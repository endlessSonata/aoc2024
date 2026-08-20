package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.SpecialMath;
import net.roederapp.aoc.lib.day.StandardAocDay;
import org.apache.commons.lang3.tuple.Pair;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day13 extends StandardAocDay<BigInteger> {

    private static final String BUTTON_A = "Button A", BUTTON_B = "Button B", PRIZE = "Prize";

    private static final Pattern INPUT_PATTERN = Pattern.compile("(.+): X[=+](\\d+), Y[=+](\\d+)");

    public BigInteger runDayPart1OnInputNasty(String input) {
        return parseInput(input)
                .parallelStream()
                .map(ClawMachine::calculateCostNasty)
                .filter(Objects::nonNull)
                .reduce(BigInteger.ZERO, BigInteger::add);
    }

    @Override
    public BigInteger runDayPart1OnInput(String input) {
        return parseInput(input)
                .parallelStream()
                .map(ClawMachine::calculateCostWithDeterminant)
                .filter(Objects::nonNull)
                .reduce(BigInteger.ZERO, BigInteger::add);
    }

    @Override
    public BigInteger runDayPart2OnInput(String input) {
        return parseInput(input)
                .parallelStream()
                .map(ClawMachine::addPart2Delta)
                .map(ClawMachine::calculateCostWithDeterminant)
                .filter(Objects::nonNull)
                .reduce(BigInteger.ZERO, BigInteger::add);
    }

    @Override
    public int dayNumber() {
        return 13;
    }

    private List<ClawMachine> parseInput(String input) {
        List<ClawMachine> machines = new ArrayList<>();
        long ax = 0, ay = 0, bx = 0, by = 0;
        for(Matcher m : FileMatcher.readInput(INPUT_PATTERN, input)) {
            switch (m.group(1)) {
                case BUTTON_A -> {
                    ax = Long.parseLong(m.group(2));
                    ay = Long.parseLong(m.group(3));
                }
                case BUTTON_B -> {
                    bx = Long.parseLong(m.group(2));
                    by = Long.parseLong(m.group(3));
                }
                case PRIZE -> machines.add(new ClawMachine(ax, ay, bx, by, Long.parseLong(m.group(2)), Long.parseLong(m.group(3))));
            }
        }

        return machines;
    }

    private record ClawMachine(long ax, long ay, long bx, long by, long px, long py) {

        public String toString() {
            return String.format("{A*%d + B*%d = %d, A*%d + B*%d = %d}", ax, bx, px, ay, by, py);
        }

        private static final BigInteger THREE = new BigInteger("3");

        private static final long ONE_O_ONE = 101L;

        private static final long BIG_DELTA = 10000000000000L;
        private static final long MAX_GUESS = 10000000000L;

        public ClawMachine addPart2Delta() {
            return new ClawMachine(ax, ay, bx, by, px + BIG_DELTA, py + BIG_DELTA);
        }

        //doing this the nasty way cuz its easy to implement
        public BigInteger calculateCostNasty() {
            for(long a = 0 ; a < ONE_O_ONE; a++) {
                for(long b = 0; b < ONE_O_ONE; b++) {
                    if(checkAB(a, b)) {
                        return THREE.multiply(new BigInteger(Long.toString(a))).add(new BigInteger(Long.toString(b)));
                    }
                }
            }
            return null;
        }

        public BigInteger calculateCostWithDeterminant() {
            Pair<Long, Long> solution = SpecialMath.solveSystemOf2Equations(ax, bx, px, ay, by, py);
            if(solution == null) return null;
            return THREE.multiply(new BigInteger(Long.toString(solution.getLeft()))).add(new BigInteger(Long.toString(solution.getRight())));
        }

        private boolean checkAB(long a, long b) {
            return ax * a + bx * b == px &&
                    ay * a + by * b == py;
        }
    }
}
