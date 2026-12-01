package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.animation.SquallGolemAnimations;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.entity.AnimationState;

public class SquallGolemModel extends EntityModel<SquallGolemModel.State> {
	private final GoetyModelAnimations keyframes = new GoetyModelAnimations(this::root);
	private final ModelPart golem;
	private final ModelPart head;
	private final ModelPart body;
	private final ModelPart pelvis;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightFan;
	private final ModelPart leftFan;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public SquallGolemModel(ModelPart root) {
		super(root);
		this.golem = root.getChild("golem");
		this.body = this.golem.getChild("body");
		this.pelvis = this.body.getChild("pelvis");
		this.head = this.body.getChild("head");
		this.rightArm = this.body.getChild("right_arm");
		this.leftArm = this.body.getChild("left_arm");
		this.rightFan = this.body.getChild("right_fan_base").getChild("right_fan");
		this.leftFan = this.body.getChild("left_fan_base").getChild("left_fan");
		this.rightLeg = this.golem.getChild("right_leg");
		this.leftLeg = this.golem.getChild("left_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition golem = partdefinition.addOrReplaceChild("golem", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body = golem.addOrReplaceChild("body", CubeListBuilder.create().texOffs(1, 23).addBox(-15.0F, -11.0F, -7.0F, 30.0F, 22.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -30.0F, 0.0F));

		PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(89, 0).addBox(-6.5F, 0.5F, -4.0F, 7.0F, 35.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(89, 43).addBox(-6.5F, 31.5F, 4.0F, 7.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-15.5F, -5.5F, 0.0F));

		PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(89, 53).addBox(-0.5F, 0.5F, -4.0F, 7.0F, 35.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(89, 96).addBox(-0.5F, 31.5F, 4.0F, 7.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(15.5F, -5.5F, 0.0F));

		PartDefinition right_fan_base = body.addOrReplaceChild("right_fan_base", CubeListBuilder.create().texOffs(42, 4).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-12.0F, -12.0F, -4.0F));

		PartDefinition right_fan = right_fan_base.addOrReplaceChild("right_fan", CubeListBuilder.create().texOffs(66, 11).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition right_blades = right_fan.addOrReplaceChild("right_blades", CubeListBuilder.create().texOffs(74, 0).mirror().addBox(-6.0F, -11.0F, 0.0F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(74, 9).addBox(1.0F, -11.0F, 0.0F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cube_r1 = right_blades.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(74, 9).addBox(1.0F, -11.0F, 0.0F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(74, 0).mirror().addBox(-6.0F, -11.0F, 0.0F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition left_fan_base = body.addOrReplaceChild("left_fan_base", CubeListBuilder.create().texOffs(58, 4).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(12.0F, -12.0F, -4.0F));

		PartDefinition left_fan = left_fan_base.addOrReplaceChild("left_fan", CubeListBuilder.create().texOffs(66, 11).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition left_blades = left_fan.addOrReplaceChild("left_blades", CubeListBuilder.create().texOffs(74, 9).mirror().addBox(-6.0F, -11.0F, 0.0F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(74, 0).addBox(1.0F, -11.0F, 0.0F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition cube_r2 = left_blades.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(74, 9).addBox(1.0F, -11.0F, 0.0F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.0F))
		.texOffs(74, 0).mirror().addBox(-6.0F, -11.0F, 0.0F, 5.0F, 9.0F, 0.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -6.0F, -10.0F, 16.0F, 13.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(75, 21).addBox(-1.0F, -6.0F, -12.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -5.0F, -7.0F));

		PartDefinition nose = head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(52, 13).addBox(-2.0F, 3.0F, -13.0F, 4.0F, 7.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition pelvis = body.addOrReplaceChild("pelvis", CubeListBuilder.create().texOffs(0, 59).addBox(-7.0F, 0.0F, -5.0F, 14.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 11.0F, 0.0F));

		PartDefinition right_leg = golem.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 73).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 15.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(-7.0F, -15.0F, 0.0F));

		PartDefinition left_leg = golem.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(32, 73).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 15.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(7.0F, -15.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	public static final class State extends LivingEntityRenderState {
		public final AnimationState idle = new AnimationState();
		public final AnimationState alert = new AnimationState();
		public final AnimationState walk = new AnimationState();
		public final AnimationState attack = new AnimationState();
		public final AnimationState activate = new AnimationState();
		public final AnimationState deactivate = new AnimationState();
		public final AnimationState off = new AnimationState();
		public float groundSpeed;
		public boolean lookAtTarget;
		public boolean fansRunning;
		public boolean aggressive;
		public boolean friendlyTexture;
	}

	@Override
	public void setupAnim(State state) {
		super.setupAnim(state);
		if (state.lookAtTarget) {
			this.head.yRot = state.yRot * ((float) Math.PI / 180.0F);
			this.head.xRot = state.xRot * ((float) Math.PI / 180.0F);
		}

		float age = state.ageInTicks;
		this.keyframes.get(SquallGolemAnimations.IDLE).apply(state.idle, age);
		this.keyframes.get(SquallGolemAnimations.ALERT).apply(state.alert, age);
		this.keyframes.get(SquallGolemAnimations.WALK).apply(state.walk, age, state.groundSpeed * 20);
		this.keyframes.get(SquallGolemAnimations.ATTACK).apply(state.attack, age);
		this.keyframes.get(SquallGolemAnimations.ACTIVATE).apply(state.activate, age);
		this.keyframes.get(SquallGolemAnimations.DEACTIVATE).apply(state.deactivate, age);
		this.keyframes.get(SquallGolemAnimations.OFF).apply(state.off, age);
		float speed = 0.0F;
		if (state.fansRunning) {
			speed = state.aggressive ? age : age / 2.0F;
		}
		this.rightFan.yRot -= speed;
		this.leftFan.yRot = speed;
	}
}
