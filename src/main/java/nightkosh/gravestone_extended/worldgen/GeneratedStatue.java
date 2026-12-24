package nightkosh.gravestone_extended.worldgen;

import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import nightkosh.gravestone.api.grave.EnumGraveMaterial;
import nightkosh.gravestone_extended.block.memorial.EnumMemorialType;
import nightkosh.gravestone_extended.block_entity.MemorialBlockEntity;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.helper.GraveGenerationHelper;
import nightkosh.gravestone_extended.structures.catacombs.dimension.RoomType;

import java.util.List;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class GeneratedStatue {
    private static final List<EnumMemorialType> HUMAN_STATUES = List.of(
            EnumMemorialType.STEVE, EnumMemorialType.VILLAGER, EnumMemorialType.ANGEL);

    private GeneratedStatue() {
    }

    public static void place(ServerLevel level, BlockPos pos, Direction facing, RoomType room) {
        var random = RandomSource.create(level.getSeed())
                .forkPositional()
                .at(pos);
        var type = room == RoomType.CREEPER_ROOM
                ? EnumMemorialType.CREEPER
                : HUMAN_STATUES.get(random.nextInt(HUMAN_STATUES.size()));
        // Both legacy rooms commemorate a human, independently of the statue model.
        var victim = GraveGenerationHelper.getRandomHumanGraveType(random);
        var name = GraveNames.getRandomName(level.getServer(), victim, random);
        var inscription = GraveDeathMessage.inscription(level.registryAccess(), random, name);
        var json = ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, inscription.message())
                .result();
        // The void biome uses the original stone fallback. Fire and lava deaths use obsidian.
        var material = inscription.burned()
                ? EnumGraveMaterial.OBSIDIAN
                : EnumGraveMaterial.STONE;
        var selected = GSEBlocks.findMemorial(type, material);
        if (selected.isEmpty() || json.isEmpty()) {
            return;
        }
        var memorial = selected.get();
        var state = memorial.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
        if (level.setBlock(pos, state, Block.UPDATE_CLIENTS) &&
                level.getBlockEntity(pos) instanceof MemorialBlockEntity entity) {
            entity.setDeathMessageJson(json.get()
                    .toString());
            entity.setChanged();
            for (var part : type.parts) {
                level.setBlock(pos.offset(part.offset(facing)), memorial.partState(part, facing), Block.UPDATE_CLIENTS);
            }
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
    }
}
