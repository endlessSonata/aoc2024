package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Day05 extends StandardAocDay<Long> {
    @Override
    public Long runDayPart1OnInput(String input) {
        ParsedInput parsedInput = new ParsedInput(input);

        return parsedInput.updates
                .parallelStream()
                .filter(x -> isValidUpdate(x, parsedInput.rules))
                .mapToLong(x -> x[Math.floorDiv(x.length, 2)])
                .sum();
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        ParsedInput parsedInput = new ParsedInput(input);

        return parsedInput.updates
                .parallelStream()
                .filter(x -> !isValidUpdate(x, parsedInput.rules))
                .map(x -> fixUpdate(x, parsedInput.rules))
                .mapToLong(x -> x[Math.floorDiv(x.length, 2)])
                .sum();
    }

    private boolean isValidUpdate(int[] update, List<int[]> rules) {
        return findInvalidUpdate(update, rules) == null;
    }

    private int[] findInvalidUpdate(int[] update, List<int[]> rules) {

        for(int i = 0; i < update.length - 1; i++) {
            for(int j = i + 1; j < update.length; j++) {
                int before = update[i], after = update[j];

                for(int[] rule : rules){
                    if(after == rule[0] && before == rule[1]) return new int[]{i, j};
                }
            }
        }

        return null;
    }

    private int[] fixUpdate(int[] update, List<int[]> rules) {

        int[] invalidUpdate = findInvalidUpdate(update, rules);
        while (invalidUpdate != null) {
            int temp = update[invalidUpdate[0]];
            update[invalidUpdate[0]] = update[invalidUpdate[1]];
            update[invalidUpdate[1]] = temp;

            invalidUpdate = findInvalidUpdate(update, rules);
        }

        return update;
    }

    private static class ParsedInput {

        final List<int[]> rules = new ArrayList<>();
        final List<int[]> updates = new ArrayList<>();

        public ParsedInput(String file) {
            boolean updatesSection = false;
            for(String line : FileMatcher.readInput(file)) {
                if("".equals(line)) {
                    updatesSection = true;
                    continue;
                }

                if(updatesSection) {
                    updates.add(Arrays.stream(line.split(",")).mapToInt(Integer::parseInt).toArray());
                } else {
                    String[] split = line.split("\\|");
                    rules.add(new int[]{Integer.parseInt(split[0]), Integer.parseInt(split[1])});
                }
            }
        }
    }

    @Override
    public int dayNumber() {
        return 5;
    }
}
