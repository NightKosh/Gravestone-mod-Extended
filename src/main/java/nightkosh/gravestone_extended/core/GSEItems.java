package nightkosh.gravestone_extended.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import java.util.Map;
import nightkosh.gravestone_extended.core.GSMaterials.BoneArmorTier;
import nightkosh.gravestone_extended.item.CemeteryKey;
import nightkosh.gravestone_extended.item.Corpse;
import nightkosh.gravestone_extended.item.EnchantedSkeletonSkull;
import nightkosh.gravestone_extended.item.EnchantedWitherSkull;
import nightkosh.gravestone_extended.item.FrozenMirror;
import nightkosh.gravestone_extended.item.armor.bone.ItemBoneHelmet;
import nightkosh.gravestone_extended.item.armor.bone.ItemBoneChestplate;
import nightkosh.gravestone_extended.item.armor.bone.ItemBoneLeggings;
import nightkosh.gravestone_extended.item.armor.bone.ItemBoneBoots;
import nightkosh.gravestone_extended.item.armor.phantom_diver.DivingBoots;
import nightkosh.gravestone_extended.item.armor.phantom_diver.DivingChestplate;
import nightkosh.gravestone_extended.item.armor.phantom_diver.DivingHelmet;
import nightkosh.gravestone_extended.item.armor.phantom_diver.DivingLeggings;
import nightkosh.gravestone_extended.item.armor.mummy_costume.ItemMummyHelmet;
import nightkosh.gravestone_extended.item.armor.mummy_costume.ItemMummyChestplate;
import nightkosh.gravestone_extended.item.armor.mummy_costume.ItemMummyLeggings;
import nightkosh.gravestone_extended.item.armor.mummy_costume.ItemMummyBoots;
import nightkosh.gravestone_extended.item.armor.swamp_thing_costume.ItemSwampThingHelmet;
import nightkosh.gravestone_extended.item.armor.swamp_thing_costume.ItemSwampThingChestplate;
import nightkosh.gravestone_extended.item.armor.swamp_thing_costume.ItemSwampThingLeggings;
import nightkosh.gravestone_extended.item.armor.swamp_thing_costume.ItemSwampThingBoots;
import nightkosh.gravestone_extended.item.compass.EnderSkull;
import nightkosh.gravestone_extended.item.compass.ImpSkull;
import nightkosh.gravestone_extended.item.compass.SlimeChunk;
import nightkosh.gravestone_extended.item.tools.ItemBoneFishingPole;
import nightkosh.gravestone_extended.item.tools.ItemWitheredFishingPole;
import nightkosh.gravestone_extended.item.weapon.BoneShield;

