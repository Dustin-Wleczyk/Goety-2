package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ScatterMineModel;
import com.Polarice3.Goety.common.entities.projectiles.ScatterBomb;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;

public class ScatterBombRenderer extends EntityRenderer<ScatterBomb, ProjectileRotationState> {
    private static final RenderType GLOW = RenderTypes.eyes(Goety.location("textures/entity/projectiles/scatter_mine_glow.png"));
    private final ScatterMineModel model;

    public ScatterBombRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ScatterMineModel(context.bakeLayer(ModModelLayer.SCATTER_MINE));
        this.shadowRadius = 0.5F;
    }

    @Override
    public ProjectileRotationState createRenderState() {
        return new ProjectileRotationState();
    }

    @Override
    public void extractRenderState(ScatterBomb entity, ProjectileRotationState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.extractRotation(entity, partialTick);
    }

    @Override
    public void submit(ProjectileRotationState state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.0F, -1.25F, 0.0F);
        nodes.submitModel(this.model, state, pose, GLOW, LightCoordsUtil.FULL_SKY,
                OverlayTexture.NO_OVERLAY, 0x80FFFFFF, null, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, nodes, camera);
    }
}
