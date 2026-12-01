package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.visual.TrailRenderer;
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
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import com.Polarice3.Goety.client.render.model.SmackStoneModel;
import com.Polarice3.Goety.common.entities.projectiles.SmackStone;

public class SmackStoneRenderer extends EntityRenderer<SmackStone, SmackStoneRenderer.State> {
    private static final RenderType TEXTURE = RenderTypes.entityTranslucent(Goety.location("textures/entity/projectiles/smack_stone.png"));
    private static final RenderType FIERY = RenderTypes.entityTranslucent(Goety.location("textures/entity/projectiles/smack_stone_fiery.png"));
    private static final RenderType GLOW = RenderTypes.eyes(Goety.location("textures/entity/projectiles/smack_stone_fiery_glow.png"));
    private static final RenderType TRAIL = RenderTypes.entityCutout(Goety.location("textures/entity/projectiles/solid_trail.png"));
    private static final ColorUtil STONE_COLOR = new ColorUtil(0x79553a);
    private static final ColorUtil FIERY_COLOR = new ColorUtil(0xca4e06);
    private final SmackStoneModel model;

    public SmackStoneRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SmackStoneModel(context.bakeLayer(ModModelLayer.SMACK_STONE));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SmackStone entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.extractRotation(entity, partialTick);
        state.fiery = entity.getFiery() > 0;
        state.trail = TrailRenderer.capture(entity.trail, new Vec3(state.x, state.y + entity.getBbHeight() * 0.5F, state.z), partialTick);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.scale(-1.0F, -1.0F, 1.0F);
        nodes.submitModel(this.model, state, pose, state.fiery ? FIERY : TEXTURE, LightCoordsUtil.FULL_SKY,
                OverlayTexture.NO_OVERLAY, 0x80FFFFFF, null, state.outlineColor);
        nodes.submitModel(this.model, state, pose, GLOW, LightCoordsUtil.FULL_SKY,
                OverlayTexture.NO_OVERLAY, 0x80FFFFFF, null, state.outlineColor);
        pose.popPose();
        ColorUtil color = state.fiery ? FIERY_COLOR : STONE_COLOR;
        pose.pushPose();
        pose.translate(-state.x, -state.y, -state.z);
        TrailRenderer.submit(state.trail, TRAIL, pose, nodes, camera, TrailEffect.TrailOffsetFunction.FACE_CAMERA,
                true, color.red(), color.green(), color.blue(), 1.0F, LightCoordsUtil.FULL_BRIGHT);
        pose.popPose();
        super.submit(state, pose, nodes, camera);
    }

    public static final class State extends ProjectileRotationState {
        private boolean fiery;
        private TrailRenderer.Snapshot trail;
    }
}
