package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;
import net.roederapp.aoc.lib.geometry.Area2D;
import net.roederapp.aoc.lib.geometry.BigPoint;
import net.roederapp.aoc.lib.geometry.Point;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/*
 * Part 2:
 * TOO HIGH:
 * 16318
 * 16317
 */
public class Day14 extends StandardAocDay<Long> {

    private static final Pattern ROBOT_PATTERN = Pattern.compile("p=(-?\\d+),(-?\\d+) v=(-?\\d+),(-?\\d+)");

    @Override
    public Long runDayPart1OnInput(String input) {
        List<Matcher> matchers = FileMatcher.readInput(ROBOT_PATTERN, input);
        Area2D inBounds = matchers.size() <= 12 ?
                new Area2D(BigPoint.ORIGIN, new BigPoint(10, 6)):
                new Area2D(BigPoint.ORIGIN, new BigPoint(100, 102));

        Set<Robot> robots = matchers.stream()
                .map(m -> new Robot(m, inBounds))
                .peek(r -> {
                    for(int i = 0; i < 100; i++) r.move();
                }).collect(Collectors.toSet());

        return Arrays.stream(inBounds.quadrants()).mapToLong(q ->
                robots.stream().filter(r -> q.containsPoint(r.position)).count()
        ).reduce(1, (a, b) -> a * b);
    }

    @Override
    //This is a terrible puzzle.
    public Long runDayPart2OnInput(String input) {
        List<Matcher> matchers = FileMatcher.readInput(ROBOT_PATTERN, input);
        Area2D inBounds = matchers.size() <= 12 ?
                new Area2D(BigPoint.ORIGIN, new BigPoint(10, 6)):
                new Area2D(BigPoint.ORIGIN, new BigPoint(100, 102));

        Set<Robot> robots = matchers.stream()
                .map(m -> new Robot(m, inBounds))
                .collect(Collectors.toSet());

        for(long move = 0; move < 220000; move++) {
            List<String> map = charTree(robots, inBounds);

            boolean hasBlock = false;

            for(String s : map) {
                // If what the tree looked like was communicated ahead of time, then I would have written a proper check.
                // However, I don't respect this puzzle.
                if(s.contains("###############################")) {
                    hasBlock = true;
                }
            }

            if(hasBlock) {
                //System.out.println("Move " + move);
                //for (String line : map) {
                //    System.out.println(line);
                //}
                //System.out.println();
                return move;
            }
            robots.parallelStream().forEach(Robot::move);
        }

        return 0L;
    }

    @Override
    public int dayNumber() {
        return 14;
    }

    private static class Robot {

        final Point velocityVector;
        final Area2D inBounds;
        Point position;

        Robot(Matcher m, Area2D inBounds) {
            position = new Point(m.group(1), m.group(2));
            velocityVector = new Point(m.group(3), m.group(4));
            this.inBounds = inBounds;
        }

        public void move() {
            position = position.add(velocityVector);
            if(!inBounds.containsPoint(position)) {
                long newX = position.x, newY = position.y;

                while (newX < 0) {
                    newX += inBounds.width().longValue();
                }
                while (newY < 0) {
                    newY += inBounds.height().longValue();
                }

                position = new Point(newX % inBounds.width().longValue(), newY % inBounds.height().longValue());
            }
        }
    }

    private List<String> charTree(Set<Robot> robots, Area2D inBounds) {
        int w = inBounds.width().intValue(), h = inBounds.height().intValue();
        char[][] grid = new char[h][w];

        for(int y = 0; y < h; y++) {
            for(int x = 0; x < w; x++) {
                grid[y][x] = '.';
            }
        }

        robots.parallelStream().map(x -> x.position).forEach(p -> grid[(int) p.y][(int) p.x] = '#');

        return Arrays.stream(grid).map(String::new).toList();
    }
}
