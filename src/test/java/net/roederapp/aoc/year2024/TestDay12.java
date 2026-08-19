package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.day.StandardAocDay;
import net.roederapp.aoc.lib.geometry.Point;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.Set;

public class TestDay12 {

    @Test
    public void fullTest(){
        StandardAocDay<Long> testDay = new Day12();
        Assertions.assertEquals(140L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(772L, testDay.runDayPart1OnInput(testDay.dayTestInputFile() + "b"));
        Assertions.assertEquals(1930L, testDay.runDayPart1OnInput(testDay.dayTestInputFile() + "c"));

        Assertions.assertEquals(80L, testDay.runDayPart2OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(436L, testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "b"));
        Assertions.assertEquals(1206L, testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "c"));
        Assertions.assertEquals(236L, testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "d"));
        Assertions.assertEquals(368L, testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "e"));

        Assertions.assertEquals(1550156L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
        Assertions.assertEquals(946084L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }

    @Test
    public void calculateSidesTest() {
        Assertions.assertEquals(4, new Day12.Sector(' ', Set.of(new Point(0, 0))).calculateSides(), ".");
        Assertions.assertEquals(4, new Day12.Sector(' ', Set.of(new Point(0, 0), new Point(1, 0))).calculateSides(), "-");
        Assertions.assertEquals(4, new Day12.Sector(' ', Set.of(
                new Point(0, 0), new Point(1, 0),
                new Point(0, 1), new Point(1, 1)
        )).calculateSides(), "BOX");


        Assertions.assertEquals(6, new Day12.Sector(' ', Set.of(
                new Point(0, 0),
                new Point(0, 1),
                new Point(0, 2),  new Point(1, 2)
        )).calculateSides(), "L");

        Assertions.assertEquals(8, new Day12.Sector(' ', Set.of(
                new Point(0, 0), new Point(1, 0), new Point(2, 0),
                new Point(0, 1),                        new Point(2, 1),
                new Point(0, 2), new Point(1, 2), new Point(2, 2)
        )).calculateSides(), "O");
        Assertions.assertEquals(8, new Day12.Sector(' ', Set.of(
                                       new Point(1, 0),
                new Point(0, 1), new Point(1, 1),
                new Point(0, 2)
        )).calculateSides(), "Z");
        Assertions.assertEquals(8, new Day12.Sector(' ', Set.of(
                new Point(0, 0),
                new Point(0, 1), new Point(1, 1),
                new Point(0, 2)
        )).calculateSides(), "T");
        Assertions.assertEquals(8, new Day12.Sector(' ', Set.of(
                new Point(0, 0), new Point(1, 0),
                new Point(0, 1),
                new Point(0, 2), new Point(1, 2)
        )).calculateSides(), "C");
    }

    @Test
    public void countTransitionsTest() {
        Assertions.assertEquals(1, Day12.countTransitions("vvvvv"));
        Assertions.assertEquals(1, Day12.countTransitions("^^^^^"));
        Assertions.assertEquals(2, Day12.countTransitions("#v#v#"));
        Assertions.assertEquals(0, Day12.countTransitions("#####"));
        Assertions.assertEquals(3, Day12.countTransitions("v#^#v"));
        Assertions.assertEquals(3, Day12.countTransitions("v#v##v"));
        Assertions.assertEquals(3, Day12.countTransitions("#v#^^##v#"));

        Assertions.assertEquals(2, Day12.countTransitions("#vv^^#"));
        Assertions.assertEquals(2, Day12.countTransitions("vv^^"));
        Assertions.assertEquals(2, Day12.countTransitions("#vv#^^#"));
        Assertions.assertEquals(2, Day12.countTransitions("vv#^^"));

        Assertions.assertEquals(2, Day12.countTransitions("#^^vv#"));
        Assertions.assertEquals(2, Day12.countTransitions("^^vv"));
        Assertions.assertEquals(2, Day12.countTransitions("#^^#vv#"));
        Assertions.assertEquals(2, Day12.countTransitions("^^#vv"));


        Assertions.assertEquals(3, Day12.countTransitions("^^vv^^"));
    }
}
