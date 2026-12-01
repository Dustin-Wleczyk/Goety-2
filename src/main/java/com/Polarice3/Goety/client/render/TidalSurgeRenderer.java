package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.TidalSurgeModel;
import com.Polarice3.Goety.common.entities.projectiles.AbstractWave;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;

import java.util.List;
import java.util.stream.IntStream;

public class TidalSurgeRenderer<T extends AbstractWave> extends EntityRenderer<T, TidalSurgeRenderer.State> {
    private static final List<RenderType> WAVE = waveFrames("surge");
    private static final List<RenderType> OVERLAY = waveFrames("overlay");
    private final TidalSurgeModel model;

    public TidalSurgeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new TidalSurgeModel(context.bakeLayer(ModModelLayer.TIDAL_SURGE));
    }

    private static List<RenderType> waveFrames(String prefix) {
        return IntStream.range(0, 4)
                .mapToObj(frame -> RenderTypes.entityTranslucent(Goety.location("textures/entity/projectiles/tidal_surge/" + prefix + "_" + frame + ".png")))
                .toList();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.extractRotation(entity, partialTicks);
        state.waveAge = entity.activeWaveTicks + partialTicks;
        state.waveScale = entity.getWaveScale();
        state.slam = entity.getSlamAmount(partialTicks) * 1.4F;
        state.frame = Math.floorMod(entity.activeWaveTicks, 12) / 3;
        state.waterColor = ARGB.opaque(entity.level().getBiome(entity.blockPosition()).value().getWaterColor());
        state.overlayColor = ARGB.color(
                Math.min(255, ARGB.red(state.waterColor) + 128),
                Math.min(255, ARGB.green(state.waterColor) + 128),
                Math.min(255, ARGB.blue(state.waterColor) + 128));
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector queue, CameraRenderState camera) {
        if (state.isInvisible) {
            return;
        }
        poses.pushPose();
        poses.translate(0.0, 1.5, 0.0);
        poses.rotateDegrees(Axis.YN, state.yaw + 180.0F);
        float grow = state.waveAge / 10.0F;
        poses.translate(0.0, -0.1 + (1.0 - grow * 0.5) * -1.0, -0.5);
        poses.scale((0.2F + grow) * 0.9F, -1.0F, 1.0F);
        queue.submitModel(this.model, state, poses, WAVE.get(state.frame), state.lightCoords, OverlayTexture.NO_OVERLAY,
                state.waterColor, null, state.outlineColor);
        queue.order(1).submitModel(this.model, state, poses, OVERLAY.get(state.frame), state.lightCoords, OverlayTexture.NO_OVERLAY,
                state.overlayColor, null, state.outlineColor);
        poses.popPose();
        super.submit(state, poses, queue, camera);
    }

    public static final class State extends ProjectileRotationState {
        public float waveAge;
        public float waveScale;
        public float slam;
        private int waterColor;
        private int overlayColor;
        private int frame;
    }
}
