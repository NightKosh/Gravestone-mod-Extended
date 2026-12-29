package nightkosh.gravestone_extended.core;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import nightkosh.gravestone_extended.block_entity.GraveSpawnManager;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsUnderground;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class GSEAttachments {

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, GSEModInfo.ID);

    // structures
    public static final Supplier<AttachmentType<BlockPos>> GRAVE_GROUP_CENTER =
            ATTACHMENTS.register("grave_group_center", () ->
                    AttachmentType.builder(() -> BlockPos.ZERO)
                            .serialize(BlockPos.CODEC.fieldOf("center"))
                            .build());
    public static final Supplier<AttachmentType<GraveSpawnManager>> GRAVE_SPAWN_MANAGER =
            ATTACHMENTS.register("grave_spawn_manager", () ->
                    AttachmentType.builder(GraveSpawnManager::new)
                            .build());
    public static final Supplier<AttachmentType<List<CatacombsUnderground.Construction>>> CATACOMBS_QUEUE =
            ATTACHMENTS.register("catacombs_queue", () ->
                    AttachmentType.<List<CatacombsUnderground.Construction>>builder(() -> List.of())
                            .serialize(CatacombsUnderground.Construction.CODEC.listOf().fieldOf("jobs"))
                            .build());
    public static final Supplier<AttachmentType<List<BlockPos>>> RETURN_PORTALS =
            ATTACHMENTS.register("catacombs_return_portals", () ->
                    AttachmentType.<List<BlockPos>>builder(() -> List.of())
                            .serialize(BlockPos.CODEC.listOf().fieldOf("portals"))
                            .build());

    // items
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> IN_SLIME_CHUNK =
            ATTACHMENTS.register("in_slime_chunk", () ->
                    AttachmentType.builder(() -> false)
                            .sync(ByteBufCodecs.BOOL)
                            .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Map<String, BlockPos>>> PLAYER_CEMETERIES =
            ATTACHMENTS.register("player_cemeteries", GSEAttachments::cemeteries);
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Map<String, BlockPos>>> PET_CEMETERIES =
            ATTACHMENTS.register("pet_cemeteries", GSEAttachments::cemeteries);

    private static AttachmentType<Map<String, BlockPos>> cemeteries() {
        return AttachmentType.<Map<String, BlockPos>>builder(() -> Map.of())
                .serialize(Codec.unboundedMap(Codec.STRING, BlockPos.CODEC)
                        .fieldOf("bindings"))
                .build();
    }

    public static void register(IEventBus bus) {
        ATTACHMENTS.register(bus);
    }

}
