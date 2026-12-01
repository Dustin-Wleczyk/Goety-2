package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.utils.RenderBlockUtils;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.VineHook;
import com.Polarice3.Goety.common.magic.spells.wild.GrappleSpell;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.WandUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class VineHookRenderer extends EntityRenderer<VineHook, VineHookRenderer.State> {
    private static final Identifier GRAPPLE_LOCATION = Goety.location("textures/entity/vine_grapple.png");
    private static final Identifier GRAPPLE_NETHER_LOCATION = Goety.location("textures/entity/vine_grapple_nether.png");
    private static final Identifier GRAPPLE_END_LOCATION = Goety.location("textures/entity/vine_grapple_end.png");
    private static final Identifier TEXTURE_LOCATION = Goety.location("textures/entity/projectiles/grapple_hook.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutoutCull(TEXTURE_LOCATION);

    public VineHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public static final class State extends EntityRenderState {
        Vec3 line;
        Identifier lineTexture;
        ColorUtil color;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(VineHook hook, State state, float partialTick) {
        super.extractRenderState(hook, state, partialTick);
        Player player = hook.getPlayerOwner();
        state.line = null;
        if (player == null) {
            return;
        }
        Vec3 hand = getPlayerHandPos(player, partialTick);
        Vec3 origin = hook.getPosition(partialTick).add(0.0, hook.getEyeHeight(), 0.0);
        state.line = hand.subtract(origin);
        var dimension = hook.level().dimension();
        if (dimension == Level.NETHER) {
            state.lineTexture = GRAPPLE_NETHER_LOCATION;
            state.color = new ColorUtil(90, 0, 0, 255);
        } else if (dimension == Level.END) {
            state.lineTexture = GRAPPLE_END_LOCATION;
            state.color = new ColorUtil(167, 114, 190, 255);
        } else {
            state.lineTexture = GRAPPLE_LOCATION;
            state.color = new ColorUtil(128, 255, 128, 255);
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.line == null) {
            return;
        }
        ColorUtil color = state.color;
        int light = state.lightCoords;
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.rotate(camera.orientation);
        poseStack.rotateDegrees(Axis.YP, 180.0F);
        collector.submitCustomGeometry(poseStack, RENDER_TYPE, (frame, vertices) -> {
            vertex0(color, vertices, frame.pose(), frame.normal(), light, 0.0F, 0, 0, 1);
            vertex0(color, vertices, frame.pose(), frame.normal(), light, 1.0F, 0, 1, 1);
            vertex0(color, vertices, frame.pose(), frame.normal(), light, 1.0F, 1, 1, 0);
            vertex0(color, vertices, frame.pose(), frame.normal(), light, 0.0F, 1, 0, 0);
        });
        poseStack.popPose();

        poseStack.pushPose();
        float f0 = state.ageInTicks;
        float f1 = f0 * 0.15F % 1.0F;
        Vec3 vec33 = state.line;
        float f2 = (float)(vec33.length() + 0.1);
        vec33 = vec33.normalize();
        float f3 = (float)Math.acos(vec33.y);
        float f4 = (float)Math.atan2(vec33.z, vec33.x);
        poseStack.rotateDegrees(Axis.YP, ((float) (Math.PI / 2) - f4) * (180.0F / (float)Math.PI));
        poseStack.rotateDegrees(Axis.XP, f3 * (180.0F / (float)Math.PI));
        float f5 = f0 * 0.05F * -1.5F;
        float f6 = 0.2F;
        float f7 = Mth.cos(f5 + (float) Math.PI) * f6;
        float f8 = Mth.sin(f5 + (float) Math.PI) * f6;
        float f9 = Mth.cos(f5 + 0.0F) * f6;
        float f10 = Mth.sin(f5 + 0.0F) * f6;
        float f11 = Mth.cos(f5 + (float) (Math.PI / 2)) * f6;
        float f12 = Mth.sin(f5 + (float) (Math.PI / 2)) * f6;
        float f13 = Mth.cos(f5 + (float) (Math.PI * 3.0 / 2.0)) * f6;
        float f14 = Mth.sin(f5 + (float) (Math.PI * 3.0 / 2.0)) * f6;
        float f15 = -1.0F + f1;
        float f16 = f2 * 2.5F + f15;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(state.lineTexture), (frame, vertices) -> {
            vertex(color, vertices, frame, f7, f2, f8, 0.4999F, f16);
            vertex(color, vertices, frame, f7, 0.0F, f8, 0.4999F, f15);
            vertex(color, vertices, frame, f9, 0.0F, f10, 0.0F, f15);
            vertex(color, vertices, frame, f9, f2, f10, 0.0F, f16);
            vertex(color, vertices, frame, f11, f2, f12, 0.4999F, f16);
            vertex(color, vertices, frame, f11, 0.0F, f12, 0.4999F, f15);
            vertex(color, vertices, frame, f13, 0.0F, f14, 0.0F, f15);
            vertex(color, vertices, frame, f13, f2, f14, 0.0F, f16);
        });
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    private static void vertex0(ColorUtil colorUtil, VertexConsumer vertexConsumer, Matrix4f p_114713_, Matrix3f p_114714_, int packedLight, float p_114716_, int p_114717_, int uv0, int uv1) {
        RenderBlockUtils.setNormal(vertexConsumer.addVertex(p_114713_, p_114716_ - 0.5F, (float)p_114717_ - 0.5F, 0.0F)
                .setColor(colorUtil.red, colorUtil.green, colorUtil.blue, 255)
                .setUv((float)uv0, (float)uv1)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                , p_114714_, 0.0F, 1.0F, 0.0F);
    }

    private static void vertex(ColorUtil colorUtil, VertexConsumer vertexConsumer, PoseStack.Pose pose, float x, float y, float z, float uv0, float uv1) {
        vertexConsumer.addVertex(pose.pose(), x, y, z)
                .setColor(colorUtil.red, colorUtil.green, colorUtil.blue, 255)
                .setUv(uv0, uv1)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightCoordsUtil.FULL_BRIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);
    }

    private Vec3 getPlayerHandPos(Player player, float pPartialTicks) {
        int i;
        if (WandUtil.getSpellOnHand(player, InteractionHand.MAIN_HAND) instanceof GrappleSpell){
            if (player.getMainArm() == HumanoidArm.RIGHT){
                i = 1;
            } else {
                i = -1;
            }
        } else {
            if (player.getMainArm() == HumanoidArm.RIGHT){
                i = -1;
            } else {
                i = 1;
            }
        }
        float f = player.getSwingAnimation(pPartialTicks);
        float f1 = Mth.sin(Mth.sqrt(f) * (float)Math.PI);

        if (this.entityRenderDispatcher.options.getCameraType().isFirstPerson() && player == Minecraft.getInstance().player) {
            float fov = this.entityRenderDispatcher.options.fov().get().intValue();
            double d7 = 960.0D / fov;
            Vec3 vec3 = this.entityRenderDispatcher.camera.getNearPlane(fov).getPointOnPlane((float)i * 0.525F, -0.1F);
            vec3 = vec3.scale(d7);
            vec3 = vec3.yRot(f1 * 0.5F);
            vec3 = vec3.xRot(-f1 * 0.7F);
            return player.getEyePosition(pPartialTicks).add(vec3);
        } else {
            float f2 = Mth.lerp(pPartialTicks, player.yBodyRotO, player.yBodyRot) * (float) (Math.PI / 180.0);
            double d0 = Mth.sin(f2);
            double d1 = Mth.cos(f2);
            double d2 = (double)i * 0.35D;
            double d3 = 0.8D;
            float f3 = player.isCrouching() ? -0.1875F : 0.0F;
            return player.getEyePosition(pPartialTicks).add(-d1 * d2 - d0 * d3, (double)f3 - 0.45F, -d0 * d2 + d1 * d3);
        }
    }
}
