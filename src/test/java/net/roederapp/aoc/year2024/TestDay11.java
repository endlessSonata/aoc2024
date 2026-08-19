package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.day.StandardAocDay;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class TestDay11 {

    @Test
    public void fullTest(){
        StandardAocDay<BigInteger> testDay = new Day11();
        Assertions.assertEquals(new BigInteger("55312"), testDay.runDayPart1OnInput(testDay.dayTestInputFile()));

        Assertions.assertEquals(new BigInteger("193899"), testDay.runDayPart1OnInput(testDay.dayInputFile()));
        Assertions.assertEquals(new BigInteger("229682160383225"), testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
