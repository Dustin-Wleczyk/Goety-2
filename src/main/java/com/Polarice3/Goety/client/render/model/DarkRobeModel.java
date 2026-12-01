package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.model.geom.LayerDefinitions;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class DarkRobeModel extends HumanoidModel<HumanoidRenderState> {
    private final ModelPart cape;

    public DarkRobeModel(ModelPart root) {
        super(root);
        this.cape = root.getChild("cape");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = HumanoidModel.createMesh(LayerDefinitions.OUTER_ARMOR_DEFORMATION, 0.5F);
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 24.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.75F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        head.addOrReplaceChild("head_r1", CubeListBuilder.create().texOffs(40, 58).addBox(-4.0F, -2.71F, 0.63F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.75F)), PartPose.offsetAndRotation(0.0F, -5.5F, 3.5F, -0.3927F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(24, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.3F)), PartPose.offset(-5.0F, 2.0F, 0.0F));

        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(24, 16).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.3F)).mirror(false), PartPose.offset(5.0F, 2.0F, 0.0F));

        partdefinition.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(44, 15).addBox(-4.5F, 0.0F, -1.0F, 9.0F, 20.0F, 1.0F, new CubeDeformation(0.0F), 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    public static LayerDefinition createGrandRobeLayer() {
        MeshDefinition meshdefinition = HumanoidModel.createMesh(LayerDefinitions.OUTER_ARMOR_DEFORMATION, 0.5F);
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 24.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.75F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        head.addOrReplaceChild("head_r1", CubeListBuilder.create().texOffs(40, 58).addBox(-4.0F, -2.71F, 0.63F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.75F)), PartPose.offsetAndRotation(0.0F, -5.5F, 3.5F, -0.3927F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(24, 16).mirror().addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.3F)).mirror(false)
                .texOffs(40, 36).addBox(-5.75F, -2.5F, -2.5F, 7.0F, 4.0F, 5.0F, new CubeDeformation(0.3F))
                .texOffs(24, 32).addBox(-3.5F, -1.55F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.5F)), PartPose.offset(-5.0F, 2.0F, 0.0F));

        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(24, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.3F))
                .texOffs(40, 36).mirror().addBox(-1.25F, -2.5F, -2.5F, 7.0F, 4.0F, 5.0F, new CubeDeformation(0.3F)).mirror(false)
                .texOffs(24, 32).mirror().addBox(-0.5F, -1.55F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.5F)).mirror(false), PartPose.offset(5.0F, 2.0F, 0.0F));

        partdefinition.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(44, 15).addBox(-4.5F, 0.0F, -1.0F, 9.0F, 20.0F, 1.0F, new CubeDeformation(0.0F), 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        super.setupAnim(state);
        boolean visible = !state.isInvisible;
        this.head.visible = visible;
        this.hat.visible = false;
        this.body.visible = visible;
        this.leftArm.visible = visible;
        this.rightArm.visible = visible;
        this.leftLeg.visible = false;
        this.rightLeg.visible = false;
        this.cape.visible = false;
    }


    public ModelPart cape() {
        return this.cape;
    }
}
