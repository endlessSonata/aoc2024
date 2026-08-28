package net.roederapp.aoc.year2024;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TestDay25 {

    private static final Day25 testDay = new Day25();

    @Test
    @Order(1)
    public void providedTest() {
        Assertions.assertEquals(3, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
    }

    @Test
    @Order(2)
    public void realTest() {
        Assertions.assertEquals(3451L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
    }
}
