package nightkosh.gravestone_extended.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import nightkosh.gravestone.block.BlockGraveStone;
import nightkosh.gravestone.block_entity.GraveStoneBlockEntity;
import nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static nightkosh.gravestone_extended.ModGravestoneExtended.LOGGER;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class GraveStructureProcessor implements StructureProcessor {
    public static final GraveStructureProcessor INSTANCE = new GraveStructureProcessor();
    public static final MapCodec<GraveStructureProcessor> CODEC = MapCodec.unit(INSTANCE);

    private GraveStructureProcessor() {
    }

    @Override
    public MapCodec<GraveStructureProcessor> codec() {
        return CODEC;
    }

    @Override
    public List<StructureBlockInfo> finalizeProcessing(ServerLevelAccessor accessor, BlockPos origin,
            BlockPos reference, List<StructureBlockInfo> original, List<StructureBlockInfo> blocks,
            StructurePlaceSettings settings) {
        if (!(accessor instanceof WorldGenLevel level)) {
            return blocks;
        }
        var bounds = settings.getBoundingBox();
        var states = new HashMap<BlockPos, BlockState>();
        for (var block : blocks) {
            states.put(block.pos(), block.state());
        }
        var result = new ArrayList<StructureBlockInfo>(blocks.size());
        for (var block : blocks) {
            var pos = block.pos();
            if ((bounds == null || bounds.isInside(pos)) && !level.getBlockState(pos)
                    .hasBlockEntity()) {
                if (block.state().getBlock() instanceof BlockGraveStone) {
                    var ground = states.get(pos.below());
                    if (ground == null) {
                        ground = level.getBlockState(pos.below());
                    }
                    result.add(generate(level, block, ground));
                } else {
                    result.add(block);
                }
            }
        }
        return result;
    }

    private static StructureBlockInfo generate(WorldGenLevel level, StructureBlockInfo marker, BlockState ground) {
        var pos = marker.pos();
        // Vanilla rotates the returned state after processing. Keep the template facing here.
        var facing = marker.state()
                .getValue(BlockGraveStone.FACING);
        var random = RandomSource.create(level.getSeed())
                .forkPositional()
                .at(pos);
        var generated = GeneratedGrave.create(level, random, pos, EnumGraveTypeByEntity.PLAYER_GRAVES,
                Optional.of(facing), ground);
        var grave = new GraveStoneBlockEntity(pos, generated.state());
        generated.fill(grave);
        LOGGER.info("Grave pos {}", pos.toShortString());
        return new StructureBlockInfo(pos, generated.state(), grave.saveWithoutMetadata(level.registryAccess()));
    }
}
