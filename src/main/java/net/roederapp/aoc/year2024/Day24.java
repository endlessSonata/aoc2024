package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.TwoSet;
import net.roederapp.aoc.lib.day.SplitOutputAocDay;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * PART 2:
 * WRONG:
 * cqk,gds,jrs,ksw,wrk,z15,z21,z34
 */
public class Day24 extends SplitOutputAocDay<Long, String> {

    private static final Pattern GATE_PATTERN = Pattern.compile("(\\S{3}) (AND|X?OR) (\\S{3}) -> (\\S{3})");
    private static final Pattern WIRE_PATTERN = Pattern.compile("(\\S{3}): (1|0)");
    private static final Pattern Z_WIRE_PATTERN = Pattern.compile("z(\\d\\d)");
    private static final Pattern XYZ_WIRE_PATTERN = Pattern.compile("[xyz](\\d\\d)");

    @Override
    public Long runDayPart1OnInput(String input) {
        Map<String, Boolean> wires = new TreeMap<>(
                FileMatcher.readInput(WIRE_PATTERN, input)
                .stream()
                .collect(Collectors.toMap(m -> m.group(1), m -> 1 == Integer.parseInt(m.group(2))))
        );

        Set<Gate> gates = new HashSet<>();
        for(Matcher m : FileMatcher.readInput(GATE_PATTERN, input)) {
            gates.add(new Gate(m));
        }

        boolean foundWrite = true;
        while (foundWrite) {
            foundWrite = false;
            Set<Gate> toRemove = new HashSet<>();
            for(Gate g : gates) {
                if(g.writeWire(wires)) {
                    toRemove.add(g);
                    foundWrite = true;
                }
            }
            gates.removeAll(toRemove);
        }

        return wires.entrySet()
                .stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .map(Z_WIRE_PATTERN::matcher)
                .filter(Matcher::matches)
                .mapToLong(x -> 1L << Integer.parseInt(x.group(1)))
                .sum();
    }

