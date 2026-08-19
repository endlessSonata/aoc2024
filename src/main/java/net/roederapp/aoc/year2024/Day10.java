package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;
import net.roederapp.aoc.lib.geometry.Area2D;
import net.roederapp.aoc.lib.geometry.Direction2D;
import net.roederapp.aoc.lib.geometry.Point;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Day10 extends StandardAocDay<Long> {

    @Override
    public Long runDayPart1OnInput(String input) {
        int[][] map = FileMatcher.read2dIntGridInput(input);
        Set<Point> trailheads = new HashSet<>();
        Area2D inBounds = new Area2D(new Point(0, 0), new Point(map[0].length - 1, map.length - 1));
        for(int y = 0; y < map.length; y++) {
            for(int x = 0; x < map.length; x++) {
                if(map[y][x] == 0) trailheads.add(new Point(x, y));
            }
        }

        return trailheads.parallelStream().mapToLong(x -> calculateScore(map, x, inBounds).size()).sum();
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        int[][] map = FileMatcher.read2dIntGridInput(input);
        Set<Point> trailheads = new HashSet<>();
        Area2D inBounds = new Area2D(new Point(0, 0), new Point(map[0].length - 1, map.length - 1));
        for(int y = 0; y < map.length; y++) {
            for(int x = 0; x < map.length; x++) {
                if(map[y][x] == 0) trailheads.add(new Point(x, y));
            }
        }

        return trailheads.parallelStream().mapToLong(x -> calculateRating(map, x, inBounds)).sum();
    }

    private Set<Point> calculateScore(int[][] map, Point location, Area2D inBounds) {
        int height = map[(int) location.y][(int) location.x];

        return Arrays.stream(Direction2D.values())
                .parallel()
                .map(location::add)
                .filter(inBounds::containsPoint)
                .filter(x -> height + 1 == map[(int) x.y][(int) x.x])
                .flatMap(x -> {
                    if(height == 8) return Stream.of(x);
                    return calculateScore(map, x, inBounds).stream();
                }).collect(Collectors.toSet());
    }

    private long calculateRating(int[][] map, Point location, Area2D inBounds) {
        int height = map[(int) location.y][(int) location.x];

        return Arrays.stream(Direction2D.values())
                .parallel()
                .map(location::add)
                .filter(inBounds::containsPoint)
                .filter(x -> height + 1 == map[(int) x.y][(int) x.x])
                .mapToLong(x -> {
                    if(height == 8) return 1L;
                    return calculateRating(map, x, inBounds);
                }).sum();
    }

    @Override
    public int dayNumber() {
        return 10;
    }
}
