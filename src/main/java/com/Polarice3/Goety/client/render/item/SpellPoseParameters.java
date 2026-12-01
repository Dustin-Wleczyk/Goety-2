package com.Polarice3.Goety.client.render.item;

import com.Polarice3.Goety.utils.MathHelper;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

public final class SpellPoseParameters {
    private SpellPoseParameters() {
    }
    public static final EnumProxy<HumanoidModel.ArmPose> SPELL = new EnumProxy<>(HumanoidModel.ArmPose.class, false, false,
            (IArmPoseTransformer)(model, entity, arm) -> {
        float f5 = entity.walkAnimationPos;
        if (arm == HumanoidArm.RIGHT) {
            model.rightArm.xRot -= MathHelper.modelDegrees(105);
            model.rightArm.zRot = Mth.cos(f5 * 0.6662F) * 0.25F;
            model.leftArm.xRot += MathHelper.modelDegrees(25);
        } else {
            model.leftArm.xRot -= MathHelper.modelDegrees(105);
            model.leftArm.zRot = -Mth.cos(f5 * 0.6662F) * 0.25F;
            model.rightArm.xRot += MathHelper.modelDegrees(25);
        }
    });

    public static final EnumProxy<HumanoidModel.ArmPose> FLIGHT_POSE = new EnumProxy<>(HumanoidModel.ArmPose.class, false, false,
            (IArmPoseTransformer)(model, entity, arm) -> {
        float f5 = 1.0F;
        if (arm == HumanoidArm.RIGHT) {
            model.rightArm.xRot = -MathHelper.modelDegrees(105);
            model.rightArm.zRot = Mth.cos(f5 * 0.6662F) * 0.25F;
            model.leftArm.xRot = MathHelper.modelDegrees(25);
        } else {
            model.leftArm.xRot = -MathHelper.modelDegrees(105);
            model.leftArm.zRot = -Mth.cos(f5 * 0.6662F) * 0.25F;
            model.rightArm.xRot = MathHelper.modelDegrees(25);
        }
        model.rightLeg.xRot = MathHelper.modelDegrees(17.5F);
        model.leftLeg.xRot = MathHelper.modelDegrees(17.5F);

        model.rightLeg.xRot += 1.0F * Mth.sin(entity.ageInTicks * 0.067F) * 0.05F;
        model.leftLeg.xRot += -1.0F * Mth.sin(entity.ageInTicks * 0.067F) * 0.05F;
    });

    public static final EnumProxy<HumanoidModel.ArmPose> HOLD_STAFF = new EnumProxy<>(HumanoidModel.ArmPose.class, false, false,
            (IArmPoseTransformer)(model, entity, arm) -> {
        float f5 = entity.walkAnimationPos;
        if (arm == HumanoidArm.RIGHT) {
            model.rightArm.xRot -= MathHelper.modelDegrees(90);
            model.rightArm.zRot = Mth.cos(f5 * 0.6662F) * 0.1F;
        } else {
            model.leftArm.xRot -= MathHelper.modelDegrees(90);
            model.leftArm.zRot = -Mth.cos(f5 * 0.6662F) * 0.1F;
        }
    });
}
