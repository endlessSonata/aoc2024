package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.SplitOutputAocDay;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public class Day17 extends SplitOutputAocDay<String, Long> {

    private static final BigInteger
            ZERO =  BigInteger.ZERO,
            ONE =   BigInteger.ONE,
            TWO =   BigInteger.TWO,
            THREE = new BigInteger("3"),
            FOUR =  new BigInteger("4"),
            FIVE =  new BigInteger("5"),
            SIX =   new BigInteger("6"),
            SEVEN = new BigInteger("7"),
            EIGHT = new BigInteger("8");

    @Override
    public String runDayPart1OnInput(String input) {
        ParsedInput parsedInput = new ParsedInput(input);

        return runProgramWithARegisterSet(parsedInput, parsedInput.a, null).stream().map(BigInteger::toString).collect(Collectors.joining(","));
    }

    private static final long BATCH_SIZE = 1_000_000_000;

    @Override
    public Long runDayPart2OnInput(String input) {
        ParsedInput parsedInput = new ParsedInput(input);
        List<BigInteger> expected = Arrays.stream(parsedInput.programBig).toList();

        for(long batch = 0;;batch++) {
            Stream<Long> stream = LongStream.range(1, BATCH_SIZE).parallel().boxed();
            assert stream.isParallel();
            long finalBatch = batch;

            Optional<Long> result = stream.map(j -> {
                long i = (finalBatch * BATCH_SIZE) + j;
                try {
                    if(expected.equals(runProgramWithARegisterSet(parsedInput, new BigInteger(Long.toString(i)), parsedInput.programBig))) {
                        return i;
                    }
                } catch (RuntimeException ignored) {}
                return null;
            }).filter(Objects::nonNull).findFirst();

            if(result.isPresent()) return result.get();

            System.out.println("Batch done: " + batch);
        }
    }

    private BigInteger adv(BigInteger operand, BigInteger a, BigInteger b, BigInteger c) {
        return a.shiftRight(combo(operand, a, b, c).intValue());
    }

    private BigInteger combo(BigInteger operand, BigInteger a, BigInteger b, BigInteger c) {
        if(operand.compareTo(THREE) <= 0) return operand;
        if(operand.compareTo(FOUR) == 0) return a;
        if(operand.compareTo(FIVE) == 0) return b;
        if(operand.compareTo(SIX) == 0) return c;
        throw new RuntimeException("Invalid combo operand: " + operand);
    }

    private List<BigInteger> runProgramWithARegisterSet(ParsedInput parsedInput, BigInteger startA, BigInteger[] expected) {
        final byte[] program = parsedInput.program;
        final BigInteger[] programBig = parsedInput.programBig;
        BigInteger a = startA, b = parsedInput.b, c = parsedInput.c;
        List<BigInteger> output = new ArrayList<>();
        int out = 0;

        for (int instruction = 0; instruction >= 0 && instruction < program.length; instruction += 2) {
            switch (program[instruction]) {
                case 0 -> a = adv(programBig[instruction + 1], a, b, c);
                case 1 -> b = b.xor(programBig[instruction + 1]);
                case 2 -> b = combo(programBig[instruction + 1], a, b, c).and(SEVEN);
                case 3 -> {
                    if(ZERO.compareTo(a) == 0) continue;
                    instruction = program[instruction + 1] - 2;
                }
                case 4 -> b = b.xor(c);
                case 5 -> {
                    BigInteger o = combo(programBig[instruction + 1], a, b, c).and(SEVEN);
                    if(expected != null && !expected[out].equals(o)) {
                        return output;
                    }
                    output.add(o);
                    out++;
                }
                case 6 -> b = adv(programBig[instruction + 1], a, b, c);
                case 7 -> c = adv(programBig[instruction + 1], a, b, c);
                default -> throw new RuntimeException("Invalid instruction: " + program[instruction]);
            }
        }

        return output;
    }

    private static class ParsedInput {
        public final BigInteger a, b, c;
        public final byte[] program;
        public final BigInteger[] programBig;

        public ParsedInput(String input) {
            List<String> lines = FileMatcher.readInput(input);
            assert lines.size() >= 5;

            a = new BigInteger(lines.get(0).substring(12));
            b = new BigInteger(lines.get(1).substring(12));
            c = new BigInteger(lines.get(2).substring(12));

            List<Byte> programList = Arrays.stream(lines.get(4)
                            .substring(9)
                            .split(","))
                            .map(Byte::parseByte)
                            .toList();

            program = new byte[programList.size()];
            programBig = new BigInteger[programList.size()];

            for(int i = 0; i < programList.size(); i++) {
                program[i] = programList.get(i);
                programBig[i] = new BigInteger(programList.get(i).toString());
            }
        }
    }

    @Override
    public int dayNumber() {
        return 17;
    }
}
