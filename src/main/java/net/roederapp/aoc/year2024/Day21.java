package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;
import net.roederapp.aoc.lib.geometry.Direction2D;
import net.roederapp.aoc.lib.geometry.Point;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/*
 * This definitely isn't as clean as can be, but it works!
 */
public class Day21 extends StandardAocDay<Long> {

    private static final Map<Character, Point> NUMBER_PAD_POINTS = new TreeMap<>(), D_PAD_POINTS = new TreeMap<>();

    static {
        NUMBER_PAD_POINTS.put('7', Point.ORIGIN);
        NUMBER_PAD_POINTS.put('8', new Point(1, 0));
        NUMBER_PAD_POINTS.put('9', new Point(2, 0));

        NUMBER_PAD_POINTS.put('4', new Point(0, 1));
        NUMBER_PAD_POINTS.put('5', new Point(1, 1));
        NUMBER_PAD_POINTS.put('6', new Point(2, 1));

        NUMBER_PAD_POINTS.put('1', new Point(0, 2));
        NUMBER_PAD_POINTS.put('2', new Point(1, 2));
        NUMBER_PAD_POINTS.put('3', new Point(2, 2));

        NUMBER_PAD_POINTS.put('0', new Point(1, 3));
        NUMBER_PAD_POINTS.put('A', new Point(2, 3));

        D_PAD_POINTS.put(Direction2D.UP.symbol, new Point(1, 0));
        D_PAD_POINTS.put('A', new Point(2, 0));

        D_PAD_POINTS.put(Direction2D.LEFT.symbol, new Point(0, 1));
        D_PAD_POINTS.put(Direction2D.DOWN.symbol, new Point(1, 1));
        D_PAD_POINTS.put(Direction2D.RIGHT.symbol, new Point(2, 1));
    }

    public static final KeyPad NUMBER_PAD = new KeyPad(NUMBER_PAD_POINTS), D_PAD = new KeyPad(D_PAD_POINTS);

    @Override
    public Long runDayPart1OnInput(String input) {
        List<Code> codes = FileMatcher.readInput(input).stream().map(Code::new).toList();

        return codes.stream().mapToLong(x -> x.numericCode * shortestSequenceLength(x, 2)).sum();
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        List<Code> codes = FileMatcher.readInput(input).stream().map(Code::new).toList();

        return codes.stream().mapToLong(x -> x.numericCode * shortestSequenceLength(x, 25)).sum();
    }

    private long shortestSequenceLength(Code c, int iterations) {
        Set<String> p = calculateMovementsFor(NUMBER_PAD, c.toType);

        Map<String, Long> costs = Day21.D_PAD.costOfNextDPad(Day21.D_PAD.firstDpadCost);
        for(int i = 2; i < iterations; i++) {
            costs = Day21.D_PAD.costOfNextDPad(costs);
        }

        Map<String, Long> finalCosts = costs;
        return p.parallelStream().mapToLong(s -> Day21.D_PAD.minCostForMovement(s, finalCosts)).min().getAsLong();
    }


    public static Set<String> calculateMovementsFor(KeyPad pad, String code) {
        Set<StringBuilder> possibilities = new HashSet<>();
        possibilities.add(new StringBuilder());
        code = "A" + code;
        char[] chars = code.toCharArray();

        for(int i = 1; i < chars.length; i++) {
            Set<StringBuilder> newPossibilities = new HashSet<>();
            for(String allowedMovement : pad.getInstructionsForMovement(chars[i - 1], chars[i])) {
                for(StringBuilder sb : possibilities) {
                    StringBuilder nextSb = new StringBuilder(sb.toString());
                    nextSb.append(allowedMovement);
                    newPossibilities.add(nextSb);
                }
            }
            possibilities = newPossibilities;
        }

        return possibilities.stream().map(StringBuilder::toString).collect(Collectors.toSet());
    }

    public static class KeyPad {
        private final Map<Character, Point> inputPad;
        private final Map<Character, Map<Character, Set<String>>> cachedInstructionsForMovement = new ConcurrentHashMap<>();
        public final Map<String, Long> firstDpadCost;

