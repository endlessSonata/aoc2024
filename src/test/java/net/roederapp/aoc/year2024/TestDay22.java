package net.roederapp.aoc.year2024;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.math.BigInteger;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TestDay22 {

    private static final Day22 testDay = new Day22();

    @Test
    @Order(1)
    public void providedPart1Test() {
        Assertions.assertEquals(new BigInteger("37327623"), testDay.runDayPart1OnInput(testDay.dayTestInputFile()));
    }

    @Test
    public void nextSecretTest() {
        BigInteger secret = new BigInteger("123");

        secret = Day22.nextSecret(secret);
        Assertions.assertEquals(new BigInteger("15887950"), secret);

        secret = Day22.nextSecret(secret);
        Assertions.assertEquals(new BigInteger("16495136"), secret);

        secret = Day22.nextSecret(secret);
        Assertions.assertEquals(new BigInteger("527345"), secret);
    }

    @Test
    @Order(3)
    public void realPart1Test() {
        Assertions.assertEquals(new BigInteger("13753970725"), testDay.runDayPart1OnInput(testDay.dayInputFile()));
    }

    @Test
    @Order(2)
    public void providedPart2Test() {
        Assertions.assertEquals(23L, testDay.runDayPart2OnInput(testDay.dayTestInputFile() + "b"));
    }

    @Test
    @Order(4)
    public void realPart2Test() {
        Assertions.assertEquals(1570L, testDay.runDayPart2OnInput(testDay.dayInputFile()));
    }
}
