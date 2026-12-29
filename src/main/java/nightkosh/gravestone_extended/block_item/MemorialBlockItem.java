package nightkosh.gravestone_extended.block_item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import nightkosh.gravestone.block_entity.AInscriptionBlockEntity;
import nightkosh.gravestone.helper.GraveStoneHelper;
import nightkosh.gravestone_extended.block.memorial.Memorial;

import java.util.function.Consumer;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class MemorialBlockItem extends BlockItem {

    private final Memorial memorial;

    public MemorialBlockItem(Memorial block, ResourceKey<Item> id) {
        super(block, new Item.Properties().setId(id));
        memorial = block;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("block.gravestone_extended." + memorial.type.path);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> consumer, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, consumer, flag);
        consumer.accept(Component.translatable("gravestone.material.title")
                .append(" ")
                .append(memorial.material.getBlock().getName()));
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            var tag = data.copyTag();
            tag.getString(AInscriptionBlockEntity.TAG_DEATH_MESSAGE)
                    .ifPresent(text -> consumer.accept(GraveStoneHelper.readInscription(text, context.registries())));
            int age = tag.getIntOr(AInscriptionBlockEntity.TAG_AGE, 0);
            if (age > 0) {
                consumer.accept(Component.translatable("item.grave.age")
                        .append(" " + age + " ")
                        .append(Component.translatable("item.grave.days")));
            }
        }
    }

}
