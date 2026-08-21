package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.day.StandardAocDay;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TestDay16 {

    private static StandardAocDay<Long> testDay;

    @BeforeAll
    public static void init() {
        testDay = new Day16();
    }

    @AfterAll
    public static void done() {
        testDay = null;
        System.gc();
    }

    @Test
    @Order(1)
    public void providedPart1Test() {
        Assertions.assertEquals(7036L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(11048L, testDay.runDayPart1OnInput(testDay.dayTestInputFile() + "b"));
    }

    @Test
    @Order(2)
    public void providedPart2Test() {
        Assertions.assertEquals(45L, testDay.runDayPart2OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(64L, testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "b"));
    }

    @Test
    @Order(3)
    public void realPart1Test() {
        Assertions.assertEquals(85480L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
    }

    @Test
    @Order(4)
    public void realPart2Test() {
        Assertions.assertEquals(518L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
