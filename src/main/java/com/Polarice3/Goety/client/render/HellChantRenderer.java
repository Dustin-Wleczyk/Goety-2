package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.HellChantModel;
import com.Polarice3.Goety.common.entities.projectiles.HellChant;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;

public class HellChantRenderer<T extends HellChant> extends EntityRenderer<T, ProjectileRotationState> {
    private static final RenderType TEXTURE = RenderTypes.entityTranslucent(Goety.location("textures/entity/projectiles/hell_chant.png"));
    private final HellChantModel model;

    public HellChantRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new HellChantModel(context.bakeLayer(ModModelLayer.SCREAM));
    }

    @Override
    public ProjectileRotationState createRenderState() {
        return new ProjectileRotationState();
    }

    @Override
    public void extractRenderState(T entity, ProjectileRotationState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.extractRotation(entity, partialTicks);
        state.yaw = entity.getYRot();
    }

    @Override
    public void submit(ProjectileRotationState state, PoseStack poses, SubmitNodeCollector queue, CameraRenderState camera) {
        poses.pushPose();
        poses.translate(0.0F, -0.7F, 0.0F);
        poses.rotateDegrees(Axis.YP, state.yaw);
        queue.submitModel(this.model, state, poses, TEXTURE, LightCoordsUtil.pack(15, 0), OverlayTexture.NO_OVERLAY, state.outlineColor);
        poses.popPose();
        super.submit(state, poses, queue, camera);
    }
}
