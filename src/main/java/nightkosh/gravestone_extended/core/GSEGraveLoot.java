package nightkosh.gravestone_extended.core;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.event.RegisterLootContextParamsEvent;
import nightkosh.gravestone.api.grave.GraveLoot;
import nightkosh.gravestone_extended.loot.LootContextGrave;
import nightkosh.gravestone_extended.loot.condition.*;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class GSEGraveLoot {
    private static final DeferredRegister<MapCodec<? extends LootItemCondition>> CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, GSEModInfo.ID);
    private static final DeferredRegister<ContextKeySet> CONTEXTS =
            DeferredRegister.create(Registries.CONTEXT_KEY_SET, GSEModInfo.ID);

    public static final DeferredHolder<ContextKeySet, ContextKeySet> GRAVE = CONTEXTS.register("grave",
            () -> new ContextKeySet.Builder()
                    .required(LootContextParams.ORIGIN)
                    .required(LootContextGrave.KEY)
                    .build());

    static {
        CONDITIONS.register("grave_type", () -> LootConditionGraveTypeByEntity.CODEC);
        CONDITIONS.register("content_type", () -> LootConditionGraveContentType.CODEC);
        CONDITIONS.register("grave_material", () -> LootConditionGraveMaterial.CODEC);
        CONDITIONS.register("corpse_content_type", () -> LootConditionCorpseContentType.CODEC);
    }

    public static void register(IEventBus bus) {
        CONDITIONS.register(bus);
        CONTEXTS.register(bus);
        bus.addListener(GSEGraveLoot::registerParams);
        GraveLoot.register(GSELootTables.GRAVE, (level, pos, context) ->
                LootContextGrave.CODEC.parse(NbtOps.INSTANCE, context).result()
                        .map(grave -> new LootParams.Builder(level)
                                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                                .withParameter(LootContextGrave.KEY, grave)
                                .create(GRAVE.get())));
    }

    private static void registerParams(RegisterLootContextParamsEvent event) throws IllegalArgumentException {
        event.register(LootContextGrave.KEY);
    }

}
