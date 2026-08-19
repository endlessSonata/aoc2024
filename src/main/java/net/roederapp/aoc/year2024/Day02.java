package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;

import java.util.ArrayList;
import java.util.List;

public class Day02 extends StandardAocDay<Long> {
    @Override
    public Long runDayPart1OnInput(String input) {
        List<List<Long>> lines = FileMatcher.readCsvInput(input, ' ').stream().map(x -> x.stream().map(Long::parseLong).toList()).toList();

        return lines.parallelStream().filter(this::hasGoodLevels).count();
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        List<List<Long>> lines = FileMatcher.readCsvInput(input, ' ').stream().map(x -> x.stream().map(Long::parseLong).toList()).toList();

        return lines.parallelStream().filter(this::iterateSingleRemovedHasGoodLevels).count();
    }

    private boolean strictlyIncreasing(List<Long> list) {
        long lastVal = list.get(0);

        for(int i = 1; i < list.size(); i++) {
            if(list.get(i) <= lastVal) return false;
            lastVal = list.get(i);
        }

        return true;
    }

    private boolean strictlyDecreasing(List<Long> list) {
        long lastVal = list.get(0);

        for(int i = 1; i < list.size(); i++) {
            if(list.get(i) >= lastVal) return false;
            lastVal = list.get(i);
        }

        return true;
    }

    private boolean deltaInRange(List<Long> list, long min, long max) {
        long lastVal = list.get(0);

        for(int i = 1; i < list.size(); i++) {
            long delta = Math.abs(lastVal - list.get(i));
            if(delta > max || delta < min) return false;
            lastVal = list.get(i);
        }

        return true;
    }

    private boolean iterateSingleRemovedHasGoodLevels(List<Long> x) {
        if(hasGoodLevels(x)) return true;

        for(int i = 0; i < x.size(); i++) {
            List<Long> dupe = new ArrayList<>(x);
            dupe.remove(i);

            if(hasGoodLevels(dupe)) return true;
        }

        return false;
    }

    private boolean hasGoodLevels(List<Long> x) {
        return (strictlyIncreasing(x) || strictlyDecreasing(x)) && deltaInRange(x, 1, 3);
    }

    @Override
    public int dayNumber() {
        return 2;
    }
}
