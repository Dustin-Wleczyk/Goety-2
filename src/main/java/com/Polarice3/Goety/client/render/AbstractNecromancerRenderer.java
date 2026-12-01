package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.NecromancerModel.State;
import com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public abstract class AbstractNecromancerRenderer<T extends AbstractNecromancer, M extends EntityModel<State>> extends MobRenderer<T, State, M> {
    private final float baseSize;
    private final Identifier hostileTexture;
    private final Identifier servantTexture;

    protected AbstractNecromancerRenderer(EntityRendererProvider.Context context, M model, float baseSize,
                                          Identifier hostileTexture, Identifier servantTexture, Identifier glowTexture) {
        super(context, model, 0.5F);
        this.baseSize = baseSize;
        this.hostileTexture = hostileTexture;
        this.servantTexture = servantTexture;
        RenderType glow = RenderTypes.eyes(glowTexture);
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return glow;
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
        state.servant = !entity.isHostile() && MobsConfig.NecromancerServantTexture.get();
        state.necroLevel = entity.getNecroLevel();
        state.dead = entity.isDeadOrDying();
        state.shaking = entity.cantDo > 0;
        state.riding = entity.isPassenger() && entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
        state.normalWalk = entity.isIdleOrNoAnimation();
        state.attackSpeed = entity.getAttackSpeed();
        state.capeSpeed = 1.0F;
        if (entity.getFallFlyingTicks() > 4) {
            float speed = (float) entity.getDeltaMovement().lengthSqr() / 0.2F;
            state.capeSpeed = Math.max(1.0F, speed * speed * speed);
        }
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.summonAnimationState.copyFrom(entity.summonAnimationState);
        state.spellAnimationState.copyFrom(entity.spellAnimationState);
    }

    @Override
    protected void scale(State state, PoseStack poses) {
        float size = this.baseSize + Math.max(state.necroLevel * 0.15F, 0.0F);
        poses.scale(size, size, size);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.servant ? this.servantTexture : this.hostileTexture;
    }
}
