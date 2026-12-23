package nightkosh.gravestone_extended.models.armor.bone;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.item.equipment.ArmorType;

public final class ModelBoneBoots {
    public static final ModelLayerLocation LAYER = BoneArmorExtension.layer(ArmorType.BOOTS);

    private ModelBoneBoots() {
    }

    public static LayerDefinition createLayerDefinition() {
        var mesh = BoneArmorExtension.emptyMesh();
        var root = mesh.getRoot();

        var bootLeft = root.getChild("left_leg")
                .addOrReplaceChild("bootLeft",
                        CubeListBuilder.create()
                                .texOffs(20, 0)
                                .addBox(-2.3F, 6.1F, -2.5F, 5, 6, 5),
                        PartPose.ZERO);

        var bootRight = root.getChild("right_leg")
                .addOrReplaceChild("bootRight",
                        CubeListBuilder.create()
                                .texOffs(20, 0)
                                .mirror()
                                .addBox(-2.6F, 6.1F, -2.5F, 5, 6, 5),
                        PartPose.ZERO);
        bootLeft.addOrReplaceChild("plateLeft11",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-0.8F, 7.0F, -5.5F, 3, 3, 1),
                PartPose.rotation(0.2617993877991494F, 0.5235987755982988F, 0.0F));
        bootLeft.addOrReplaceChild("plateLeft12",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-1.0F, 5.9F, -5.1F, 3, 3, 1),
                PartPose.rotation(0.2617993877991494F, 0.5235987755982988F, 0.0F));
        bootLeft.addOrReplaceChild("plateLeft13",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-1.2F, 4.8F, -4.7F, 3, 3, 1),
                PartPose.rotation(0.2617993877991494F, 0.5235987755982988F, 0.0F));
        bootLeft.addOrReplaceChild("plateLeft21",
                CubeListBuilder.create()
                        .texOffs(9, 0)
                        .addBox(-1.4F, 7.0F, -5.9F, 3, 3, 1),
                PartPose.rotation(0.2617993877991494F, -0.5235987755982988F, 0.0F));
        bootLeft.addOrReplaceChild("plateLeft22",
                CubeListBuilder.create()
                        .texOffs(9, 0)
                        .addBox(-1.2F, 5.9F, -5.5F, 3, 3, 1),
                PartPose.rotation(0.2617993877991494F, -0.5235987755982988F, 0.0F));
        bootLeft.addOrReplaceChild("plateLeft23",
                CubeListBuilder.create()
                        .texOffs(9, 0)
                        .addBox(-1.0F, 4.8F, -5.1F, 3, 3, 1),
                PartPose.rotation(0.2617993877991494F, -0.5235987755982988F, 0.0F));
        bootRight.addOrReplaceChild("plateRight11",
                CubeListBuilder.create()
                        .texOffs(9, 0)
                        .addBox(-1.5F, 7.0F, -5.8F, 3, 3, 1),
                PartPose.rotation(0.2617993877991494F, 0.5235987755982988F, 0.0F));
        bootRight.addOrReplaceChild("plateRight12",
                CubeListBuilder.create()
                        .texOffs(9, 0)
                        .addBox(-1.7F, 5.9F, -5.4F, 3, 3, 1),
                PartPose.rotation(0.2617993877991494F, 0.5235987755982988F, 0.0F));
        bootRight.addOrReplaceChild("plateRight13",
                CubeListBuilder.create()
                        .texOffs(9, 0)
                        .addBox(-1.9F, 4.8F, -5.0F, 3, 3, 1),
                PartPose.rotation(0.2617993877991494F, 0.5235987755982988F, 0.0F));
        bootRight.addOrReplaceChild("plateRight21",
                CubeListBuilder.create()
                        .texOffs(9, 0)
                        .addBox(-2.0F, 7.0F, -5.5F, 3, 3, 1),
                PartPose.rotation(0.2617993877991494F, -0.5235987755982988F, 0.0F));
        bootRight.addOrReplaceChild("plateRight22",
                CubeListBuilder.create()
                        .texOffs(9, 0)
                        .addBox(-1.8F, 5.9F, -5.1F, 3, 3, 1),
                PartPose.rotation(0.2617993877991494F, -0.5235987755982988F, 0.0F));
        bootRight.addOrReplaceChild("plateRight23",
                CubeListBuilder.create()
                        .texOffs(9, 0)
                        .addBox(-1.6F, 4.8F, -4.7F, 3, 3, 1),
                PartPose.rotation(0.2617993877991494F, -0.5235987755982988F, 0.0F));
        bootLeft.addOrReplaceChild("feetLeft",
                CubeListBuilder.create()
                        .texOffs(0, 5)
                        .addBox(-1.7F, 10.1F, -4.0F, 4, 2, 2),
                PartPose.ZERO);
        bootRight.addOrReplaceChild("feetRight",
                CubeListBuilder.create()
                        .texOffs(0, 5)
                        .addBox(-2.2F, 10.1F, -4.0F, 4, 2, 2),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }
}
