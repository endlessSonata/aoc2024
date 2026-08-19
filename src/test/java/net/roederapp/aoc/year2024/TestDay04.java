package net.roederapp.aoc.year2024;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import net.roederapp.aoc.lib.day.StandardAocDay;

public class TestDay04 {

    @Test
    public void fullTest(){
        StandardAocDay<Long> testDay = new Day04();
        Assertions.assertEquals(18L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(9L, testDay.runDayPart2OnInput(testDay.dayTestInputFile()));

        Assertions.assertEquals(2401L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
        Assertions.assertEquals(1822L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
