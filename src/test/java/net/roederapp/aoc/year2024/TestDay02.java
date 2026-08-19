package net.roederapp.aoc.year2024;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import net.roederapp.aoc.lib.day.StandardAocDay;

public class TestDay02 {

    @Test
    public void fullTest(){
        StandardAocDay<Long> testDay = new Day02();
        Assertions.assertEquals(2L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(4L, testDay.runDayPart2OnInput(testDay.dayTestInputFile()));

        Assertions.assertEquals(486L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
        Assertions.assertEquals(540L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
