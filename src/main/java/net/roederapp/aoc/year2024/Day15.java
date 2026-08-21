package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.ArrayUtil;
import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;
import net.roederapp.aoc.lib.geometry.Area2D;
import net.roederapp.aoc.lib.geometry.BigPoint;
import net.roederapp.aoc.lib.geometry.Direction2D;
import net.roederapp.aoc.lib.geometry.Point;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Day15 extends StandardAocDay<Long> {
    @Override
    public Long runDayPart1OnInput(String input) {
        ParsedInput parsedInput = new ParsedInput(input);
        parsedInput.performAllMovements();
        return parsedInput.boxGpsCoordinateSum();
    }

    private static class ParsedInput {
        Area2D inBounds;
        Direction2D[] movements;
        Set<Point> walls = ConcurrentHashMap.newKeySet(), boxes = ConcurrentHashMap.newKeySet();
        Point robot = null;

        public ParsedInput(String input) {
            List<String> gridLines = new ArrayList<>();
            List<Direction2D> movements = new ArrayList<>();
            for(String line : FileMatcher.readInput(input)){
                if(line.isEmpty()) continue;
                if(line.contains("#") || line.contains("O") || line.contains(".")) gridLines.add(line);
                else {
                    for(char c : line.toCharArray()) {
                        movements.add(Direction2D.fromSymbol(c));
                    }
                }
            }

            this.movements = movements.toArray(new Direction2D[0]);
            char[][] map = ArrayUtil.charArrayFromLines(gridLines);
            inBounds = new Area2D(map);
            for(Point p : inBounds) {
                switch (map[(int) p.y][(int) p.x]) {
                    case '@' -> robot = p;
                    case '#' -> walls.add(p);
                    case 'O' -> boxes.add(p);
                }
            }

            assert robot != null;
        }

        public void performAllMovements() {
            for(Direction2D d : movements) {
                tryMove(d);
            }
        }

        public void tryMove(Direction2D d) {
            Map<Point, Point> newBoxes = new HashMap<>();
            Point newRobotPos = robot.add(d);
            if(walls.contains(newRobotPos)) return;
            Point boxPointer = newRobotPos;
            while (boxes.contains(boxPointer)) {
                Point newBox = boxPointer.add(d);
                if(walls.contains(newBox)) return;
                newBoxes.put(boxPointer, newBox);
                boxPointer = newBox;
            }

            robot = newRobotPos;
            boxes.removeAll(newBoxes.keySet());
            boxes.addAll(newBoxes.values());
        }

        public long boxGpsCoordinateSum() {
            return boxes.stream().mapToLong(p -> p.x + p.y * 100).sum();
        }
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        ParsedPart2Input parsedInput = new ParsedPart2Input(input);
        parsedInput.performAllMovements();
        return parsedInput.boxGpsCoordinateSum();
    }

    private static class ParsedPart2Input {
        Area2D inBounds;
        Direction2D[] movements;
        Set<Point> walls = ConcurrentHashMap.newKeySet(), boxes = ConcurrentHashMap.newKeySet();
        Point robot = null;

        public ParsedPart2Input(String input) {
            List<String> gridLines = new ArrayList<>();
            List<Direction2D> movements = new ArrayList<>();
            for(String line : FileMatcher.readInput(input)){
                if(line.isEmpty()) continue;
                if(line.contains("#") || line.contains("O") || line.contains(".")) gridLines.add(line);
                else {
                    for(char c : line.toCharArray()) {
                        movements.add(Direction2D.fromSymbol(c));
                    }
                }
            }

            this.movements = movements.toArray(new Direction2D[0]);
            char[][] map = ArrayUtil.charArrayFromLines(gridLines);
            inBounds = new Area2D(map);
            for(Point p : inBounds) {
                Point newXPoint = p.add(new Point(p.x, 0));
                switch (map[(int) p.y][(int) p.x]) {
                    case '@' -> robot = newXPoint;
                    case '#' -> {
                        walls.add(newXPoint);
                        walls.add(newXPoint.add(Direction2D.RIGHT));
                    }
                    case 'O' -> boxes.add(newXPoint);
                }
            }
            inBounds = new Area2D(inBounds.a, new BigPoint(inBounds.width().add(inBounds.b.x), inBounds.b.y));

            assert robot != null;
        }

        //public void printBoard(Direction2D d) {
        //    char[][] grid = new char[inBounds.height().intValue()][inBounds.width().intValue()];
        //    for(Point p : inBounds) grid[(int) p.y][(int) p.x] = '.';
        //    for(Point p : walls) grid[(int) p.y][(int) p.x] = '#';
        //    for(Point p : boxes) {
        //        grid[(int) p.y][(int) p.x] = '[';
        //        grid[(int) p.y][(int) p.x + 1] = ']';
        //    }
        //    grid[(int) robot.y][(int) robot.x] = d.symbol;
        //    for (char[] l : grid) {
        //         System.out.println(l);
        //    }
        //}

        public void performAllMovements() {
            for(Direction2D d : movements) {
                tryMove(d);
                //printBoard(d);
            }
        }

        public void tryMove(Direction2D d) {
            Point newRobotPos = robot.add(d);
            if(walls.contains(newRobotPos)) return;

            if(boxes.contains(newRobotPos) || boxes.contains(newRobotPos.add(Direction2D.LEFT))) {
                Map<Point, Point> newBoxes = new HashMap<>();

                switch (d) {
                    case UP, DOWN -> newBoxes = tryMoveBoxVertical(d, boxes.contains(newRobotPos) ? newRobotPos : newRobotPos.add(Direction2D.LEFT), newBoxes);
                    case LEFT, RIGHT -> newBoxes = tryMoveBoxHorizontal(d, newRobotPos, newBoxes);
                }

                if(newBoxes == null) return;

                boxes.removeAll(newBoxes.keySet());
                boxes.addAll(newBoxes.values());
            }

            robot = newRobotPos;
        }

        private Map<Point, Point> tryMoveBoxHorizontal(Direction2D d, Point newPos, Map<Point, Point> newBoxes) {
            Point currentBoxPos;
            if(d.equals(Direction2D.RIGHT) && boxes.contains(newPos)) {
                currentBoxPos = newPos;
            } else if (d.equals(Direction2D.LEFT) && boxes.contains(newPos.add(d))) {
                currentBoxPos = newPos.add(d);
            } else return newBoxes;

            Point newBoxPos = currentBoxPos.add(d);
            newBoxes.put(currentBoxPos, newBoxPos);

            if(walls.contains(newBoxPos) || walls.contains(newBoxPos.add(Direction2D.RIGHT))) return null;

            if(boxes.contains(newBoxPos)) return tryMoveBoxHorizontal(d, newBoxPos, newBoxes);
            if(boxes.contains(newBoxPos.add(d))) return tryMoveBoxHorizontal(d, d.equals(Direction2D.RIGHT) ? newBoxPos.add(d) : newBoxPos, newBoxes);

            return newBoxes;
        }

        private Map<Point, Point> tryMoveBoxVertical(Direction2D d, Point currentBoxPos, Map<Point, Point> newBoxes) {
            Point newBoxPos = currentBoxPos.add(d);
            newBoxes.put(currentBoxPos, newBoxPos);

            Point newBoxOtherPos = newBoxPos.add(Direction2D.RIGHT);

            if(walls.contains(newBoxPos) || walls.contains(newBoxOtherPos)) return null;

            if(boxes.contains(newBoxPos)) {
                newBoxes = tryMoveBoxVertical(d, newBoxPos, newBoxes);
                if(newBoxes == null) return null;
            }
            if(boxes.contains(newBoxPos.add(Direction2D.LEFT))) {
                newBoxes = tryMoveBoxVertical(d, newBoxPos.add(Direction2D.LEFT), newBoxes);
                if(newBoxes == null) return null;
            }
            if(boxes.contains(newBoxOtherPos)) {
                newBoxes = tryMoveBoxVertical(d, newBoxOtherPos, newBoxes);
            }

            return newBoxes;
        }

        public long boxGpsCoordinateSum() {
            return boxes.stream().mapToLong(p -> p.x + p.y * 100).sum();
        }
    }


    @Override
    public int dayNumber() {
        return 15;
    }
}
