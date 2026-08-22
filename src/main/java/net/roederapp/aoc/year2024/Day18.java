package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.SplitOutputAocDay;
import net.roederapp.aoc.lib.geometry.Area2D;
import net.roederapp.aoc.lib.geometry.BigPoint;
import net.roederapp.aoc.lib.geometry.Direction2D;
import net.roederapp.aoc.lib.geometry.Point;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Similar to day 16; you'll need a higher thread stack size to run this
 * -Xss10m
 */
public class Day18 extends SplitOutputAocDay<Long, String> {

    @Override
    public Long runDayPart1OnInput(String input) {
        ParsedInput parsedInput = new ParsedInput(input);
        return costMap(parsedInput, parsedInput.part1fallenBytes).get(parsedInput.end);
    }

    @Override
    public String runDayPart2OnInput(String input) {
        ParsedInput parsedInput = new ParsedInput(input);

        for(int i = parsedInput.bytes.size(); i > parsedInput.part1fallenBytes.size(); i--) {
            ConcurrentHashMap<Point, Long> costMap = costMap(parsedInput, new HashSet<>(parsedInput.bytes.subList(0, i)));

            if(costMap.containsKey(parsedInput.end)) {
                Point p = parsedInput.bytes.get(i);
                return String.format("%d,%d", p.x, p.y);
            }
        }

        return "";
    }

    private static ConcurrentHashMap<Point, Long> costMap(ParsedInput parsedInput, Set<Point> fallenBytes) {
        ConcurrentHashMap<Point, Long> costMap = new ConcurrentHashMap<>();

        costMap.put(Point.ORIGIN, 0L);

        Arrays.stream(Direction2D.values())
                .parallel()
                .map(d -> {
                    RouteInfo r = new RouteInfo(Point.ORIGIN, Direction2D.RIGHT);
                    if(r.preCheck(d, parsedInput, fallenBytes)) {
                        return r.travel(d);
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .forEach(r -> routeSeek(r, parsedInput, costMap, fallenBytes));

        return costMap;
    }

    //a little bit of reuse from day 16 :^]
    private static void routeSeek(RouteInfo routeInfo, ParsedInput parsedInput, ConcurrentHashMap<Point, Long> costMap, Set<Point> walls) {
        synchronized (costMap) {
            if(costMap.containsKey(routeInfo.at)) {
                long costHere = costMap.get(routeInfo.at);
                if(costHere <= routeInfo.cost) return;
                costMap.put(routeInfo.at, routeInfo.cost);
            } else {
                costMap.put(routeInfo.at, routeInfo.cost);
            }
        }
        if(routeInfo.at.equals(parsedInput.end)) return;

        List<Direction2D> possibleDirections = Arrays.stream(Direction2D.values())
                .filter(d -> routeInfo.preCheck(d, parsedInput, walls))
                .toList();

        if(possibleDirections.size() == 1) {
            Direction2D d = possibleDirections.get(0);
            routeInfo.travelCheap(d);
            routeSeek(routeInfo, parsedInput, costMap, walls);
        } else {
            possibleDirections.parallelStream()
                    .map(routeInfo::travel)
                    .forEach(r -> routeSeek(r, parsedInput, costMap, walls));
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
        public boolean preCheck(Direction2D d, ParsedInput parsedInput, Set<Point> walls) {
            Point next = at.add(d);
            return !(
                    d == currentlyFacing.flip() ||
                    visted.contains(next) ||
                    walls.contains(next) ||
                    !parsedInput.inbounds.containsPoint(next)
            );
        }
    }

    private static class ParsedInput {
        final public List<Point> bytes;
        final public Set<Point> part1fallenBytes;
        final public Area2D inbounds;
        final public int toFall;
        final public Point end;

        public ParsedInput(String input) {
            bytes = FileMatcher.readInput(input)
                    .stream()
                    .map(s -> s.split(","))
                    .filter(a -> a.length == 2)
                    .map(a -> new Point(a[0], a[1]))
                    .toList();

            if(bytes.size() == 25) {
                inbounds = new Area2D(BigPoint.ORIGIN, new BigPoint(6, 6));
                toFall = 12;
            }
            else {
                inbounds = new Area2D(BigPoint.ORIGIN, new BigPoint(70, 70));
                toFall = 1024;
            }

            part1fallenBytes = IntStream.range(0, toFall).boxed().map(bytes::get).collect(Collectors.toSet());
            end = new Point(inbounds.b.x.longValue(), inbounds.b.y.longValue());
        }
    }

    @Override
    public int dayNumber() {
        return 18;
    }
}
