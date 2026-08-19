package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.day.StandardAocDay;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class TestDay10 {

    @Test
    public void fullTest(){
        StandardAocDay<Long> testDay = new Day10();
        Assertions.assertEquals(36L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(2L, testDay.runDayPart1OnInput(testDay.dayTestInputFile() + "b"));
        Assertions.assertEquals(81L, testDay.runDayPart2OnInput(testDay.dayTestInputFile()));

        Assertions.assertEquals(566L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
        Assertions.assertEquals(1324L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
