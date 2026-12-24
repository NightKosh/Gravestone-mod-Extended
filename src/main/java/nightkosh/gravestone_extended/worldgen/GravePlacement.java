package nightkosh.gravestone_extended.worldgen;

import java.util.Random;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class GravePlacement {
    public static final int MIN_DISTANCE = 100;
    public static final int CHUNK_SIZE = 16;

    // Keep candidates four blocks away from chunk edges.
    private static final int EDGE_MARGIN = 4;
    private static final int POSITION_COUNT = CHUNK_SIZE - 2 * EDGE_MARGIN;
    private static final int SEARCH_RADIUS = Math.ceilDiv(MIN_DISTANCE, CHUNK_SIZE);

    private record Candidate(int x, int z, double priority) {
    }

    private GravePlacement() {
    }

    private static Candidate candidate(long seed, int chunkX, int chunkZ) {
        // Each coordinate reseeds a local generator. No shared random state or custom hash is needed.
        var random = new Random(seed);
        random.setSeed(random.nextLong() + chunkX);
        random.setSeed(random.nextLong() + chunkZ);
        // Spread neighboring coordinate seeds before drawing the candidate's priority and position.
        random.setSeed(random.nextLong());
        double priority = random.nextDouble();
        int x = chunkX * CHUNK_SIZE + EDGE_MARGIN + random.nextInt(POSITION_COUNT);
        int z = chunkZ * CHUNK_SIZE + EDGE_MARGIN + random.nextInt(POSITION_COUNT);
        return new Candidate(x, z, priority);
    }

    public static int x(long seed, int chunkX, int chunkZ) {
        return candidate(seed, chunkX, chunkZ)
                .x();
    }

    public static int z(long seed, int chunkX, int chunkZ) {
        return candidate(seed, chunkX, chunkZ)
                .z();
    }

    public static boolean shouldPlace(long seed, int chunkX, int chunkZ, double chance) {
        var own = candidate(seed, chunkX, chunkZ);
        boolean canPlace = own.priority() < chance;
        if (canPlace) {
            for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS && canPlace; dx++) {
                for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS && canPlace; dz++) {
                    if (dx != 0 || dz != 0) {
                        int nx = chunkX + dx;
                        int nz = chunkZ + dz;
                        var other = candidate(seed, nx, nz);
                        // Coordinates break equal-priority ties consistently in either traversal order.
                        boolean precedes = other.priority() < own.priority()
                                || (other.priority() == own.priority() && (nx < chunkX || (nx == chunkX && nz < chunkZ)));
                        if (precedes && other.priority() < chance
                                && Math.abs(other.x() - own.x()) < MIN_DISTANCE
                                && Math.abs(other.z() - own.z()) < MIN_DISTANCE) {
                            canPlace = false;
                        }
                    }
                }
            }
        }
        return canPlace;
    }

}
