package com.example.verity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class VerityModel extends EntityModel<VerityEntity> {

    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(VerityMod.MODID, "verity"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public VerityModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // Round-ish body: one 8x8x8 cube, bottom at y=16
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        // Arms hang from the sides, pivot at the shoulder
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(0, 16)
                        .addBox(0.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(4.0F, 10.0F, 0.0F));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(0, 16)
                        .addBox(-2.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(-4.0F, 10.0F, 0.0F));
        // Legs hang from the bottom of the body, pivot at the hip
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(8, 16)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(2.0F, 16.0F, 0.0F));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(8, 16)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(-2.0F, 16.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(VerityEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.body.yRot = netHeadYaw * ((float) Math.PI / 180F);

        // Walk cycle: legs and arms swing in opposite phases, scaled by how fast it moves
        float cycle = limbSwing * 0.6662F;
        float swing = limbSwingAmount;
        this.leftLeg.xRot = Mth.cos(cycle) * 1.4F * swing;
        this.rightLeg.xRot = Mth.cos(cycle + (float) Math.PI) * 1.4F * swing;
        this.leftArm.xRot = Mth.cos(cycle + (float) Math.PI) * 1.0F * swing;
        this.rightArm.xRot = Mth.cos(cycle) * 1.0F * swing;

        // Idle: arms sway slightly when standing still
        float idle = Mth.cos(ageInTicks * 0.09F) * 0.05F;
        this.leftArm.zRot = idle + 0.05F * (1.0F - swing);
        this.rightArm.zRot = -idle - 0.05F * (1.0F - swing);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
