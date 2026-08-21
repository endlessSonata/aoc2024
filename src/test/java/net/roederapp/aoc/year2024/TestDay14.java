package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.day.StandardAocDay;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class TestDay14 {

    @Test
    public void fullTest(){
        StandardAocDay<Long> testDay = new Day14();
        Assertions.assertEquals(12L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));

        Assertions.assertEquals(231852216L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
        Assertions.assertEquals(8159L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
