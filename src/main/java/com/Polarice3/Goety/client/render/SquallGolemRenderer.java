package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.SquallGolemModel;
import com.Polarice3.Goety.client.render.model.SquallGolemModel.State;
import com.Polarice3.Goety.common.entities.ally.golem.SquallGolem;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

public class SquallGolemRenderer<T extends SquallGolem> extends MobRenderer<T, State, SquallGolemModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/squall_golem/squall_golem.png");
    private static final Identifier HOSTILE = Goety.location("textures/entity/servants/squall_golem/squall_golem_hostile.png");
    private static final RenderType GLOW = RenderTypes.eyes(Goety.location("textures/entity/servants/squall_golem/squall_golem_glow.png"));
    private static final RenderType HOSTILE_GLOW = RenderTypes.eyes(Goety.location("textures/entity/servants/squall_golem/squall_golem_hostile_glow.png"));

    public SquallGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new SquallGolemModel(context.bakeLayer(ModModelLayer.SQUALL_GOLEM)), 1.0F);
        this.addLayer(new RenderLayer<State, SquallGolemModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State state, float yaw, float pitch) {
                if (state.fansRunning) {
                    RenderType glow = state.friendlyTexture ? GLOW : HOSTILE_GLOW;
                    collector.submitModel(getParentModel(), state, pose, glow, LightCoordsUtil.FULL_BRIGHT,
                            OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.friendlyTexture ? TEXTURE : HOSTILE;
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.lookAtTarget = entity.isActivated() && !entity.isDeadOrDying();
        state.fansRunning = entity.isActivated() || entity.isStartingUp();
        state.aggressive = entity.isAggressive();
        state.friendlyTexture = MobsConfig.SquallGolemTexture.get() && !entity.isHostile();
        state.groundSpeed = Mth.sqrt((float) entity.getDeltaMovement().horizontalDistanceSqr());
        state.idle.copyFrom(entity.idleAnimationState);
        state.alert.copyFrom(entity.alertAnimationState);
        state.walk.copyFrom(entity.walkAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
        state.activate.copyFrom(entity.activateAnimationState);
        state.deactivate.copyFrom(entity.deactivateAnimationState);
        state.off.copyFrom(entity.offAnimationState);
    }
}
