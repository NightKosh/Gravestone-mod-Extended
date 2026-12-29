package nightkosh.gravestone_extended.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nightkosh.gravestone_extended.block.*;
import nightkosh.gravestone_extended.block.execution.BlockExecution;
import nightkosh.gravestone_extended.block.execution.EnumExecution;
import nightkosh.gravestone_extended.block.execution.ExecutionPartBlock;
import nightkosh.gravestone_extended.block.haunted_chest.*;
import nightkosh.gravestone_extended.block.bone_block.*;
import nightkosh.gravestone_extended.block.fluid.BlightwaterBlock;
import nightkosh.gravestone_extended.block.memorial.Memorial;
import nightkosh.gravestone_extended.block.memorial.MemorialPartBlock;
import nightkosh.gravestone_extended.block.pile_of_bones.*;
import nightkosh.gravestone_extended.block.spawner.*;

import nightkosh.gravestone.api.grave.EnumGraveMaterial;
import nightkosh.gravestone_extended.block.memorial.EnumMemorialType;
import nightkosh.gravestone_extended.block_item.MemorialBlockItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import static net.minecraft.resources.Identifier.fromNamespaceAndPath;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class GSEBlocks {

    public static final DeferredRegister<Block> BLOCKS_REGISTER =
            DeferredRegister.create(Registries.BLOCK, GSEModInfo.ID);

    // skull candles
    public static final ResourceKey SKULL_CANDLE_SKELETON_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "skull_candle_skeleton"));
    public static final DeferredHolder<Block, Block> SKULL_CANDLE_SKELETON =
            registerBlock("skull_candle_skeleton", SKULL_CANDLE_SKELETON_RK, () -> new SkullCandle(SKULL_CANDLE_SKELETON_RK));

    public static final ResourceKey SKULL_CANDLE_ZOMBIE_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "skull_candle_zombie"));
    public static final DeferredHolder<Block, Block> SKULL_CANDLE_ZOMBIE =
            registerBlock("skull_candle_zombie", SKULL_CANDLE_ZOMBIE_RK, () -> new SkullCandle(SKULL_CANDLE_ZOMBIE_RK));

    public static final ResourceKey SKULL_CANDLE_WITHER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "skull_candle_wither"));
    public static final DeferredHolder<Block, Block> SKULL_CANDLE_WITHER =
            registerBlock("skull_candle_wither", SKULL_CANDLE_WITHER_RK, () -> new SkullCandle(SKULL_CANDLE_WITHER_RK));

    public static final ResourceKey SKULL_CANDLE_DROWNED_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "skull_candle_drowned"));
    public static final DeferredHolder<Block, Block> SKULL_CANDLE_DROWNED =
            registerBlock("skull_candle_drowned", SKULL_CANDLE_DROWNED_RK, () -> new SkullCandle(SKULL_CANDLE_DROWNED_RK));

    public static final ResourceKey SKULL_CANDLE_HUSK_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "skull_candle_husk"));
    public static final DeferredHolder<Block, Block> SKULL_CANDLE_HUSK =
            registerBlock("skull_candle_husk", SKULL_CANDLE_HUSK_RK, () -> new SkullCandle(SKULL_CANDLE_HUSK_RK));

    public static final ResourceKey SKULL_CANDLE_FROSTBITE_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "skull_candle_frostbite"));
    public static final DeferredHolder<Block, Block> SKULL_CANDLE_FROSTBITE =
            registerBlock("skull_candle_frostbite", SKULL_CANDLE_FROSTBITE_RK, () -> new SkullCandle(SKULL_CANDLE_FROSTBITE_RK));

    public static final ResourceKey SKULL_CANDLE_PARCHED_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "skull_candle_parched"));
    public static final DeferredHolder<Block, Block> SKULL_CANDLE_PARCHED =
            registerBlock("skull_candle_parched", SKULL_CANDLE_PARCHED_RK, () -> new SkullCandle(SKULL_CANDLE_PARCHED_RK));

    public static final ResourceKey SKULL_CANDLE_BOGGED_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "skull_candle_bogged"));
    public static final DeferredHolder<Block, Block> SKULL_CANDLE_BOGGED =
            registerBlock("skull_candle_bogged", SKULL_CANDLE_BOGGED_RK, () -> new SkullCandle(SKULL_CANDLE_BOGGED_RK));

    public static final ResourceKey SKULL_CANDLE_PIGLIN_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "skull_candle_piglin"));
    public static final DeferredHolder<Block, Block> SKULL_CANDLE_PIGLIN =
            registerBlock("skull_candle_piglin", SKULL_CANDLE_PIGLIN_RK, () -> new SkullCandle(SKULL_CANDLE_PIGLIN_RK));

    public static final ResourceKey SKULL_CANDLE_STRAY_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "skull_candle_stray"));
    public static final DeferredHolder<Block, Block> SKULL_CANDLE_STRAY =
            registerBlock("skull_candle_stray", SKULL_CANDLE_STRAY_RK, () -> new SkullCandle(SKULL_CANDLE_STRAY_RK));

    // haunted chests
    public static final ResourceKey CHEST_WITH_BATS_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "chest_with_bats"));
    public static final DeferredHolder<Block, ABlockHauntedChest> CHEST_WITH_BATS =
            registerBlock("chest_with_bats", CHEST_WITH_BATS_RK, HauntedChestBats::new);

    public static final ResourceKey CHEST_WITH_SKELETON_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "chest_with_skeleton"));
    public static final DeferredHolder<Block, ABlockHauntedChest> CHEST_WITH_SKELETON =
            registerBlock("chest_with_skeleton", CHEST_WITH_SKELETON_RK, HauntedChestSkeleton::new);

    public static final ResourceKey CHEST_WITH_GHOST_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "chest_with_ghost"));
    public static final DeferredHolder<Block, ABlockHauntedChest> CHEST_WITH_GHOST =
            registerBlock("chest_with_ghost", CHEST_WITH_GHOST_RK, HauntedChestGhost::new);

    // spawners
    public static final ResourceKey SPAWNER_SKELETON_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "spawner_skeleton"));
    public static final DeferredHolder<Block, Block> SPAWNER_SKELETON =
            registerBlock("spawner_skeleton", SPAWNER_SKELETON_RK, SpawnerSkeleton::new);

    public static final ResourceKey SPAWNER_STRAY_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "spawner_stray"));
    public static final DeferredHolder<Block, Block> SPAWNER_STRAY =
            registerBlock("spawner_stray", SPAWNER_STRAY_RK, SpawnerStray::new);

    public static final ResourceKey SPAWNER_BOGGED_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "spawner_bogged"));
    public static final DeferredHolder<Block, Block> SPAWNER_BOGGED =
            registerBlock("spawner_bogged", SPAWNER_BOGGED_RK, SpawnerBogged::new);

    public static final ResourceKey SPAWNER_PARCHED_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "spawner_parched"));
    public static final DeferredHolder<Block, Block> SPAWNER_PARCHED =
            registerBlock("spawner_parched", SPAWNER_PARCHED_RK, SpawnerParched::new);

    public static final ResourceKey SPAWNER_WITHER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "spawner_wither"));
    public static final DeferredHolder<Block, Block> SPAWNER_WITHER =
            registerBlock("spawner_wither", SPAWNER_WITHER_RK, SpawnerWither::new);

    public static final ResourceKey SPAWNER_ZOMBIE_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "spawner_zombie"));
    public static final DeferredHolder<Block, Block> SPAWNER_ZOMBIE =
            registerBlock("spawner_zombie", SPAWNER_ZOMBIE_RK, SpawnerZombie::new);

    public static final ResourceKey SPAWNER_HUSK_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "spawner_husk"));
    public static final DeferredHolder<Block, Block> SPAWNER_HUSK =
            registerBlock("spawner_husk", SPAWNER_HUSK_RK, SpawnerHusk::new);

    public static final ResourceKey SPAWNER_FROSTBITE_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "spawner_frostbite"));
    public static final DeferredHolder<Block, Block> SPAWNER_FROSTBITE =
            registerBlock("spawner_frostbite", SPAWNER_FROSTBITE_RK, SpawnerFrostbite::new);

    public static final ResourceKey SPAWNER_DROWNED_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "spawner_drowned"));
    public static final DeferredHolder<Block, Block> SPAWNER_DROWNED =
            registerBlock("spawner_drowned", SPAWNER_DROWNED_RK, SpawnerDrowned::new);

    public static final ResourceKey SPAWNER_PIGLIN_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "spawner_piglin"));
    public static final DeferredHolder<Block, Block> SPAWNER_PIGLIN =
            registerBlock("spawner_piglin", SPAWNER_PIGLIN_RK, SpawnerPiglin::new);

    public static final ResourceKey SPAWNER_SPIDER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "spawner_spider"));
    public static final DeferredHolder<Block, Block> SPAWNER_SPIDER =
            registerBlock("spawner_spider", SPAWNER_SPIDER_RK, SpawnerSpider::new);

    // pile of bones
    public static final ResourceKey PILE_OF_BONES_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "pile_of_bones"));
    public static final DeferredHolder<Block, Block> PILE_OF_BONES =
            registerBlock("pile_of_bones", PILE_OF_BONES_RK, PileOfBones::new);

    public static final ResourceKey PILE_OF_BONES_SKULL_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "pile_of_bones_skull"));
    public static final DeferredHolder<Block, Block> PILE_OF_BONES_SKULL =
            registerBlock("pile_of_bones_skull", PILE_OF_BONES_SKULL_RK, PileOfBonesSkull::new);

    public static final ResourceKey PILE_OF_BONES_SKULL_SKELETON_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "pile_of_bones_skull_skeleton_crawler"));
    public static final DeferredHolder<Block, Block> PILE_OF_BONES_SKULL_SKELETON =
            registerBlock("pile_of_bones_skull_skeleton_crawler", PILE_OF_BONES_SKULL_SKELETON_RK, PileOfBonesSkeleton::new);

    public static final ResourceKey PILE_OF_BONES_SKULL_STRAY_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "pile_of_bones_skull_stray_crawler"));
    public static final DeferredHolder<Block, Block> PILE_OF_BONES_SKULL_STRAY =
            registerBlock("pile_of_bones_skull_stray_crawler", PILE_OF_BONES_SKULL_STRAY_RK, PileOfBonesStray::new);

    public static final ResourceKey PILE_OF_BONES_SKULL_BOGGED_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "pile_of_bones_skull_bogged_crawler"));
    public static final DeferredHolder<Block, Block> PILE_OF_BONES_SKULL_BOGGED =
            registerBlock("pile_of_bones_skull_bogged_crawler", PILE_OF_BONES_SKULL_BOGGED_RK, PileOfBonesBogged::new);

    public static final ResourceKey PILE_OF_BONES_SKULL_PARCHED_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "pile_of_bones_skull_parched_crawler"));
    public static final DeferredHolder<Block, Block> PILE_OF_BONES_SKULL_PARCHED =
            registerBlock("pile_of_bones_skull_parched_crawler", PILE_OF_BONES_SKULL_PARCHED_RK, PileOfBonesParched::new);

    public static final ResourceKey PILE_OF_BONES_SKULL_WITHER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "pile_of_bones_skull_wither_crawler"));
    public static final DeferredHolder<Block, Block> PILE_OF_BONES_SKULL_WITHER =
            registerBlock("pile_of_bones_skull_wither_crawler", PILE_OF_BONES_SKULL_WITHER_RK, PileOfBonesWither::new);

    public static final ResourceKey PILE_OF_BONES_SKULL_ZOMBIE_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "pile_of_bones_skull_zombie_crawler"));
    public static final DeferredHolder<Block, Block> PILE_OF_BONES_SKULL_ZOMBIE =
            registerBlock("pile_of_bones_skull_zombie_crawler", PILE_OF_BONES_SKULL_ZOMBIE_RK, PileOfBonesZombie::new);

    public static final ResourceKey PILE_OF_BONES_SKULL_HUSK_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "pile_of_bones_skull_husk_crawler"));
    public static final DeferredHolder<Block, Block> PILE_OF_BONES_SKULL_HUSK =
            registerBlock("pile_of_bones_skull_husk_crawler", PILE_OF_BONES_SKULL_HUSK_RK, PileOfBonesHusk::new);

    public static final ResourceKey PILE_OF_BONES_SKULL_FROSTBITE_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "pile_of_bones_skull_frostbite_crawler"));
    public static final DeferredHolder<Block, Block> PILE_OF_BONES_SKULL_FROSTBITE =
            registerBlock("pile_of_bones_skull_frostbite_crawler", PILE_OF_BONES_SKULL_FROSTBITE_RK, PileOfBonesFrostbite::new);

    public static final ResourceKey PILE_OF_BONES_SKULL_DROWNED_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "pile_of_bones_skull_drowned_crawler"));
    public static final DeferredHolder<Block, Block> PILE_OF_BONES_SKULL_DROWNED =
            registerBlock("pile_of_bones_skull_drowned_crawler", PILE_OF_BONES_SKULL_DROWNED_RK, PileOfBonesDrowned::new);

    public static final ResourceKey PILE_OF_BONES_SKULL_PIGLIN_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "pile_of_bones_skull_piglin_crawler"));
    public static final DeferredHolder<Block, Block> PILE_OF_BONES_SKULL_PIGLIN =
            registerBlock("pile_of_bones_skull_piglin_crawler", PILE_OF_BONES_SKULL_PIGLIN_RK, PileOfBonesPiglin::new);

    // bone blocks
    public static final ResourceKey BONE_BLOCK_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK =
            registerBlock("bone_block", BONE_BLOCK_RK, BoneBlock::new);

    public static final ResourceKey BONE_BLOCK_SKULL_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_skull"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_SKULL =
            registerBlock("bone_block_skull", BONE_BLOCK_SKULL_RK, BoneBlockSkull::new);

    public static final ResourceKey BONE_SLAB_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_slab"));
    public static final DeferredHolder<Block, Block> BONE_SLAB =
            registerBlock("bone_slab", BONE_SLAB_RK, BoneSlab::new);

    public static final ResourceKey BONE_STAIRS_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_stairs"));
    public static final DeferredHolder<Block, Block> BONE_STAIRS =
            registerBlock("bone_stairs", BONE_STAIRS_RK, BoneStairs::new);

    public static final ResourceKey BONE_BLOCK_SKELETON_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_skeleton_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_SKELETON_CRAWLER =
            registerBlock("bone_block_skeleton_crawler", BONE_BLOCK_SKELETON_CRAWLER_RK, BoneBlockSkeletonCrawler::new);

    public static final ResourceKey BONE_BLOCK_SKULL_SKELETON_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_skull_skeleton_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_SKULL_SKELETON_CRAWLER =
            registerBlock("bone_block_skull_skeleton_crawler", BONE_BLOCK_SKULL_SKELETON_CRAWLER_RK, BoneBlockSkullSkeletonCrawler::new);

    public static final ResourceKey BONE_BLOCK_STRAY_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_stray_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_STRAY_CRAWLER =
            registerBlock("bone_block_stray_crawler", BONE_BLOCK_STRAY_CRAWLER_RK, BoneBlockStrayCrawler::new);

    public static final ResourceKey BONE_BLOCK_SKULL_STRAY_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_skull_stray_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_SKULL_STRAY_CRAWLER =
            registerBlock("bone_block_skull_stray_crawler", BONE_BLOCK_SKULL_STRAY_CRAWLER_RK, BoneBlockSkullStrayCrawler::new);

    public static final ResourceKey BONE_BLOCK_BOGGED_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_bogged_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_BOGGED_CRAWLER =
            registerBlock("bone_block_bogged_crawler", BONE_BLOCK_BOGGED_CRAWLER_RK, BoneBlockBoggedCrawler::new);

    public static final ResourceKey BONE_BLOCK_SKULL_BOGGED_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_skull_bogged_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_SKULL_BOGGED_CRAWLER =
            registerBlock("bone_block_skull_bogged_crawler", BONE_BLOCK_SKULL_BOGGED_CRAWLER_RK, BoneBlockSkullBoggedCrawler::new);

    public static final ResourceKey BONE_BLOCK_PARCHED_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_parched_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_PARCHED_CRAWLER =
            registerBlock("bone_block_parched_crawler", BONE_BLOCK_PARCHED_CRAWLER_RK, BoneBlockParchedCrawler::new);

    public static final ResourceKey BONE_BLOCK_SKULL_PARCHED_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_skull_parched_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_SKULL_PARCHED_CRAWLER =
            registerBlock("bone_block_skull_parched_crawler", BONE_BLOCK_SKULL_PARCHED_CRAWLER_RK, BoneBlockSkullParchedCrawler::new);

    public static final ResourceKey BONE_BLOCK_WITHER_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_wither_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_WITHER_CRAWLER =
            registerBlock("bone_block_wither_crawler", BONE_BLOCK_WITHER_CRAWLER_RK, BoneBlockWitherCrawler::new);

    public static final ResourceKey BONE_BLOCK_SKULL_WITHER_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_skull_wither_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_SKULL_WITHER_CRAWLER =
            registerBlock("bone_block_skull_wither_crawler", BONE_BLOCK_SKULL_WITHER_CRAWLER_RK, BoneBlockSkullWitherCrawler::new);

    public static final ResourceKey BONE_BLOCK_ZOMBIE_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_zombie_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_ZOMBIE_CRAWLER =
            registerBlock("bone_block_zombie_crawler", BONE_BLOCK_ZOMBIE_CRAWLER_RK, BoneBlockZombieCrawler::new);

    public static final ResourceKey BONE_BLOCK_SKULL_ZOMBIE_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_skull_zombie_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_SKULL_ZOMBIE_CRAWLER =
            registerBlock("bone_block_skull_zombie_crawler", BONE_BLOCK_SKULL_ZOMBIE_CRAWLER_RK, BoneBlockSkullZombieCrawler::new);

    public static final ResourceKey BONE_BLOCK_HUSK_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_husk_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_HUSK_CRAWLER =
            registerBlock("bone_block_husk_crawler", BONE_BLOCK_HUSK_CRAWLER_RK, BoneBlockHuskCrawler::new);

    public static final ResourceKey BONE_BLOCK_SKULL_HUSK_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_skull_husk_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_SKULL_HUSK_CRAWLER =
            registerBlock("bone_block_skull_husk_crawler", BONE_BLOCK_SKULL_HUSK_CRAWLER_RK, BoneBlockSkullHuskCrawler::new);

    public static final ResourceKey BONE_BLOCK_FROSTBITE_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_frostbite_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_FROSTBITE_CRAWLER =
            registerBlock("bone_block_frostbite_crawler", BONE_BLOCK_FROSTBITE_CRAWLER_RK, BoneBlockFrostbiteCrawler::new);

    public static final ResourceKey BONE_BLOCK_SKULL_FROSTBITE_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_skull_frostbite_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_SKULL_FROSTBITE_CRAWLER =
            registerBlock("bone_block_skull_frostbite_crawler", BONE_BLOCK_SKULL_FROSTBITE_CRAWLER_RK, BoneBlockSkullFrostbiteCrawler::new);

    public static final ResourceKey BONE_BLOCK_DROWNED_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_drowned_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_DROWNED_CRAWLER =
            registerBlock("bone_block_drowned_crawler", BONE_BLOCK_DROWNED_CRAWLER_RK, BoneBlockDrownedCrawler::new);

    public static final ResourceKey BONE_BLOCK_SKULL_DROWNED_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_skull_drowned_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_SKULL_DROWNED_CRAWLER =
            registerBlock("bone_block_skull_drowned_crawler", BONE_BLOCK_SKULL_DROWNED_CRAWLER_RK, BoneBlockSkullDrownedCrawler::new);

    public static final ResourceKey BONE_BLOCK_PIGLIN_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_piglin_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_PIGLIN_CRAWLER =
            registerBlock("bone_block_piglin_crawler", BONE_BLOCK_PIGLIN_CRAWLER_RK, BoneBlockPiglinCrawler::new);

    public static final ResourceKey BONE_BLOCK_SKULL_PIGLIN_CRAWLER_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "bone_block_skull_piglin_crawler"));
    public static final DeferredHolder<Block, Block> BONE_BLOCK_SKULL_PIGLIN_CRAWLER =
            registerBlock("bone_block_skull_piglin_crawler", BONE_BLOCK_SKULL_PIGLIN_CRAWLER_RK, BoneBlockSkullPiglinCrawler::new);

    // withered blocks
    public static final ResourceKey WITHERED_GLASS_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "withered_glass"));
    public static final DeferredHolder<Block, Block> WITHERED_GLASS =
            registerBlock("withered_glass", WITHERED_GLASS_RK, WitheredGlass::new);

    public static final ResourceKey WITHERED_BRICKS_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "withered_bricks"));
    public static final DeferredHolder<Block, Block> WITHERED_BRICKS =
            registerBlock("withered_bricks", WITHERED_BRICKS_RK, WitheredBricks::new);

    // altar
    public static final ResourceKey ALTAR_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "altar"));
    public static final DeferredHolder<Block, Block> ALTAR =
            registerBlock("altar", ALTAR_RK, Altar::new);

    // fluids
    public static final Supplier<LiquidBlock> BLIGHTWATER = registerBlock("blightwater", BlightwaterBlock::new);

    public static final ResourceKey BLIGHTWATER_CAULDRON_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "blightwater_cauldron"));
    public static final DeferredHolder<Block, Block> BLIGHTWATER_CAULDRON = registerBlock(
            "blightwater_cauldron",
            () -> new LayeredCauldronBlock(
                    Biome.Precipitation.NONE,
                    GSECauldronInteractions.BLIGHTWATER,
                    BlockBehaviour.Properties.of()
                            .strength(1)
                            .noOcclusion()
                            .mapColor(MapColor.STONE)
                            .setId(BLIGHTWATER_CAULDRON_RK)));

    public static final DeferredHolder<Block, ExecutionPartBlock> EXECUTION_PART =
            registerBlock("execution_part", () -> new ExecutionPartBlock(ResourceKey.create(
                    Registries.BLOCK, fromNamespaceAndPath(GSEModInfo.ID, "execution_part"))));
    public static final DeferredHolder<Block, BlockExecution> GALLOWS = registerExecution(EnumExecution.GALLOWS);
    public static final DeferredHolder<Block, BlockExecution> GIBBET = registerExecution(EnumExecution.GIBBET);
    public static final DeferredHolder<Block, BlockExecution> STOCKS = registerExecution(EnumExecution.STOCKS);
    public static final DeferredHolder<Block, BlockExecution> BURNING_STAKE = registerExecution(EnumExecution.BURNING_STAKE);

    private static DeferredHolder<Block, BlockExecution> registerExecution(EnumExecution type) {
        var path = type.getSerializedName();
        var id = ResourceKey.create(Registries.BLOCK, fromNamespaceAndPath(GSEModInfo.ID, path));
        return registerBlock(path, id, () -> new BlockExecution(id, type));
    }

    // traps
    public static final ResourceKey<Block> NIGHT_STONE_RK = ResourceKey.create(
            Registries.BLOCK, fromNamespaceAndPath(GSEModInfo.ID, "night_stone"));
    public static final DeferredHolder<Block, NightStoneBlock> NIGHT_STONE =
            registerBlock("night_stone", NIGHT_STONE_RK, NightStoneBlock::new);
    public static final ResourceKey<Block> THUNDER_STONE_RK = ResourceKey.create(
            Registries.BLOCK, fromNamespaceAndPath(GSEModInfo.ID, "thunder_stone"));
    public static final DeferredHolder<Block, ThunderStoneBlock> THUNDER_STONE =
            registerBlock("thunder_stone", THUNDER_STONE_RK, ThunderStoneBlock::new);

    // portal
    public static final ResourceKey PORTAL_CATACOMBS_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "portal_catacombs"));
    public static final DeferredHolder<Block, Block> PORTAL_CATACOMBS =
            registerBlock("portal_catacombs", PORTAL_CATACOMBS_RK, PortalCatacombsBlock::new);

    // other
    public static final ResourceKey FROZEN_LAVA_RK = ResourceKey.create(
            Registries.BLOCK,
            fromNamespaceAndPath(GSEModInfo.ID, "frozen_lava"));
    public static final DeferredHolder<Block, Block> FROZEN_LAVA =
            registerBlock("frozen_lava", FROZEN_LAVA_RK, FrozenLava::new);

    private static <T extends Block> DeferredHolder<Block, T> registerBlock(
            String name, Supplier<T> block) {
        return BLOCKS_REGISTER.register(name, block);
    }

    private static <T extends Block> DeferredHolder<Block, T> registerBlock(
            String name, ResourceKey resourceKey, Supplier<T> factory) {
        var block = BLOCKS_REGISTER.register(name, factory);
        GSEItems.ITEMS_REGISTER.register(name, () -> new BlockItem(block.get(),
                new Item.Properties()
                        .stacksTo(64)
                        .setId(GSEItems.blockIdToItemId(resourceKey))));
        return block;
    }

    public static final DeferredHolder<Block, MemorialPartBlock> MEMORIAL_PART =
            registerBlock("memorial_part", () -> new MemorialPartBlock(ResourceKey.create(
                    Registries.BLOCK, fromNamespaceAndPath(GSEModInfo.ID, "memorial_part"))));
    public static final List<DeferredHolder<Block, Memorial>> MEMORIALS = registerMemorials();

    public static Optional<Memorial> findMemorial(EnumMemorialType type, EnumGraveMaterial material) {
        return MEMORIALS.stream()
                .map(holder -> holder.get())
                .filter(candidate -> candidate.type == type && candidate.material == material)
                .findFirst();
    }

    private static List<DeferredHolder<Block, Memorial>> registerMemorials() {
        var memorials = new ArrayList<DeferredHolder<Block, Memorial>>();
        for (var type : EnumMemorialType.values()) {
            for (var material : EnumGraveMaterial.values()) {
                var name = type.path + "_" + material.getSerializedName();
                var id = ResourceKey.create(Registries.BLOCK, fromNamespaceAndPath(GSEModInfo.ID, name));
                var block = registerBlock(name, () -> new Memorial(id, type, material));
                GSEItems.ITEMS_REGISTER.register(name, () -> new MemorialBlockItem(block.get(), GSEItems.blockIdToItemId(id)));
                memorials.add(block);
            }
        }
        return List.copyOf(memorials);
    }

    public static void register(IEventBus eventBus) {
        BLOCKS_REGISTER.register(eventBus);
    }

}
