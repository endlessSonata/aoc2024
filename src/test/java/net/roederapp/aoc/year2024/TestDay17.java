package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.day.SplitOutputAocDay;
import net.roederapp.aoc.lib.day.StandardAocDay;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.math.BigInteger;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TestDay17 {

    private static final SplitOutputAocDay<String, BigInteger> testDay = new Day17();

    @Test
    @Order(1)
    public void providedPart1Test() {
        Assertions.assertEquals("4,6,3,5,6,3,5,2,1,0", testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
    }

    @Test
    @Order(3)
    public void realPart1Test() {
        Assertions.assertEquals("5,1,3,4,3,7,2,1,7", testDay.runDayPart1OnInput(testDay.dayInputFile()));
    }

    @Test
    @Order(2)
    public void providedPart2Test() {
        Assertions.assertEquals(new BigInteger("117440"), testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "b"));
    }

    @Test
    @Order(4)
    public void realPart2Test() {
        Assertions.assertEquals(new BigInteger("216584205979245"), testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