        public KeyPad(Map<Character, Point> inputPad) {
            this.inputPad = inputPad;
            for(char c1 : inputPad.keySet()) {
                for(char c2 : inputPad.keySet()) {
                    getInstructionsForMovement(c1, c2);
                }
            }

            firstDpadCost = cachedInstructionsForMovement.values()
                    .stream()
                    .flatMap(x -> x.values().stream())
                    .flatMap(Collection::stream)
                    .distinct()
                    .collect(Collectors.toMap(x -> x, x -> (long) x.length()));
        }

        public Map<String, Long> costOfNextDPad(Map<String, Long> currentCosts) {
            return currentCosts
                    .entrySet()
                    .stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, e -> minCostForMovement(e.getKey(), currentCosts)));
        }

        public Long minCostForMovement(String movement, Map<String, Long> currentCosts) {
            Set<String> movements = calculateMovementsFor(this, movement);

            long min = Long.MAX_VALUE;
            for(String m : movements) {
                if(m.equals("A")) return currentCosts.get("A");
                min = Math.min(min, Arrays.stream(m.split("A")).mapToLong(x -> currentCosts.get(x + "A")).sum());
            }

            return min;
        }

        public Set<String> getInstructionsForMovement(char a, char b) {
            Map<Character, Set<String>> bMap = cachedInstructionsForMovement.computeIfAbsent(a, x -> new ConcurrentHashMap<>());
            return bMap.computeIfAbsent(b, x -> calculateInstructionsForMovement(a, b));
        }

        private Set<String> calculateInstructionsForMovement(char a, char b) {
            Set<List<Direction2D>> possibleInstructions = new HashSet<>(2);

            Point pointA = inputPad.get(a);
            Point pointB = inputPad.get(b);

            int manDist = (int) pointA.manhattanDist(pointB);

            {
                List<Direction2D> xFirst = new ArrayList<>(manDist);
                boolean doAdd = true;
                Point at = pointA;
                Direction2D toAdd = at.x > pointB.x ? Direction2D.LEFT : Direction2D.RIGHT;

                while (at.x != pointB.x) {
                    at = at.add(toAdd);
                    if(!inputPad.containsValue(at)) {
                        doAdd = false;
                        break;
                    }
                    xFirst.add(toAdd);
                }

                toAdd = at.y > pointB.y ? Direction2D.UP : Direction2D.DOWN;
                while (at.y != pointB.y && doAdd) {
                    at = at.add(toAdd);
                    if(!inputPad.containsValue(at)) {
                        doAdd = false;
                        break;
                    }
                    xFirst.add(toAdd);
                }

                if(doAdd) {
                    possibleInstructions.add(xFirst);
                }
            }

            {
                List<Direction2D> yFirst = new ArrayList<>(manDist);
                boolean doAdd = true;
                Point at = pointA;



                Direction2D toAdd = at.y > pointB.y ? Direction2D.UP : Direction2D.DOWN;
                while (at.y != pointB.y) {
                    at = at.add(toAdd);
                    if(!inputPad.containsValue(at)) {
                        doAdd = false;
                        break;
                    }
                    yFirst.add(toAdd);
                }

                toAdd = at.x > pointB.x ? Direction2D.LEFT : Direction2D.RIGHT;
                while (at.x != pointB.x) {
                    at = at.add(toAdd);
                    if(!inputPad.containsValue(at)) {
                        doAdd = false;
                        break;
                    }
                    yFirst.add(toAdd);
                }

                if(doAdd) {
                    possibleInstructions.add(yFirst);
                }
            }

            return possibleInstructions
                    .stream()
                    .map(x -> {
                        StringBuilder sb = new StringBuilder();
                        for(Direction2D d : x) {
                            sb.append(d.symbol);
                        }
                        sb.append('A');
                        return sb.toString();
                    }).collect(Collectors.toSet());
        }
    }

    private static class Code {
        final long numericCode;
        final String toType;

        public Code(String toType) {
            this.toType = toType;
            numericCode = Long.parseLong(toType.substring(0, toType.length() - 1));
        }
    }

    @Override
    public int dayNumber() {
        return 21;
    }
}
