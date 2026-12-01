package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.animation.MinistrosityAnimations;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class MinistrosityModel extends EntityModel<MinistrosityModel.State> {
	private final GoetyModelAnimations keyframes = new GoetyModelAnimations(this::root);

	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart eyes;
	private final ModelPart left_arm;
	private final ModelPart right_arm;
	private final ModelPart right_leg;
	private final ModelPart left_leg;

	public MinistrosityModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = this.body.getChild("head");
		this.eyes = this.head.getChild("eyes");
		this.left_arm = this.body.getChild("left_arm");
		this.right_arm = this.body.getChild("right_arm");
		this.right_leg = root.getChild("right_leg");
		this.left_leg = root.getChild("left_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 13).addBox(-3.5F, -6.0F, -3.25F, 7.0F, 6.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(43, 7).addBox(-3.5F, -3.0F, -3.25F, 7.0F, 0.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 20.75F, -0.25F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -6.0F, -7.0F, 7.0F, 6.0F, 7.0F, new CubeDeformation(0.0F))
		.texOffs(43, 0).addBox(-3.5F, -2.0F, -7.0F, 7.0F, 0.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.0F, 3.75F, -0.2182F, 0.0F, 0.0F));

		PartDefinition eyes = head.addOrReplaceChild("eyes", CubeListBuilder.create().texOffs(0, 1).addBox(2.5F, -2.0F, -7.0F, 1.0F, 1.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(0, 1).addBox(-3.5F, -2.0F, -7.0F, 1.0F, 1.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-1.0F, -4.0F, -7.0F, 2.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -0.1F));

		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(28, 0).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(28, 18).addBox(-1.5F, 5.0F, -2.0F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5F, -3.5F, 0.0F, 0.0F, 0.0F, -0.9599F));

		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(28, 9).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(28, 23).addBox(-1.5F, 5.0F, -2.0F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.5F, -3.5F, 0.0F, 0.0F, 0.0F, 0.9599F));

		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(50, 22).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 20.0F, 0.0F));

		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(50, 14).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 20.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 32);
	}

	@Override
	public void setupAnim(State state) {
		super.setupAnim(state);
		this.keyframes.get(MinistrosityAnimations.IDLE).apply(state.idleAnimationState, state.ageInTicks);
		this.keyframes.get(MinistrosityAnimations.SIT).apply(state.sitAnimationState, state.ageInTicks);
		this.keyframes.get(MinistrosityAnimations.ATTACK).apply(state.attackAnimationState, state.ageInTicks);
		this.keyframes.get(MinistrosityAnimations.WALK).applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 1.0F, 2.5F);
	}

	public static class State extends LivingEntityRenderState {
		public final AnimationState idleAnimationState = new AnimationState();
		public final AnimationState sitAnimationState = new AnimationState();
		public final AnimationState attackAnimationState = new AnimationState();
	}
}
