package nightkosh.gravestone_extended.tests;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import nightkosh.gravestone_extended.block.pile_of_bones.PileOfBones;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSEConfigs;
import nightkosh.gravestone_extended.structures.catacombs.dimension.Room;
import nightkosh.gravestone_extended.structures.catacombs.dimension.RoomBuilder;
import nightkosh.gravestone_extended.structures.catacombs.dimension.ERoomType;

import java.util.ArrayList;
import java.util.List;

final class CatacombsBonesTest {
    static void checkArea(GameTestHelper helper, ServerLevel level, Room room) {
        var right = room.forward()
                .getClockWise();
        for (int x = 0; x < room.type().width; x++) {
            for (int z = 0; z < room.type().length; z++) {
                var pos = room.entrance()
                        .relative(right, x - room.type().width / 2)
                        .relative(room.forward(), z)
                        .above();
                var state = level.getBlockState(pos);
                if (state.getBlock() instanceof PileOfBones) {
                    boolean inside = switch (room.type()) {
                        case CORRIDOR -> x >= 1 && x <= 3 && z >= 1 && z <= 3;
                        case CROSSING -> x >= 1 && x <= 11 && z >= 1 && z <= 11;
                        case HALL_ENDER -> x >= 1 && x <= 11 && z >= 1 && z <= 17;
                        case CORRIDOR_GRAVE -> x >= 2 && x <= 4 && z >= 2 && z <= 3;
                        case HALL_GRAVE -> x >= 3 && x <= 13 && z >= 3 && z <= 15;
                        case HALL_STATUES -> x >= 1 && x <= 9 && z >= 1 && z <= 17;
                        case TREASURY -> x >= 1 && x <= 5 && z >= 1 && z <= 6;
                        default -> false;
                    };
                    helper.assertTrue(inside && GSEConfigs.GENERATE_PILES_OF_BONES.get(), "Unexpected pile at " + pos);
                    helper.assertTrue(state.is(GSEBlocks.PILE_OF_BONES.get()) ||
                            state.is(GSEBlocks.PILE_OF_BONES_SKULL.get()) ||
                            state.is(GSEBlocks.PILE_OF_BONES_SKULL_SKELETON.get()), "Wrong pile at " + pos);
                    helper.assertTrue(!level.isEmptyBlock(pos.below()), "Floating pile at " + pos);
                }
            }
        }
    }

    static void checkToggle(GameTestHelper helper, ServerLevel level) {
        var config = GSEConfigs.GENERATE_PILES_OF_BONES;
        boolean previous = config.get();
        var room = new Room(ERoomType.HALL_ENDER, 1, new BlockPos(2800, 120, 2800), Direction.SOUTH);
        try {
            config.set(true);
            var decorated = buildFloor(level, room);
            config.set(false);
            var bare = buildFloor(level, room);
            int piles = 0;
            for (int i = 0; i < decorated.size(); i++) {
                if (decorated.get(i).getBlock() instanceof PileOfBones) {
                    piles++;
                    helper.assertTrue(bare.get(i).isAir(), "Pile replaced another block");
                } else {
                    helper.assertTrue(bare.get(i) == decorated.get(i), "Bone toggle changed other decoration");
                }
            }
            helper.assertTrue(piles > 0, "No piles generated in Ender hall");
            config.set(true);
            helper.assertTrue(decorated.equals(buildFloor(level, room)), "Seeded piles changed on rebuild");
        } finally {
            config.set(previous);
        }
    }

    private static List<BlockState> buildFloor(ServerLevel level, Room room) {
        new RoomBuilder(level, room).build();
        var box = room.bounds();
        int y = room.entrance()
                .getY() + 1;
        var states = new ArrayList<BlockState>();
        for (var pos : BlockPos.betweenClosed(box.minX(), y, box.minZ(), box.maxX(), y, box.maxZ())) {
            states.add(level.getBlockState(pos));
        }
        return states;
    }
}
