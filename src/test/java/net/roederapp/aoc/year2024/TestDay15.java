package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.day.StandardAocDay;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TestDay15 {

    private static final StandardAocDay<Long> testDay = new Day15();

    @Test
    public void day1ProvidedTest(){
        Assertions.assertEquals(10092L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(2028L, testDay.runDayPart1OnInput(testDay.dayTestInputFile() + "b"));

        Assertions.assertEquals(1568399L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
    }

    @Test
    public void day2ProvidedTest(){
        Assertions.assertEquals((100L + 5L) + (200L + 7L) + (300L + 6L), testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "f"));
        Assertions.assertEquals(9021L, testDay.runDayPart2OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(1575877L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }

    @Test
    public void testHorizontalWideBoxPushing() {
        Assertions.assertEquals(200L + 6L + 8L, testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "c"));
        Assertions.assertEquals(200L + 2L + 4L, testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "d"));
        Assertions.assertEquals(100L + 4L, testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "h"));
    }

    @Test
    public void testVerticalWideBoxPushing() {
        Assertions.assertEquals((200L + 2L + 4L) + (200L + 3L), testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "e"));
        Assertions.assertEquals((200L + 5L) + (200L + 7L) + (300L + 6L), testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "g"));
    }
}
