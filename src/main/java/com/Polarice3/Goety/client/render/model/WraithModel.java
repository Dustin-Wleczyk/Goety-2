package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.animation.WraithAnimations;
import com.Polarice3.Goety.utils.MathHelper;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;

public class WraithModel extends EntityModel<WraithModel.State> {
    private final GoetyModelAnimations keyframes = new GoetyModelAnimations(this::root);
    private final ModelPart Ghost;
    private final ModelPart head;
    private final ModelPart RightArm;
    private final ModelPart RightBone;
    private final ModelPart LeftArm;
    private final ModelPart LeftBone;
    private final ModelPart body;
    private final ModelPart robe;

    public WraithModel(ModelPart root) {
        super(root);
        this.Ghost = root.getChild("Ghost");
        this.head = this.Ghost.getChild("head");
        this.RightArm = this.Ghost.getChild("right_arm");
        this.RightBone = this.RightArm.getChild("right_bone");
        this.LeftArm = this.Ghost.getChild("left_arm");
        this.LeftBone = this.LeftArm.getChild("left_bone");
        this.body = this.Ghost.getChild("body");
        this.robe = this.body.getChild("robe");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();


        PartDefinition Ghost = partdefinition.addOrReplaceChild("Ghost", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition head = Ghost.addOrReplaceChild("head", CubeListBuilder.create().texOffs(2, 3).addBox(-3.0F, -7.0F, -2.0F, 6.0F, 7.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -24.0F, -1.0F));

        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -3.0F, 8.0F, 12.0F, 8.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, 1.0F, 0.0F));

        PartDefinition hat_r1 = hat.addOrReplaceChild("hat_r1", CubeListBuilder.create().texOffs(0, 51).addBox(-5.0F, -4.7F, -0.6F, 10.0F, 4.0F, 9.0F, new CubeDeformation(-0.75F)), PartPose.offsetAndRotation(0.0F, -5.3F, 2.6F, -0.6981F, 0.0F, 0.0F));

        PartDefinition right_arm = Ghost.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-6.0F, -22.0F, 0.0F));

        PartDefinition right_robe = right_arm.addOrReplaceChild("right_robe", CubeListBuilder.create().texOffs(0, 33).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 14.0F, 4.0F, new CubeDeformation(-0.01F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition right_bone = right_arm.addOrReplaceChild("right_bone", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-0.5F, -2.0F, -0.5F, 1.0F, 12.0F, 1.0F, new CubeDeformation(-0.01F)).mirror(false), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition left_arm = Ghost.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(6.0F, -22.0F, 0.0F));

        PartDefinition left_robe = left_arm.addOrReplaceChild("left_robe", CubeListBuilder.create().texOffs(16, 33).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 14.0F, 4.0F, new CubeDeformation(-0.01F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition left_bone = left_arm.addOrReplaceChild("left_bone", CubeListBuilder.create().texOffs(0, 16).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 12.0F, 1.0F, new CubeDeformation(-0.01F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition body = Ghost.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, -24.0F, 0.0F));

        PartDefinition ribs = body.addOrReplaceChild("ribs", CubeListBuilder.create().texOffs(8, 17).addBox(-3.0F, 0.0F, -4.0F, 6.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition spine = body.addOrReplaceChild("spine", CubeListBuilder.create().texOffs(0, 16).addBox(-0.5F, -1.0F, -1.5F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition robe = body.addOrReplaceChild("robe", CubeListBuilder.create().texOffs(35, 34).addBox(-4.0F, -1.0F, -2.0F, 8.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(State state) {
        super.setupAnim(state);
        this.keyframes.get(WraithAnimations.ATTACK).apply(state.attackAnimationState, state.ageInTicks);
        this.keyframes.get(WraithAnimations.PUKE).apply(state.breathingAnimationState, state.ageInTicks);
        this.keyframes.get(WraithAnimations.TELEPORT_OUT).apply(state.postTeleportAnimationState, state.ageInTicks);
        this.keyframes.get(WraithAnimations.ACID).apply(state.acidAnimationState, state.ageInTicks);
        if (!state.firing && !state.breathing && !state.postTeleport) {
            if (state.teleporting) {
                float f7 = Mth.sin(((float) (state.teleportTime - 20) - state.partialTeleportTime) / 20.0F * (float) Math.PI * 0.25F);
                this.head.xRot = (((float) Math.PI) * f7) + 2.0F;
                this.RightArm.xRot = ((float) Math.PI) * f7;
                this.LeftArm.xRot = ((float) Math.PI) * f7;
                this.Ghost.y += (((float) Math.PI) * f7) * 5.0F;
            } else {
                float f = state.ageInTicks * 0.0025F;
                if (state.moving){
                    f *= 2.0F;
                }
                this.Ghost.y = Mth.sin(f * 40.0F) + 24.0F;
                float f4 = Math.min(state.walkAnimationSpeed / 0.3F, 1.0F);
                this.robe.xRot = f4 * MathHelper.modelDegrees(40.0F);
                this.robe.xRot += Mth.cos(state.ageInTicks * 0.09F) * 0.1F + 0.1F;
                this.head.yRot = state.yRot * ((float)Math.PI / 180F);
                float f5 = Math.min(state.walkAnimationSpeed / 2.0F, 1.0F);
                float degrees;
                if (state.lookingAtTarget) {
                    degrees = 0.0F;
                } else {
                    degrees = MathHelper.modelDegrees(10.0F) - f5;
                }
                this.head.xRot = state.xRot * ((float) Math.PI / 180F) + degrees;
                animateArms(this.LeftArm, this.RightArm, state.walkAnimationSpeed, state.ageInTicks);
                this.RightBone.xRot = -MathHelper.modelDegrees(12.5F);
                this.LeftBone.xRot = -MathHelper.modelDegrees(12.5F);
            }
        } else if (state.breathing){
            this.Ghost.yRot = state.yRot * ((float)Math.PI / 180F);
            this.Ghost.xRot = state.xRot * ((float)Math.PI / 180F);
        }
    }

    public static void animateArms(ModelPart leftArm, ModelPart rightArm, float attackTime, float ageInTicks) {
        rightArm.zRot = Math.min(attackTime / 0.9F, 1.0F);
        leftArm.zRot = -Math.min(attackTime / 0.9F, 1.0F);
        rightArm.yRot = -(0.1F - 0 * 0.6F);
        leftArm.yRot = 0.1F - 0 * 0.6F;
        float f2 = -MathHelper.modelDegrees(40.0F);
        rightArm.xRot = f2;
        leftArm.xRot = f2;
        AnimationUtils.bobArms(rightArm, leftArm, ageInTicks);
    }

    public static final class State extends LivingEntityRenderState {
        public boolean firing;
        public boolean breathing;
        public boolean postTeleport;
        public boolean teleporting;
        public boolean moving;
        public boolean lookingAtTarget;
        public boolean interested;
        public boolean showBands;
        public float teleportTime;
        public float partialTeleportTime;
        public float animationProgress;
        public final AnimationState attackAnimationState = new AnimationState();
        public final AnimationState breathingAnimationState = new AnimationState();
        public final AnimationState postTeleportAnimationState = new AnimationState();
        public final AnimationState acidAnimationState = new AnimationState();
    }
}
