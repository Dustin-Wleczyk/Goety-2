package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.animation.IceGolemAnimations;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class IceGolemModel extends EntityModel<IceGolemModel.State> {
	private final GoetyModelAnimations keyframes = new GoetyModelAnimations(this::root);

    private final ModelPart head;

	public IceGolemModel(ModelPart root) {
		super(root);
		this.head = root.getChild("body").getChild("head");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(45, 0).mirror().addBox(8.0F, -8.0F, -5.0F, 7.0F, 10.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(45, 0).addBox(-15.0F, -8.0F, -5.0F, 7.0F, 10.0F, 9.0F, new CubeDeformation(0.0F))
				.texOffs(0, 14).addBox(-8.0F, -9.0F, -7.0F, 16.0F, 20.0F, 13.0F, new CubeDeformation(0.0F))
				.texOffs(78, 38).addBox(-4.5F, 11.0F, -3.0F, 9.0F, 4.0F, 6.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, -7.0F, 0.0F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -3.0F, -7.0F));

		PartDefinition frost2 = head.addOrReplaceChild("frost2", CubeListBuilder.create().texOffs(45, 50).addBox(-4.0F, 0.0F, -6.0F, 8.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -8.0F, 0.0F));

		PartDefinition frost = body.addOrReplaceChild("frost", CubeListBuilder.create().texOffs(96, 51).addBox(-15.0F, -2.0F, -5.0F, 7.0F, 4.0F, 9.0F, new CubeDeformation(0.0F))
				.texOffs(96, 51).mirror().addBox(8.0F, -2.0F, -5.0F, 7.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(0, 47).addBox(-8.0F, -3.0F, -7.0F, 16.0F, 4.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, 0.0F));

		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-12.0F, -7.0F, 0.0F));

		PartDefinition upper_right = right_arm.addOrReplaceChild("upper_right", CubeListBuilder.create().texOffs(58, 19).mirror().addBox(-2.0F, -2.0F, -3.0F, 4.0F, 16.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 1.5F, 0.0F));

		PartDefinition bottom_right = right_arm.addOrReplaceChild("bottom_right", CubeListBuilder.create().texOffs(77, 0).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 16.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 13.5F, 0.0F));

		PartDefinition frost3 = bottom_right.addOrReplaceChild("frost3", CubeListBuilder.create().texOffs(73, 48).mirror().addBox(-4.0F, -4.0F, -4.0F, 8.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(12.0F, -7.0F, 0.0F));

		PartDefinition upper_left = left_arm.addOrReplaceChild("upper_left", CubeListBuilder.create().texOffs(58, 19).addBox(-2.0F, -2.0F, -3.0F, 4.0F, 16.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 1.5F, 0.0F));

		PartDefinition bottom_left = left_arm.addOrReplaceChild("bottom_left", CubeListBuilder.create().texOffs(77, 0).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 16.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 13.5F, 0.0F));

		PartDefinition frost4 = bottom_left.addOrReplaceChild("frost4", CubeListBuilder.create().texOffs(73, 48).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(102, 17).mirror().addBox(-3.5F, 0.0F, -4.0F, 6.0F, 16.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-4.0F, 8.0F, 0.0F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(102, 17).addBox(-2.5F, 0.0F, -4.0F, 6.0F, 16.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, 8.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 64);
	}

	@Override
	public void setupAnim(State state) {
		super.setupAnim(state);
		if (!state.dead){
			this.animateHeadLookTarget(state.yRot, state.xRot);
		}

		float groundSpeed = state.speed;
		this.keyframes.get(IceGolemAnimations.IDLE).apply(state.idleAnimationState, state.ageInTicks);
		this.keyframes.get(IceGolemAnimations.WALK).apply(state.walkAnimationState, state.ageInTicks, groundSpeed * 25);
		this.keyframes.get(IceGolemAnimations.ATTACK).apply(state.attackAnimationState, state.ageInTicks);
		this.keyframes.get(IceGolemAnimations.SMASH).apply(state.smashAnimationState, state.ageInTicks);
	}

	private void animateHeadLookTarget(float netHeadYaw, float headPitch) {
		this.head.yRot = netHeadYaw * ((float)Math.PI / 180F);
		this.head.xRot = headPitch * ((float)Math.PI / 180F);
	}

	public static class State extends LivingEntityRenderState {
		public boolean dead;
		public float speed;
		public boolean upgraded;
		public final AnimationState idleAnimationState = new AnimationState();
		public final AnimationState walkAnimationState = new AnimationState();
		public final AnimationState attackAnimationState = new AnimationState();
		public final AnimationState smashAnimationState = new AnimationState();
	}
}
