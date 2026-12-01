package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.EntangleVinesModel;
import com.Polarice3.Goety.common.entities.projectiles.EntangleVines;
import com.Polarice3.Goety.common.entities.projectiles.SnarelingGoop;
import com.Polarice3.Goety.common.entities.projectiles.SpiderWeb;
import com.Polarice3.Goety.common.entities.projectiles.TangleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;

public class EntangleVinesRenderer<T extends TangleEntity> extends EntityRenderer<T, EntangleVinesRenderer.State> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/entangle_vines.png");
    private final EntangleVinesModel model;
    private final RenderType renderType;

    public EntangleVinesRenderer(EntityRendererProvider.Context context) {
        this(context, TEXTURE, false);
    }

    protected EntangleVinesRenderer(EntityRendererProvider.Context context, Identifier texture, boolean wraith) {
        super(context);
        this.model = new EntangleVinesModel(context.bakeLayer(ModModelLayer.ENTANGLE_VINES));
        this.renderType = wraith ? ModRenderType.wraith(texture) : this.model.renderType(texture);
    }

    public static final class State extends EntityRenderState {
        public final AnimationState hidden = new AnimationState();
        public final AnimationState hold = new AnimationState();
        public final AnimationState burst = new AnimationState();
        public final AnimationState burrow = new AnimationState();
        private float yaw;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yaw = entity.getYRot();
        switch (entity) {
            case EntangleVines vines -> {
                state.hidden.copyFrom(vines.hiddenAnimationState);
                state.hold.copyFrom(vines.holdAnimationState);
                state.burst.copyFrom(vines.burstAnimationState);
                state.burrow.copyFrom(vines.burrowAnimationState);
            }
            case SpiderWeb web -> {
                state.hold.copyFrom(web.holdAnimationState);
                state.burrow.copyFrom(web.burrowAnimationState);
            }
            case SnarelingGoop goop -> {
                state.hold.copyFrom(goop.holdAnimationState);
                state.burrow.copyFrom(goop.burrowAnimationState);
            }
            default -> {
                state.hidden.stop();
                state.hold.stop();
                state.burst.stop();
                state.burrow.stop();
            }
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.rotateDegrees(Axis.YP, 90.0F - state.yaw);
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0D, -1.45D, 0.0D);
        collector.submitModel(this.model, state, pose, this.renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, -1);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }
}
