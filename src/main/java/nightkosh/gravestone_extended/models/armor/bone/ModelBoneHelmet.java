package nightkosh.gravestone_extended.models.armor.bone;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.item.equipment.ArmorType;

public final class ModelBoneHelmet {
    public static final ModelLayerLocation LAYER = BoneArmorExtension.layer(ArmorType.HELMET);

    private ModelBoneHelmet() {
    }

    public static LayerDefinition createLayerDefinition() {
        var mesh = BoneArmorExtension.emptyMesh();
        var root = mesh.getRoot();

        var skull = root.getChild("head")
                .addOrReplaceChild("skull",
                        CubeListBuilder.create()
                                .texOffs(0, 0)
                                .addBox(-4.5F, -9.0F, -4.5F, 9, 7, 9),
                        PartPose.ZERO);
        skull.addOrReplaceChild("teeth",
                CubeListBuilder.create()
                        .texOffs(31, 0)
                        .addBox(-2.5F, -2.0F, -4.5F, 5, 2, 1),
                PartPose.ZERO);
        skull.addOrReplaceChild("hornLeft11",
                CubeListBuilder.create()
                        .texOffs(40, 17)
                        .addBox(4.4F, -7.1F, 2.5F, 3, 3, 3),
                PartPose.rotation(0.2617993877991494F, 0.0F, 0.0F));
        skull.addOrReplaceChild("hornLeft12",
                CubeListBuilder.create()
                        .texOffs(50, 15)
                        .addBox(1.5F, -6.6F, 6.9F, 5, 2, 2),
                PartPose.rotation(0.36425021489121656F, 0.7285004297824331F, 0.24609142453120048F));
        skull.addOrReplaceChild("hornLeft13",
                CubeListBuilder.create()
                        .texOffs(54, 19)
                        .addBox(9.8F, -6.1F, -2.1F, 1, 1, 4),
                PartPose.rotation(0.2617993877991494F, 0.0F, 0.0F));
        skull.addOrReplaceChild("hornRight11",
                CubeListBuilder.create()
                        .texOffs(40, 17)
                        .addBox(-7.5F, -7.1F, 2.5F, 3, 3, 3),
                PartPose.rotation(0.2617993877991494F, 0.0F, 0.0F));
        skull.addOrReplaceChild("hornRight12",
                CubeListBuilder.create()
                        .texOffs(50, 15)
                        .addBox(-6.8F, -6.5F, 6.9F, 5, 2, 2),
                PartPose.rotation(0.36425021489121656F, -0.7285004297824331F, -0.24609142453120048F));
        skull.addOrReplaceChild("hornRight13",
                CubeListBuilder.create()
                        .texOffs(54, 19)
                        .addBox(-11.0F, -6.1F, -2.3F, 1, 1, 4),
                PartPose.rotation(0.2617993877991494F, 0.0F, 0.0F));
        skull.addOrReplaceChild("hornLeft21",
                CubeListBuilder.create()
                        .texOffs(52, 0)
                        .addBox(0.9F, -11.3F, 1.8F, 3, 4, 3),
                PartPose.rotation(0.7853981633974483F, 0.0F, 0.0F));
        skull.addOrReplaceChild("hornLeft22",
                CubeListBuilder.create()
                        .texOffs(43, 0)
                        .addBox(1.4F, -13.55F, -6.6F, 2, 4, 2),
                PartPose.ZERO);
        skull.addOrReplaceChild("hornLeft23",
                CubeListBuilder.create()
                        .texOffs(32, 4)
                        .addBox(1.9F, -12.6F, -11.3F, 1, 3, 1),
                PartPose.rotation(-0.4363323129985824F, 0.0F, 0.0F));
        skull.addOrReplaceChild("hornRight21",
                CubeListBuilder.create()
                        .texOffs(52, 0)
                        .addBox(-3.8F, -11.3F, 1.8F, 3, 4, 3),
                PartPose.rotation(0.7853981633974483F, 0.0F, 0.0F));
        skull.addOrReplaceChild("hornRight22",
                CubeListBuilder.create()
                        .texOffs(43, 0)
                        .addBox(-3.3F, -13.55F, -6.6F, 2, 4, 2),
                PartPose.ZERO);
        skull.addOrReplaceChild("hornRight23",
                CubeListBuilder.create()
                        .texOffs(32, 4)
                        .addBox(-2.8F, -12.6F, -11.3F, 1, 3, 1),
                PartPose.rotation(-0.4363323129985824F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }
}
