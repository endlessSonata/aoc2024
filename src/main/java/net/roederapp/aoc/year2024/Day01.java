package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day01 extends StandardAocDay<Long> {

    public static final Pattern INPUT_PATTERN = Pattern.compile("^(\\d+) +(\\d+)$");

    @Override
    public Long runDayPart1OnInput(String input) {
        List<Matcher> matcherList = FileMatcher.readInput(INPUT_PATTERN, input);

        List<Long> column1 = new ArrayList<>(matcherList.size()),
                   column2 = new ArrayList<>(matcherList.size());

        for(Matcher m : matcherList) {
            column1.add(Long.parseLong(m.group(1)));
            column2.add(Long.parseLong(m.group(2)));
        }

        Collections.sort(column1);
        Collections.sort(column2);

        long delta = 0;

        for(int i = 0; i < column1.size(); i++) {
            delta += Math.abs(column1.get(i) - column2.get(i));
        }

        return delta;
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        List<Matcher> matcherList = FileMatcher.readInput(INPUT_PATTERN, input);

        List<Long> column1 = new ArrayList<>(matcherList.size());
        HashMap<Long, Long> column2 = new HashMap<>();

        for(Matcher m : matcherList) {
            column1.add(Long.parseLong(m.group(1)));
            long column2Val = Long.parseLong(m.group(2));
            column2.putIfAbsent(column2Val, 0L);
            column2.computeIfPresent(column2Val, (k, v) -> v + 1);
        }


        long sum = 0;

        for(Long val : column1) {
            sum += val * column2.getOrDefault(val, 0L);
        }

        return sum;
    }

    @Override
    public int dayNumber() {
        return 1;
    }
}
