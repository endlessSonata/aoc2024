package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.SpecialMath;
import net.roederapp.aoc.lib.day.StandardAocDay;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Arrays;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class Day07 extends StandardAocDay<Long> {
    private static final Pattern PATTERN = Pattern.compile("(\\d+): ([ \\d]+)");

    @Override
    public Long runDayPart1OnInput(String input) {
        return parseInput(input)
                .filter(x -> countPossibilities(x) > 0)
                .mapToLong(Pair::getLeft)
                .sum();
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        return parseInput(input)
                .filter(Day07::hasPossibilityWithConcat)
                .mapToLong(Pair::getLeft)
                .sum();
    }

    @Override
    public int dayNumber() {
        return 7;
    }

    private static long countPossibilities(Pair<Long, long[]> equation) {
        long[] values = equation.getRight();
        long expected = equation.getLeft();
        return SpecialMath.combinateBooleans((byte) (values.length - 1))
                .filter(operators -> {
                    long result = operators.get(0) ? values[0] + values[1] : values[0] * values[1];

                    for(int i = 1; i < operators.size(); i++) {
                        result = operators.get(i) ? result + values[i + 1] : result * values[i + 1];
                    }

                    return expected == result;
                }).count();
    }

    private static boolean hasPossibilityWithConcat(Pair<Long, long[]> equation) {
        long[] values = equation.getRight();
        long expected = equation.getLeft();

        return hasPossibilityWithConcat(expected, values, values[0] * values[1], 2) ||
                hasPossibilityWithConcat(expected, values, values[0] + values[1], 2) ||
                hasPossibilityWithConcat(expected, values, concat(values[0], values[1]), 2);
    }

    private static boolean hasPossibilityWithConcat(long expected, long[] values, long currentValue, int pos) {
        if(pos >= values.length) return currentValue == expected;

        if(pos == values.length - 1) {
            return currentValue * values[pos] == expected ||
                    currentValue + values[pos] == expected ||
                    concat(currentValue, values[pos]) == expected;
        }

        return hasPossibilityWithConcat(expected, values, currentValue * values[pos], pos + 1) ||
                hasPossibilityWithConcat(expected, values, currentValue + values[pos], pos + 1) ||
                hasPossibilityWithConcat(expected, values, concat(currentValue, values[pos]), pos + 1);
    }

    private static long concat(long a, long b) {
        return Long.parseLong(Long.toString(a) + b);
    }

    private static Stream<Pair<Long, long[]>> parseInput(String input) {
        return FileMatcher.readInput(PATTERN, input)
                .parallelStream()
                .map(x -> Pair.of(Long.parseLong(x.group(1)), Arrays.stream(x.group(2).split(" ")).mapToLong(Long::parseLong).toArray()));
    }
}
