package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.IceGolemModel;
import com.Polarice3.Goety.client.render.model.IceGolemModel.State;
import com.Polarice3.Goety.common.entities.ally.golem.IceGolem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class IceGolemRenderer<T extends IceGolem> extends MobRenderer<T, State, IceGolemModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/ice_golem.png");
    private static final Identifier OVERLAY = Goety.location("textures/entity/servants/ice_golem_spikes.png");

    public IceGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new IceGolemModel(context.bakeLayer(ModModelLayer.ICE_GOLEM)), 1.0F);
        IceGolemModel overlayModel = new IceGolemModel(context.bakeLayer(ModModelLayer.ICE_GOLEM));
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poses, SubmitNodeCollector queue, int light, State state, float yaw, float pitch) {
                if (state.upgraded) {
                    coloredCutoutModelCopyLayerRender(overlayModel, OVERLAY, poses, queue, light, state, -1, 1);
                }
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.dead = entity.isDeadOrDying();
        state.speed = (float) entity.getDeltaMovement().horizontalDistance();
        state.upgraded = entity.isUpgraded();
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.walkAnimationState.copyFrom(entity.walkAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.smashAnimationState.copyFrom(entity.smashAnimationState);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

}
