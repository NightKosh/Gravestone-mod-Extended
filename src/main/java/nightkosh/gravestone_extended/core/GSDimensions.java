package nightkosh.gravestone_extended.core;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import nightkosh.gravestone_extended.block_entity.GraveSpawnManager;
import nightkosh.gravestone_extended.dimension.catacombs.ChunkGeneratorCatacombs;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsUnderground.Construction;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class GSDimensions {
    // Bottom portal block and player feet. The bridge is one block below.
    public static final int CATACOMBS_EXIT_Y = 220;
    private static final String CATACOMBS_PATH = "catacombs";
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, GSEModInfo.ID);
    public static final Supplier<AttachmentType<BlockPos>> GRAVE_GROUP_CENTER =
            ATTACHMENTS.register("grave_group_center", () -> AttachmentType.builder(() -> BlockPos.ZERO)
                    .serialize(BlockPos.CODEC.fieldOf("center"))
                    .build());
    public static final Supplier<AttachmentType<GraveSpawnManager>> GRAVE_SPAWN_MANAGER =
            ATTACHMENTS.register("grave_spawn_manager", () -> AttachmentType.builder(GraveSpawnManager::new)
                    .build());
    public static final Supplier<AttachmentType<List<Construction>>> CATACOMBS_QUEUE =
            ATTACHMENTS.register("catacombs_queue", () -> AttachmentType.<List<Construction>>builder(() -> List.of())
                    .serialize(Construction.CODEC.listOf()
                            .fieldOf("jobs"))
                    .build());
    public static final Supplier<AttachmentType<List<BlockPos>>> RETURN_PORTALS =
            ATTACHMENTS.register("catacombs_return_portals", () -> AttachmentType.<List<BlockPos>>builder(() -> List.of())
                    .serialize(BlockPos.CODEC.listOf()
                            .fieldOf("portals"))
                    .build());
    private static final DeferredRegister<MapCodec<? extends ChunkGenerator>> GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, GSEModInfo.ID);

    public static final ResourceKey<Level> CATACOMBS = ResourceKey.create(
            Registries.DIMENSION, Identifier.fromNamespaceAndPath(GSEModInfo.ID, CATACOMBS_PATH));

    private GSDimensions() {
    }

    public static void register(IEventBus bus) {
        ATTACHMENTS.register(bus);
        GENERATORS.register(CATACOMBS_PATH, () -> ChunkGeneratorCatacombs.CODEC);
        GENERATORS.register(bus);
    }
}
