package net.roederapp.aoc.year2024;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TestDay21 {

    private static final Day21 testDay = new Day21();

    @Test
    @Order(1)
    public void providedPart1Test() {
        Assertions.assertEquals(126384L, testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
    }

    @Test
    @Order(3)
    public void realPart1Test() {
        Assertions.assertEquals(278748L, testDay.runDayPart1OnInput(testDay.dayInputFile()));
    }

    @Test
    @Order(4)
    public void realPart2Test() {
        Assertions.assertEquals(337744744231414L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
