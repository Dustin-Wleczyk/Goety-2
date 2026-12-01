package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.animation.RedstoneMonstrosityAnimations;
import net.minecraft.client.model.EntityModel;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class RedstoneMonstrosityModel extends EntityModel<RedstoneMonstrosityModel.State> {
	private final GoetyModelAnimations keyframes = new GoetyModelAnimations(this::root);
	private final ModelPart monstrosity;
	private final ModelPart head;
	private final ModelPart eyes;

	public RedstoneMonstrosityModel(ModelPart root) {
		super(root);
		this.monstrosity = root.getChild("monstrosity");
		this.head = this.monstrosity.getChild("upper").getChild("head");
		this.eyes = this.head.getChild("top").getChild("eyes");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition monstrosity = partdefinition.addOrReplaceChild("monstrosity", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition upper = monstrosity.addOrReplaceChild("upper", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -36.0F, 0.0F, 0.1309F, 0.0F, 0.0F));

		PartDefinition body = upper.addOrReplaceChild("body", CubeListBuilder.create().texOffs(1, 52).addBox(-37.0F, -57.0F, -14.5F, 74.0F, 57.0F, 30.0F, new CubeDeformation(0.0F))
				.texOffs(179, 41).addBox(-14.0F, -51.0F, 15.5F, 28.0F, 16.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition head = upper.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -28.0F, -15.0F, -0.1309F, 0.0F, 0.0F));

		PartDefinition top = head.addOrReplaceChild("top", CubeListBuilder.create().texOffs(0, 0).addBox(-14.0F, -25.0F, -20.0F, 28.0F, 31.0F, 21.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -1.0F));

		PartDefinition right_horn = top.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(196, 0).addBox(-7.25F, 0.5F, -6.5F, 20.0F, 13.0F, 13.0F, new CubeDeformation(0.0F))
				.texOffs(262, 0).addBox(-7.25F, -14.5F, -6.5F, 9.0F, 15.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offset(-26.75F, -23.5F, -8.5F));

		PartDefinition left_horn = top.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(446, 0).addBox(-12.75F, 0.5F, -6.5F, 20.0F, 13.0F, 13.0F, new CubeDeformation(0.0F))
				.texOffs(306, 0).addBox(-1.75F, -14.5F, -6.5F, 9.0F, 15.0F, 13.0F, new CubeDeformation(0.0F)), PartPose.offset(26.75F, -23.5F, -8.5F));

		PartDefinition eyes = top.addOrReplaceChild("eyes", CubeListBuilder.create().texOffs(0, 14).addBox(-14.0F, -6.0F, -20.5F, 4.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
				.texOffs(0, 14).addBox(10.25F, -6.0F, -20.5F, 4.0F, 4.0F, 0.0F, new CubeDeformation(0.0F))
				.texOffs(0, 18).addBox(-2.0F, -9.0F, -20.5F, 6.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition bottom = head.addOrReplaceChild("bottom", CubeListBuilder.create().texOffs(98, 0).addBox(-14.0F, 0.0F, -20.0F, 28.0F, 10.0F, 21.0F, new CubeDeformation(0.0F))
				.texOffs(77, 31).addBox(-14.0F, 7.0F, -20.0F, 28.0F, 0.0F, 21.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.1745F, 0.0F, -0.1745F));

		PartDefinition right_arm = upper.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(-38.0F, -44.0F, -0.5F, -0.1595F, -0.2933F, 0.0843F));

		PartDefinition right_shoulder = right_arm.addOrReplaceChild("right_shoulder", CubeListBuilder.create().texOffs(257, 28).addBox(-36.0F, -12.0F, -13.5F, 37.0F, 23.0F, 27.0F, new CubeDeformation(0.0F))
				.texOffs(358, 0).addBox(-19.0F, -35.0F, -13.5F, 20.0F, 23.0F, 27.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 8.0F, 0.0F));

		PartDefinition right_middle = right_shoulder.addOrReplaceChild("right_middle", CubeListBuilder.create().texOffs(209, 78).addBox(-11.0F, 3.0F, -13.0F, 22.0F, 22.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-18.0F, 8.0F, 4.5F, -0.1299F, 0.0226F, 0.0843F));

		PartDefinition right_hand = right_middle.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(182, 116).addBox(-14.5F, -1.0F, -13.5F, 29.0F, 20.0F, 27.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5F, 26.0F, -4.5F, -0.3054F, 0.0F, 0.0F));

		PartDefinition r_finger_s = right_hand.addOrReplaceChild("r_finger_s", CubeListBuilder.create().texOffs(182, 163).addBox(-1.5F, 1.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.0F, 18.0F, 4.0F, 0.0F, 0.0F, -0.1309F));

		PartDefinition r_finger_n = right_hand.addOrReplaceChild("r_finger_n", CubeListBuilder.create().texOffs(182, 163).addBox(-1.5F, 1.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.0F, 18.0F, -5.0F, 0.0F, 0.0F, 0.3054F));

		PartDefinition r_thumb = right_hand.addOrReplaceChild("r_thumb", CubeListBuilder.create().texOffs(198, 163).addBox(-1.5F, 1.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.0F, 18.0F, 1.0F, 0.0F, 0.0F, -0.1309F));

		PartDefinition left_arm = upper.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(38.0F, -44.0F, 0.0F, -0.1421F, -0.1119F, 0.1477F));

		PartDefinition left_shoulder = left_arm.addOrReplaceChild("left_shoulder", CubeListBuilder.create().texOffs(285, 78).addBox(-1.0F, -12.0F, -13.5F, 37.0F, 23.0F, 27.0F, new CubeDeformation(0.0F))
				.texOffs(386, 50).addBox(-1.0F, -35.0F, -13.5F, 20.0F, 23.0F, 27.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 8.0F, -0.5F));

		PartDefinition left_middle = left_shoulder.addOrReplaceChild("left_middle", CubeListBuilder.create().texOffs(209, 78).mirror().addBox(-11.0F, 3.0F, -13.0F, 22.0F, 22.0F, 16.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(17.0F, 8.0F, 4.5F, -0.474F, -0.0375F, -0.1665F));

		PartDefinition left_hand = left_middle.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(294, 128).addBox(-14.5F, -1.0F, -13.5F, 29.0F, 20.0F, 27.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 26.0F, -4.5F, -0.1745F, 0.0F, 0.0F));

		PartDefinition l_finger_s = left_hand.addOrReplaceChild("l_finger_s", CubeListBuilder.create().texOffs(182, 163).addBox(-1.5F, 1.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(8.0F, 18.0F, 4.0F));

		PartDefinition l_finger_n = left_hand.addOrReplaceChild("l_finger_n", CubeListBuilder.create().texOffs(182, 163).addBox(-1.5F, 1.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(8.0F, 18.0F, -5.0F));

		PartDefinition l_thumb = left_hand.addOrReplaceChild("l_thumb", CubeListBuilder.create().texOffs(198, 163).addBox(-1.5F, 1.0F, -2.5F, 3.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-7.0F, 18.0F, 1.0F, 0.1052F, -0.5828F, -0.2671F));

		PartDefinition pelvis = monstrosity.addOrReplaceChild("pelvis", CubeListBuilder.create().texOffs(0, 139).addBox(-14.0F, -5.5F, -10.5F, 28.0F, 11.0F, 21.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -30.5F, 0.5F, 0.0873F, 0.0F, 0.0F));

		PartDefinition right_leg = monstrosity.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 171).addBox(-22.0F, 0.0F, -10.0F, 22.0F, 29.0F, 21.0F, new CubeDeformation(0.0F)), PartPose.offset(-9.0F, -29.0F, 0.0F));

		PartDefinition left_leg = monstrosity.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(86, 171).addBox(0.0F, 0.0F, -10.0F, 22.0F, 29.0F, 21.0F, new CubeDeformation(0.0F)), PartPose.offset(9.0F, -29.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 512, 256);
	}

    @Override
    public void setupAnim(State state) {
        super.setupAnim(state);
		if (!state.summoning && !state.belching && !state.dying) {
			this.animateHeadLookTarget(state.yRot, state.xRot);
		}
		if (state.moving) {
		this.keyframes.get(RedstoneMonstrosityAnimations.WALK).applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 2.5F, 20.0F);
		}
		this.keyframes.get(RedstoneMonstrosityAnimations.ACTIVATE).apply(state.activate, state.ageInTicks);
		this.keyframes.get(RedstoneMonstrosityAnimations.IDLE).apply(state.idle, state.ageInTicks);
		this.keyframes.get(RedstoneMonstrosityAnimations.SMASH).apply(state.attack, state.ageInTicks);
		this.keyframes.get(RedstoneMonstrosityAnimations.SUMMON).apply(state.summon, state.ageInTicks);
		this.keyframes.get(RedstoneMonstrosityAnimations.SIT).apply(state.sit, state.ageInTicks);
		this.keyframes.get(RedstoneMonstrosityAnimations.TO_SIT).apply(state.toSit, state.ageInTicks);
		this.keyframes.get(RedstoneMonstrosityAnimations.TO_STAND).apply(state.toStand, state.ageInTicks);
		this.keyframes.get(RedstoneMonstrosityAnimations.SPIT).apply(state.belch, state.ageInTicks);
		this.keyframes.get(RedstoneMonstrosityAnimations.DEATH).apply(state.death, state.ageInTicks);
    }

	private void animateHeadLookTarget(float netHeadYaw, float headPitch) {
		this.head.yRot = netHeadYaw * ((float)Math.PI / 180F);
		this.head.xRot = headPitch * ((float)Math.PI / 180F);
	}

    public static final class State extends LivingEntityRenderState {
        public final AnimationState activate = new AnimationState();
        public final AnimationState idle = new AnimationState();
        public final AnimationState attack = new AnimationState();
        public final AnimationState summon = new AnimationState();
        public final AnimationState sit = new AnimationState();
        public final AnimationState toSit = new AnimationState();
        public final AnimationState toStand = new AnimationState();
        public final AnimationState belch = new AnimationState();
        public final AnimationState death = new AnimationState();
        public boolean summoning, belching, dying, moving, activating, bands;
        public float bigGlow, minorGlow;
        public int deathTicks;
    }
}
