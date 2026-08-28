package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.ArrayUtil;
import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.FinalAocDay;

import java.util.ArrayList;
import java.util.List;

public class Day25 extends FinalAocDay<Long> {
    @Override
    public Long runDayOnInput(String input) {
        ParsedInput parsedInput = new ParsedInput(input);
        long fits = 0;
        for(int[] lock : parsedInput.locks) {
            for(int[] key : parsedInput.keys) {
                boolean doesFit = true;
                for(int i = 0; i < key.length; i++) {
                    if(lock[i] + key[i] >= 6) {
                        doesFit = false;
                        break;
                    }
                }
                if(doesFit) fits++;
            }
        }
        return fits;
    }

    @Override
    public int dayNumber() {
        return 25;
    }

    public static class ParsedInput {

        private static final String BASE_ROW = "#####";
        public final List<int[]> locks = new ArrayList<>();
        public final List<int[]> keys = new ArrayList<>();

        public ParsedInput(String input) {
            List<String> forGrid = new ArrayList<>(7);
            for(String line : FileMatcher.readInput(input)) {
                if(line.isEmpty()) {
                    parseGrid(forGrid);
                    forGrid = new ArrayList<>(7);
                } else {
                    forGrid.add(line);
                }
            }

            if(!forGrid.isEmpty()) {
                parseGrid(forGrid);
            }
        }

        private void parseGrid(List<String> forGrid) {
            boolean isLock = BASE_ROW.equals(forGrid.get(0));
            char[][] rotated = ArrayUtil.rotate(ArrayUtil.charArrayFromLines(forGrid));
            int[] counts = new int[rotated.length];

            for(int i = 0; i < rotated.length; i++) {
                counts[i] = -1;
                for(int j = 0; j < rotated[i].length; j++) {
                    if(rotated[i][j] == '#') {
                        counts[i]++;
                    }
                }
            }

            if(isLock) {
                locks.add(counts);
            } else {
                keys.add(counts);
            }
        }
    }
}
