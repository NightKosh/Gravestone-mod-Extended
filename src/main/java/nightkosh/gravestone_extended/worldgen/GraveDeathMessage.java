package nightkosh.gravestone_extended.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DeathMessageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public final class GraveDeathMessage {

    private static final String VANILLA_NAMESPACE = "minecraft";
    private static final String GENERIC_DEATH = "death.attack.generic";
    private static final double MOB_DEATH_CHANCE = 0.7;

    // Intentionally shared until process restart. In the uncommon case of switching worlds with
    // different damage-type datapacks, messages still use the first world's snapshot.
    // Store message keys and static entity types, not holders or references to a world's registry.
    private static volatile CauseCache causeCache;

    record Inscription(Component message, boolean burned) {
    }

    private record Cause(String translationKey, List<EntityType<?>> attackers, boolean burned) {
    }

    private record CauseCache(List<Cause> mobCauses, List<Cause> otherCauses) {
    }

    private static final Set<ResourceKey<DamageType>> EXCLUDED_TYPES = Set.of(
            // These deaths require a player or equipment context we do not simulate.
            DamageTypes.PLAYER_ATTACK, DamageTypes.SPEAR, DamageTypes.MACE_SMASH, DamageTypes.THORNS,
            // Passive/neutral animals or an unspecified projectile source are outside our enemy scenarios.
            DamageTypes.SPIT, DamageTypes.THROWN, DamageTypes.MOB_ATTACK_NO_AGGRO,
            // Aquatic physiology and technical/command deaths do not fit these graves.
            DamageTypes.DRY_OUT, DamageTypes.GENERIC_KILL, DamageTypes.OUTSIDE_BORDER);

    // The registry does not describe which mob can cause which damage. Keep only that missing context here.
    private static final Map<ResourceKey<DamageType>, List<EntityType<?>>> ATTACKERS = Map.ofEntries(
            Map.entry(DamageTypes.MOB_ATTACK, List.of(
                    EntityTypes.ZOMBIE, EntityTypes.HUSK, EntityTypes.DROWNED, EntityTypes.ZOMBIE_VILLAGER, EntityTypes.GIANT,
                    EntityTypes.SPIDER, EntityTypes.CAVE_SPIDER,
                    EntityTypes.ENDERMAN, EntityTypes.VINDICATOR, EntityTypes.PILLAGER,
                    EntityTypes.SLIME, EntityTypes.MAGMA_CUBE,
                    EntityTypes.PIGLIN, EntityTypes.PIGLIN_BRUTE, EntityTypes.ZOMBIFIED_PIGLIN,
                    EntityTypes.FOX, EntityTypes.WOLF, EntityTypes.PANDA, EntityTypes.POLAR_BEAR,
                    EntityTypes.WITHER_SKELETON)),
            Map.entry(DamageTypes.ARROW, List.of(EntityTypes.SKELETON, EntityTypes.STRAY, EntityTypes.BOGGED, EntityTypes.PILLAGER)),
            Map.entry(DamageTypes.TRIDENT, List.of(EntityTypes.DROWNED)),
            Map.entry(DamageTypes.STING, List.of(EntityTypes.BEE)),
            Map.entry(DamageTypes.MOB_PROJECTILE, List.of(EntityTypes.SHULKER)),
            Map.entry(DamageTypes.WIND_CHARGE, List.of(EntityTypes.BREEZE)),
            Map.entry(DamageTypes.FIREBALL, List.of(EntityTypes.GHAST)),
            Map.entry(DamageTypes.DRAGON_BREATH, List.of(EntityTypes.ENDER_DRAGON)),
            Map.entry(DamageTypes.WITHER_SKULL, List.of(EntityTypes.WITHER)),
            Map.entry(DamageTypes.INDIRECT_MAGIC, List.of(EntityTypes.WITCH)),
            Map.entry(DamageTypes.PLAYER_EXPLOSION, List.of(EntityTypes.CREEPER))
    );

    private GraveDeathMessage() {
    }

    public static Component create(HolderLookup.Provider registries, RandomSource random, Component victimName) {
        return inscription(registries, random, victimName)
                .message();
    }

    static Inscription inscription(HolderLookup.Provider registries, RandomSource random, Component victimName) {
        boolean burned = false;
        var candidates = getCauseCache(registries);
        Component message;
        if (candidates.mobCauses()
                .isEmpty() && candidates.otherCauses()
                .isEmpty()) {
            // Remain readable even if a datapack has replaced all usable vanilla definitions.
            message = Component.translatable(GENERIC_DEATH, victimName);
        } else {
            var selected = selectCause(candidates, random);
            burned = selected.burned();
            String translationKey = selected.translationKey();
            var attackers = selected.attackers();
            if (attackers.isEmpty()) {
                message = Component.translatable(translationKey, victimName);
            } else {
                message = Component.translatable(translationKey, victimName,
                        attackers.get(random.nextInt(attackers.size())).getDescription());
            }
        }
        // Base DamageSource message variants only: no CombatTracker history or named-weapon .item variants.
        // Store untranslated components; every client renders them in its own language.
        return new Inscription(message, burned);
    }

    private static CauseCache getCauseCache(HolderLookup.Provider registries) {
        var cached = causeCache;
        if (cached == null) {
            synchronized (GraveDeathMessage.class) {
                cached = causeCache;
                if (cached == null) {
                    // Sorting and partitioning happen once; initialization consumes no random numbers.
                    var groups = registries.lookupOrThrow(Registries.DAMAGE_TYPE)
                            .listElements()
                            .filter(GraveDeathMessage::isSupported)
                            .sorted(Comparator.comparing(GraveDeathMessage::identifier))
                            .map(holder -> new Cause("death.attack." + holder.value()
                                    .msgId(),
                                    ATTACKERS.getOrDefault(holder.key(), List.of()),
                                    holder.is(DamageTypes.IN_FIRE) || holder.is(DamageTypes.ON_FIRE) ||
                                            holder.is(DamageTypes.LAVA)))
                            .collect(Collectors.partitioningBy(cause -> !cause.attackers()
                                    .isEmpty()));
                    cached = new CauseCache(List.copyOf(groups.get(true)), List.copyOf(groups.get(false)));
                    causeCache = cached;
                }
            }
        }
        return cached;
    }

    private static Cause selectCause(CauseCache candidates, RandomSource random) {
        var mobCauses = candidates.mobCauses();
        var otherCauses = candidates.otherCauses();
        List<Cause> selectedGroup;
        if (mobCauses.isEmpty()) {
            selectedGroup = otherCauses;
        } else if (otherCauses.isEmpty()) {
            selectedGroup = mobCauses;
        } else {
            // Choose the group first so its probability does not depend on the number of damage types.
            selectedGroup = random.nextDouble() < MOB_DEATH_CHANCE ?
                    mobCauses :
                    otherCauses;
        }
        return selectedGroup.get(random.nextInt(selectedGroup.size()));
    }

    private static boolean isSupported(Holder.Reference<DamageType> holder) {
        var id = holder.key()
                .identifier();
        var type = holder.value();
        var messageType = type.deathMessageType();
        // FALL_VARIANTS has a usable basic death.attack.fall message; special fall histories are not generated.
        boolean basicMessage = messageType == DeathMessageType.DEFAULT || messageType == DeathMessageType.FALL_VARIANTS;
        return VANILLA_NAMESPACE.equals(id.getNamespace()) &&
                !EXCLUDED_TYPES.contains(holder.key()) &&
                basicMessage &&
                !type.msgId().endsWith(".item");
    }

    private static String identifier(Holder.Reference<DamageType> holder) {
        return holder.key()
                .identifier()
                .toString();
    }

}
