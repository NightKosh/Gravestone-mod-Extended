package nightkosh.gravestone_extended.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import nightkosh.gravestone.api.grave.EnumGraveMaterial;
import nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity;
import nightkosh.gravestone_extended.core.GSEModInfo;
import nightkosh.gravestone_extended.helper.GraveInventoryHelper.GraveContentType;
import nightkosh.gravestone_extended.helper.GraveInventoryHelper.GraveCorpseContentType;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public record LootContextGrave(EnumGraveTypeByEntity entityType, GraveContentType contentType,
                               EnumGraveMaterial material, GraveCorpseContentType corpseType) {
    public static final ContextKey<LootContextGrave> KEY =
            new ContextKey<>(Identifier.fromNamespaceAndPath(GSEModInfo.ID, "grave"));

    public static <E extends Enum<E>> Codec<E> enumCodec(E[] values) {
        return Codec.STRING.comapFlatMap(name -> {
            for (E value : values) {
                if (value.name().equals(name)) {
                    return DataResult.success(value);
                }
            }
            return DataResult.error(() -> "Unknown grave enum value: " + name);
        }, Enum::name);
    }

    /** Natural stone variants use the ordinary equipment tier, formerly named OTHER. */
    public EnumGraveMaterial lootMaterial() {
        return switch (material) {
            case IRON, GOLD, REDSTONE, LAPIS, EMERALD, DIAMOND, QUARTZ -> material;
            default -> EnumGraveMaterial.STONE;
        };
    }

}
