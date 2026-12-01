package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.spells.geomancy.BurrowingSpell;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.WandUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Beam geometry follows Direwolf20's Mining Gadgets 1.20.1 renderer.
 */
public final class BurrowingLaserRenderer {
    private static final Identifier LASER = Goety.location("textures/entity/burrow/laser.png");
    private static final Identifier BODY = Goety.location("textures/entity/burrow/laser2.png");
    private static final Identifier CORE = Goety.location("textures/entity/burrow/laser_glow.png");
    private static final float WIDTH = 0.02F;

    private BurrowingLaserRenderer() {
    }

    public record State(Vec3 origin, float yaw, float pitch, float length, float glowWidth, float textureOffset, int color) {
    }

    public static State extract(Player player, Camera camera, float partialTick) {
        boolean mainHand = WandUtil.getSpellOnHand(player, InteractionHand.MAIN_HAND) instanceof BurrowingSpell;
        Vec3 origin = WandBeamOrigin.position(player, camera, partialTick, mainHand);
        Vec3 target = player.pick(16 + WandUtil.getRangeLevel(player), partialTick, false).getLocation();
        long time = player.level().getGameTime();
        float flicker = 0.9F + 0.1F * Mth.sin(time * 0.99F) * Mth.sin(time * 0.3F) * Mth.sin(time * 0.1F);
        float speed = !WandUtil.enchantedFocus(player) ? -0.02F
                : -Mth.lerp(WandUtil.getPotencyLevel(player) / 5.0F, 0.02F, 0.05F);
        int color = WandUtil.getLevels(ModEnchantments.BURNING, player) > 0 ? 0xff9166 : 0xfff2d2;
        return new State(origin, MathHelper.positionToYaw(origin, target), MathHelper.positionToPitch(origin, target),
                (float) Math.max(1.0D, origin.distanceTo(target)), WIDTH * 3.5F * flicker, time * speed, color);
    }

    public static void submit(State state, Vec3 camera, PoseStack pose, SubmitNodeCollector collector) {
        pose.pushPose();
        Vec3 relative = state.origin.subtract(camera);
        pose.translate(relative.x, relative.y, relative.z);
        pose.rotateDegrees(Axis.YP, 90.0F - state.yaw);
        pose.rotateDegrees(Axis.XP, -state.pitch);
        float textureEnd = state.textureOffset + state.length * 1.5F;
        layer(collector, pose, LASER, state.glowWidth, state.length, 0.5F, 1.0F, ARGB.color(179, state.color));
        layer(collector, pose, BODY, WIDTH, state.length, state.textureOffset, textureEnd, ARGB.color(255, state.color));
        layer(collector, pose, CORE, WIDTH / 2.0F, state.length, state.textureOffset, textureEnd, ARGB.color(255, state.color));
        pose.popPose();
    }

    private static void layer(SubmitNodeCollector collector, PoseStack pose, Identifier texture,
                              float width, float distance, float v0, float v1, int color) {
        collector.submitCustomGeometry(pose, ModRenderType.magicBeam(texture), (matrix, vertices) -> {
            vertices.addVertex(matrix, 0.0F, width, 0.0F).setColor(color).setUv(0.0F, v0);
            vertices.addVertex(matrix, 0.0F, width, distance).setColor(color).setUv(0.0F, v1);
            vertices.addVertex(matrix, 0.0F, -width, distance).setColor(color).setUv(1.0F, v1);
            vertices.addVertex(matrix, 0.0F, -width, 0.0F).setColor(color).setUv(1.0F, v0);
        });
    }
}
