package nightkosh.gravestone_extended.models.armor.bone;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.item.equipment.ArmorType;

public final class ModelBoneLeggings {
    public static final ModelLayerLocation LAYER = BoneArmorExtension.layer(ArmorType.LEGGINGS);

    private ModelBoneLeggings() {
    }

    public static LayerDefinition createLayerDefinition() {
        var mesh = BoneArmorExtension.emptyMesh();
        var root = mesh.getRoot();

        root.getChild("left_leg")
                .addOrReplaceChild("legLeft",
                        CubeListBuilder.create()
                                .texOffs(0, 0)
                                .addBox(-2.0F, 0.0F, -2.0F, 4, 7, 4, new CubeDeformation(0.15F)),
                        PartPose.ZERO);

        root.getChild("right_leg")
                .addOrReplaceChild("legRight",
                        CubeListBuilder.create()
                                .texOffs(0, 0)
                                .mirror()
                                .addBox(-2.0F, 0.0F, -2.0F, 4, 7, 4, new CubeDeformation(0.15F)),
                        PartPose.ZERO);

        var belt = root.getChild("body")
                .addOrReplaceChild("belt",
                        CubeListBuilder.create()
                                .texOffs(18, 0)
                                .addBox(-5.0F, 9.05F, -3.0F, 10, 3, 6),
                        PartPose.ZERO);
        belt.addOrReplaceChild("belt10",
                CubeListBuilder.create()
                        .texOffs(16, 12)
                        .addBox(5.8F, 5.8F, -3.4F, 3, 3, 1),
                PartPose.rotation(0.0F, 0.0F, 0.7853981633974483F));
        belt.addOrReplaceChild("belt11",
                CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-1.0F, 11.8F, 0.1F, 2, 2, 1),
                PartPose.rotation(-0.2617993877991494F, 0.0F, 0.0F));
        belt.addOrReplaceChild("belt12",
                CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-1.0F, 13F, 0.5F, 2, 2, 1, new CubeDeformation(-0.1F)),
                PartPose.rotation(-0.2617993877991494F, 0.0F, 0.0F));
        belt.addOrReplaceChild("belt13",
                CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-1.0F, 14F, 0.9F, 2, 2, 1, new CubeDeformation(-0.2F)),
                PartPose.rotation(-0.2617993877991494F, 0.0F, 0.0F));
        belt.addOrReplaceChild("belt21",
                CubeListBuilder.create()
                        .texOffs(9, 17)
                        .addBox(1.9F, 7.2F, -10.2F, 1, 3, 3),
                PartPose.rotation(0.7853981633974483F, 0.0F, -0.17453292519943295F));
        belt.addOrReplaceChild("belt22",
                CubeListBuilder.create()
                        .texOffs(9, 17)
                        .addBox(1.4F, 8.1F, -11.0F, 1, 3, 3),
                PartPose.rotation(0.7853981633974483F, 0.0F, -0.17453292519943295F));
        belt.addOrReplaceChild("belt23",
                CubeListBuilder.create()
                        .texOffs(9, 17)
                        .addBox(0.9F, 9.0F, -11.8F, 1, 3, 3),
                PartPose.rotation(0.7853981633974483F, 0.0F, -0.17453292519943295F));
        belt.addOrReplaceChild("belt31",
                CubeListBuilder.create()
                        .texOffs(9, 17)
                        .mirror()
                        .addBox(-2.9F, 7.2F, -10.2F, 1, 3, 3),
                PartPose.rotation(0.7853981633974483F, 0.0F, 0.17453292519943295F));
        belt.addOrReplaceChild("belt32",
                CubeListBuilder.create()
                        .texOffs(9, 17)
                        .mirror()
                        .addBox(-2.4F, 8.1F, -11.0F, 1, 3, 3),
                PartPose.rotation(0.7853981633974483F, 0.0F, 0.17453292519943295F));
        belt.addOrReplaceChild("belt33",
                CubeListBuilder.create()
                        .texOffs(9, 17)
                        .addBox(-1.9F, 9.0F, -11.8F, 1, 3, 3),
                PartPose.rotation(0.7853981633974483F, 0.0F, 0.17453292519943295F));
        belt.addOrReplaceChild("belt41",
                CubeListBuilder.create()
                        .texOffs(25, 12)
                        .addBox(-3.5F, 12.0F, -1.4F, 7, 2, 1),
                PartPose.rotation(0.2617993877991494F, 0.0F, 0.0F));
        belt.addOrReplaceChild("belt42",
                CubeListBuilder.create()
                        .texOffs(25, 12)
                        .addBox(-3.5F, 13.30F, -1.7F, 7, 2, 1, new CubeDeformation(-0.1F)),
                PartPose.rotation(0.2617993877991494F, 0.0F, 0.0F));
        belt.addOrReplaceChild("belt43",
                CubeListBuilder.create()
                        .texOffs(25, 12)
                        .addBox(-3.5F, 14.50F, -2.1F, 7, 2, 1, new CubeDeformation(-0.2F)),
                PartPose.rotation(0.2617993877991494F, 0.0F, 0.0F));
        belt.addOrReplaceChild("bone11",
                CubeListBuilder.create()
                        .texOffs(8, 12)
                        .addBox(2.5F, 8.5F, -3.5F, 1, 4, 1),
                PartPose.ZERO);
        belt.addOrReplaceChild("bone12",
                CubeListBuilder.create()
                        .texOffs(8, 12)
                        .addBox(-3.5F, 8.5F, -3.5F, 1, 4, 1),
                PartPose.ZERO);
        belt.addOrReplaceChild("bone20",
                CubeListBuilder.create()
                        .texOffs(8, 12)
                        .addBox(-0.5F, 8.5F, 2.5F, 1, 4, 1),
                PartPose.ZERO);
        belt.addOrReplaceChild("bone21",
                CubeListBuilder.create()
                        .texOffs(8, 12)
                        .addBox(2.5F, 8.5F, 2.5F, 1, 4, 1),
                PartPose.ZERO);
        belt.addOrReplaceChild("bone22",
                CubeListBuilder.create()
                        .texOffs(8, 12)
                        .addBox(-3.5F, 8.5F, 2.5F, 1, 4, 1),
                PartPose.ZERO);
        belt.addOrReplaceChild("bone31",
                CubeListBuilder.create()
                        .texOffs(8, 12)
                        .addBox(4.5F, 8.5F, -2.0F, 1, 4, 1),
                PartPose.ZERO);
        belt.addOrReplaceChild("bone32",
                CubeListBuilder.create()
                        .texOffs(8, 12)
                        .addBox(4.5F, 8.5F, 1.0F, 1, 4, 1),
                PartPose.ZERO);
        belt.addOrReplaceChild("bone41",
                CubeListBuilder.create()
                        .texOffs(8, 12)
                        .addBox(-5.5F, 8.5F, -2.0F, 1, 4, 1),
                PartPose.ZERO);
        belt.addOrReplaceChild("bone42",
                CubeListBuilder.create()
                        .texOffs(8, 12)
                        .addBox(-5.5F, 8.5F, 1.0F, 1, 4, 1),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }
}
