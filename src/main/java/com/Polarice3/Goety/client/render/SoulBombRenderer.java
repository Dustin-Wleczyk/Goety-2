package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ScatterMineModel;
import com.Polarice3.Goety.client.render.visual.TrailRenderer;
import com.Polarice3.Goety.common.entities.projectiles.SoulBomb;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.TrailEffect;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;

public class SoulBombRenderer extends EntityRenderer<SoulBomb, SoulBombRenderer.State> {
    private static final RenderType GLOW = RenderTypes.eyes(Goety.location("textures/entity/projectiles/soul_bomb.png"));
    private static final RenderType NECRO_GLOW = RenderTypes.eyes(Goety.location("textures/entity/projectiles/soul_bomb_necro.png"));
    private static final RenderType TRAIL = RenderTypes.entityTranslucent(Goety.location("textures/entity/projectiles/trail.png"));
    private static final ColorUtil TRAIL_COLOR = new ColorUtil(0x7cf2f5);
    private static final ColorUtil NECRO_COLOR = new ColorUtil(0x9df530);
    private final ScatterMineModel model;

    public SoulBombRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ScatterMineModel(context.bakeLayer(ModModelLayer.SCATTER_MINE));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SoulBomb entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.extractRotation(entity, partialTick);
        state.necro = entity.isNecro();
        state.trail = TrailRenderer.capture(entity.trail,
                new Vec3(state.x, state.y + entity.getBbHeight() * 0.5F, state.z), partialTick);
    }

    @Override
    protected int getBlockLightLevel(SoulBomb entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.0F, -1.25F, 0.0F);
        nodes.submitModel(this.model, state, pose, state.necro ? NECRO_GLOW : GLOW, LightCoordsUtil.FULL_SKY,
                OverlayTexture.NO_OVERLAY, 0x80FFFFFF, null, state.outlineColor);
        pose.popPose();
        ColorUtil color = state.necro ? NECRO_COLOR : TRAIL_COLOR;
        pose.pushPose();
        pose.translate(-state.x, -state.y, -state.z);
        TrailRenderer.submit(state.trail, TRAIL, pose, nodes, camera, TrailEffect.TrailOffsetFunction.FACE_CAMERA,
                false, color.red(), color.green(), color.blue(), 1.0F, LightCoordsUtil.FULL_BRIGHT);
        pose.popPose();
        super.submit(state, pose, nodes, camera);
    }

    public static final class State extends ProjectileRotationState {
        private boolean necro;
        private TrailRenderer.Snapshot trail;
    }
}
