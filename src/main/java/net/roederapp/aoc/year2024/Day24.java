package net.roederapp.aoc.year2024;

import lombok.ToString;
import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.TwoSet;
import net.roederapp.aoc.lib.day.SplitOutputAocDay;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Day24 extends SplitOutputAocDay<Long, String> {

    private static final Pattern GATE_PATTERN = Pattern.compile("(\\S{3}) (AND|X?OR) (\\S{3}) -> (\\S{3})");
    private static final Pattern WIRE_PATTERN = Pattern.compile("(\\S{3}): (1|0)");
    private static final Pattern Z_WIRE_PATTERN = Pattern.compile("z(\\d\\d)");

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

    @Override
    public String runDayPart2OnInput(String input) {
        Set<Gate> gates = FileMatcher.readInput(GATE_PATTERN, input).stream().map(Gate::new).collect(Collectors.toSet());
        Set<String> involved = new TreeSet<>();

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

        if(involved.size() == 8)
            return involved.stream().sorted().collect(Collectors.joining(","));

        //all of the OR gates should output to a carrier half adder except for the last Z wire's or
        for(Gate g : gates) {
            if(g.op.equals("OR") && !g.dest.equals(String.format("z%02d", numberOfZWires))) {
                if(gates.stream().filter(g2 -> g2.inputs.contains(g.dest)).count() != 2) {
                    involved.add(g.dest);
                }
            }
        }
        // in my puzzle input, nothing was caught by this...

        if(involved.size() == 8)
            return involved.stream().sorted().collect(Collectors.joining(","));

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

        //check for problems with the input half adders' outputs
        for(int i = 0; i < numberOfEachInputWires; i++) {

        }

        if(involved.size() == 8)
            return involved.stream().sorted().collect(Collectors.joining(","));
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
            inputs = new TwoSet<>(m.group(1), m.group(3));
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
    }

    @Override
    public int dayNumber() {
        return 24;
    }
}
