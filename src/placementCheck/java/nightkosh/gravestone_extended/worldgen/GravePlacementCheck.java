package nightkosh.gravestone_extended.worldgen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Run by checkGravePlacement; this check does not need a Minecraft server or test framework. */
public final class GravePlacementCheck {
    private record Chunk(int x, int z) {
    }

    public static void main(String[] args) {
        List<Chunk> chunks = new ArrayList<>();
        for (int x = -64; x <= 64; x++) {
            for (int z = -64; z <= 64; z++) {
                chunks.add(new Chunk(x, z));
            }
        }
        int total = 0;
        for (long seed : new long[]{0, 1, -1, 987654321L, Long.MIN_VALUE}) {
            for (double chance : new double[]{0, 0.1, 1}) {
                Set<Chunk> selected = select(chunks, seed, chance);
                if (chance == 0 && !selected.isEmpty()) {
                    throw new AssertionError("Disabled generation");
                }
                if (chance > 0 && selected.isEmpty()) {
                    throw new AssertionError("No candidates");
                }
                for (Chunk a : selected) {
                    int x = GravePlacement.x(seed, a.x, a.z);
                    int z = GravePlacement.z(seed, a.x, a.z);
                    if (Math.floorDiv(x, 16) != a.x || Math.floorDiv(z, 16) != a.z) {
                        throw new AssertionError("Candidate escaped its chunk");
                    }
                    for (Chunk b : selected) {
                        if (!a.equals(b)) {
                            if (Math.abs(x - GravePlacement.x(seed, b.x, b.z)) < GravePlacement.MIN_DISTANCE
                                    && Math.abs(z - GravePlacement.z(seed, b.x, b.z)) < GravePlacement.MIN_DISTANCE) {
                                throw new AssertionError("Graves too close: " + a + " / " + b);
                            }
                        }
                    }
                }
                Collections.shuffle(chunks, new Random(seed));
                if (!selected.equals(select(chunks, seed, chance))) {
                    throw new AssertionError("Order-dependent placement");
                }
                total += selected.size();
            }
        }
        if (select(chunks, 1, 0.1)
                .equals(select(chunks, 2, 0.1))) {
            throw new AssertionError("Seed ignored");
        }
        System.out.println("Placement checks passed: 5 seeds, 3 chances, negative coordinates, shuffled order; " + total + " candidates.");
    }

    private static Set<Chunk> select(List<Chunk> chunks, long seed, double chance) {
        Set<Chunk> result = new HashSet<>();
        for (Chunk chunk : chunks) {
            if (GravePlacement.shouldPlace(seed, chunk.x, chunk.z, chance)) {
                result.add(chunk);
            }
        }
        return result;
    }
}
