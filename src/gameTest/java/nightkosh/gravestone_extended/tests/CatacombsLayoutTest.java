package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsLevel;
import nightkosh.gravestone_extended.structures.catacombs.dimension.RoomType;

import java.util.ArrayList;
import java.util.HashSet;

final class CatacombsLayoutTest {
    static void check(GameTestHelper helper) {
        var exit = new BlockPos(-17, 220, 32);
        for (var direction : Direction.Plane.HORIZONTAL) {
            for (int seed = 0; seed < 32; seed++) {
                var rooms = CatacombsLevel.plan(exit, direction, seed);
                helper.assertTrue(!rooms.isEmpty(), "Layout failed " + direction + seed);
                helper.assertTrue(rooms.equals(CatacombsLevel.plan(exit, direction, seed)), "Unstable layout");
                var occupied = new ArrayList<BoundingBox>();
                var connections = new HashSet<BlockPos>();
                var landings = new HashSet<BlockPos>();
                int[] counts = new int[4];
                int halls = 0;
                for (var room : rooms) {
                    var box = room.bounds();
                    for (var other : occupied) {
                        if (other.intersects(box)) {
                            helper.fail("Overlap at " + room);
                        }
                    }
                    occupied.add(box);
                    helper.assertTrue(room.entrance().getY() == 219 - (room.level() - 1) * 12, "Wrong elevation");
                    if (room.type() != RoomType.PORTAL) {
                        helper.assertTrue(connections.contains(room.entrance()), "Disconnected room " + room);
                    }
                    landings.remove(room.entrance());
                    for (var passage : room.exits()) {
                        connections.add(passage.start());
                        if (room.type() == RoomType.STAIRS) {
                            landings.add(passage.start());
                        }
                    }
                    if (room.type() == RoomType.WITHER_HALL) {
                        halls++;
                        helper.assertTrue(room.level() == 4, "Wrong final level");
                    } else if (room.type() != RoomType.PORTAL && room.type() != RoomType.STAIRS) {
                        counts[room.level() - 1]++;
                    }
                }
                helper.assertTrue(halls == 1 && landings.isEmpty(), "Missing end or blocked stair");
                helper.assertTrue(counts[0] >= 30 && counts[1] >= 60 && counts[2] >= 90 && counts[3] >= 160,
                        "Incomplete floor");
            }
        }
        helper.succeed();
    }
}
