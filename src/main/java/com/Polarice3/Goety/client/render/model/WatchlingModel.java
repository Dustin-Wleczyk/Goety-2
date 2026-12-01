package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.animation.WatchlingAnimations;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class WatchlingModel extends EntityModel<WatchlingModel.State> {
	private final GoetyModelAnimations keyframes = new GoetyModelAnimations(this::root);

    private final ModelPart head;

	public WatchlingModel(ModelPart root) {
		super(root);
        ModelPart watchling = root.getChild("watchling");
        ModelPart body = watchling.getChild("body");
		this.head = body.getChild("head");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition watchling = partdefinition.addOrReplaceChild("watchling", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body = watchling.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16).addBox(-5.5F, -15.5F, -3.0F, 11.0F, 15.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -18.5F, 0.0F, 0.0873F, 0.0F, 0.0F));

		PartDefinition eyes2 = body.addOrReplaceChild("eyes2", CubeListBuilder.create(), PartPose.offset(0.0F, -8.0F, 0.0F));

		PartDefinition eye9 = eyes2.addOrReplaceChild("eye9", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, -4.0F, -3.1F));

		PartDefinition eye10 = eyes2.addOrReplaceChild("eye10", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, -2.0F, -3.1F));

		PartDefinition eye11 = eyes2.addOrReplaceChild("eye11", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, 4.0F, -3.1F));

		PartDefinition eye12 = eyes2.addOrReplaceChild("eye12", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.0F, 3.1F, 0.0F, 3.1416F, 0.0F));

		PartDefinition eye13 = eyes2.addOrReplaceChild("eye13", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, 1.0F, 3.1F, 0.0F, 3.1416F, 0.0F));

		PartDefinition eye14 = eyes2.addOrReplaceChild("eye14", CubeListBuilder.create(), PartPose.offset(2.0F, 5.0F, 3.1F));

		PartDefinition cube_r1 = eye14.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(34, 0).addBox(-4.0F, -1.0F, -1.0F, 4.0F, 29.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.5F, -14.5F, -1.0F, -0.2182F, 0.0F, 0.0F));

		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(48, 29).addBox(0.0F, -2.0F, -2.0F, 4.0F, 29.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.5F, -13.5F, 0.0F, -0.0436F, 0.0F, -0.0873F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -8.0F, -4.0F, 9.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -15.5F, 0.0F));

		PartDefinition eyes = head.addOrReplaceChild("eyes", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition eye1 = eyes.addOrReplaceChild("eye1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, -5.5F, -4.1F));

		PartDefinition eye2 = eyes.addOrReplaceChild("eye2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(3.0F, -2.5F, -4.1F));

		PartDefinition eye3 = eyes.addOrReplaceChild("eye3", CubeListBuilder.create().texOffs(0, -3).addBox(0.0F, -0.5F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.6F, -6.5F, 2.5F));

		PartDefinition eye4 = eyes.addOrReplaceChild("eye4", CubeListBuilder.create().texOffs(0, -3).addBox(0.0F, -0.5F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.6F, -1.5F, -0.5F));

		PartDefinition eye5 = eyes.addOrReplaceChild("eye5", CubeListBuilder.create(), PartPose.offset(-3.0F, -5.5F, 4.1F));

		PartDefinition cube_r2 = eye5.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition eye6 = eyes.addOrReplaceChild("eye6", CubeListBuilder.create(), PartPose.offset(3.0F, -2.5F, 4.1F));

		PartDefinition cube_r3 = eye6.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition eye7 = eyes.addOrReplaceChild("eye7", CubeListBuilder.create(), PartPose.offset(4.6F, -6.5F, 0.5F));

		PartDefinition cube_r4 = eye7.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(0, -3).addBox(0.0F, -0.5F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition eye8 = eyes.addOrReplaceChild("eye8", CubeListBuilder.create(), PartPose.offset(4.6F, -1.5F, 2.5F));

		PartDefinition cube_r5 = eye8.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(0, -3).addBox(0.0F, -0.5F, -1.5F, 0.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));

		PartDefinition right_leg = watchling.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 43).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 19.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, -19.0F, 0.0F, -0.0436F, 0.0F, 0.0873F));

		PartDefinition left_leg = watchling.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(8, 43).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 19.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(2.0F, -19.0F, 0.0F, 0.0436F, 0.0F, -0.0436F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	@Override
	public void setupAnim(State state) {
		super.setupAnim(state);
		if (!state.dead){
			this.animateHeadLookTarget(state.yRot, state.xRot);
		}
		this.keyframes.get(WatchlingAnimations.BLINK).apply(state.blinkAnimationState, state.ageInTicks);
		this.keyframes.get(WatchlingAnimations.IDLE).apply(state.idleAnimationState, state.ageInTicks);
		if (state.walking) {
			this.keyframes.get(WatchlingAnimations.WALK).applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.5F, 20.0F);
		}
		this.keyframes.get(WatchlingAnimations.SWING).apply(state.attackAnimationState, state.ageInTicks);
		this.keyframes.get(WatchlingAnimations.SMASH).apply(state.smashAnimationState, state.ageInTicks);
		this.keyframes.get(WatchlingAnimations.TELEPORT_OUT).apply(state.teleportOutAnimationState, state.ageInTicks);
		this.keyframes.get(WatchlingAnimations.TELEPORT_IN).apply(state.teleportInAnimationState, state.ageInTicks);
	}

	private void animateHeadLookTarget(float netHeadYaw, float headPitch) {
		this.head.yRot = netHeadYaw * ((float)Math.PI / 180F);
		this.head.xRot = headPitch * ((float)Math.PI / 180F);
	}

	public static class State extends LivingEntityRenderState {
		public boolean dead;
		public boolean walking;
		public boolean servant;
		public final AnimationState blinkAnimationState = new AnimationState();
		public final AnimationState idleAnimationState = new AnimationState();

		public final AnimationState attackAnimationState = new AnimationState();
		public final AnimationState smashAnimationState = new AnimationState();
		public final AnimationState teleportOutAnimationState = new AnimationState();
		public final AnimationState teleportInAnimationState = new AnimationState();
	}
}
