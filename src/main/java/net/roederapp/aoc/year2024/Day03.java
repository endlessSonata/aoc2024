package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PART 1:
 * TOO LOW:
 * 36583451
 */
public class Day03 extends StandardAocDay<Long> {

    public static final Pattern MUL_PATTERN_PART1 = Pattern.compile("mul\\((\\d{1,3}),(\\d{1,3})\\)");
    public static final Pattern MUL_PATTERN_PART2 = Pattern.compile("do(n't)?\\(\\)|mul\\((\\d{1,3}),(\\d{1,3})\\)");

    @Override
    public Long runDayPart1OnInput(String input) {
        List<String> lines = FileMatcher.readInput(input);

        return lines.parallelStream().mapToLong(x -> {
            long sum = 0;
            Matcher m = MUL_PATTERN_PART1.matcher(x);

            while (m.find()) {
                sum += Long.parseLong(m.group(1)) * Long.parseLong(m.group(2));
            }

            return sum;
        }).sum();
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        List<String> lines = FileMatcher.readInput(input);

        boolean doing = true;
        long sum = 0;

        for(String line : lines) {
            Matcher m = MUL_PATTERN_PART2.matcher(line);

            while (m.find()) {
                if(m.group(2) == null) {
                    doing = m.group(1) == null;
                } else if (doing) {
                    sum += Long.parseLong(m.group(2)) * Long.parseLong(m.group(3));
                }
            }
        }

        return sum;
    }

    @Override
    public int dayNumber() {
        return 3;
    }
}
