package nightkosh.gravestone_extended.core.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import nightkosh.gravestone_extended.block_entity.HauntedChestBlockEntity;
import nightkosh.gravestone_extended.renderer.block.HauntedChestRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import nightkosh.gravestone_extended.core.*;
import nightkosh.gravestone_extended.helper.FogHandler;
import nightkosh.gravestone_extended.models.armor.phantom_diver_costume.DivingHelmetModel;
import nightkosh.gravestone_extended.particle.*;
import nightkosh.gravestone_extended.renderer.item.SlimeChunkPulse;
import nightkosh.gravestone_extended.renderer.block.MemorialPartModel;
import nightkosh.gravestone_extended.renderer.entity.projectile.BoneFishHookRenderer;
import nightkosh.gravestone_extended.renderer.entity.projectile.WitheredFishHookRenderer;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;

import static net.minecraft.resources.Identifier.fromNamespaceAndPath;
import static nightkosh.gravestone_extended.ModGravestoneExtended.LOGGER;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
@EventBusSubscriber(modid = ModInfo.ID, value = Dist.CLIENT)
public class GSEEventsClient {

    @SubscribeEvent
    public static void registerSlimeChunkPulse(RegisterEvent event) {
        event.register(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE,
                fromNamespaceAndPath(ModInfo.ID, "slime_chunk_pulse"), () -> SlimeChunkPulse.MAP_CODEC);
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        MemorialPartModel.applyParticleMaterials(event.getBakingResult());
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (GSEConfigs.GRAVES_FOG_ENABLED.get() &&
                FogHandler.currentFog > 0 &&
                event.getEnvironment() instanceof AtmosphericFogEnvironment) {
            float far = Mth.lerp(FogHandler.currentFog, FogHandler.MAX_FOG_DISTANCE, FogHandler.MIN_FOG_DISTANCE);

            event.setNearPlaneDistance(Math.max(0, far * 0.25F));
            event.setFarPlaneDistance(Math.min(far, event.getFarPlaneDistance()));

            var camera = event.getCamera();
            var entity = camera.entity();
            if (entity != null) {
                float brightness = FogHandler.fogBrightness(entity, camera.blockPosition(), event.getPartialTick());
                event.getFogData().color.mul(brightness, brightness, brightness, 1.0F);
            }
        }
    }

