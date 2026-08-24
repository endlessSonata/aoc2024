package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.SplitOutputAocDay;
import org.apache.commons.lang3.tuple.Pair;

import java.math.BigInteger;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Day22 extends SplitOutputAocDay<BigInteger, Long> {

    private static final BigInteger PRUNE_MOD = new BigInteger("16777216");

    @Override
    public BigInteger runDayPart1OnInput(String input) {
        List<BigInteger> buyers = FileMatcher.readInput(input).stream().map(BigInteger::new).toList();

        return buyers.parallelStream()
                .map(x -> {
                    for(int i = 0; i < 2000; i++)
                        x = nextSecret(x);
                    return x;
                })
                .reduce(BigInteger.ZERO, BigInteger::add);
    }

    @Override
    public Long runDayPart2OnInput(String input) {
        Set<Pair<byte[], byte[]>> buyerPrices = FileMatcher.readInput(input).parallelStream().map(BigInteger::new).map(x -> allPrices(x, 2000)).collect(Collectors.toSet());

        long maxBananas = Long.MIN_VALUE;

        for(byte a = -9; a < 10; a++) {
            for(byte b = -9; b < 10; b++) {
                for(byte c = -9; c < 10; c++) {
                    for(byte d = -9; d < 10; d++) {
                        final byte[] sequence = {a, b, c, d};
                        maxBananas = Math.max(maxBananas,
                            buyerPrices.parallelStream().mapToLong(x -> findFirstOfSequence(sequence, x.getKey(), x.getValue())).sum()
                        );
                    }
                }
            }
        }

        return maxBananas;
    }

    private static byte findFirstOfSequence(final byte[] sequence, final byte[] prices, final byte[] changes) {
        for(int i = 3; i < changes.length; i++) {
            if(
                    changes[i-3] == sequence[0] &&
                    changes[i-2] == sequence[1] &&
                    changes[i-1] == sequence[2] &&
                    changes[i]   == sequence[3]
            ) {
                return prices[i+1];
            }
        }
        return 0;
    }

    private static Pair<byte[], byte[]> allPrices(BigInteger secret, final int length) {
        byte[] prices = new byte[length + 1];
        byte[] changes = new byte[length];
        for(int i = 0; i < length + 1; i++) {
            String secretString = secret.toString();
            byte small = (byte) (secretString.charAt(secretString.length() - 1) - '0');
            if(small >= 10) small -= 10;
            prices[i] = small;
            if(i > 0) {
                changes[i - 1] = (byte) (prices[i - 1] - prices[i]);
            }
            secret = nextSecret(secret);
        }
        return Pair.of(prices, changes);
    }

    public static BigInteger nextSecret(BigInteger secret) {

        secret = secret.shiftLeft(6).xor(secret).mod(PRUNE_MOD);

        secret = secret.shiftRight(5).xor(secret).mod(PRUNE_MOD);

        secret = secret.shiftLeft(11).xor(secret).mod(PRUNE_MOD);

        return secret;
    }

    @Override
    public int dayNumber() {
        return 22;
    }
}
