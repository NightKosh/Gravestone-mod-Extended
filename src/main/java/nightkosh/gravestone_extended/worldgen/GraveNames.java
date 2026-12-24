package nightkosh.gravestone_extended.worldgen;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.resource.ListenerKey;
import nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity;
import nightkosh.gravestone_extended.core.ModInfo;

import java.io.IOException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static nightkosh.gravestone_extended.ModGravestoneExtended.LOGGER;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class GraveNames extends SimplePreparableReloadListener<Map<GraveNames.NameGroup, List<String>>> {
    public static final ListenerKey<GraveNames> LISTENER_KEY =
            ListenerKey.create(Identifier.fromNamespaceAndPath(ModInfo.ID, "grave_names"));
    private static final Codec<List<String>> NAMES_CODEC = Codec.STRING.listOf()
            .fieldOf("names")
            .codec();
    private volatile Map<NameGroup, List<String>> names = Map.of();

    public enum NameGroup {
        HUMAN("human", EntityTypes.PLAYER),
        DOG("dog", EntityTypes.WOLF),
        CAT("cat", EntityTypes.CAT),
        HORSE("horse", EntityTypes.HORSE);

        private final Identifier resource;
        private final EntityType<?> fallbackType;

        NameGroup(String fileName, EntityType<?> fallbackType) {
            this.resource = Identifier.fromNamespaceAndPath(ModInfo.ID, "grave_names/" + fileName + ".json");
            this.fallbackType = fallbackType;
        }

        public static NameGroup forGrave(EnumGraveTypeByEntity type) {
            return switch (type) {
                case DOGS_GRAVES -> DOG;
                case CATS_GRAVES -> CAT;
                case HORSE_GRAVES -> HORSE;
                case null, default -> HUMAN;
            };
        }
    }

    public static Component getRandomName(MinecraftServer server, EnumGraveTypeByEntity type, RandomSource random) {
        return server.getServerResources()
                .managers()
                .getListener(LISTENER_KEY)
                .getRandomName(type, random);
    }

    public Component getRandomName(EnumGraveTypeByEntity type, RandomSource random) {
        var group = NameGroup.forGrave(type);
        var available = names.getOrDefault(group, List.of());
        if (!available.isEmpty()) {
            return Component.literal(available.get(random.nextInt(available.size())));
        } else {
            return group.fallbackType.getDescription();
        }
    }

    @Override
    protected Map<NameGroup, List<String>> prepare(ResourceManager manager, ProfilerFiller profiler) {
        var loaded = new EnumMap<NameGroup, List<String>>(NameGroup.class);
        for (var group : NameGroup.values()) {
            var resources = manager.getResourceStack(group.resource);
            List<String> selected = List.of();
            // Resource stacks are ordered from lowest to highest pack priority.
            for (int i = resources.size() - 1; i >= 0; i--) {
                selected = readNames(group.resource, resources.get(i));
                if (!selected.isEmpty()) {
                    break;
                }
            }
            if (selected.isEmpty()) {
                LOGGER.warn("No usable names for {}; using the entity name", group.resource);
            }
            loaded.put(group, selected);
        }
        return Map.copyOf(loaded);
    }

    private static List<String> readNames(Identifier id, Resource resource) {
        try (var reader = resource.openAsReader()) {
            var result = NAMES_CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader));
            result.error()
                    .ifPresent(error -> LOGGER.warn("Invalid grave names {} in {}: {}", id, resource.sourcePackId(), error.message()));
            var decoded = result.result()
                    .orElse(List.of());
            var validNames = decoded.stream()
                    .map(String::strip)
                    .filter(name -> !name.isEmpty())
                    .toList();
            if (validNames.isEmpty()) {
                LOGGER.warn("Empty grave name list {} in {}; trying a lower priority pack", id, resource.sourcePackId());
            }
            return validNames;
        } catch (IOException | JsonParseException exception) {
            LOGGER.warn("Could not read grave names {} in {}; trying a lower priority pack",
                    id, resource.sourcePackId(), exception);
            return List.of();
        }
    }

    @Override
    protected void apply(Map<NameGroup, List<String>> loaded, ResourceManager manager, ProfilerFiller profiler) {
        names = loaded;
    }

}
