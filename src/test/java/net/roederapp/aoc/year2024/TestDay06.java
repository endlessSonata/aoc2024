package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.day.StandardAocDay;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TestDay06 {

    @Test
    public void fullTest(){
        StandardAocDay<Long> testDay = new Day06();
        Assertions.assertEquals(41L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(6L, testDay.runDayPart2OnInput(testDay.dayTestInputFile()));

        Assertions.assertEquals(4559L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
        Assertions.assertEquals(1604L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
