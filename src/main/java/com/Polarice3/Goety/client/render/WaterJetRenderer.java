package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.magic.spells.abyss.WaterJetSpell;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MiscCapHelper;
import com.Polarice3.Goety.utils.WandUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;


public class WaterJetRenderer {
    private static final Identifier JET_INNER = Goety.location("textures/entity/water_jet/jet_inner.png");
    private static final Identifier JET_OUTER = Goety.location("textures/entity/water_jet/jet_outer.png");

    private static final float INNER_RADIUS = 0.04F;
    private static final float OUTER_RADIUS = 0.05F;

    public record State(Vec3 origin, float yaw, float pitch, float length, float textureOffset) {
    }

    public static State extract(Player player, Camera camera, float ticks) {
        int range = 8 + WandUtil.getRangeLevel(player);
        boolean mainHand = WandUtil.getSpellOnHand(player, InteractionHand.MAIN_HAND) instanceof WaterJetSpell;
        Vec3 playerPos = WandBeamOrigin.position(player, camera, ticks, mainHand);
        HitResult trace = player.pick(range, ticks, false);
        Vec3 towards = trace.getLocation();

        Entity entity = MiscCapHelper.getClientTarget(player);
        if (entity != null) {
            towards = new Vec3(
                    Mth.lerp(ticks, entity.xo, entity.getX()),
                    Mth.lerp(ticks, entity.yo, entity.getY()) + entity.getBbHeight() / 2,
                    Mth.lerp(ticks, entity.zo, entity.getZ())
            );
        }
        return new State(playerPos, MathHelper.positionToYaw(playerPos, towards), MathHelper.positionToPitch(playerPos, towards),
                (float) playerPos.distanceTo(towards), -(player.tickCount + ticks) * getSpeedModifier(player));
    }

    public static void submit(State state, Vec3 camera, PoseStack pose, SubmitNodeCollector collector) {
        pose.pushPose();
        Vec3 relative = state.origin.subtract(camera);
        pose.translate(relative.x, relative.y, relative.z);
        pose.rotate(new Quaternionf().rotationX(90 * Mth.DEG_TO_RAD));
        pose.rotate(new Quaternionf().rotationZ((state.yaw - 90) * Mth.DEG_TO_RAD));
        pose.rotate(new Quaternionf().rotationX(-state.pitch * Mth.DEG_TO_RAD));
        collector.submitCustomGeometry(pose, ModRenderType.magicBeam(JET_INNER), (matrix, vertices) ->
                renderJetLayer(vertices, matrix, INNER_RADIUS, state.length, 16.0F, state.textureOffset));
        collector.submitCustomGeometry(pose, ModRenderType.magicBeam(JET_OUTER), (matrix, vertices) ->
                renderJetLayer(vertices, matrix, OUTER_RADIUS, state.length, 128.0F, state.textureOffset * 0.2F));
        pose.popPose();
    }

    private static float getSpeedModifier(Player player) {
        if (WandUtil.enchantedFocus(player)) {
            double efficiency = WandUtil.getPotencyLevel(player) / 5.0F;
            double speedModifier = Mth.lerp(efficiency, 0.4F, 0.6F);
            return (float) speedModifier;
        } else {
            return 0.4F;
        }
    }

    private static void renderJetLayer(VertexConsumer consumer, PoseStack.Pose pose, float radius, float length, float textureRatio, float textureOffset) {
        float uEnd = length / (radius * textureRatio * 2.0F);

        consumer.addVertex(pose, -radius, 0, -radius).setColor(-1).setUv(textureOffset, 0);
        consumer.addVertex(pose, -radius, 0, radius).setColor(-1).setUv(textureOffset, 1);
        consumer.addVertex(pose, -radius, length, radius).setColor(-1).setUv(uEnd + textureOffset, 1);
        consumer.addVertex(pose, -radius, length, -radius).setColor(-1).setUv(uEnd + textureOffset, 0);

        consumer.addVertex(pose, -radius, 0, -radius).setColor(-1).setUv(textureOffset, 0);
        consumer.addVertex(pose, radius, 0, -radius).setColor(-1).setUv(textureOffset, 1);
        consumer.addVertex(pose, radius, length, -radius).setColor(-1).setUv(uEnd + textureOffset, 1);
        consumer.addVertex(pose, -radius, length, -radius).setColor(-1).setUv(uEnd + textureOffset, 0);

        consumer.addVertex(pose, radius, 0, -radius).setColor(-1).setUv(textureOffset, 0);
        consumer.addVertex(pose, radius, 0, radius).setColor(-1).setUv(textureOffset, 1);
        consumer.addVertex(pose, radius, length, radius).setColor(-1).setUv(uEnd + textureOffset, 1);
        consumer.addVertex(pose, radius, length, -radius).setColor(-1).setUv(uEnd + textureOffset, 0);

        consumer.addVertex(pose, -radius, 0, radius).setColor(-1).setUv(textureOffset, 0);
        consumer.addVertex(pose, radius, 0, radius).setColor(-1).setUv(textureOffset, 1);
        consumer.addVertex(pose, radius, length, radius).setColor(-1).setUv(uEnd + textureOffset, 1);
        consumer.addVertex(pose, -radius, length, radius).setColor(-1).setUv(uEnd + textureOffset, 0);
    }
}
