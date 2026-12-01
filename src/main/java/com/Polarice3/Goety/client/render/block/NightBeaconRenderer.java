package com.Polarice3.Goety.client.render.block;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.utils.RenderBlockUtils;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.entities.NightBeaconBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.List;

public class NightBeaconRenderer implements BlockEntityRenderer<NightBeaconBlockEntity, NightBeaconRenderer.State> {
    public static final Identifier BEAM_LOCATION = Goety.location("textures/entity/night_beacon_beam.png");

    public NightBeaconRenderer(BlockEntityRendererProvider.Context p_173529_) {
    }

    public static final class State extends BlockEntityRenderState {
        List<Integer> sectionHeights = List.of();
        long gameTime;
        float partialTick;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(NightBeaconBlockEntity block, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(block, state, partialTick, camera, crumbling);
        state.sectionHeights = block.getBeamSections().stream().map(NightBeaconBlockEntity.BeaconBeamSection::getHeight).toList();
        state.gameTime = block.getLevel() == null ? 0 : block.getLevel().getGameTime();
        state.partialTick = partialTick;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        int bottom = 0;
        for (int index = 0; index < state.sectionHeights.size(); index++) {
            int height = state.sectionHeights.get(index);
            int visibleHeight = index == state.sectionHeights.size() - 1 ? 1024 : height;
            renderBeaconBeam(pose, collector, BEAM_LOCATION, state.partialTick, 1.0F, state.gameTime,
                    bottom, visibleHeight, 0.2F, 0.25F);
            bottom += height;
        }
    }

    public static void renderBeaconBeam(PoseStack p_112185_, SubmitNodeCollector collector, Identifier p_112187_, float p_112188_, float p_112189_, long p_112190_, int p_112191_, int p_112192_, float p_112194_, float p_112195_) {
        int i = p_112191_ + p_112192_;
        p_112185_.pushPose();
        p_112185_.translate(0.5D, 0.0D, 0.5D);
        float f = (float)Math.floorMod(p_112190_, 40) + p_112188_;
        float f1 = p_112192_ < 0 ? f : -f;
        float f2 = Mth.frac(f1 * 0.2F - (float)Mth.floor(f1 * 0.1F));
        p_112185_.pushPose();
        p_112185_.rotateDegrees(Axis.YP, f * 2.25F - 45.0F);
        float coreRadius = p_112194_;
        float shellRadius = p_112195_;
        float bottomV = -1.0F + f2;
        float coreTopV = p_112192_ * p_112189_ * (0.5F / coreRadius) + bottomV;
        collector.submitCustomGeometry(p_112185_, RenderTypes.beaconBeam(p_112187_, false),
                (pose, vertices) -> renderPart(pose, vertices, 1.0F, p_112191_, i,
                        0, coreRadius, coreRadius, 0, -coreRadius, 0, 0, -coreRadius, 0, 1, coreTopV, bottomV));
        p_112185_.popPose();
        float shellTopV = p_112192_ * p_112189_ + bottomV;
        collector.submitCustomGeometry(p_112185_, RenderTypes.beaconBeam(p_112187_, true),
                (pose, vertices) -> renderPart(pose, vertices, 0.125F, p_112191_, i,
                        -shellRadius, -shellRadius, shellRadius, -shellRadius,
                        -shellRadius, shellRadius, shellRadius, shellRadius, 0, 1, shellTopV, bottomV));
        p_112185_.popPose();
    }

    private static void renderPart(PoseStack.Pose posestack$pose, VertexConsumer vertexConsumer, float alpha, int p_112162_, int p_112163_, float p_112164_, float p_112165_, float p_112166_, float p_112167_, float p_112168_, float p_112169_, float p_112170_, float p_112171_, float p_112172_, float p_112173_, float p_112174_, float p_112175_) {
        Matrix4f matrix4f = posestack$pose.pose();
        Matrix3f matrix3f = posestack$pose.normal();
        renderQuad(matrix4f, matrix3f, vertexConsumer, alpha, p_112162_, p_112163_, p_112164_, p_112165_, p_112166_, p_112167_, p_112172_, p_112173_, p_112174_, p_112175_);
        renderQuad(matrix4f, matrix3f, vertexConsumer, alpha, p_112162_, p_112163_, p_112170_, p_112171_, p_112168_, p_112169_, p_112172_, p_112173_, p_112174_, p_112175_);
        renderQuad(matrix4f, matrix3f, vertexConsumer, alpha, p_112162_, p_112163_, p_112166_, p_112167_, p_112170_, p_112171_, p_112172_, p_112173_, p_112174_, p_112175_);
        renderQuad(matrix4f, matrix3f, vertexConsumer, alpha, p_112162_, p_112163_, p_112168_, p_112169_, p_112164_, p_112165_, p_112172_, p_112173_, p_112174_, p_112175_);
    }

    private static void renderQuad(Matrix4f p_112120_, Matrix3f p_112121_, VertexConsumer p_112122_, float alpha, int p_112127_, int p_112128_, float p_112129_, float p_112130_, float p_112131_, float p_112132_, float p_112133_, float p_112134_, float p_112135_, float p_112136_) {
        addVertex(p_112120_, p_112121_, p_112122_, alpha, p_112128_, p_112129_, p_112130_, p_112134_, p_112135_);
        addVertex(p_112120_, p_112121_, p_112122_, alpha, p_112127_, p_112129_, p_112130_, p_112134_, p_112136_);
        addVertex(p_112120_, p_112121_, p_112122_, alpha, p_112127_, p_112131_, p_112132_, p_112133_, p_112136_);
        addVertex(p_112120_, p_112121_, p_112122_, alpha, p_112128_, p_112131_, p_112132_, p_112133_, p_112135_);
    }

    private static void addVertex(Matrix4f p_112107_, Matrix3f p_112108_, VertexConsumer p_112109_, float alpha, int p_112114_, float p_112115_, float p_112116_, float p_112117_, float p_112118_) {
        RenderBlockUtils.setNormal(p_112109_.addVertex(p_112107_, p_112115_, (float)p_112114_, p_112116_).setColor(1.0F, 1.0F, 1.0F, alpha).setUv(p_112117_, p_112118_).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880), p_112108_, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    public int getViewDistance() {
        return 256;
    }

    public boolean shouldRender(NightBeaconBlockEntity p_173531_, Vec3 p_173532_) {
        return Vec3.atCenterOf(p_173531_.getBlockPos()).multiply(1.0D, 0.0D, 1.0D).closerThan(p_173532_.multiply(1.0D, 0.0D, 1.0D), (double)this.getViewDistance());
    }
}
