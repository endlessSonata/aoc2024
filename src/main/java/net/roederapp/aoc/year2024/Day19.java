package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PART 1:
 * TOO HIGH:
 * 270
 */
public class Day19 extends StandardAocDay<Long> {
    @Override
    public Long runDayPart1OnInput(String input) {
        ParsedInput parsedInput = new ParsedInput(input);

        return parsedInput.designs
                .parallelStream()
                .filter(d -> designCanBeMade(parsedInput.availablePatterns, d, 0))
                .count();
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        ParsedInput parsedInput = new ParsedInput(input);

        Map<String, Long> waysDesignCanBeMadeCache = new ConcurrentHashMap<>();

        return parsedInput.designs
                .parallelStream()
                .mapToLong(d -> waysDesignCanBeMade(parsedInput.availablePatterns, new String(d), waysDesignCanBeMadeCache))
                .sum();
    }

    private boolean designCanBeMade(List<char[]> availablePatterns, char[] design, int at) {
        if(design.length == at) return true;
        Set<Integer> nextCandidates = new TreeSet<>();
        final int remainingLength = design.length - at;
        for(char[] pattern : availablePatterns) {
            if(pattern.length > remainingLength || nextCandidates.contains(pattern.length)) continue;

            boolean patternCanWork = true;
            for(int i = 0; i < pattern.length; i++) {
                if(pattern[i] != design[at + i]) {
                    patternCanWork = false;
                    break;
                }
            }
            if(patternCanWork) nextCandidates.add(pattern.length);
        }

        if(nextCandidates.isEmpty()) return false;

        if(nextCandidates.size() > 1) {
            return nextCandidates.parallelStream().anyMatch(x -> designCanBeMade(availablePatterns, design, at + x));
        }

        return designCanBeMade(availablePatterns, design, nextCandidates.iterator().next() + at);
    }

    private long waysDesignCanBeMade(List<char[]> availablePatterns, String design, Map<String, Long> waysDesignCanBeMadeCache) {
        if(design.isEmpty()) return 1;

        if(waysDesignCanBeMadeCache.containsKey(design)) {
            return waysDesignCanBeMadeCache.get(design);
        }

        Map<Integer, Long> nextCandidates = new TreeMap<>();

        for(char[] pattern : availablePatterns) {
            if(pattern.length > design.length()) continue;

            boolean patternCanWork = true;
            for(int i = 0; i < pattern.length; i++) {
                if(pattern[i] != design.charAt(i)) {
                    patternCanWork = false;
                    break;
                }
            }
            if(patternCanWork) {
                nextCandidates.putIfAbsent(pattern.length, 0L);
                nextCandidates.compute(pattern.length, (k, v) -> v + 1L);
            }
        }

        if(nextCandidates.isEmpty()) return 0;

        if(nextCandidates.size() > 1) {
            return nextCandidates
                    .entrySet()
                    .parallelStream()
                    .mapToLong(x -> {
                        String subDesign = design.substring(x.getKey());

                        long waysDesignCanBeMade = waysDesignCanBeMade(availablePatterns, subDesign, waysDesignCanBeMadeCache) * x.getValue();

                        waysDesignCanBeMadeCache.putIfAbsent(subDesign, waysDesignCanBeMade);

                        return waysDesignCanBeMade;
                    })
                    .sum();
        }

        Integer k = nextCandidates.keySet().iterator().next();
        String subDesign = design.substring(k);

        long waysDesignCanBeMade = waysDesignCanBeMade(availablePatterns, subDesign, waysDesignCanBeMadeCache) * nextCandidates.get(k);

        waysDesignCanBeMadeCache.putIfAbsent(subDesign, waysDesignCanBeMade);

        return waysDesignCanBeMade;
    }

    private static class ParsedInput {
        public final List<char[]> availablePatterns;
        public final List<char[]> designs;

        public ParsedInput(String input) {
            List<String> lines = FileMatcher.readInput(input);

            availablePatterns = Arrays.stream(lines.get(0).split(", ")).map(String::toCharArray).toList();

            List<char[]> designs = new ArrayList<>(lines.size() - 2);
            for(String line : lines) {
                if("".equals(line) || line.contains(",")) {
                    continue;
                }
                designs.add(line.toCharArray());
            }
            this.designs = designs.stream().toList();
        }
    }

    @Override
    public int dayNumber() {
        return 19;
    }
}
