package net.roederapp.aoc.year2024;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class TestDay13 {

    private static final Day13 testDay = new Day13();

    @Test
    public void part1ProvidedTest(){
        Assertions.assertEquals(new BigInteger("480"), testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
    }

    @Test
    public void part1ActualTest(){
        Assertions.assertEquals(new BigInteger("36571"), testDay.runDayPart1OnInput(testDay.dayInputFile()));
    }

    @Test
    public void part2ActualTest(){
        Assertions.assertEquals(new BigInteger("85527711500010"), testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }

    @Test
    public void nastyTest() {
        Assertions.assertEquals(new BigInteger("480"), testDay.runDayPart1OnInputNasty(testDay.dayTestInputFile()));
        Assertions.assertEquals(new BigInteger("36571"), testDay.runDayPart1OnInputNasty(testDay.dayInputFile()));
    }
}
