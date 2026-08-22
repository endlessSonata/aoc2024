package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.CloneableImmutableIterator;
import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.SplitOutputAocDay;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Day17 extends SplitOutputAocDay<String, BigInteger> {

    private static final BigInteger
            ZERO =  BigInteger.ZERO,
            ONE =   BigInteger.ONE,
            THREE = new BigInteger("3"),
            FOUR =  new BigInteger("4"),
            FIVE =  new BigInteger("5"),
            SEVEN = new BigInteger("7"),
            EIGHT = new BigInteger("8");

    @Override
    public String runDayPart1OnInput(String input) {
        ParsedInput parsedInput = new ParsedInput(input);

        return runProgramWithARegisterSet(parsedInput, parsedInput.a).stream().map(BigInteger::toString).collect(Collectors.joining(","));
    }

    @Override
    public BigInteger runDayPart2OnInput(String input) {
        ParsedInput parsedInput = new ParsedInput(input);
        List<BigInteger> expected = Arrays.stream(parsedInput.programBig).toList();

        List<BigInteger> reverseExpected = new ArrayList<>(expected);
        Collections.reverse(reverseExpected);

        return possibleSolutions(ZERO, parsedInput, new CloneableImmutableIterator<>(reverseExpected))
                .parallelStream()
                .filter(x -> expected.equals(runProgramWithARegisterSet(parsedInput, x)))
                .reduce(null, (a, b) -> {
                    if(a == null) return b;
                    if(b == null) return a;
                    return a.min(b);
                });
    }

    private Set<BigInteger> possibleSolutions(BigInteger currentSolution, ParsedInput parsedInput, CloneableImmutableIterator<BigInteger> elements) {
        if(!elements.hasNext()) return Set.of();

        currentSolution = currentSolution.shiftLeft(3);
        List<BigInteger> canWork = new ArrayList<>(2);
        BigInteger checkingFor = elements.next();

        for(BigInteger j = ZERO; j.compareTo(EIGHT) < 0; j = j.add(ONE)) {
            BigInteger checking = currentSolution.add(j);
            List<BigInteger> values = runProgramWithARegisterSet(parsedInput, checking);
            if(values.get(0).compareTo(checkingFor) == 0) {
                canWork.add(checking);
            }
        }

        if(canWork.isEmpty()) return Set.of();

        if(elements.hasNext()) {
            if(canWork.size() == 1) return possibleSolutions(canWork.get(0), parsedInput, elements);
            return canWork.parallelStream().flatMap(x -> possibleSolutions(x, parsedInput, elements.clone()).stream()).collect(Collectors.toSet());
        }
        return new HashSet<>(canWork);
    }

    private BigInteger adv(BigInteger operand, BigInteger a, BigInteger b, BigInteger c) {
        return a.shiftRight(combo(operand, a, b, c).intValue());
    }

    private BigInteger combo(BigInteger operand, BigInteger a, BigInteger b, BigInteger c) {
        if(operand.compareTo(THREE) <= 0) return operand;
        if(operand.compareTo(FOUR) == 0) return a;
        if(operand.compareTo(FIVE) == 0) return b;
        return c;
    }

    private List<BigInteger> runProgramWithARegisterSet(ParsedInput parsedInput, BigInteger startA) {
        final byte[] program = parsedInput.program;
        final BigInteger[] programBig = parsedInput.programBig;
        BigInteger a = startA, b = parsedInput.b, c = parsedInput.c;
        List<BigInteger> output = new ArrayList<>();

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
                    output.add(o);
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
