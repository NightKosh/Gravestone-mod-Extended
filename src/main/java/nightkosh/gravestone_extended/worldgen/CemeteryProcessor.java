package nightkosh.gravestone_extended.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public record CemeteryProcessor(boolean desert) implements StructureProcessor {
    public static final MapCodec<CemeteryProcessor> CODEC = com.mojang.serialization.Codec.BOOL
            .optionalFieldOf("desert", false)
            .xmap(CemeteryProcessor::new, CemeteryProcessor::desert);
    private static final int BREAK_CHANCE = 5;
    private static final int WEB_CHANCE = 8;
    private static final int GRASS_CHANCE = 6;

    @Override
    public MapCodec<CemeteryProcessor> codec() {
        return CODEC;
    }

    @Override
    public StructureBlockInfo processBlock(LevelReader level, BlockPos origin, BlockPos reference,
            StructureBlockInfo original, StructureBlockInfo info, StructurePlaceSettings settings,
            StructureTemplate template) {
        var pos = info.pos();
        var state = info.state();
        // The desert template includes a sandstone layer beneath the sand.
        int decorationY = desert ? 2 : 1;
        if (original.pos().getY() == decorationY && !original.state().is(Blocks.JIGSAW)) {
            var random = settings.getRandom(pos);
            if (state.is(BlockTags.WALLS) || state.is(BlockTags.FENCES)) {
                if (random.nextInt(BREAK_CHANCE) == 0) {
                    return new StructureBlockInfo(pos, Blocks.AIR.defaultBlockState(), null);
                }
            } else if (state.isAir() || state.is(Blocks.SNOW)) {
                if (random.nextInt(WEB_CHANCE) == 0) {
                    return new StructureBlockInfo(pos, Blocks.COBWEB.defaultBlockState(), null);
                }
                if (random.nextInt(GRASS_CHANCE) == 0) {
                    var plant = desert ?
                            Blocks.DEAD_BUSH :
                            Blocks.SHORT_GRASS;
                    return new StructureBlockInfo(pos, plant.defaultBlockState(), null);
                }
            }
        }
        return info;
    }

}
