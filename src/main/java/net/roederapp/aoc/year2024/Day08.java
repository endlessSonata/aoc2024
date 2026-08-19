package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;
import net.roederapp.aoc.lib.geometry.Area2D;
import net.roederapp.aoc.lib.geometry.Point;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * PART 1:
 * TOO HIGH:
 * 279
 */
public class Day08 extends StandardAocDay<Long> {
    @Override
    public Long runDayPart1OnInput(String input) {
        char[][] map = FileMatcher.read2dInput(input);

        Map<Character, List<Point>> stations = new HashMap<>();
        for(int y = 0; y < map.length; y++) {
            for(int x = 0; x < map[y].length; x++) {
                if(map[y][x] != '.') {
                    stations.putIfAbsent(map[y][x], new ArrayList<>());
                    stations.get(map[y][x]).add(new Point(x, y));
                }
            }
        }

        Area2D inBounds = new Area2D(new Point(0, 0), new Point(map[0].length - 1, map.length - 1));

        return stations.values()
                .parallelStream()
                .flatMap(x -> findAntinodesForStations(x).parallelStream())
                .distinct()
                .filter(inBounds::containsPoint)
                .count();
    }

    public static Set<Point> findAntinodesForStations(List<Point> stations) {
        Set<Point> antinodes = new HashSet<>();

        for(int i = 0; i < stations.size(); i++) {
            for(int j = 0; j < stations.size(); j++) {
                if(i == j) continue;
                antinodes.add(findAntinodeFor(stations.get(i), stations.get(j)));
            }
        }

        return antinodes;
    }

    public static Point findAntinodeFor(Point forStation, Point reflectingStation) {
        long dx = forStation.x - reflectingStation.x;
        long dy = forStation.y - reflectingStation.y;

        return new Point(forStation.x + dx, forStation.y + dy);
    }

    public static Set<Point> findAllAntinodesForStations(List<Point> stations, Area2D inBounds) {
        Set<Point> antinodes = new HashSet<>();

        for(int i = 0; i < stations.size(); i++) {
            for(int j = 0; j < stations.size(); j++) {
                if(i == j) continue;
                antinodes.addAll(findAllAntinodesFor(stations.get(i), stations.get(j), inBounds));
            }
        }

        return antinodes;
    }

    public static Set<Point> findAllAntinodesFor(Point forStation, Point reflectingStation, Area2D inBounds) {
        long dx = forStation.x - reflectingStation.x;
        long dy = forStation.y - reflectingStation.y;

        Set<Point> antinodes = new HashSet<>();
        Point checkingPoint = forStation;

        while (inBounds.containsPoint(checkingPoint)) {
            antinodes.add(checkingPoint);
            checkingPoint = new Point(checkingPoint.x + dx, checkingPoint.y + dy);
        }

        return antinodes;
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        char[][] map = FileMatcher.read2dInput(input);

        Map<Character, List<Point>> stations = new HashMap<>();
        for(int y = 0; y < map.length; y++) {
            for(int x = 0; x < map[y].length; x++) {
                if(map[y][x] != '.') {
                    stations.putIfAbsent(map[y][x], new ArrayList<>());
                    stations.get(map[y][x]).add(new Point(x, y));
                }
            }
        }

        Set<Character> ignored = stations.entrySet()
                .stream()
                .filter(x -> x.getValue().size() == 1)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        for(Character c : ignored) {
            stations.remove(c);
        }

        Area2D inBounds = new Area2D(new Point(0, 0), new Point(map[0].length - 1, map.length - 1));

        return stations.values()
                .parallelStream()
                .flatMap(x -> findAllAntinodesForStations(x, inBounds).parallelStream())
                .distinct()
                .filter(inBounds::containsPoint)
                .count();
    }

    @Override
    public int dayNumber() {
        return 8;
    }
}
