package nightkosh.gravestone_extended.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.clock.WorldClocks;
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
public final class NightStoneBlock extends Block {
    private static final int LATE_NIGHT = 20000;

    public NightStoneBlock() {
        super(Properties.ofFullCopy(Blocks.NETHER_BRICKS)
                .strength(4.5F, 5)
                .setId(GSEBlocks.NIGHT_STONE_RK));
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level instanceof ServerLevel server && entity instanceof Player player && GSEConfigs.ENABLE_NIGHT_STONE.get()) {
            if (server.dimension() == Level.OVERWORLD) {
                changeTime(server, player);
            }
            // TODO Restore the curse when its effect is available.
            // player.addEffect(new MobEffectInstance(GSEMobEffects.CURSE, TimeHelper.SECONDS_60));
        }
        super.stepOn(level, pos, state, entity);
    }

    private static void changeTime(ServerLevel level, Player player) {
        long time = TimeHelper.getDayTime(level);
        long dayStart = level.getOverworldClockTime() - time;
        var clock = level.registryAccess()
                .getOrThrow(WorldClocks.OVERWORLD);
        var clocks = level.getServer()
                .clockManager();
        if (time < TimeHelper.PRE_NIGHT || time > TimeHelper.PRE_MORNING) {
            clocks.setTotalTicks(clock, dayStart + TimeHelper.PRE_NIGHT);
            if (GSEConfigs.SHOW_NIGHT_STONE_MESSAGE.get()) {
                player.sendSystemMessage(Component.translatable("message.gravestone_extended.night_stone"));
            }
        } else if (time > LATE_NIGHT && time < TimeHelper.PRE_MORNING) {
            clocks.setTotalTicks(clock, dayStart + TimeHelper.NIGHT);
        }
    }
}
