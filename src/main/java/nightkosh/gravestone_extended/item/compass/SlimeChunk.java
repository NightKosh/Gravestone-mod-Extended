package nightkosh.gravestone_extended.item.compass;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import nightkosh.gravestone_extended.core.GSEAttachments;
import nightkosh.gravestone_extended.core.GSEModInfo;
import org.jspecify.annotations.Nullable;

import static net.minecraft.resources.Identifier.fromNamespaceAndPath;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class SlimeChunk extends Item {

    // Same salt and probability as Slime.checkSlimeSpawnRules.
    private static final long SLIME_CHUNK_SALT = 987234911L;
    private static final int SLIME_CHUNK_CHANCE = 10;

    private static final ResourceKey<Item> RK = ResourceKey.create(
            Registries.ITEM, fromNamespaceAndPath(GSEModInfo.ID, "slime_chunk"));

    public SlimeChunk() {
        super(new Item.Properties()
                .stacksTo(1)
                .rarity(Rarity.UNCOMMON)
                .equippable(EquipmentSlot.HEAD)
                .setId(RK));
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (entity instanceof Player player) {
            var chunk = player.chunkPosition();
            boolean active = level.dimension() == Level.OVERWORLD &&
                    WorldgenRandom.seedSlimeChunk(chunk.x(), chunk.z(), level.getSeed(), SLIME_CHUNK_SALT)
                            .nextInt(SLIME_CHUNK_CHANCE) == 0;
            if (player.getData(GSEAttachments.IN_SLIME_CHUNK) != active) {
                player.setData(GSEAttachments.IN_SLIME_CHUNK, active);
            }
        }
    }

}
