package nightkosh.gravestone_extended.models.armor.bone;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.item.equipment.ArmorType;

public final class ModelBoneChestplate {
    public static final ModelLayerLocation LAYER = BoneArmorExtension.layer(ArmorType.CHESTPLATE);

    private ModelBoneChestplate() {
    }

    public static LayerDefinition createLayerDefinition() {
        var mesh = BoneArmorExtension.emptyMesh();
        var root = mesh.getRoot();

        var skullRight = root.getChild("right_arm")
                .addOrReplaceChild("skullRight",
                        CubeListBuilder.create()
                                .texOffs(0, 0)
                                .addBox(-4.3F, -2.8F, -3.0F, 6, 4, 6),
                        PartPose.ZERO);
        skullRight.addOrReplaceChild("teethRight",
                CubeListBuilder.create()
                        .texOffs(19, 0)
                        .addBox(-4.2F, 1.1F, -1.4F, 1, 1, 3),
                PartPose.ZERO);
        skullRight.addOrReplaceChild("horn11",
                CubeListBuilder.create()
                        .texOffs(28, 0)
                        .addBox(-3.4F, -5.0F, 0.6F, 2, 2, 2),
                PartPose.rotation(0, 0, -0.385F));
        skullRight.addOrReplaceChild("horn12",
                CubeListBuilder.create()
                        .texOffs(37, 0)
                        .addBox(-4.7F, -5.3F, 1.1F, 1, 2, 1),
                PartPose.ZERO);
        skullRight.addOrReplaceChild("horn13",
                CubeListBuilder.create()
                        .texOffs(37, 0)
                        .addBox(-5.9F, -5.8F, 1.1F, 1, 2, 1),
                PartPose.rotation(0, 0, 0.273F));
        skullRight.addOrReplaceChild("horn21",
                CubeListBuilder.create()
                        .texOffs(28, 0)
                        .addBox(-3.4F, -5.0F, -2.7F, 2, 2, 2),
                PartPose.rotation(0, 0, -0.385F));
        skullRight.addOrReplaceChild("horn22",
                CubeListBuilder.create()
                        .texOffs(37, 0)
                        .addBox(-4.7F, -5.3F, -2.2F, 1, 2, 1),
                PartPose.ZERO);
        skullRight.addOrReplaceChild("horn23",
                CubeListBuilder.create()
                        .texOffs(37, 0)
                        .addBox(-5.9F, -5.8F, -2.2F, 1, 2, 1),
                PartPose.rotation(0, 0, 0.273F));
        skullRight.addOrReplaceChild("armRight",
                CubeListBuilder.create()
                        .texOffs(48, 0)
                        .addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, new CubeDeformation(0.2F)),
                PartPose.ZERO);
        skullRight.addOrReplaceChild("gloveRight",
                CubeListBuilder.create()
                        .texOffs(22, 9)
                        .mirror()
                        .addBox(-3.6F, 6.0F, -2.5F, 5, 5, 5),
                PartPose.ZERO);

