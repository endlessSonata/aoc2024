package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.day.StandardAocDay;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TestDay05 {

    @Test
    public void fullTest(){
        StandardAocDay<Long> testDay = new Day05();
        Assertions.assertEquals(143L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(123L, testDay.runDayPart2OnInput(testDay.dayTestInputFile()));

        Assertions.assertEquals(5713L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
        Assertions.assertEquals(5180L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
