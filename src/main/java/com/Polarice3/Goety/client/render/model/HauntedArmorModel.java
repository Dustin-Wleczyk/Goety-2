package com.Polarice3.Goety.client.render.model;

import com.Polarice3.Goety.common.entities.neutral.AbstractHauntedArmor;
import com.Polarice3.Goety.utils.MathHelper;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

public class HauntedArmorModel extends HumanoidModel<HauntedArmorModel.State> {
    public HauntedArmorModel(ModelPart p_170821_) {
        super(p_170821_);
    }

    @Override
    public void setupAnim(State state) {
        super.setupAnim(state);
        this.rightLeg.x = -1.9F;
        this.leftLeg.x = 1.9F;
        switch (state.hauntedPose) {
            case ATTACK -> {
                if (!state.getMainHandItemStack().isEmpty()) {
                    AnimationUtils.swingWeaponDown(this.rightArm, this.leftArm, state.mainArm, state.swingAnimation, state.ageInTicks);
                }
            }
            case CROSSBOW_CHARGE -> AnimationUtils.animateCrossbowCharge(this.rightArm, this.leftArm, state.maxCrossbowChargeDuration, state.ticksUsingItem, true);
            case CROSSBOW_HOLD -> AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, true);
            case BOW -> {
                this.rightArm.yRot = -0.1F + this.head.yRot;
                this.leftArm.yRot = 0.1F + this.head.yRot + 0.4F;
                this.rightArm.xRot = (-(float)Math.PI / 2F) + this.head.xRot;
                this.leftArm.xRot = (-(float)Math.PI / 2F) + this.head.xRot;
            }
            case GUARD -> {
                this.body.xRot = MathHelper.modelDegrees(25.0F);
                this.rightLeg.x = -3.0F;
                this.rightLeg.z = 4.0F;
                this.leftLeg.x = 3.0F;
                this.leftLeg.z = 4.0F;
                this.getArm(state.mainArm).xRot = MathHelper.modelDegrees(45.0F);
            }
        }
    }

    public static class State extends HumanoidRenderState {
        public AbstractHauntedArmor.HauntedArmPose hauntedPose;
    }
}