        var armLeft = root.getChild("left_arm")
                .addOrReplaceChild("armLeft",
                        CubeListBuilder.create()
                                .texOffs(48, 0)
                                .addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, new CubeDeformation(0.20F)),
                        PartPose.ZERO);
        armLeft.addOrReplaceChild("armPlate11",
                CubeListBuilder.create()
                        .texOffs(0, 12)
                        .mirror()
                        .addBox(-0.9F, -3.8F, -2.0F, 3, 1, 4),
                PartPose.rotation(-0.558F, 0, 0));
        armLeft.addOrReplaceChild("armPlate12",
                CubeListBuilder.create()
                        .texOffs(0, 18)
                        .mirror()
                        .addBox(0.7F, -3.8F, -2.2F, 2, 1, 4),
                PartPose.rotation(-0.558F, 0, 0.349F));
        armLeft.addOrReplaceChild("armPlate13",
                CubeListBuilder.create()
                        .texOffs(0, 18)
                        .mirror()
                        .addBox(1.1F, -3.7F, -2.3F, 2, 1, 4),
                PartPose.rotation(-0.558F, 0, 0.698F));
        armLeft.addOrReplaceChild("armPlate21",
                CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-0.9F, -4.0F, -2.2F, 3, 1, 4),
                PartPose.rotation(0.558F, 0, 0));
        armLeft.addOrReplaceChild("armPlate22",
                CubeListBuilder.create()
                        .texOffs(0, 18)
                        .addBox(0.7F, -3.9F, -2.0F, 2, 1, 4),
                PartPose.rotation(0.558F, 0, 0.349F));
        armLeft.addOrReplaceChild("armPlate23",
                CubeListBuilder.create()
                        .texOffs(0, 18)
                        .addBox(1.1F, -3.8F, -1.9F, 2, 1, 4),
                PartPose.rotation(0.558F, 0, 0.698F));
        armLeft.addOrReplaceChild("gloveLeft",
                CubeListBuilder.create()
                        .texOffs(22, 9)
                        .addBox(-1.4F, 6.0F, -2.5F, 5, 5, 5),
                PartPose.ZERO);

        var body = root.getChild("body")
                .addOrReplaceChild("body",
                        CubeListBuilder.create()
                                .texOffs(40, 16)
                                .addBox(-4.0F, 0, -2.0F, 8, 12, 4, new CubeDeformation(0.15F)),
                        PartPose.ZERO);
        body.addOrReplaceChild("rib0",
                CubeListBuilder.create()
                        .texOffs(22, 20)
                        .addBox(1.4F, 0.2F, -2.4F, 1, 5, 1),
                PartPose.rotation(0, 0.7853981633974483F, 0));
        body.addOrReplaceChild("rib11",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .addBox(0, 0.2F, -3.0F, 5, 1, 1),
                PartPose.rotation(0, 0, -0.09774593461356461F));
        body.addOrReplaceChild("rib12",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .addBox(-0.2F, 1.5F, -3.0F, 5, 1, 1),
                PartPose.rotation(-0.008994344241520959F, 0, -0.08726646259971647F));
        body.addOrReplaceChild("rib13",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .addBox(-0.3F, 2.8F, -3.0F, 5, 1, 1),
                PartPose.rotation(0, 0, -0.08726646259971647F));
        body.addOrReplaceChild("rib14",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .addBox(-0.4F, 4.1F, -3.0F, 5, 1, 1),
                PartPose.rotation(0, 0, -0.08726646259971647F));
        body.addOrReplaceChild("rib15",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .addBox(1.4F, 5.4F, -3.0F, 3, 1, 1),
                PartPose.rotation(0, 0, -0.08726646259971647F));
        body.addOrReplaceChild("rib21",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .mirror()
                        .addBox(-4.8F, 0.2F, -3.0F, 5, 1, 1),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("rib22",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .mirror()
                        .addBox(-4.6F, 1.5F, -3.0F, 5, 1, 1),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("rib23",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .mirror()
                        .addBox(-4.5F, 2.8F, -3.0F, 5, 1, 1),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("rib24",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .mirror()
                        .addBox(-4.4F, 4.1F, -3.0F, 5, 1, 1),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("rib25",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .mirror()
                        .addBox(-4.2F, 5.4F, -3.0F, 3, 1, 1),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("rib31",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .addBox(0, 0.2F, 1.5F, 5, 1, 1),
                PartPose.rotation(0, 0, -0.08726646259971647F));
        body.addOrReplaceChild("rib32",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .addBox(-0.2F, 1.5F, 1.5F, 5, 1, 1),
                PartPose.rotation(0, 0, -0.08726646259971647F));
        body.addOrReplaceChild("rib33",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .addBox(-0.3F, 2.8F, 1.5F, 5, 1, 1),
                PartPose.rotation(0, 0, -0.08726646259971647F));
        body.addOrReplaceChild("rib34",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .addBox(-0.4F, 4.1F, 1.5F, 5, 1, 1),
                PartPose.rotation(0, 0, -0.08726646259971647F));
        body.addOrReplaceChild("rib35",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .addBox(-0.6F, 5.4F, 1.5F, 5, 1, 1),
                PartPose.rotation(0, 0, -0.08726646259971647F));
        body.addOrReplaceChild("rib41",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .mirror()
                        .addBox(-4.8F, 0.2F, 1.5F, 5, 1, 1),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("rib42",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .mirror()
                        .addBox(-4.6F, 1.5F, 1.5F, 5, 1, 1),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("rib43",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .mirror()
                        .addBox(-4.5F, 2.8F, 1.5F, 5, 1, 1),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("rib44",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .mirror()
                        .addBox(-4.4F, 4.1F, 1.5F, 5, 1, 1),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("rib45",
                CubeListBuilder.create()
                        .texOffs(27, 20)
                        .mirror()
                        .addBox(-4.2F, 5.4F, 1.5F, 5, 1, 1),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("rib51",
                CubeListBuilder.create()
                        .texOffs(29, 23)
                        .addBox(4.0F, 0.2F, -2.3F, 1, 1, 4),
                PartPose.rotation(0, 0, -0.08726646259971647F));
        body.addOrReplaceChild("rib52",
                CubeListBuilder.create()
                        .texOffs(29, 23)
                        .addBox(3.8F, 1.5F, -2.3F, 1, 1, 4),
                PartPose.rotation(0, 0, -0.08726646259971647F));
        body.addOrReplaceChild("rib53",
                CubeListBuilder.create()
                        .texOffs(29, 23)
                        .addBox(3.7F, 2.8F, -2.3F, 1, 1, 4),
                PartPose.rotation(0, 0, -0.08726646259971647F));
        body.addOrReplaceChild("rib54",
                CubeListBuilder.create()
                        .texOffs(29, 23)
                        .addBox(3.6F, 4.1F, -2.3F, 1, 1, 4),
                PartPose.rotation(0, 0, -0.08726646259971647F));
        body.addOrReplaceChild("rib55",
                CubeListBuilder.create()
                        .texOffs(29, 23)
                        .addBox(3.4F, 5.4F, -2.3F, 1, 1, 4),
                PartPose.rotation(0, 0, -0.08726646259971647F));
        body.addOrReplaceChild("rib61",
                CubeListBuilder.create()
                        .texOffs(29, 23)
                        .mirror()
                        .addBox(-4.8F, 0.2F, -2.3F, 1, 1, 4),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("rib62",
                CubeListBuilder.create()
                        .texOffs(29, 23)
                        .mirror()
                        .addBox(-4.6F, 1.5F, -2.3F, 1, 1, 4),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("rib63",
                CubeListBuilder.create()
                        .texOffs(29, 23)
                        .mirror()
                        .addBox(-4.5F, 2.8F, -2.3F, 1, 1, 4),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("rib64",
                CubeListBuilder.create()
                        .texOffs(29, 23)
                        .mirror()
                        .addBox(-4.4F, 4.1F, -2.3F, 1, 1, 4),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("rib65",
                CubeListBuilder.create()
                        .texOffs(29, 23)
                        .mirror()
                        .addBox(-4.2F, 5.4F, -2.3F, 1, 1, 4),
                PartPose.rotation(0, 0, 0.08726646259971647F));
        body.addOrReplaceChild("spine0",
                CubeListBuilder.create()
                        .texOffs(22, 27)
                        .addBox(-2.2F, -2.6F, 1.2F, 1, 1, 1),
                PartPose.rotation(0, 0.7853981633974483F, 0));
        body.addOrReplaceChild("spine1",
                CubeListBuilder.create()
                        .texOffs(22, 27)
                        .addBox(-2.2F, -1.5F, 1.2F, 1, 1, 1),
                PartPose.rotation(0, 0.7853981633974483F, 0));
        body.addOrReplaceChild("spine2",
                CubeListBuilder.create()
                        .texOffs(22, 27)
                        .addBox(-2.2F, -0.4F, 1.2F, 1, 1, 1),
                PartPose.rotation(0, 0.7853981633974483F, 0));
        body.addOrReplaceChild("spine3",
                CubeListBuilder.create()
                        .texOffs(22, 27)
                        .addBox(-2.2F, 0.7F, 1.2F, 1, 1, 1),
                PartPose.rotation(0, 0.7853981633974483F, 0));
        body.addOrReplaceChild("spine4",
                CubeListBuilder.create()
                        .texOffs(22, 27)
                        .addBox(-2.2F, 1.8F, 1.2F, 1, 1, 1),
                PartPose.rotation(0, 0.7853981633974483F, 0));
        body.addOrReplaceChild("spine5",
                CubeListBuilder.create()
                        .texOffs(22, 27)
                        .addBox(-2.2F, 2.9F, 1.2F, 1, 1, 1),
                PartPose.rotation(0, 0.7853981633974483F, 0));
        body.addOrReplaceChild("spine6",
                CubeListBuilder.create()
                        .texOffs(22, 27)
                        .addBox(-2.2F, 4.0F, 1.2F, 1, 1, 1),
                PartPose.rotation(0, 0.7853981633974483F, 0));
        body.addOrReplaceChild("spine7",
                CubeListBuilder.create()
                        .texOffs(22, 27)
                        .addBox(-2.2F, 5.1F, 1.2F, 1, 1, 1),
                PartPose.rotation(0, 0.7853981633974483F, 0));
        body.addOrReplaceChild("spine8",
                CubeListBuilder.create()
                        .texOffs(22, 27)
                        .addBox(-2.2F, 6.2F, 1.2F, 1, 1, 1),
                PartPose.rotation(0, 0.7853981633974483F, 0));
        body.addOrReplaceChild("spine9",
                CubeListBuilder.create()
                        .texOffs(22, 27)
                        .addBox(-2.2F, 7.3F, 1.2F, 1, 1, 1),
                PartPose.rotation(0, 0.7853981633974483F, 0));
        body.addOrReplaceChild("spine10",
                CubeListBuilder.create()
                        .texOffs(22, 27)
                        .addBox(-2.2F, 8.4F, 1.2F, 1, 1, 1),
                PartPose.rotation(0, 0.7853981633974483F, 0));
        body.addOrReplaceChild("spine11",
                CubeListBuilder.create()
                        .texOffs(22, 27)
                        .addBox(-2.2F, 9.5F, 1.2F, 1, 1, 1),
                PartPose.rotation(0, 0.7853981633974483F, 0));
        body.addOrReplaceChild("spine12",
                CubeListBuilder.create()
                        .texOffs(22, 27)
                        .addBox(-2.2F, 10.6F, 1.2F, 1, 1, 1),
                PartPose.rotation(0, 0.7853981633974483F, 0));
        return LayerDefinition.create(mesh, 64, 32);
    }
}
