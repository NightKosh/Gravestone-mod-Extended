package nightkosh.gravestone_extended.structures.catacombs.dimension;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootTable;
import nightkosh.gravestone_extended.core.GSEBlocks;

import java.util.List;

import static net.minecraft.world.level.storage.loot.BuiltInLootTables.*;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class CatacombsChest {

    private static final int CORRIDOR_CHANCE_PERCENT = 40;
    private static final int HAUNTED_CHANCE_DENOMINATOR = 7;
    private static final List<ResourceKey<LootTable>> TREASURE = List.of(
            STRONGHOLD_CORRIDOR, SIMPLE_DUNGEON, ABANDONED_MINESHAFT, DESERT_PYRAMID,
            STRONGHOLD_CROSSING, STRONGHOLD_LIBRARY, NETHER_BRIDGE);
    // The village weaponsmith replaces the old blacksmith loot table.
    private static final List<ResourceKey<LootTable>> COMMON = List.of(
            STRONGHOLD_CORRIDOR, SIMPLE_DUNGEON, ABANDONED_MINESHAFT, DESERT_PYRAMID, JUNGLE_TEMPLE,
            STRONGHOLD_CROSSING, STRONGHOLD_LIBRARY, VILLAGE_WEAPONSMITH, NETHER_BRIDGE);
    private static final List<Block> HAUNTED = List.of(GSEBlocks.CHEST_WITH_BATS.get(),
            GSEBlocks.CHEST_WITH_SKELETON.get(), GSEBlocks.CHEST_WITH_GHOST.get());

    public static void place(ServerLevel level, BlockPos pos, Direction facing, ERoomType room, RandomSource random) {
        if (room == ERoomType.CORRIDOR_GRAVE && random.nextInt(100) >= CORRIDOR_CHANCE_PERCENT) {
            return;
        }
        if (room != ERoomType.TREASURY && random.nextInt(HAUNTED_CHANCE_DENOMINATOR) == 0) {
            // Haunted chests release mobs instead of holding a vanilla inventory.
            var haunted = HAUNTED.get(random.nextInt(HAUNTED.size()));
            level.setBlock(pos,
                    haunted.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing),
                    Block.UPDATE_CLIENTS);
        } else {
            var chest = (room == ERoomType.CORRIDOR_GRAVE) ?
                    Blocks.CHEST :
                    Blocks.TRAPPED_CHEST;
            var tables = (room == ERoomType.TREASURY) ?
                    TREASURE :
                    COMMON;
            var loot = tables.get(random.nextInt(tables.size()));
            level.setBlock(pos,
                    chest.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing),
                    Block.UPDATE_CLIENTS);
            RandomizableContainer.setBlockEntityLootTable(level, random, pos, loot);
        }
    }

}
