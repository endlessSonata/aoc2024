package net.roederapp.aoc.year2024;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TestDay24 {

    private static final Day24 testDay = new Day24();

    @Test
    @Order(1)
    public void providedPart1Test() {
        Assertions.assertEquals(2024L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
        Assertions.assertEquals(4L, testDay.runDayPart1OnInput(testDay.dayTestInputFile() + "b"));
    }

    @Test
    @Order(3)
    public void realPart1Test() {
        Assertions.assertEquals(46463754151024L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
    }

    @Test
    @Order(4)
    public void realPart2Test() {
        Assertions.assertEquals("cqk,fph,gds,jrs,wrk,z15,z21,z34", testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
