package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.TwoSet;
import net.roederapp.aoc.lib.day.SplitOutputAocDay;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class Day23 extends SplitOutputAocDay<Integer, String> {
    @Override
    public Integer runDayPart1OnInput(String input) {
        Set<TwoSet<String>> connections = connections(input);
        Map<String, List<String>> tClientConnections = new TreeMap<>();

        for(TwoSet<String> connection : connections) {
            if(connection.item1.startsWith("t")) {
                tClientConnections.putIfAbsent(connection.item1, new ArrayList<>());
                tClientConnections.get(connection.item1).add(connection.item2);
            }
            if(connection.item2.startsWith("t")) {
                tClientConnections.putIfAbsent(connection.item2, new ArrayList<>());
                tClientConnections.get(connection.item2).add(connection.item1);
            }
        }

        Set<Set<String>> trios = new HashSet<>();
        for(Map.Entry<String, List<String>> tClientConnection : tClientConnections.entrySet()) {
            List<String> others = tClientConnection.getValue();
            for(int i = 0; i < others.size() - 1; i++) {
                for(int j = i + 1; j < others.size(); j++) {
                    if(connections.contains(new TwoSet<>(others.get(i), others.get(j)))) {
                        trios.add(Set.of(tClientConnection.getKey(), others.get(i), others.get(j)));
                    }
                }
            }
        }

        return trios.size();
    }

    @Override
    public String runDayPart2OnInput(String input) {
        Set<TwoSet<String>> connections = connections(input);
        Map<String, Set<String>> neightborMap = new TreeMap<>();

        for(TwoSet<String> connection : connections) {
            neightborMap.putIfAbsent(connection.item1, new TreeSet<>());
            neightborMap.putIfAbsent(connection.item2, new TreeSet<>());

            neightborMap.get(connection.item1).add(connection.item2);
            neightborMap.get(connection.item2).add(connection.item1);
        }

        Set<Set<String>> bundles = new HashSet<>();

        for(Map.Entry<String, Set<String>> neighbours : neightborMap.entrySet()) {
            List<String> others = neighbours.getValue().stream().toList();
            for(int i = 0; i < others.size() - 1; i++) {
                for(int j = i + 1; j < others.size(); j++) {
                    if(connections.contains(new TwoSet<>(others.get(i), others.get(j)))) {
                        bundles.add(Set.of(neighbours.getKey(), others.get(i), others.get(j)));
                    }
                }
            }
        }

        do {
            Set<Set<String>> nextBundles = new HashSet<>();
            for(Set<String> bundle : bundles) {
                Set<String> inCommon = new TreeSet<>(neightborMap.get(bundle.stream().findAny().get()));

                for(String host : bundle) {
                    inCommon.retainAll(neightborMap.get(host));
                }

                if(!inCommon.isEmpty()) {
                    if(inCommon.size() == 1) {
                        Set<String> newBundle = new TreeSet<>(bundle);
                        newBundle.addAll(inCommon);
                        nextBundles.add(newBundle);
                    } else {
                        for(String s : inCommon) {
                            Set<String> newBundle = new TreeSet<>(bundle);
                            newBundle.add(s);
                            nextBundles.add(newBundle);
                        }
                    }
                }
            }
            bundles = nextBundles;
        } while (bundles.size() > 1);

        if(bundles.size() == 1)
            return bundles.stream().findFirst().get().stream().sorted().collect(Collectors.joining(","));

        return null;
    }

    private Set<TwoSet<String>> connections(String input) {
        return FileMatcher.readInput(input)
                .parallelStream()
                .map(x -> x.split("-"))
                .map(x -> new TwoSet<>(x[0], x[1]))
                .collect(Collectors.toSet());
    }

    @Override
    public int dayNumber() {
        return 23;
    }
}
