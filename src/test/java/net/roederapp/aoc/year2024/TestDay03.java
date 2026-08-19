package net.roederapp.aoc.year2024;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import net.roederapp.aoc.lib.day.StandardAocDay;

public class TestDay03 {

    @Test
    public void fullTest(){
        StandardAocDay<Long> testDay = new Day03();
        Assertions.assertEquals(161L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(48L, testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "b"));

        Assertions.assertEquals(183380722L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
        Assertions.assertEquals(82733683L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
