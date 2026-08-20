package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;
import net.roederapp.aoc.lib.geometry.Area2D;
import net.roederapp.aoc.lib.geometry.Direction2D;
import net.roederapp.aoc.lib.geometry.Point;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class Day12 extends StandardAocDay<Long> {

    @Override
    public Long runDayPart1OnInput(String input) {
        return findAllSectors(input).parallelStream().mapToLong(x -> x.cells.size() * x.calculatePerimeter()).sum();
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        return findAllSectors(input).stream().mapToLong(x -> x.cells.size() * x.calculateSides()).sum();
    }

    @Override
    public int dayNumber() {
        return 12;
    }

    private Set<Sector> findAllSectors(String input) {
        char[][] grid = FileMatcher.read2dInput(input);
        Area2D inBounds = new Area2D(grid);

        Set<Sector> sectors = new HashSet<>();

        for(Point p : inBounds) {
            if(inAnySector(p, sectors)) continue;

            char c = grid[(int) p.y][(int) p.x];
            Sector newSector = new Sector(c);
            newSector.cells.add(p);

            if(populateSector(p, sectors, newSector, grid, inBounds)) sectors.add(newSector);
        }

        return sectors;
    }

    private boolean populateSector(Point p, Set<Sector> sectors, Sector newSector, char[][] grid, Area2D inBounds) {
        if(inAnySector(p, sectors)) return false;

        for(Direction2D d : Direction2D.values()) {
            Point neighbor = p.add(d);
            if(newSector.cells.contains(neighbor) || !inBounds.containsPoint(neighbor)) continue;

            if(grid[(int) p.y][(int) p.x] == grid[(int) neighbor.y][(int) neighbor.x]) {
                newSector.cells.add(neighbor);
                if(!populateSector(neighbor, sectors, newSector, grid, inBounds)) return false;
            }
        }

        return true;
    }

    private boolean inAnySector(Point p, Set<Sector> sectors) {
        return sectors.stream().anyMatch(x -> x.cells.contains(p));
    }

    public record Sector(char crop, Set<Point> cells) {
        Sector(char crop) {
            this(crop, new TreeSet<>());
        }

        public long calculatePerimeter() {
            return cells.parallelStream().mapToLong(p -> {
                int per = 0;
                for(Direction2D d : Direction2D.values()) {
                    if(!cells.contains(p.add(d))) per++;
                }
                return per;
            }).sum();
        }

        public long calculateSides() {
            return calculateSidesOnOneAxis(cells) + calculateSidesOnOneAxis(cells.stream().map(Point::swapAxes).collect(Collectors.toSet()));
        }
    }

    private static long calculateSidesOnOneAxis(Set<Point> cells) {
        long minX = Long.MAX_VALUE, minY = Long.MAX_VALUE;
        long maxX = Long.MIN_VALUE, maxY = Long.MIN_VALUE;

        for(Point p : cells) {
            minX = Math.min(p.x, minX);
            minY = Math.min(p.y, minY);
            maxX = Math.max(p.x, maxX);
            maxY = Math.max(p.y, maxY);
        }

        maxY++;

        boolean[] lastContained = new boolean[(int) (maxX - minX + 1)];
        long sum = 0;

        for(long y = minY; y <= maxY; y++) {
            StringBuilder sb = new StringBuilder();
            for(long x = minX; x <= maxX; x++) {
                int index = (int) (x - minX);
                boolean contains = cells.contains(new Point(x, y));
                boolean isTransition = lastContained[index] ^ contains;

                if(isTransition) sb.append(contains ? "^" : "v");
                else sb.append("#");

                lastContained[index] = contains;
            }
            sum += countTransitions(sb.toString());
        }

        return sum;
    }

    public static long countTransitions(String line) {
        if(!line.contains("^") && !line.contains("v")) return 0;
        if(!line.contains("#") && !line.contains("v")) return 1;
        if(!line.contains("#") && !line.contains("^")) return 1;
        return Arrays.stream(line.split("#")).mapToLong(x -> {
            if(x.isEmpty()) return 0L;
            if(!x.contains("^") || !x.contains("v")) return 1L;

            long transitions = 1;
            char last = x.charAt(0);

            for(int i = 1; i < x.length(); i ++) {
                if(last != x.charAt(i)) transitions++;
                last = x.charAt(i);
            }

            return transitions;
        }).sum();
    }
}
