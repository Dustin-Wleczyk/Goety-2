package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.VolcanoModel;
import com.Polarice3.Goety.common.entities.neutral.AbstractMonolith;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class VolcanoRenderer extends EntityRenderer<AbstractMonolith, VolcanoRenderer.State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/monolith/volcano.png");
    private static final RenderType ACTIVE = RenderTypes.eyes(Goety.location("textures/entity/monolith/volcano_active.png"));
    private final VolcanoModel model;

    public VolcanoRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new VolcanoModel(context.bakeLayer(ModModelLayer.VOLCANO));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AbstractMonolith entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.yaw = entity.getYRot();
        state.glow = !entity.isEmerging() && !entity.isInvisible();
        state.heightOffset = entity.isEmerging() || entity.isDescending()
                ? entity.localEmergingTime() - Math.min(entity.localEmergingTime(), entity.getAge()) : 0.0F;
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector queue, CameraRenderState camera) {
        poses.pushPose();
        poses.rotateDegrees(Axis.YP, state.yaw);
        poses.scale(-1.0F, -1.0F, 1.0F);
        queue.submitModel(this.model, state, poses, this.model.renderType(TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        if (state.glow) {
            queue.order(1).submitModel(this.model, state, poses, ACTIVE, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
        poses.popPose();
        super.submit(state, poses, queue, camera);
    }

    public static final class State extends ProjectileRotationState {
        public float heightOffset;
        private boolean glow;
    }
}
