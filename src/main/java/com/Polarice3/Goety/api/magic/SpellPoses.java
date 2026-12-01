package com.Polarice3.Goety.api.magic;

import com.Polarice3.Goety.client.render.item.SpellPoseParameters;
import net.minecraft.client.model.HumanoidModel;

public final class SpellPoses {
    public static final HumanoidModel.ArmPose SPELL = SpellPoseParameters.SPELL.getValue();
    public static final HumanoidModel.ArmPose FLIGHT_POSE = SpellPoseParameters.FLIGHT_POSE.getValue();
    public static final HumanoidModel.ArmPose HOLD_STAFF = SpellPoseParameters.HOLD_STAFF.getValue();

    private SpellPoses() {
    }
}
