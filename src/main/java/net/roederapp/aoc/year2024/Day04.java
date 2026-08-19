package net.roederapp.aoc.year2024;

import com.google.common.collect.Streams;
import net.roederapp.aoc.lib.ArrayUtil;
import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.ListUtil;
import net.roederapp.aoc.lib.day.StandardAocDay;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class Day04 extends StandardAocDay<Long> {

    private final Pattern XMAS = Pattern.compile("XMAS"), SAMX = Pattern.compile("SAMX");

    @Override
    public Long runDayPart1OnInput(String input) {
        List<String> lines = FileMatcher.readInput(input);
        List<String> rotatedLines = ListUtil.rotateLines(lines);
        List<String> diagonals1 = ListUtil.diagonalLines(lines);
        List<String> diagonals2 = ListUtil.diagonalLines(rotatedLines);

        Stream<String> lineStream = Streams.concat(lines.parallelStream(),
                rotatedLines.parallelStream(),
                diagonals1.parallelStream(),
                diagonals2.parallelStream());

        return lineStream.mapToLong(this::countXmasOnLine).sum();
    }

    private long countXmasOnLine(String line) {
        if(line.length() < 4) return 0;
        long count = 0;

        Matcher m = XMAS.matcher(line);
        while (m.find()) count++;
        m = SAMX.matcher(line);
        while (m.find()) count++;

        return count;
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        char[][] grid = ArrayUtil.charArrayFromLines(FileMatcher.readInput(input));

        long sum = 0;

        for(int y = 1; y < grid.length - 1; y++) {
            for(int x = 1; x < grid[y].length - 1; x++) {

                if(grid[y][x] == 'A') {
                    if (
                            (grid[y - 1][x - 1] == 'M' && grid[y + 1][x + 1] == 'S') ||
                            (grid[y - 1][x - 1] == 'S' && grid[y + 1][x + 1] == 'M')
                    ) {
                        if (
                                (grid[y - 1][x + 1] == 'M' && grid[y + 1][x - 1] == 'S') ||
                                (grid[y - 1][x + 1] == 'S' && grid[y + 1][x - 1] == 'M')
                        ) {
                            sum++;
                        }
                    }
                }
            }
        }

        return sum;
    }

    @Override
    public int dayNumber() {
        return 4;
    }
}
