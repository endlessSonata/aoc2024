package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.day.StandardAocDay;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TestDay16 {

    @Test
    public void fullTest(){
        StandardAocDay<Long> testDay = new Day16();
        Assertions.assertEquals(7036L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(11048L, testDay.runDayPart1OnInput(testDay.dayTestInputFile() + "b"));
        Assertions.assertEquals(45L, testDay.runDayPart2OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(64L, testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "b"));

        Assertions.assertEquals(85480L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
        Assertions.assertEquals(518L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
