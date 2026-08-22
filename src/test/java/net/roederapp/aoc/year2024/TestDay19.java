package net.roederapp.aoc.year2024;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TestDay19 {

    private static final Day19 testDay = new Day19();

    @Test
    @Order(1)
    public void providedPart1Test() {
        Assertions.assertEquals(6L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
    }

    @Test
    @Order(3)
    public void realPart1Test() {
        Assertions.assertEquals(269L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
    }

    @Test
    @Order(2)
    public void providedPart2Test() {
        Assertions.assertEquals(16L, testDay.runDayPart2OnInput(testDay.dayTestInputFile()));
    }

    @Test
    @Order(4)
    public void realPart2Test() {
        Assertions.assertEquals(758839075658876L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
