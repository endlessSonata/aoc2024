package net.roederapp.aoc.year2024;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TestDay18 {

    private static Day18 testDay;

    @BeforeAll
    public static void init() {
        testDay = new Day18();
    }

    @AfterAll
    public static void done() {
        testDay = null;
        System.gc();
    }

    @Test
    @Order(1)
    public void providedPart1Test() {
        Assertions.assertEquals(22L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
    }

    @Test
    @Order(3)
    public void realPart1Test() {
        Assertions.assertEquals(330L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
    }

    @Test
    @Order(2)
    public void providedPart2Test() {
        Assertions.assertEquals("6,1", testDay.runDayPart2OnInput(testDay.dayTestInputFile()));
    }

    @Test
    @Order(4)
    public void realPart2Test() {
        Assertions.assertEquals("10,38", testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
