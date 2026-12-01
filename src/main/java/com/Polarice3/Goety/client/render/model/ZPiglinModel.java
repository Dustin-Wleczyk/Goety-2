package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

public class ZPiglinModel extends PlayerModel {
    public final ModelPart rightEar = this.head.getChild("right_ear");
    public final ModelPart leftEar = this.head.getChild("left_ear");

    public ZPiglinModel(ModelPart p_170810_) {
        super(p_170810_, false);
    }

    public static MeshDefinition createMesh(CubeDeformation p_170812_) {
        MeshDefinition meshdefinition = PlayerModel.createMesh(p_170812_, false);
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, p_170812_), PartPose.ZERO);
        PartDefinition partdefinition1 = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -8.0F, -4.0F, 10.0F, 8.0F, 8.0F, p_170812_).texOffs(31, 1).addBox(-2.0F, -4.0F, -5.0F, 4.0F, 4.0F, 1.0F, p_170812_).texOffs(2, 4).addBox(2.0F, -2.0F, -5.0F, 1.0F, 2.0F, 1.0F, p_170812_).texOffs(2, 0).addBox(-3.0F, -2.0F, -5.0F, 1.0F, 2.0F, 1.0F, p_170812_), PartPose.ZERO);
        partdefinition1.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(51, 6).addBox(0.0F, 0.0F, -2.0F, 1.0F, 5.0F, 4.0F, p_170812_), PartPose.offsetAndRotation(4.5F, -6.0F, 0.0F, 0.0F, 0.0F, (-(float)Math.PI / 6F)));
        partdefinition1.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(39, 6).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 5.0F, 4.0F, p_170812_), PartPose.offsetAndRotation(-4.5F, -6.0F, 0.0F, 0.0F, 0.0F, ((float)Math.PI / 6F)));
        partdefinition1.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        return meshdefinition;
    }

    public static LayerDefinition createBodyLayer(){
        return LayerDefinition.create(createMesh(CubeDeformation.NONE), 64, 64);
    }

    @Override
    public void setupAnim(AvatarRenderState avatar) {
        super.setupAnim(avatar);
        State state = (State) avatar;
        float motion = state.ageInTicks * 0.1F + state.walkAnimationPos * 0.5F;
        float amplitude = 0.08F + state.walkAnimationSpeed * 0.4F;
        this.rightEar.zRot = (float) Math.PI / 6.0F + Mth.cos(motion) * amplitude;
        this.leftEar.zRot = -(float) Math.PI / 6.0F - Mth.cos(motion * 1.2F) * amplitude;
        float swing = Mth.sin(state.swingAnimation * (float) Math.PI);
        float ease = Mth.sin((1.0F - (1.0F - state.swingAnimation) * (1.0F - state.swingAnimation)) * (float) Math.PI);
        this.rightArm.zRot = 0.0F;
        this.leftArm.zRot = 0.0F;
        this.rightArm.yRot = -(0.1F - swing * 0.6F);
        this.leftArm.yRot = 0.1F - swing * 0.6F;
        float armPitch = -(float) Math.PI / (state.aggressive ? 1.5F : 2.25F);
        this.rightArm.xRot = armPitch + swing * 1.2F - ease * 0.4F;
        this.leftArm.xRot = armPitch + swing * 1.2F - ease * 0.4F;
        AnimationUtils.bobArms(this.rightArm, this.leftArm, state.ageInTicks);
    }

    public static final class State extends AvatarRenderState {
        public boolean aggressive;
        public boolean brute;
        public boolean bands;
    }
}
