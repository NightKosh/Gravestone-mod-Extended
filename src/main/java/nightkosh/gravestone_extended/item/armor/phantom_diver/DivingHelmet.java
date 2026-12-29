package nightkosh.gravestone_extended.item.armor.phantom_diver;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import nightkosh.gravestone_extended.core.GSEMaterials.Costume;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class DivingHelmet extends Item {

    private static final int BUBBLES_PER_TICK = 2;

    public DivingHelmet() {
        super(Costume.DIVING.properties(ArmorType.HELMET, ArmorMaterials.IRON)
                .rarity(Rarity.EPIC));
    }

    @Override
    public void inventoryTick(@Nonnull ItemStack stack, @Nonnull ServerLevel level,
                              @Nonnull Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (slot == EquipmentSlot.HEAD && entity instanceof Player player &&
                player.getAirSupply() < player.getMaxAirSupply()) {
            player.setAirSupply(player.getMaxAirSupply());
        }
    }

    public static void spawnBubbles(Player player) {
        var eyes = player.getEyePosition();
        for (int i = 0; i < BUBBLES_PER_TICK; i++) {
            player.level()
                    .addParticle(ParticleTypes.BUBBLE, eyes.x, eyes.y, eyes.z, 0, 0, 0);
        }
    }

    @Override
    public void appendHoverText(
            @Nonnull ItemStack stack, @Nonnull Item.TooltipContext context,
            @Nonnull TooltipDisplay tooltipDisplay, @Nonnull Consumer<Component> consumer,
            @Nonnull TooltipFlag flag) {
        consumer.accept(Component.translatable("item.gravestone_extended.diving_helmet.tooltip"));

        super.appendHoverText(stack, context, tooltipDisplay, consumer, flag);
    }

}