import static net.minecraft.resources.Identifier.fromNamespaceAndPath;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class GSEItems {

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ModInfo.ID);
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> IN_SLIME_CHUNK =
            ATTACHMENTS.register("in_slime_chunk", () -> AttachmentType.builder(() -> false)
                    .sync(ByteBufCodecs.BOOL)
                    .build());

    public static final DeferredRegister<Item> ITEMS_REGISTER =
            DeferredRegister.create(Registries.ITEM, ModInfo.ID);

    public static final DeferredHolder<Item, Item> BONE_SHIELD = ITEMS_REGISTER.register("bone_shield", BoneShield::new);

    public static final DeferredHolder<Item, Item> BONE_FISHING_POLE = ITEMS_REGISTER.register("fishing_pole_bone", ItemBoneFishingPole::new);
    public static final DeferredHolder<Item, Item> WITHERED_FISHING_POLE = ITEMS_REGISTER.register("fishing_pole_withered", ItemWitheredFishingPole::new);

    public static final DeferredHolder<Item, Item> BONE_HELMET =
            ITEMS_REGISTER.register("bone_helmet", () -> new ItemBoneHelmet(BoneArmorTier.BASIC));
    public static final DeferredHolder<Item, Item> BONE_CHESTPLATE =
            ITEMS_REGISTER.register("bone_chestplate", () -> new ItemBoneChestplate(BoneArmorTier.BASIC));
    public static final DeferredHolder<Item, Item> BONE_LEGGINGS =
            ITEMS_REGISTER.register("bone_leggings", () -> new ItemBoneLeggings(BoneArmorTier.BASIC));
    public static final DeferredHolder<Item, Item> BONE_BOOTS =
            ITEMS_REGISTER.register("bone_boots", () -> new ItemBoneBoots(BoneArmorTier.BASIC));

    public static final DeferredHolder<Item, Item> NETHERITE_BONE_HELMET =
            ITEMS_REGISTER.register("netherite_bone_helmet", () -> new ItemBoneHelmet(BoneArmorTier.NETHERITE));
    public static final DeferredHolder<Item, Item> NETHERITE_BONE_CHESTPLATE =
            ITEMS_REGISTER.register("netherite_bone_chestplate", () -> new ItemBoneChestplate(BoneArmorTier.NETHERITE));
    public static final DeferredHolder<Item, Item> NETHERITE_BONE_LEGGINGS =
            ITEMS_REGISTER.register("netherite_bone_leggings", () -> new ItemBoneLeggings(BoneArmorTier.NETHERITE));
    public static final DeferredHolder<Item, Item> NETHERITE_BONE_BOOTS =
            ITEMS_REGISTER.register("netherite_bone_boots", () -> new ItemBoneBoots(BoneArmorTier.NETHERITE));

    public static final DeferredHolder<Item, Item> MUMMY_HELMET =
            ITEMS_REGISTER.register("mummy_helmet", ItemMummyHelmet::new);
    public static final DeferredHolder<Item, Item> MUMMY_CHESTPLATE =
            ITEMS_REGISTER.register("mummy_chestplate", ItemMummyChestplate::new);
    public static final DeferredHolder<Item, Item> MUMMY_LEGGINGS =
            ITEMS_REGISTER.register("mummy_leggings", ItemMummyLeggings::new);
    public static final DeferredHolder<Item, Item> MUMMY_BOOTS =
            ITEMS_REGISTER.register("mummy_boots", ItemMummyBoots::new);

    public static final DeferredHolder<Item, Item> SWAMP_THING_HELMET =
            ITEMS_REGISTER.register("swamp_thing_helmet", ItemSwampThingHelmet::new);
    public static final DeferredHolder<Item, Item> SWAMP_THING_CHESTPLATE =
            ITEMS_REGISTER.register("swamp_thing_chestplate", ItemSwampThingChestplate::new);
    public static final DeferredHolder<Item, Item> SWAMP_THING_LEGGINGS =
            ITEMS_REGISTER.register("swamp_thing_leggings", ItemSwampThingLeggings::new);
    public static final DeferredHolder<Item, Item> SWAMP_THING_BOOTS =
            ITEMS_REGISTER.register("swamp_thing_boots", ItemSwampThingBoots::new);

    public static final DeferredHolder<Item, Item> DIVING_HELMET = ITEMS_REGISTER.register("diving_helmet", DivingHelmet::new);
    public static final DeferredHolder<Item, Item> DIVING_CHESTPLATE = ITEMS_REGISTER.register("diving_chestplate", DivingChestplate::new);
    public static final DeferredHolder<Item, Item> DIVING_LEGGINGS = ITEMS_REGISTER.register("diving_leggings", DivingLeggings::new);
    public static final DeferredHolder<Item, Item> DIVING_BOOTS = ITEMS_REGISTER.register("diving_boots", DivingBoots::new);

    public static final DeferredHolder<Item, Item> SLIME_CHUNK = ITEMS_REGISTER.register("slime_chunk", SlimeChunk::new);
    public static final DeferredHolder<Item, Item> IMP_SKULL = ITEMS_REGISTER.register("imp_skull", () -> new ImpSkull());
    public static final DeferredHolder<Item, Item> ENDER_SKULL = ITEMS_REGISTER.register("ender_skull", EnderSkull::new);
    public static final DeferredHolder<Item, Item> FROZEN_MIRROR = ITEMS_REGISTER.register("frozen_mirror", FrozenMirror::new);

    public static final DeferredHolder<Item, Item> ENCHANTED_SKELETON_SKULL = ITEMS_REGISTER.register("enchanted_skeleton_skull", EnchantedSkeletonSkull::new);
    public static final DeferredHolder<Item, Item> ENCHANTED_WITHER_SKULL = ITEMS_REGISTER.register("enchanted_wither_skull", EnchantedWitherSkull::new);

    // corpse
    private static final ResourceKey<Item> CORPSE_VILLAGER_RK = ResourceKey.create(
            Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "corpse_villager"));
    public static final DeferredHolder<Item, Item> CORPSE_VILLAGER = ITEMS_REGISTER.register(
            "corpse_villager", () -> new Corpse(CORPSE_VILLAGER_RK));

    private static final ResourceKey<Item> CORPSE_DOG_RK = ResourceKey.create(
            Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "corpse_dog"));
    public static final DeferredHolder<Item, Item> CORPSE_DOG = ITEMS_REGISTER.register(
            "corpse_dog", () -> new Corpse(CORPSE_DOG_RK));

    private static final ResourceKey<Item> CORPSE_CAT_RK = ResourceKey.create(
            Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "corpse_cat"));
    public static final DeferredHolder<Item, Item> CORPSE_CAT = ITEMS_REGISTER.register(
            "corpse_cat", () -> new Corpse(CORPSE_CAT_RK));

    private static final ResourceKey<Item> CORPSE_HORSE_RK = ResourceKey.create(
            Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "corpse_horse"));
    public static final DeferredHolder<Item, Item> CORPSE_HORSE = ITEMS_REGISTER.register(
            "corpse_horse", () -> new Corpse(CORPSE_HORSE_RK));

    // cemetery keys
    public static final DeferredHolder<Item, Item> CEMETERY_KEY = ITEMS_REGISTER.register("cemetery_key",
            id -> new CemeteryKey(ResourceKey.create(Registries.ITEM, id), false));
    public static final DeferredHolder<Item, Item> CEMETERY_KEY_SERVER = ITEMS_REGISTER.register("cemetery_key_server",
            id -> new CemeteryKey(ResourceKey.create(Registries.ITEM, id), true));

    // fluids
    private static final ResourceKey<Item> BLIGHTWATER_BUCKET_RK = ResourceKey.create(
            Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "blightwater_bucket"));
    public static final DeferredHolder<Item, Item> BLIGHTWATER_BUCKET = ITEMS_REGISTER.register(
            "blightwater_bucket",
            () -> new BucketItem(
                    GSEFluids.BLIGHTWATER.get(),
                    new Item.Properties()
                            .craftRemainder(Items.BUCKET)
                            .stacksTo(1)
                            .setId(BLIGHTWATER_BUCKET_RK)));

    // technical items for advancements
    public static final DeferredHolder<Item, Item> INFERNO = ITEMS_REGISTER.register(
            "inferno",
            () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "inferno")))));

    public static final DeferredHolder<Item, Item> BLIZZARD = ITEMS_REGISTER.register(
            "blizzard",
            () -> new Item(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, fromNamespaceAndPath(ModInfo.ID, "blizzard")))));

