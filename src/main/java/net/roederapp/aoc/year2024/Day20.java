package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.TwoSet;
import net.roederapp.aoc.lib.day.StandardAocDay;
import net.roederapp.aoc.lib.geometry.Area2D;
import net.roederapp.aoc.lib.geometry.Direction2D;
import net.roederapp.aoc.lib.geometry.Point;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class Day20 extends StandardAocDay<Long> {

    @Override
    public Long runDayPart1OnInput(String input) {
        ParsedMaze maze = new ParsedMaze(input);

        Set<TwoSet<Point>> validCheats = cheatsWithinDistance(maze, 2);
        return validCheats.parallelStream()
                .mapToLong(x -> calculateCheatTimeSaved(x, maze.costMap))
                .filter(x -> x >= (maze.isExample ? 1 : 100))
                .count();
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        ParsedMaze maze = new ParsedMaze(input);

        Set<TwoSet<Point>> validCheats = cheatsWithinDistance(maze, 20);
        return validCheats.parallelStream()
                .mapToLong(x -> calculateCheatTimeSaved(x, maze.costMap))
                .filter(x -> x >= (maze.isExample ? 50 : 100))
                .count();
    }

    public long calculateCheatTimeSaved(TwoSet<Point> cheat, ConcurrentHashMap<Point, Long> costMap) {
        long manDist = cheat.item1.manhattanDist(cheat.item2);
        long a = costMap.get(cheat.item1), b = costMap.get(cheat.item2);
        long newCost = manDist + a;
        return b - newCost;
    }

    private Set<TwoSet<Point>> cheatsWithinDistance(ParsedMaze maze, int distance) {
        return maze.costMap.keySet()
                .parallelStream()
                .flatMap(p1 -> {
                    long p1Cost = maze.costMap.get(p1);
                    return p1.pointsWithinManhattanDist(distance, p2 ->
                                    maze.nonBorderBounds.containsPoint(p2) &&
                                            !p1.equals(p2) &&
                                            maze.costMap.containsKey(p2)
                            ).stream()
                            .map(p2 -> {
                                if(maze.costMap.get(p2) > p1Cost) {
                                    return new TwoSet<>(p1, p2);
                                }
                                return new TwoSet<>(p2, p1);
                            });
                }).collect(Collectors.toSet());
    }

    private static void routeSeek(RouteInfo routeInfo, ParsedMaze maze, ConcurrentHashMap<Point, Long> costMap, Set<Point> walls) {
        synchronized (costMap) {
            if(costMap.containsKey(routeInfo.at)) {
                long costHere = costMap.get(routeInfo.at);
                if(costHere <= routeInfo.cost) return;
                costMap.put(routeInfo.at, routeInfo.cost);
            } else {
                costMap.put(routeInfo.at, routeInfo.cost);
            }
        }
        if(routeInfo.at.equals(maze.end)) return;

        List<Direction2D> possibleDirections = Arrays.stream(Direction2D.values())
                .filter(d -> routeInfo.preCheck(d, maze, walls))
                .toList();

        if(possibleDirections.size() == 1) {
            Direction2D d = possibleDirections.get(0);
            routeInfo.travelCheap(d);
            routeSeek(routeInfo, maze, costMap, walls);
        } else {
            possibleDirections.parallelStream()
                    .map(routeInfo::travel)
                    .forEach(r -> routeSeek(r, maze, costMap, walls));
        }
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
            clone.visted = new HashSet<>(this.visted);
            clone.visted.add(this.at);
            clone.cost = this.cost + 1;
            return clone;
        }

        public void travelCheap(Direction2D d) {
            visted.add(this.at);
            at = at.add(d);
            cost += 1;
            currentlyFacing = d;
        }

        //checking this before cloning is important for performance
        public boolean preCheck(Direction2D d, ParsedMaze maze, Set<Point> walls) {
            Point next = at.add(d);
            return !(
                    d == currentlyFacing.flip() ||
                            visted.contains(next) ||
                            walls.contains(next) ||
                            !maze.nonBorderBounds.containsPoint(next)
            );
        }
    }

    public static class ParsedMaze {
        final String fileName;
        final Area2D inBounds, nonBorderBounds;
        final Set<Point> walls;
        final Point start, end;
        final boolean isExample;
        final ConcurrentHashMap<Point, Long> costMap;

        ParsedMaze(String input) {
            fileName = input;
            char[][] grid = FileMatcher.read2dInput(input);
            inBounds = new Area2D(grid);
            nonBorderBounds = new Area2D(inBounds.a.add(1, 1), inBounds.b.add(-1, -1));
            Set<Point> walls = new TreeSet<>();
            Point s = null, e = null;

            for (Point p : inBounds) {
                switch (grid[(int) p.y][(int) p.x]) {
                    case '#' -> walls.add(p);
                    case 'S' -> s = p;
                    case 'E' -> e = p;
                }
            }

            start = s;
            end = e;

            isExample = inBounds.width().intValue() < 20;

            this.walls = walls;

            costMap = mazeSpeed();
        }


        private ConcurrentHashMap<Point, Long> mazeSpeed() {
            ConcurrentHashMap<Point, Long> costMap = new ConcurrentHashMap<>(nonBorderBounds.size().intValue() - walls.size());

            costMap.put(start, 0L);

            Arrays.stream(Direction2D.values())
                    .parallel()
                    .map(d -> {
                        RouteInfo r = new RouteInfo(start, d);
                        if(r.preCheck(d, this, walls)) {
                            return r.travel(d);
                        }
                        return null;
                    })
                    .filter(Objects::nonNull)
                    .forEach(r -> routeSeek(r, this, costMap, walls));

            return costMap;
        }
    }

    @Override
    public int dayNumber() {
        return 20;
    }
}
