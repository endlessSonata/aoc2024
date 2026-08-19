package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.day.StandardAocDay;
import net.roederapp.aoc.lib.geometry.Point;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

public class TestDay08 {

    @Test
    public void fullTest(){
        StandardAocDay<Long> testDay = new Day08();
        Assertions.assertEquals(14L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(4L, testDay.runDayPart1OnInput(testDay.dayTestInputFile() + "b"));
        Assertions.assertEquals(2L, testDay.runDayPart1OnInput(testDay.dayTestInputFile() + "c"));

        Assertions.assertEquals(9L, testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "d"));
        Assertions.assertEquals(34L, testDay.runDayPart2OnInput(testDay.dayTestInputFile()));

        Assertions.assertEquals(271L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
        Assertions.assertEquals(994L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }

    @Test
    public void findAntinodeForTest() {
        Assertions.assertEquals(new Point(0, 0), Day08.findAntinodeFor(new Point(1, 0), new Point(2, 0)));
        Assertions.assertEquals(new Point(-1, 0), Day08.findAntinodeFor(new Point(1, 0), new Point(3, 0)));
    }

    @Test
    public void findAntinodesForStations() {
        Set<Point> antinodes = Day08.findAntinodesForStations(List.of(
                new Point(4, 3),
                new Point(8, 4),
                new Point(5, 5)
        ));

        Assertions.assertEquals(6, antinodes.size());

        Assertions.assertTrue(antinodes.contains(new Point(3, 1)));
        Assertions.assertTrue(antinodes.contains(new Point(0, 2)));
        Assertions.assertTrue(antinodes.contains(new Point(2, 6)));
        Assertions.assertTrue(antinodes.contains(new Point(6, 7)));
    }
}