//    public static final Item BONE_SWORD = new ItemBoneSword();
//    public static final Item BONE_SWORD_IRON = new ItemIronBoneSword();
//    public static final Item BONE_SWORD_GOLDEN = new ItemGoldenBoneSword();
//    public static final Item BONE_SWORD_DIAMOND = new ItemDiamondBoneSword();
//
//    public static Item BONE_FISHING_POLE;
//    public static final Item BONE_HOE = new ItemBoneHoe();
//    public static final Item BONE_HOE_IRON = new ItemIronBoneHoe();
//    public static final Item BONE_HOE_GOLDEN = new ItemGoldenBoneHoe();
//    public static final Item BONE_HOE_DIAMOND = new ItemDiamondBoneHoe();
//
//    public static final Item BONE_SHOVEL = new ItemBoneShovel();
//    public static final Item BONE_SHOVEL_IRON = new ItemIronBoneShovel();
//    public static final Item BONE_SHOVEL_GOLDEN = new ItemGoldenBoneShovel();
//    public static final Item BONE_SHOVEL_DIAMOND = new ItemDiamondBoneShovel();
//
//    public static final Item BONE_AXE = new ItemBoneAxe();
//    public static final Item BONE_AXE_IRON = new ItemIronBoneAxe();
//    public static final Item BONE_AXE_GOLDEN = new ItemGoldenBoneAxe();
//    public static final Item BONE_AXE_DIAMOND = new ItemDiamondBoneAxe();
//
//    public static final Item BONE_PICKAXE = new ItemBonePickaxe();
//    public static final Item BONE_PICKAXE_IRON = new ItemIronBonePickaxe();
//    public static final Item BONE_PICKAXE_GOLDEN = new ItemGoldenBonePickaxe();
//    public static final Item BONE_PICKAXE_DIAMOND = new ItemDiamondBonePickaxe();
//
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Map<String, BlockPos>>> PLAYER_CEMETERIES =
            ATTACHMENTS.register("player_cemeteries", GSEItems::cemeteries);
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Map<String, BlockPos>>> PET_CEMETERIES =
            ATTACHMENTS.register("pet_cemeteries", GSEItems::cemeteries);

    private static AttachmentType<Map<String, BlockPos>> cemeteries() {
        return AttachmentType.<Map<String, BlockPos>>builder(() -> Map.of())
                .serialize(Codec.unboundedMap(Codec.STRING, BlockPos.CODEC)
                        .fieldOf("bindings"))
                .build();
    }

    public static void register(IEventBus eventBus) {
        ATTACHMENTS.register(eventBus);
        ITEMS_REGISTER.register(eventBus);
    }

    public static ResourceKey<Item> blockIdToItemId(ResourceKey<Block> blockName) {
        return ResourceKey.create(Registries.ITEM, blockName.identifier());
    }

}
