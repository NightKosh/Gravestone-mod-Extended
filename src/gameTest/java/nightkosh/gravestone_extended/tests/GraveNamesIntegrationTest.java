package nightkosh.gravestone_extended.tests;

import com.google.gson.JsonParser;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity;
import nightkosh.gravestone_extended.worldgen.GraveNames;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.stream.Stream;

public final class GraveNamesIntegrationTest {
    private static final Identifier DOG_NAMES = Identifier.fromNamespaceAndPath(
            "gravestone_extended", "grave_names/dog.json");

    public static void check(GameTestHelper helper) throws CompletionException {
        var server = helper.getLevel()
                .getServer();
        var resources = server.getServerResources()
                .resourceManager();
        var active = server.getServerResources()
                .managers()
                .getListener(GraveNames.LISTENER_KEY);
        var groups = Map.of(
                EnumGraveTypeByEntity.PLAYER_GRAVES, "human",
                EnumGraveTypeByEntity.VILLAGERS_GRAVES, "human",
                EnumGraveTypeByEntity.DOGS_GRAVES, "dog",
                EnumGraveTypeByEntity.CATS_GRAVES, "cat",
                EnumGraveTypeByEntity.HORSE_GRAVES, "horse");
        for (var entry : groups.entrySet()) {
            var id = Identifier.fromNamespaceAndPath("gravestone_extended", "grave_names/" + entry.getValue() + ".json");
            try (var reader = resources.getResourceOrThrow(id)
                    .openAsReader()) {
                var jsonNames = JsonParser.parseReader(reader)
                        .getAsJsonObject()
                        .getAsJsonArray("names");
                var expected = new ArrayList<String>();
                jsonNames.forEach(name -> expected.add(name.getAsString()));
                assertSequence(helper, active, entry.getKey(), expected);
            } catch (IOException exception) {
                helper.fail("Could not read bundled names: " + exception.getMessage());
            }
        }

        // Isolated listeners exercise the real reload implementation without altering the running server's state.
        var listener = new GraveNames();
        reload(listener, new OverrideResources(resources, "{\"names\":[\"Пёс Δ\",\"Пёс Δ\",\"Buddy\"]}"));
        assertSequence(helper, listener, EnumGraveTypeByEntity.DOGS_GRAVES, List.of("Пёс Δ", "Пёс Δ", "Buddy"));
        reload(listener, new OverrideResources(resources, "{\"names\":[\"Second pack\"]}"));
        assertSequence(helper, listener, EnumGraveTypeByEntity.DOGS_GRAVES, List.of("Second pack"));
        for (var invalid : List.of("{\"names\":[]}", "{\"names\":[\"  \"]}", "{broken",
                "{\"names\":[false]}", "{\"names\":[\"Incomplete list\",false]}")) {
            reload(listener, new OverrideResources(resources, invalid));
            assertSameSequence(helper, listener, active);
        }
        reload(listener, resources);
        assertSameSequence(helper, listener, active);
        reload(listener, ResourceManager.Empty.INSTANCE);
        helper.assertTrue(listener.getRandomName(EnumGraveTypeByEntity.DOGS_GRAVES, RandomSource.create(1))
                .equals(EntityTypes.WOLF.getDescription()), "Missing resources must use the entity name");
        helper.succeed();
    }

    private static void assertSequence(GameTestHelper helper, GraveNames listener, EnumGraveTypeByEntity type,
                                       List<String> expected) {
        var actualRandom = RandomSource.create(123);
        var expectedRandom = RandomSource.create(123);
        for (int i = 0; i < 100; i++) {
            var actual = listener.getRandomName(type, actualRandom)
                    .getString();
            helper.assertTrue(actual.equals(expected.get(expectedRandom.nextInt(expected.size()))),
                    "Wrong name group, order or duplicate weighting for " + type);
        }
    }

    private static void assertSameSequence(GameTestHelper helper, GraveNames listener, GraveNames original) {
        var first = RandomSource.create(321);
        var second = RandomSource.create(321);
        for (int i = 0; i < 100; i++) {
            helper.assertTrue(listener.getRandomName(EnumGraveTypeByEntity.DOGS_GRAVES, first)
                    .equals(original.getRandomName(EnumGraveTypeByEntity.DOGS_GRAVES, second)),
                    "Reload must fall back to the bundled list, not retain the old override");
        }
    }

    private static void reload(GraveNames listener, ResourceManager resources) throws CompletionException {
        var barrier = new PreparableReloadListener.PreparationBarrier() {
            @Override
            public <T> CompletableFuture<T> wait(T prepared) {
                return CompletableFuture.completedFuture(prepared);
            }
        };
        listener.reload(new PreparableReloadListener.SharedState(resources), Runnable::run, barrier, Runnable::run)
                .join();
    }

    private record OverrideResources(ResourceManager base, String json) implements ResourceManager {
        @Override
        public List<Resource> getResourceStack(Identifier id) {
            var stack = new ArrayList<>(base.getResourceStack(id));
            if (id.equals(DOG_NAMES) && !stack.isEmpty()) {
                var source = stack.getLast().source();
                stack.add(new Resource(source, () -> new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8))));
            }
            return stack;
        }

        @Override
        public Optional<Resource> getResource(Identifier id) {
            var stack = getResourceStack(id);
            if (stack.isEmpty()) {
                return Optional.empty();
            } else {
                return Optional.of(stack.getLast());
            }
        }

        @Override
        public Set<String> getNamespaces() {
            return base.getNamespaces();
        }

        @Override
        public Map<Identifier, Resource> listResources(String directory, Selector selector) {
            return base.listResources(directory, selector);
        }

        @Override
        public Map<Identifier, List<Resource>> listResourceStacks(String directory, Selector selector) {
            return base.listResourceStacks(directory, selector);
        }

        @Override
        public Stream<PackResources> listPacks() {
            return base.listPacks();
        }
    }
}
