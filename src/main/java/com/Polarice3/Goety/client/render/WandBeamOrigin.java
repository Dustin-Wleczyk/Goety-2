package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.utils.ModelUtil;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

final class WandBeamOrigin {
    private WandBeamOrigin() {
    }

    static Vec3 position(Player player, Camera camera, float partialTick, boolean mainHand) {
        Minecraft minecraft = Minecraft.getInstance();
        Vec3 eyes = player.getEyePosition(partialTick);
        if (minecraft.level == null) {
            return eyes;
        }
        ItemStack wand = mainHand ? player.getMainHandItem() : player.getOffhandItem();
        float height = wand.getItem() instanceof IWand item ? item.getWandVisualHeight(minecraft.level, player, wand) : 0.8F;
        HumanoidArm arm = mainHand ? player.getMainArm() : player.getMainArm().getOpposite();
        if (player == minecraft.player && minecraft.options.getCameraType() == CameraType.FIRST_PERSON) {
            float fov = minecraft.options.fov().get();
            float horizontal = (0.125F * height + 0.35F) * (arm == HumanoidArm.RIGHT ? 1 : -1);
            float vertical = 1.5F * height - 0.45F;
            return eyes.add(camera.getNearPlane(fov).getPointOnPlane(horizontal, vertical).scale(960.0D / fov));
        }
        return ModelUtil.getThirdPersonPlayerHandPosition(player, minecraft.getEntityRenderDispatcher(),
                Mth.lerp(partialTick, player.yBodyRotO, player.yBodyRot), partialTick, arm,
                new Vec3(0.0, 0.55, -height)).orElse(eyes);
    }
}
