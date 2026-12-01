package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.utils.RenderBlockUtils;
import com.Polarice3.Goety.common.magic.spells.abyss.PrismaBeamSpell;
import com.Polarice3.Goety.config.SpellConfig;
import com.Polarice3.Goety.utils.MiscCapHelper;
import com.Polarice3.Goety.utils.WandUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class PrismaBeamRenderer {
    private static final Identifier GUARDIAN_BEAM_LOCATION = Identifier.parse("textures/entity/guardian_beam.png");
    private static final RenderType BEAM_RENDER_TYPE = RenderTypes.entityCutout(GUARDIAN_BEAM_LOCATION);

    public record State(Vec3 origin, Vec3 direction, float length, float castTicks, float scale, boolean evenTick) {
    }

    public static State extract(Player player, Camera camera, float partialTick) {
        Entity entity = MiscCapHelper.getClientTarget(player);
        if (!(entity instanceof LivingEntity target)) {
            return null;
        }
        int castTime = player.getUseItem().getUseDuration(player) - player.getUseItemRemainingTicks();
        boolean mainHand = WandUtil.getSpellOnHand(player, InteractionHand.MAIN_HAND) instanceof PrismaBeamSpell;
        Vec3 origin = WandBeamOrigin.position(player, camera, partialTick, mainHand);
        Vec3 difference = getPosition(target, target.getBbHeight() * 0.5, partialTick).subtract(origin);
        return new State(origin, difference.normalize(), (float) (difference.length() + 1.0D),
                castTime + partialTick, getAttackAnimationScale(castTime, partialTick), player.tickCount % 2 == 0);
    }

    public static void submit(State state, Vec3 camera, PoseStack pose, SubmitNodeCollector collector) {
        Vec3 relative = state.origin.subtract(camera);
        pose.pushPose();
        pose.translate(relative.x, relative.y, relative.z);
        float yaw = (float) Math.atan2(state.direction.z, state.direction.x);
        float pitch = (float) Math.acos(state.direction.y);
        pose.rotate(Axis.YP.rotation(Mth.HALF_PI - yaw));
        pose.rotate(Axis.XP.rotation(pitch));
        collector.submitCustomGeometry(pose, BEAM_RENDER_TYPE, (matrix, vertices) -> draw(state, matrix, vertices));
        pose.popPose();
    }

    private static void draw(State state, PoseStack.Pose pose, VertexConsumer vertexconsumer) {
        float f1 = state.castTicks;
        float f2 = f1 * 0.5F % 1.0F;
        float f4 = state.length;
        float f = state.scale;
        float f7 = f1 * 0.05F * -1.5F;
        float f8 = f * f;
        int j = 64 + (int)(f8 * 191.0F);
        int k = 32 + (int)(f8 * 191.0F);
        int l = 128 - (int)(f8 * 64.0F);
        float f11 = Mth.cos(f7 + 2.3561945F) * 0.282F;
        float f12 = Mth.sin(f7 + 2.3561945F) * 0.282F;
        float f13 = Mth.cos(f7 + ((float)Math.PI / 4F)) * 0.282F;
        float f14 = Mth.sin(f7 + ((float)Math.PI / 4F)) * 0.282F;
        float f15 = Mth.cos(f7 + 3.926991F) * 0.282F;
        float f16 = Mth.sin(f7 + 3.926991F) * 0.282F;
        float f17 = Mth.cos(f7 + 5.4977875F) * 0.282F;
        float f18 = Mth.sin(f7 + 5.4977875F) * 0.282F;
        float f19 = Mth.cos(f7 + (float)Math.PI) * 0.2F;
        float f20 = Mth.sin(f7 + (float)Math.PI) * 0.2F;
        float f21 = Mth.cos(f7 + 0.0F) * 0.2F;
        float f22 = Mth.sin(f7 + 0.0F) * 0.2F;
        float f23 = Mth.cos(f7 + ((float)Math.PI / 2F)) * 0.2F;
        float f24 = Mth.sin(f7 + ((float)Math.PI / 2F)) * 0.2F;
        float f25 = Mth.cos(f7 + ((float)Math.PI * 1.5F)) * 0.2F;
        float f26 = Mth.sin(f7 + ((float)Math.PI * 1.5F)) * 0.2F;
        float f29 = -1.0F + f2;
        float f30 = f4 * 2.5F + f29;
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        vertex(vertexconsumer, matrix4f, matrix3f, f19, f4, f20, j, k, l, 0.4999F, f30);
        vertex(vertexconsumer, matrix4f, matrix3f, f19, 0.0F, f20, j, k, l, 0.4999F, f29);
        vertex(vertexconsumer, matrix4f, matrix3f, f21, 0.0F, f22, j, k, l, 0.0F, f29);
        vertex(vertexconsumer, matrix4f, matrix3f, f21, f4, f22, j, k, l, 0.0F, f30);
        vertex(vertexconsumer, matrix4f, matrix3f, f23, f4, f24, j, k, l, 0.4999F, f30);
        vertex(vertexconsumer, matrix4f, matrix3f, f23, 0.0F, f24, j, k, l, 0.4999F, f29);
        vertex(vertexconsumer, matrix4f, matrix3f, f25, 0.0F, f26, j, k, l, 0.0F, f29);
        vertex(vertexconsumer, matrix4f, matrix3f, f25, f4, f26, j, k, l, 0.0F, f30);
        float f31 = state.evenTick ? 0.5F : 0.0F;

        vertex(vertexconsumer, matrix4f, matrix3f, f11, f4, f12, j, k, l, 0.5F, f31 + 0.5F);
        vertex(vertexconsumer, matrix4f, matrix3f, f13, f4, f14, j, k, l, 1.0F, f31 + 0.5F);
        vertex(vertexconsumer, matrix4f, matrix3f, f17, f4, f18, j, k, l, 1.0F, f31);
        vertex(vertexconsumer, matrix4f, matrix3f, f15, f4, f16, j, k, l, 0.5F, f31);
    }

    public static float getAttackAnimationScale(float time, float partialTick) {
        return (time + partialTick) / (float) SpellConfig.PrismaBeamDuration.get();
    }

    private static Vec3 getPosition(LivingEntity livingEntity, double height, float partialTicks) {
        double d0 = Mth.lerp(partialTicks, livingEntity.xOld, livingEntity.getX());
        double d1 = Mth.lerp(partialTicks, livingEntity.yOld, livingEntity.getY()) + height;
        double d2 = Mth.lerp(partialTicks, livingEntity.zOld, livingEntity.getZ());
        return new Vec3(d0, d1, d2);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normal, float x, float y, float z, int red, int green, int blue, float u, float v) {
        RenderBlockUtils.setNormal(consumer.addVertex(pose, x, y, z).setColor(red, green, blue, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880), normal, 0.0F, 1.0F, 0.0F);
    }
}
