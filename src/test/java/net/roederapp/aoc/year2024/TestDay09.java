package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.day.StandardAocDay;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class TestDay09 {

    @Test
    public void fullTest(){
        StandardAocDay<BigInteger> testDay = new Day09();
        Assertions.assertEquals(new BigInteger("1928"), testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(new BigInteger("2858"), testDay.runDayPart2OnInput(testDay.dayTestInputFile()));

        Assertions.assertEquals(new BigInteger("6378826667552"), testDay.runDayPart1OnInput(testDay.dayInputFile()));
        Assertions.assertEquals(new BigInteger("6413328569890"), testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
