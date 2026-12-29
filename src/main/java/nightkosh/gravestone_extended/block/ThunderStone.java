package nightkosh.gravestone_extended.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import nightkosh.gravestone_extended.core.GSEBlocks;
import nightkosh.gravestone_extended.core.GSEConfigs;
import nightkosh.gravestone_extended.helper.TimeHelper;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class ThunderStone extends Block {

    public ThunderStone() {
        super(Properties.ofFullCopy(Blocks.STONE_BRICKS)
                .strength(4.5F, 5)
                .setId(GSEBlocks.THUNDER_STONE_RK));
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level instanceof ServerLevel server && server.dimension() == Level.OVERWORLD &&
                entity instanceof Player && GSEConfigs.ENABLE_THUNDER_STONE.get()) {
            var weather = server.getWeatherData();
            // The visual storm strength takes time to catch up with the weather flags.
            if (!weather.isRaining() || !weather.isThundering() ||
                    weather.getThunderTime() < TimeHelper.RENEW_STORM_BELOW_TICKS) {
                server.getServer().setWeatherParameters(
                        0, TimeHelper.STORM_DURATION_TICKS, true, true);
            }
        }
        super.stepOn(level, pos, state, entity);
    }

}
