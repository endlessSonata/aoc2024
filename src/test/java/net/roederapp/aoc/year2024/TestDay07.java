package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.day.StandardAocDay;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TestDay07 {

    @Test
    public void fullTest(){
        StandardAocDay<Long> testDay = new Day07();
        Assertions.assertEquals(3749L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(11387L, testDay.runDayPart2OnInput(testDay.dayTestInputFile()));

        Assertions.assertEquals(66343330034722L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
        Assertions.assertEquals(637696070419031L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
