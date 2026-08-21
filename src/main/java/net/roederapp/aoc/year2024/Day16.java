package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;
import net.roederapp.aoc.lib.geometry.Area2D;
import net.roederapp.aoc.lib.geometry.Direction2D;
import net.roederapp.aoc.lib.geometry.Point;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * You'll need a higher thread stack size to run this
 * -Xss10m
 */
public class Day16 extends StandardAocDay<Long> {

    //it's worthwhile to cache this from part 1
    private final Map<String, ConcurrentHashMap<Point, Long>> costMapCache = new HashMap<>();

    @Override
    public Long runDayPart1OnInput(String input) {
        ParsedMaze maze = new ParsedMaze(input);
        ConcurrentHashMap<Point, Long> costMap = new ConcurrentHashMap<>();

        Arrays.stream(Direction2D.values())
                .parallel()
                .map(d -> {
                    RouteInfo r = new RouteInfo(maze.start, Direction2D.RIGHT);
                    if(r.preCheck(d, maze)) {
                        return r.travel(d);
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .forEach(r -> routeSeek(r, maze, costMap));

        costMapCache.put(input, costMap);

        return costMap.get(maze.end);
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        ParsedMaze maze = new ParsedMaze(input);

        if(!costMapCache.containsKey(input)) runDayPart1OnInput(input);
        ConcurrentHashMap<Point, Long> costMap = costMapCache.get(input);

        Set<Point> bestTiles = Arrays.stream(Direction2D.values())
                .parallel()
                .map(d -> {
                    RouteInfo r = new RouteInfo(maze.start, Direction2D.RIGHT);
                    if(r.preCheck(d, maze)) {
                        return r.travel(d);
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .flatMap(r -> bestSeek(r, maze, costMap))
                .collect(Collectors.toSet());

        bestTiles = new HashSet<>(bestTiles);
        bestTiles.add(maze.start);
        bestTiles.add(maze.end);

        return (long) bestTiles.size();
    }

    private static void routeSeek(RouteInfo routeInfo, ParsedMaze maze, ConcurrentHashMap<Point, Long> costMap) {
        costMap.putIfAbsent(routeInfo.at, routeInfo.cost);
        long costHere = costMap.computeIfPresent(routeInfo.at, (k, v) -> Math.min(routeInfo.cost, v));
        if(costHere < routeInfo.cost) return;

        List<Direction2D> possibleDirections = Arrays.stream(Direction2D.values())
                .filter(d -> routeInfo.preCheck(d, maze))
                .toList();

        if(possibleDirections.size() == 1) {
            Direction2D d = possibleDirections.get(0);
            routeInfo.travelCheap(d);
            routeSeek(routeInfo, maze, costMap);
        } else {
            possibleDirections.parallelStream()
                    .map(routeInfo::travel)
                    .forEach(r -> routeSeek(r, maze, costMap));
        }
    }

    private static Stream<Point> bestSeek(RouteInfo routeInfo, ParsedMaze maze, ConcurrentHashMap<Point, Long> costMap) {
        if(costMap.get(routeInfo.at) + 1000 < routeInfo.cost) return Stream.of();

        if(maze.end.equals(routeInfo.at)) {
            return routeInfo.cost == costMap.get(maze.end) ? routeInfo.visted.stream() : Stream.of();
        }

        List<Direction2D> possibleDirections = Arrays.stream(Direction2D.values())
                .filter(d -> routeInfo.preCheck(d, maze))
                .toList();

        if(possibleDirections.size() == 1) {
            Direction2D d = possibleDirections.get(0);
            routeInfo.travelCheap(d);
            return bestSeek(routeInfo, maze, costMap);
        }

        return possibleDirections
                .parallelStream()
                .map(routeInfo::travel)
                .flatMap(r -> bestSeek(r, maze, costMap));
    }

    private static class RouteInfo {
        Direction2D currentlyFacing;
        Point at;
        Set<Point> visted;
        long cost;


        public RouteInfo(Point p, Direction2D d) {
            at = p;
            currentlyFacing = d;
            visted = new HashSet<>();
            cost = 0;
        }

        public RouteInfo travel(Direction2D d) {
            RouteInfo clone = new RouteInfo(this.at.add(d), d);
            clone.visted = new HashSet<>(visted);
            clone.visted.add(this.at);
            clone.cost = 1 + cost + (d == currentlyFacing ? 0 : 1000);
            return clone;
        }

        public void travelCheap(Direction2D d) {
            visted.add(this.at);
            at = at.add(d);
            cost = 1 + cost + (d == currentlyFacing ? 0 : 1000);
            currentlyFacing = d;
        }

        //checking this before cloning is important for performance
        public boolean preCheck(Direction2D d, ParsedMaze maze) {
            Point next = at.add(d);
            return !(
                        d == currentlyFacing.flip() ||
                        visted.contains(next) ||
                        maze.walls.contains(next)
                    );
        }
    }

    private static class ParsedMaze {
        final Area2D inBounds;
        final Set<Point> walls;
        final Point start, end;

        ParsedMaze(String input) {
            char[][] grid = FileMatcher.read2dInput(input);
            inBounds = new Area2D(grid);
            Set<Point> walls = new HashSet<>();
            Point s = null, e = null;

            for(Point p : inBounds) {
                switch (grid[(int) p.y][(int) p.x]) {
                    case '#' -> walls.add(p);
                    case 'S' -> s = p;
                    case 'E' -> e = p;
                }
            }

            start = s;
            end = e;

            this.walls = walls.stream().collect(Collectors.toUnmodifiableSet());
        }
    }

    @Override
    public int dayNumber() {
        return 16;
    }
}