    /*
    i ended up accidentally working out the solution to this one by hand while investigating ways to implement this...
    i might come back to this puzzle later if i feel compelled to

    y14 AND x14 -> qgm
        gnp OR qgm -> ccp

    x15 XOR y15 -> hhw
        ccp XOR hhw -> fph
        hhw AND ccp -> snp
    x15 AND y15 -> mnh
        snp OR mnh -> z15

    cqk,fph,gds,jrs,wrk,z15,z21,z34
     */
    @Override
    public String runDayPart2OnInput(String input) {
        Set<Gate> gates = FileMatcher.readInput(GATE_PATTERN, input).stream().map(Gate::new).collect(Collectors.toSet());
        Set<String> involved = new TreeSet<>();
        Set<String> intermediateWires = new TreeSet<>();

        Set<Gate> orGates = gates.stream().filter(g -> g.op.equals("OR")) .collect(Collectors.toSet());
        Set<Gate> xorGates = gates.stream().filter(g -> g.op.equals("XOR")) .collect(Collectors.toSet());
        Set<Gate> andGates = gates.stream().filter(g -> g.op.equals("AND")) .collect(Collectors.toSet());

        for(Gate g : gates) {
            for(String wire : Set.of(g.dest, g.inputs.item1, g.inputs.item2)) {
                if(!XYZ_WIRE_PATTERN.matcher(wire).matches()) {
                    intermediateWires.add(wire);
                }
            }
        }

        final int numberOfZWires = gates.stream()
                .map(g -> g.dest)
                .map(Z_WIRE_PATTERN::matcher)
                .filter(Matcher::matches)
                .map(m -> m.group(1))
                .mapToInt(Integer::parseInt)
                .max().getAsInt();

        //check for Z wires not on xor
        for(Gate g : gates) {
            Matcher m = Z_WIRE_PATTERN.matcher(g.dest);
            if(m.matches() && !g.op.equals("XOR")) {
                int wireNumber = Integer.parseInt(m.group(1));
                if(wireNumber != numberOfZWires) {
                    involved.add(g.dest);
                } else if (!g.op.equals("OR")) {
                    involved.add(g.dest);
                }
            }
        }

        if(involved.size() == 8) return involved.stream().sorted().collect(Collectors.joining(","));

        //check that all OR gate inputs come from AND gates
        for(Gate g : orGates) {
            for(String inputWire : g.inputs) {
                if(andGates.stream().noneMatch(ag -> ag.dest.equals(inputWire))) {
                    involved.add(inputWire);
                }
            }
        }

        if(involved.size() == 8) return involved.stream().sorted().collect(Collectors.joining(","));

        //check that all AND gates from XY only output to an OR (except for x00 & y00)
        for(Gate ag : andGates) {
            if(ag.inputs.stream().allMatch(i -> XYZ_WIRE_PATTERN.matcher(i).matches()) &&
                    !(ag.inputs.item1.charAt(1) == '0' && ag.inputs.item1.charAt(2) == '0') &&
                    orGates.stream().noneMatch(og -> og.inputs.contains(ag.dest))) {
                involved.add(ag.dest);
            }
        }

        if(involved.size() == 8) return involved.stream().sorted().collect(Collectors.joining(","));

        //all the OR gates should output to a carrier half adder except for the last Z wire's or
        for(Gate g : orGates) {
            if(!g.dest.equals(String.format("z%02d", numberOfZWires))) {
                if(gates.stream().filter(g2 -> g2.inputs.contains(g.dest)).count() != 2) {
                    involved.add(g.dest);
                }
            }
        }
        // in my puzzle input, nothing was caught by this...

        if(involved.size() == 8) return involved.stream().sorted().collect(Collectors.joining(","));

        //identify all the gates involved for the input half adders'
        final int numberOfEachInputWires = numberOfZWires - 1;
        List<HalfAdder> firstHalfAdders = new ArrayList<>(numberOfEachInputWires);

        for(int i = 0; i < numberOfEachInputWires; i++) {
            TwoSet<String> wireInputs = new TwoSet<>(String.format("x%02d", i), String.format("y%02d", i));
            List<Gate> firstGates = gates.stream().filter(x -> x.inputs.equals(wireInputs)).toList();
            assert firstGates.size() == 2;
            if(firstGates.get(0).op.equals("XOR")) {
                firstHalfAdders.add(new HalfAdder(firstGates.get(0), firstGates.get(1)));
            } else {
                firstHalfAdders.add(new HalfAdder(firstGates.get(1), firstGates.get(0)));
            }
        }

        Map<Integer, HalfAdder> secondHalfAdders = new HashMap<>();

        //validate the X/Y -> XOR -> XOR Z route where possible
        for(int i = 1; i < numberOfEachInputWires; i++) {
            if(!involved.contains(String.format("z%02d", i))) {
                HalfAdder ha = firstHalfAdders.get(i);
                Optional<Gate> nextXor = xorGates.stream().filter(xg -> xg.inputs.contains(ha.xor.dest)).findFirst();
                Optional<Gate> nextAnd = andGates.stream().filter(ag -> ag.inputs.contains(ha.xor.dest)).findFirst();
                if(nextXor.isPresent() && nextAnd.isPresent()) {
                    //double check next xor goes to correct Z
                    Gate g = nextXor.get();
                    if(!g.dest.equals(String.format("z%02d", i))) {
                        involved.add(ha.xor.dest);// no hits on my input
                    } else {
                        secondHalfAdders.put(i, new HalfAdder(nextXor.get(), nextAnd.get()));
                    }
                } else {
                    involved.add(ha.xor.dest);
                }
            }
        }


        if(involved.size() == 8) return involved.stream().sorted().collect(Collectors.joining(","));
        return null;
    }

    private record HalfAdder(Gate xor, Gate and) {

        public String toString() {
            return String.format(xor.inputs.item1 + "+" + xor.inputs.item2 + "=" + xor.dest + "|" + and.dest);
        }

        public String sum() {
            return xor.dest;
        }

        public String carry() {
            return and.dest;
        }
    }

    private static class Gate {
        public final String op, dest;
        public final TwoSet<String> inputs;

        public Gate(Matcher m) {
            if(XYZ_WIRE_PATTERN.matcher(m.group(1)).matches() && XYZ_WIRE_PATTERN.matcher(m.group(3)).matches()) {
                if(m.group(1).charAt(0) == 'x') {
                    inputs = new TwoSet<>(m.group(1), m.group(3));
                } else {
                    inputs = new TwoSet<>(m.group(3), m.group(1));
                }
            } else {
                inputs = new TwoSet<>(m.group(1), m.group(3));
            }
            op = m.group(2);
            dest = m.group(4);
        }

        public boolean writeWire(Map<String, Boolean> wires) {
            if(wires.containsKey(inputs.item1) && wires.containsKey(inputs.item2)) {
                boolean result;
                switch (op) {
                    case "AND" -> result = wires.get(inputs.item1) && wires.get(inputs.item2);
                    case "XOR" -> result = wires.get(inputs.item1) ^ wires.get(inputs.item2);
                    case "OR" -> result = wires.get(inputs.item1) || wires.get(inputs.item2);
                    default -> {
                        return true;
                    }
                }
                wires.put(dest, result);
                return true;
            }
            return false;
        }

        public String toString() {
            return String.format("%s %s %s -> %s", inputs.item1, op, inputs.item2, dest);
        }
    }

    @Override
    public int dayNumber() {
        return 24;
    }
}
