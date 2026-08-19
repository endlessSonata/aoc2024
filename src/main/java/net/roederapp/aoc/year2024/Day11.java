package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PART 2:
 * TOO LOW:
 * 17374164217
 */
public class Day11 extends StandardAocDay<BigInteger> {

    private static final BigInteger Y2024 = new BigInteger("2024");

    @Override
    public BigInteger runDayPart1OnInput(String input) {
        List<String> startingStones = FileMatcher.readCsvInput(input, ' ').get(0).stream().toList();

        Map<String, BigInteger> stoneMap = new HashMap<>(startingStones.size());
        for(String i : startingStones) {
            stoneMap.put(i, BigInteger.ONE);
        }

        for(int i = 0; i < 25; i++) {
            stoneMap = blink(stoneMap);
        }

        return stoneMap.values().stream().reduce(BigInteger.ZERO, BigInteger::add);
    }

    @Override
    public BigInteger runDayPart2OnInput(String input) {
        List<String> startingStones = FileMatcher.readCsvInput(input, ' ').get(0).stream().toList();

        Map<String, BigInteger> stoneMap = new HashMap<>(startingStones.size());
        for(String i : startingStones) {
            stoneMap.put(i, BigInteger.ONE);
        }

        for(int i = 0; i < 75; i++) {
            stoneMap = blink(stoneMap);
        }

        return stoneMap.values().stream().reduce(BigInteger.ZERO, BigInteger::add);
    }

    @Override
    public int dayNumber() {
        return 11;
    }

    private Map<String, BigInteger> blink(Map<String, BigInteger> stones) {
        Map<String, BigInteger> newStones = new HashMap<>(stones.size() * 2);
        for(String k : stones.keySet()) {
            if("0".equals(k)) {
                newStones.putIfAbsent("1", BigInteger.ZERO);
                newStones.computeIfPresent("1", (nk, v) -> v.add(stones.get(k)));
            } else if (k.length() % 2 == 0) {
                String a = new BigInteger(k.substring(0, k.length() / 2)).toString();
                String b = new BigInteger(k.substring(k.length() / 2)).toString();

                newStones.putIfAbsent(a, BigInteger.ZERO);
                newStones.computeIfPresent(a, (nk, v) -> v.add(stones.get(k)));

                newStones.putIfAbsent(b, BigInteger.ZERO);
                newStones.computeIfPresent(b, (nk, v) -> v.add(stones.get(k)));
            } else {
                String newKey = new BigInteger(k).multiply(Y2024).toString();
                newStones.putIfAbsent(newKey, BigInteger.ZERO);
                newStones.computeIfPresent(newKey, (nk, v) -> v.add(stones.get(k)));
            }
        }
        return newStones;
    }
}
