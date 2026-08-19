package net.roederapp.aoc.year2024;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import net.roederapp.aoc.lib.day.StandardAocDay;

public class TestDay01 {

    @Test
    public void fullTest(){
        StandardAocDay<Long> testDay = new Day01();
        Assertions.assertEquals(11L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(31L, testDay.runDayPart2OnInput(testDay.dayTestInputFile()));

        Assertions.assertEquals(1319616L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
        Assertions.assertEquals(27267728L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
