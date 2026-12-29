package nightkosh.gravestone_extended.models.armor.bone;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import nightkosh.gravestone_extended.core.GSEMaterials;

import java.util.IdentityHashMap;
import java.util.Map;

public final class BoneArmorExtension implements IClientItemExtensions {
    private final ModelLayerLocation layer;
    private EntityModelSet models;
    private final Map<HumanoidModel<?>, HumanoidModel<?>> cached = new IdentityHashMap<>();

    public BoneArmorExtension(ModelLayerLocation layer) {
        this.layer = layer;
    }

    static ModelLayerLocation layer(ArmorType type) {
        return new ModelLayerLocation(GSEMaterials.boneArmorId(type), "main");
    }

    static MeshDefinition emptyMesh() {
        // Retain vanilla joint positions and animations, replacing only the cubes.
        var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        mesh.getRoot()
                .clearRecursively();
        return mesh;
    }

    @Override
    public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
                                       EquipmentClientInfo.Layer texture, Identifier original) {
        if (type == EquipmentClientInfo.LayerType.HUMANOID_BABY) {
            // The smaller mesh uses the same UVs as the adult piece.
            var adult = layer.equals(ModelBoneLeggings.LAYER)
                    ? EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS
                    : EquipmentClientInfo.LayerType.HUMANOID;
            return texture.getTextureLocation(adult);
        }
        return original;
    }

    @Override
    public Model getHumanoidArmorModel(ItemStack stack, EquipmentClientInfo.LayerType type, Model original) {
        if (original instanceof HumanoidModel<?> humanoid) {
            var current = Minecraft.getInstance()
                    .getEntityModels();
            if (models != current) {
                cached.clear();
                models = current;
            }
            return cached.computeIfAbsent(humanoid, source -> new AnimatedArmor<>(current.bakeLayer(layer),
                    source, type == EquipmentClientInfo.LayerType.HUMANOID_BABY));
        }
        return original;
    }

    // The renderer queues the model before posing it. Use the wearer's own animation at draw time,
    // including armor stand poses and mob-specific arm movements.
    private static final class AnimatedArmor<S extends HumanoidRenderState> extends HumanoidModel<S> {
        private final HumanoidModel<S> source;
        private final boolean baby;

        private AnimatedArmor(ModelPart root, HumanoidModel<S> source, boolean baby) {
            super(root);
            this.source = source;
            this.baby = baby;
        }

        @Override
        public void setupAnim(S state) {
            source.setupAnim(state);
            ClientHooks.copyModelProperties(source, this);
            if (baby) {
                // Vanilla baby armor uses a 6 x 5 torso, 5-pixel arms and 4-pixel legs.
                body.y -= 3;
                resize(body, 6F / 8, 5F / 12);
                resize(leftArm, 3F / 4, 5F / 12);
                resize(rightArm, 3F / 4, 5F / 12);
                resize(leftLeg, 3F / 4, 4F / 12);
                resize(rightLeg, 3F / 4, 4F / 12);
            }
        }

        private static void resize(ModelPart part, float width, float height) {
            part.xScale *= width;
            part.yScale *= height;
            part.zScale *= width;
        }
    }
}
