package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmor;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.item.ItemStackRenderState;

import java.util.Set;

public class IllagerServantModel extends EntityModel<IllagerServantModel.State> implements ArmedModel<IllagerServantModel.State>, HeadedModel, HierarchicalArmor {
    public final ModelPart body;
    public final ModelPart clothes;
    public final ModelPart head;
    public final ModelPart hat;
    public final ModelPart collar;
    public final ModelPart arms;
    public final ModelPart RightArm;
    public final ModelPart LeftArm;
    public final ModelPart RightLeg;
    public final ModelPart LeftLeg;

    public IllagerServantModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.hat = this.head.getChild("hat");
        this.hat.visible = false;
        this.collar = this.head.getChild("collar");
        this.body = root.getChild("body");
        this.clothes = this.body.getChild("clothes");
        this.arms = root.getChild("arms");
        this.RightArm = root.getChild("right_arm");
        this.LeftArm = root.getChild("left_arm");
        this.LeftLeg = root.getChild("left_leg");
        this.RightLeg = root.getChild("right_leg");
    }

    public static MeshDefinition createMesh() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition partdefinition1 = partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        partdefinition1.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 12.0F, 8.0F, new CubeDeformation(0.45F)), PartPose.ZERO);
        partdefinition1.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.45F)), PartPose.ZERO);
        partdefinition1.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(0.0F, -2.0F, 0.0F));
        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 20).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("clothes", CubeListBuilder.create().texOffs(0, 38).addBox(-4.0F, -24.0F, -3.0F, 8.0F, 20.0F, 6.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition partdefinition2 = partdefinition.addOrReplaceChild("arms", CubeListBuilder.create().texOffs(44, 22).addBox(-8.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F).texOffs(40, 38).addBox(-4.0F, 2.0F, -2.0F, 8.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 3.0F, -1.0F, -0.75F, 0.0F, 0.0F));
        partdefinition2.addOrReplaceChild("left_shoulder", CubeListBuilder.create().texOffs(44, 22).mirror().addBox(4.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.ZERO);
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-2.0F, 12.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(2.0F, 12.0F, 0.0F));
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 46).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-5.0F, 2.0F, 0.0F));
        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 46).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(5.0F, 2.0F, 0.0F));
        return meshdefinition;
    }

    public static LayerDefinition createBodyLayer() {
        return LayerDefinition.create(createMesh(), 64, 64);
    }

    public static LayerDefinition createBabyLayer() {
        return createBodyLayer().apply(new BabyModelTransform(true, 16.0F, 0.0F, Set.of("head")));
    }

    @Override
    public void setupAnim(State state) {
        super.setupAnim(state);
        float ageInTicks = state.ageInTicks;
        float limbSwing = state.walkAnimationPos;
        float limbSwingAmount = state.walkAnimationSpeed;
        if (state.shakeHead) {
            this.head.zRot = 0.3F * Mth.sin(0.45F * ageInTicks);
            this.head.xRot = 0.4F;
        } else {
            this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
            this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        }
        if (state.isPassenger) {
            this.RightArm.xRot = (-(float) Math.PI / 5F);
            this.RightArm.yRot = 0.0F;
            this.RightArm.zRot = 0.0F;
            this.LeftArm.xRot = (-(float) Math.PI / 5F);
            this.LeftArm.yRot = 0.0F;
            this.LeftArm.zRot = 0.0F;
            this.RightLeg.xRot = -1.4137167F;
            this.RightLeg.yRot = ((float) Math.PI / 10F);
            this.RightLeg.zRot = 0.07853982F;
            this.LeftLeg.xRot = -1.4137167F;
            this.LeftLeg.yRot = (-(float) Math.PI / 10F);
            this.LeftLeg.zRot = -0.07853982F;
        } else {
            this.RightArm.xRot = Mth.cos(limbSwing * 0.6662F + 3.1415927F) * 2.0F * limbSwingAmount * 0.5F;
            this.RightArm.yRot = 0.0F;
            this.RightArm.zRot = 0.0F;
            this.LeftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
            this.LeftArm.yRot = 0.0F;
            this.LeftArm.zRot = 0.0F;
            this.RightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount * 0.5F;
            this.RightLeg.yRot = 0.0F;
            this.RightLeg.zRot = 0.0F;
            this.LeftLeg.xRot = Mth.cos(limbSwing * 0.6662F + 3.1415927F) * 1.4F * limbSwingAmount * 0.5F;
            this.LeftLeg.yRot = 0.0F;
            this.LeftLeg.zRot = 0.0F;
        }

        AbstractIllagerServant.IllagerServantArmPose armPose = state.armPose;
        if (armPose == AbstractIllagerServant.IllagerServantArmPose.ATTACKING) {
            if (state.getMainHandItemStack().isEmpty()) {
                AnimationUtils.animateZombieArms(this.LeftArm, this.RightArm, true, state);
            } else {
                AnimationUtils.swingWeaponDown(this.RightArm, this.LeftArm, state.mainArm, state.swingAnimation, ageInTicks);
            }
        } else if (armPose == AbstractIllagerServant.IllagerServantArmPose.SPELLCASTING) {
            this.RightArm.z = 0.0F;
            this.RightArm.x = -5.0F;
            this.LeftArm.z = 0.0F;
            this.LeftArm.x = 5.0F;
            this.RightArm.xRot = Mth.cos(ageInTicks * 0.6662F) * 0.25F;
            this.LeftArm.xRot = Mth.cos(ageInTicks * 0.6662F) * 0.25F;
            this.RightArm.zRot = 2.3561945F;
            this.LeftArm.zRot = -2.3561945F;
            this.RightArm.yRot = 0.0F;
            this.LeftArm.yRot = 0.0F;
        } else if (armPose == AbstractIllagerServant.IllagerServantArmPose.BOW_AND_ARROW) {
            this.RightArm.yRot = -0.1F + this.head.yRot;
            this.RightArm.xRot = -1.5707964F + this.head.xRot;
            this.LeftArm.xRot = -0.9424779F + this.head.xRot;
            this.LeftArm.yRot = this.head.yRot - 0.4F;
            this.LeftArm.zRot = 1.5707964F;
        } else if (armPose == AbstractIllagerServant.IllagerServantArmPose.CROSSBOW_HOLD) {
            AnimationUtils.animateCrossbowHold(this.RightArm, this.LeftArm, this.head, true);
        } else if (armPose == AbstractIllagerServant.IllagerServantArmPose.CROSSBOW_CHARGE) {
            AnimationUtils.animateCrossbowCharge(this.RightArm, this.LeftArm, state.maxCrossbowChargeDuration, state.ticksUsingItem, true);
        } else if (armPose == AbstractIllagerServant.IllagerServantArmPose.CELEBRATING) {
            this.RightArm.z = 0.0F;
            this.RightArm.x = -5.0F;
            this.RightArm.xRot = Mth.cos(ageInTicks * 0.6662F) * 0.05F;
            this.RightArm.zRot = 2.3561945F;
            this.RightArm.yRot = 0.0F;
            this.LeftArm.z = 0.0F;
            this.LeftArm.x = 5.0F;
            this.LeftArm.xRot = Mth.cos(ageInTicks * 0.6662F) * 0.05F;
            this.LeftArm.zRot = -2.3561945F;
            this.LeftArm.yRot = 0.0F;
        } else if (armPose == AbstractIllagerServant.IllagerServantArmPose.CROSSED && this.arms.visible) {
            this.RightArm.xRot = -0.75F;
            this.RightArm.zRot = 0.0F;
            this.RightArm.yRot = 0.0F;
            this.LeftArm.xRot = -0.75F;
            this.LeftArm.zRot = 0.0F;
            this.LeftArm.yRot = 0.0F;
        }
        boolean crossed = armPose == AbstractIllagerServant.IllagerServantArmPose.CROSSED;
        this.arms.visible = crossed;
        this.LeftArm.visible = !crossed;
        this.RightArm.visible = !crossed;
        if (state.usePose != UsePose.NONE) {
            this.poseUsingArm(state.useItemHand.asArm(state.mainArm), state);
        }
        this.clothes.visible = !state.hideClothes;
    }

    private void poseUsingArm(HumanoidArm arm, State state) {
        ModelPart part = this.getArm(arm);
        float direction = arm == HumanoidArm.LEFT ? 1.0F : -1.0F;
        if (state.usePose == UsePose.SPYGLASS) {
            part.xRot = Mth.clamp(this.head.xRot - 1.9198622F - (state.isCrouching ? 0.2617994F : 0.0F), -2.4F, 3.3F);
            part.yRot = this.head.yRot + direction * 0.2617994F;
        } else {
            part.xRot = Mth.clamp(this.head.xRot, -1.2F, 1.2F) - 1.4835298F;
            part.yRot = this.head.yRot + direction * ((float) Math.PI / 6.0F);
        }
    }

    public enum UsePose {
        NONE,
        SPYGLASS,
        INSTRUMENT
    }

    public static class State extends HierarchicalArmorLayer.State {
        public AbstractIllagerServant.IllagerServantArmPose armPose;
        public UsePose usePose = UsePose.NONE;
        public boolean shakeHead;
        public boolean hideClothes;
        public boolean showHandItems;
        public boolean showChefHat;
        public Identifier texture;
        public final ItemStackRenderState spyglass = new ItemStackRenderState();
    }

    private ModelPart getArm(HumanoidArm p_102923_) {
        return p_102923_ == HumanoidArm.LEFT ? this.LeftArm : this.RightArm;
    }

    public ModelPart getHat() {
        return this.hat;
    }

    public ModelPart getCollar() {
        return this.collar;
    }

    public ModelPart getHead() {
        return this.head;
    }

    @Override
    public void translateToHand(State state, HumanoidArm arm, PoseStack poseStack) {
        this.getArm(arm).translateAndRotate(poseStack);
    }

    @Override
    public void translateToHead(ModelPart modelPart, PoseStack poseStack) {
        modelPart.translateAndRotate(poseStack);
        poseStack.translate(0, 0.0F, 0);
    }

    @Override
    public void translateToChest(ModelPart modelPart, PoseStack poseStack) {
        modelPart.translateAndRotate(poseStack);
        poseStack.translate(0.0F, 0.0F, 0.0F);
        poseStack.scale(1.05F, 1.05F, 1.05F);
    }

    @Override
    public void translateToLeg(ModelPart modelPart, PoseStack poseStack) {
        modelPart.translateAndRotate(poseStack);
    }

    @Override
    public void translateToArms(ModelPart modelPart, PoseStack poseStack) {
        modelPart.translateAndRotate(poseStack);
        poseStack.scale(1.05F, 1.05F, 1.05F);
    }

    public Iterable<ModelPart> rightHandArmors() {
        return ImmutableList.of(this.RightArm);
    }

    public Iterable<ModelPart> leftHandArmors() {
        return ImmutableList.of(this.LeftArm);
    }

    public Iterable<ModelPart> rightLegPartArmors() {
        return ImmutableList.of(this.RightLeg);
    }

    public Iterable<ModelPart> leftLegPartArmors() {
        return ImmutableList.of(this.LeftLeg);
    }

    public Iterable<ModelPart> bodyPartArmors() {
        return ImmutableList.of(this.body);
    }

    public Iterable<ModelPart> headPartArmors() {
        return ImmutableList.of(this.head);
    }
}
