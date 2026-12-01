package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.LichModeRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import com.Polarice3.Goety.utils.MathHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public class LichModeModel extends PlayerModel {
    public LichModeModel(ModelPart p_170821_) {
        super(p_170821_, false);
    }

    public static MeshDefinition createMesh(CubeDeformation p_170812_) {
        MeshDefinition meshdefinition = PlayerModel.createMesh(p_170812_, false);
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.getChild("body").addOrReplaceChild("jacket", CubeListBuilder.create().texOffs(16, 32).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F), PartPose.ZERO);
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(-5.0F, 2.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(5.0F, 2.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(-2.0F, 12.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(2.0F, 12.0F, 0.0F));
        return meshdefinition;
    }

    @Override
    public void setupAnim(AvatarRenderState state) {
        super.setupAnim(state);
        if (state instanceof LichModeRenderer.State lich) {
            this.jacket.visible = lich.hasLegs;
            this.rightLeg.visible = lich.hasLegs;
            this.leftLeg.visible = lich.hasLegs;
            if (!lich.hasLegs) {
                float tilt = Math.min(state.walkAnimationSpeed / 0.3F, 1.0F) * MathHelper.modelDegrees(40.0F)
                        + Mth.cos(state.ageInTicks * 0.09F) * 0.1F + 0.1F;
                this.rightLeg.xRot = tilt;
                this.leftLeg.xRot = tilt;
            }
        }
    }

    @Override
    public void translateToHand(AvatarRenderState state, HumanoidArm arm, PoseStack poses) {
        this.root().translateAndRotate(poses);
        ModelPart part = arm == HumanoidArm.RIGHT ? this.rightArm : this.leftArm;
        float offset = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        part.x += offset;
        part.translateAndRotate(poses);
        part.x -= offset;
    }
}
