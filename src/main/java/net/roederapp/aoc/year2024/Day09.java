package net.roederapp.aoc.year2024;

import net.roederapp.aoc.lib.FileMatcher;
import net.roederapp.aoc.lib.day.StandardAocDay;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Day09 extends StandardAocDay<BigInteger> {
    @Override
    public BigInteger runDayPart1OnInput(String input) {
        char[] compressedDiskChars = FileMatcher.readInput(input).get(0).toCharArray();
        int[] compressedDisk = new int[compressedDiskChars.length];

        int requiredFileSpace = 0;
        for(int i = 0; i < compressedDiskChars.length; i++) {
            requiredFileSpace += (compressedDiskChars[i] - '0');
            compressedDisk[i] = (compressedDiskChars[i] - '0');
        }
        Integer[] disk = new Integer[requiredFileSpace];

        int writehead = 0;
        for(int i = 0; i < compressedDisk.length; i += 2) {
            int id = i / 2;
            for(int j = 0; j < compressedDisk[i]; j++) {
                disk[writehead] = id;
                writehead++;
            }
            try {
                writehead += compressedDisk[i + 1];
            } catch (ArrayIndexOutOfBoundsException ignored){}
        }

        compressDisk(disk);

        return computeChecksum(disk);
    }

    @Override
    public BigInteger runDayPart2OnInput(String input) {
        char[] compressedDiskChars = FileMatcher.readInput(input).get(0).toCharArray();
        List<DiskSegment> compressedDisk = new ArrayList<>(compressedDiskChars.length);

        int requiredFileSpace = 0;
        int maxId = 0;
        for(int i = 0; i < compressedDiskChars.length; i += 2) {
            int toAddSize = compressedDiskChars[i] - '0';
            requiredFileSpace += toAddSize;
            maxId = i/2;
            compressedDisk.add(new DiskSegment(maxId, toAddSize));
            try {
                toAddSize = compressedDiskChars[i + 1] - '0';
                if(toAddSize == 0) continue;
                requiredFileSpace += toAddSize;
                compressedDisk.add(new DiskSegment(null, toAddSize));
            } catch (ArrayIndexOutOfBoundsException ignored){}
        }

        compressDisk(compressedDisk, maxId);

        Integer[] intDisk = new Integer[requiredFileSpace];

        int writeHead = 0;
        for(DiskSegment diskSegment : compressedDisk) {
            for(int i = 0; i < diskSegment.size; i++) {
                intDisk[writeHead++] = diskSegment.id;
            }
        }

        return computeChecksum(intDisk);
    }

    private static void compressDisk(Integer[] disk) {
        int readHead = disk.length - 1, writeHead = 0;

        while (!isDiskCompressed(disk, writeHead, readHead)) {
            while (disk[writeHead] != null) writeHead++;
            disk[writeHead] = disk[readHead];
            disk[readHead] = null;
            while (disk[readHead] == null) readHead--;
        }
    }

    private static boolean isDiskCompressed(Integer[] disk, int writeHead, int readHead) {
        boolean foundNull = false;
        for(int i = writeHead; i <= readHead; i++) {
            if(disk[i] == null) {
                foundNull = true;
            } else if(foundNull) {
                return false;
            }
        }
        return true;
    }

    private BigInteger computeChecksum(Integer[] disk) {
        BigInteger sum = BigInteger.ZERO;

        for(int i = 0; i < disk.length; i++) {
            if(disk[i] != null) {
                sum = sum.add(new BigInteger(Integer.toString(disk[i] * i)));
            }
        }

        return sum;
    }

    private static void compressDisk(List<DiskSegment> disk, int maxIndex) {
        for(int movingIndex = maxIndex; movingIndex > 1; movingIndex--) {
            int seek = findIdIndexFromBack(disk, movingIndex);
            assert seek != -1;

            DiskSegment movingSegment = disk.get(seek);

            int available = indexOfEarliestAvailableBlock(disk, movingSegment.size);

            if(available != -1 && available < seek) {
                DiskSegment availableSegment = disk.get(available);

                if(availableSegment.size == movingSegment.size) {
                    availableSegment.id = movingSegment.id;
                } else {
                    disk.add(available, new DiskSegment(movingSegment.id, movingSegment.size));
                    availableSegment.size -= movingSegment.size;
                }
                movingSegment.id = null;
            }

            mergeEmptySegments(disk);
        }
    }

    private static int indexOfEarliestAvailableBlock(List<DiskSegment> disk, int size) {
        for(int i = 0; i < disk.size(); i++) {
            DiskSegment segment = disk.get(i);
            if(segment.id == null && segment.size >= size) return i;
        }
        return -1;
    }

    private static int findIdIndexFromBack(List<DiskSegment> disk, int index) {
        for(int i = disk.size() - 1; i > 1; i--) {
            DiskSegment current = disk.get(i);
            if(current.id != null && current.id == index) {
                return i;
            }
        }
        return -1;
    }

    private static void mergeEmptySegments(List<DiskSegment> disk) {
        for(int i = 1; i < disk.size() - 2;) {
            DiskSegment current = disk.get(i), next = disk.get(i + 1);
            if(current.id == null && next.id == null) {
                current.size += next.size;
                disk.remove(i + 1);
            } else if (next.id != null) {
                i += 2;
            } else {
                i++;
            }
        }
    }

    @Override
    public int dayNumber() {
        return 9;
    }

    private static class DiskSegment {
        Integer id;
        int size;

        DiskSegment(Integer id, int size) {
            this.id = id;
            this.size = size;
        }

        public String toString() {
            return String.format("%d of %s", size, id);
        }
    }
}
