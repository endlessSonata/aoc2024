package net.roederapp.aoc.year2024;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TestDay23 {

    private static final Day23 testDay = new Day23();

    @Test
    @Order(1)
    public void providedPart1Test() {
        Assertions.assertEquals(7, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
    }

    @Test
    @Order(3)
    public void realPart1Test() {
        Assertions.assertEquals(1000, testDay.runDayPart1OnInput(testDay.dayInputFile()));
    }

    @Test
    @Order(2)
    public void providedPart2Test() {
        Assertions.assertEquals("co,de,ka,ta", testDay.runDayPart2OnInput(testDay.dayTestInputFile()));
    }

    @Test
    @Order(4)
    public void realPart2Test() {
        Assertions.assertEquals("cf,ct,cv,cz,fi,lq,my,pa,sl,tt,vw,wz,yd", testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
