package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;
import net.roederapp.aoc.lib.geometry.Direction2D;
import net.roederapp.aoc.lib.geometry.Point;
import org.apache.commons.lang3.tuple.Pair;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class Day06 extends StandardAocDay<Long> {
    @Override
    public Long runDayPart1OnInput(String input) {
        return reachesOutsideInNSteps(FileMatcher.read2dInput(input));
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        char[][] map = FileMatcher.read2dInput(input);

        Set<char[][]> possibilities = new HashSet<>();

        for(int y = 0; y < map.length; y++) {
            for(int x = 0; x < map[y].length; x++) {
                if(map[y][x] == '.') {
                    char[][] newMap = new char[map.length][];

                    for(int i = 0; i < map.length; i++) {
                        newMap[i] = new char[map[i].length];
                        System.arraycopy(map[i], 0, newMap[i], 0, map[i].length);
                    }

                    newMap[y][x] = '#';
                    possibilities.add(newMap);
                }
            }
        }

        return possibilities.parallelStream().filter(this::staysInside).count();
    }

    private boolean spaceIsBlocked(Point space, char[][] map) {
        if(spaceIsOutside(space, map)) {
            return true;
        }
        return map[(int) space.y][(int) space.x] == '#';
    }

    private boolean spaceIsOutside(Point space, char[][] map) {
        return space.y < 0 || space.x < 0 || space.y >= map.length || space.x >= map[0].length;
    }

    private long reachesOutsideInNSteps(char[][] map) {
        Direction2D direction = Direction2D.UP;
        Point location = null;

        for(int y = 0; y < map.length && location == null; y++) {
            for(int x = 0; x < map[y].length; x++) {
                if(map[y][x] == '^') {
                    location = new Point(x, y);
                    break;
                }
            }
        }

        assert location != null;

        Set<Pair<Point, Direction2D>> visited = new HashSet<>();

        do {
            visited.add(Pair.of(location, direction));

            Point next = location.add(direction);

            if(spaceIsOutside(next, map)) {
                return visited.stream().map(Pair::getKey).distinct().count();
            }

            while(spaceIsBlocked(next, map)) {
                direction = direction.rotate90();
                next = location.add(direction);
            }

            location = next;

        } while (!visited.contains(Pair.of(location, direction)));

        return -1;
    }

    private boolean staysInside(char[][] map) {
        Direction2D direction = Direction2D.UP;
        Point location = null;

        for(int y = 0; y < map.length && location == null; y++) {
            for(int x = 0; x < map[y].length; x++) {
                if(map[y][x] == '^') {
                    location = new Point(x, y);
                    break;
                }
            }
        }

        assert location != null;

        Map<Point, Set<Direction2D>> visitedMap = new TreeMap<>();
        do {
            visitedMap.computeIfAbsent(location, k -> new TreeSet<>()).add(direction);

            Point next = location.add(direction);

            if (spaceIsOutside(next, map)) {
                return false;
            }

            while (spaceIsBlocked(next, map)) {
                direction = direction.rotate90();
                next = location.add(direction);
            }

            location = next;
        } while (!visitedMap.getOrDefault(location, Set.of()).contains(direction));

        return true;
    }

    @Override
    public int dayNumber() {
        return 6;
    }
}