    @SubscribeEvent
    public static void entityRenderers(RegisterEvent event) {
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, GSEBlockEntities.HAUNTED_CHEST.getId(),
                () -> (BlockEntityRendererProvider<HauntedChestBlockEntity, ChestRenderState>) HauntedChestRenderer::new);
        event.register(ClientRegistries.ENTITY_RENDERER, GSEEntities.BONE_FISH_HOOK.getId(), () -> (EntityRendererProvider<FishingHook>) BoneFishHookRenderer::new);
        event.register(ClientRegistries.ENTITY_RENDERER, GSEEntities.WITHERED_FISH_HOOK.getId(), () -> (EntityRendererProvider<FishingHook>) WitheredFishHookRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterFluidModelsEvent(RegisterFluidModelsEvent event) {
        var blightwaterModel = new FluidModel.Unbaked(
                new Material(fromNamespaceAndPath(ModInfo.ID, "block/fluid/blightwater/still"), true),
                new Material(fromNamespaceAndPath(ModInfo.ID, "block/fluid/blightwater/flow"), true),
                null, null);
        event.register(GSEFluids.BLIGHTWATER, blightwaterModel);
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterEvent event) {
        event.register(ClientRegistries.PARTICLE_PROVIDER, helper -> {
            helper.register(BuiltInRegistries.PARTICLE_TYPE.getKey(GSEParticles.BLIGHTWATER_BUBBLE.get()),
                    ParticleResources.instantiateSpriteParticleRegistration(GSEParticles.BLIGHTWATER_BUBBLE.get(), BlightwaterBubbleParticle.Provider::new));
            helper.register(BuiltInRegistries.PARTICLE_TYPE.getKey(GSEParticles.BLIGHTWATER_DRIP.get()),
                    ParticleResources.instantiateSpriteParticleRegistration(GSEParticles.BLIGHTWATER_DRIP.get(), BlightwaterDripParticle.HangProvider::new));
            helper.register(BuiltInRegistries.PARTICLE_TYPE.getKey(GSEParticles.BLIGHTWATER_FALL.get()),
                    ParticleResources.instantiateSpriteParticleRegistration(GSEParticles.BLIGHTWATER_FALL.get(), BlightwaterDripParticle.FallProvider::new));
            helper.register(BuiltInRegistries.PARTICLE_TYPE.getKey(GSEParticles.BLIGHTWATER_WAKE.get()),
                    ParticleResources.instantiateSpriteParticleRegistration(GSEParticles.BLIGHTWATER_WAKE.get(), BlightwaterWakeParticle.Provider::new));
            helper.register(BuiltInRegistries.PARTICLE_TYPE.getKey(GSEParticles.BLIGHTWATER_SPLASH.get()),
                    ParticleResources.instantiateSpriteParticleRegistration(GSEParticles.BLIGHTWATER_SPLASH.get(), BlightwaterSplashParticle.Provider::new));
            helper.register(BuiltInRegistries.PARTICLE_TYPE.getKey(GSEParticles.GREEN_FLAME.get()),
                    ParticleResources.instantiateSpriteParticleRegistration(GSEParticles.GREEN_FLAME.get(), GreenFlameParticle.Provider::new));
            helper.register(BuiltInRegistries.PARTICLE_TYPE.getKey(GSEParticles.CATACOMBS_PORTAL.get()),
                    ParticleResources.instantiateSpriteParticleRegistration(GSEParticles.CATACOMBS_PORTAL.get(), CatacombsPortalParticle.Provider::new));
        });
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        if (GSEConfigs.DEBUG_MODE.get()) {
            LOGGER.info("EntityRenderersEvent.RegisterLayerDefinitions event triggered");
        }
        event.registerLayerDefinition(DivingHelmetModel.LAYER, DivingHelmetModel::createLayerDefinition);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {

            private DivingHelmetModel<?> cached;

            @Override
            public Identifier getArmorTexture(
                    @Nonnull ItemStack stack, @Nonnull EquipmentClientInfo.LayerType type,
                    @Nonnull EquipmentClientInfo.Layer layer, @Nonnull Identifier identifier) {
                return GSETextures.DIVING_HELMET;
            }

            @Nonnull
            @Override
            public Model getHumanoidArmorModel(
                    @Nonnull ItemStack itemStack, @Nonnull EquipmentClientInfo.LayerType layerType,
                    @Nonnull Model original) {
                if (original instanceof HumanoidModel<?> humanoidModel) {
                    if (cached == null) {
                        cached = new DivingHelmetModel<>(
                                Minecraft.getInstance()
                                        .getEntityModels()
                                        .bakeLayer(DivingHelmetModel.LAYER));
                    }
                    ClientHooks.copyModelProperties(humanoidModel, cached);
                    return cached;
                } else {
                    return original;
                }
            }
        }, GSEItems.DIVING_HELMET.get());

        event.registerItem(new IClientItemExtensions() {

            @Override
            public @Nullable Identifier getArmorTexture(
                    @Nonnull ItemStack stack, @Nonnull EquipmentClientInfo.LayerType type,
                    @Nonnull EquipmentClientInfo.Layer layer, @Nonnull Identifier identifier) {
                return GSETextures.DIVING_CHESTPLATE;
            }

        }, GSEItems.DIVING_CHESTPLATE.get());

        event.registerItem(new IClientItemExtensions() {

            @Override
            public @Nullable Identifier getArmorTexture(
                    @Nonnull ItemStack stack, @Nonnull EquipmentClientInfo.LayerType type,
                    @Nonnull EquipmentClientInfo.Layer layer, @Nonnull Identifier identifier) {
                return GSETextures.DIVING_LEGGINGS;
            }

        }, GSEItems.DIVING_LEGGINGS.get());

        event.registerItem(new IClientItemExtensions() {

            @Override
            public @Nullable Identifier getArmorTexture(
                    @Nonnull ItemStack stack, @Nonnull EquipmentClientInfo.LayerType type,
                    @Nonnull EquipmentClientInfo.Layer layer, @Nonnull Identifier identifier) {
                return GSETextures.DIVING_BOOTS;
            }

        }, GSEItems.DIVING_BOOTS.get());
    }

}
