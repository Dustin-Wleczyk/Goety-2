package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.WightModel;
import com.Polarice3.Goety.client.render.model.WightModel.State;
import com.Polarice3.Goety.common.entities.hostile.Wight;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public class WightRenderer<T extends Wight> extends MobRenderer<T, State, WightModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/wight/wight.png");
    private static final Identifier EASTER_EGG = Goety.location("textures/entity/wight/waltuh.png");
    private static final Identifier DEATH_MASK = Goety.location("textures/entity/wight/wight_death.png");
    private static final RenderType DISSOLVE = RenderTypes.entityCutoutDissolve(TEXTURE, DEATH_MASK);
    private static final RenderType EASTER_DISSOLVE = RenderTypes.entityCutoutDissolve(EASTER_EGG, DEATH_MASK);
    public WightRenderer(EntityRendererProvider.Context context) {
        super(context, new WightModel(context.bakeLayer(ModModelLayer.WIGHT)), 0.5F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.easterEgg ? EASTER_EGG : TEXTURE;
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.dying = entity.isDeadOrDying();
        state.melee = entity.isMeleeAttacking();
        state.climbing = entity.isClimbing();
        state.fast = entity.attackFast;
        state.easterEgg = entity.isEasterEgg();
        float speed = entity.getFallFlyingTicks() > 4 ? (float) entity.getDeltaMovement().lengthSqr() / 0.2F : 1.0F;
        state.movementDivisor = Math.max(1.0F, speed * speed * speed);
        state.idle.copyFrom(entity.idleAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
        state.smash.copyFrom(entity.smashAnimationState);
        state.unleash.copyFrom(entity.unleashAnimationState);
        state.summon.copyFrom(entity.summonAnimationState);
        state.superSmash.copyFrom(entity.superSmashAnimationState);
    }

    @Override
    protected RenderType getRenderType(State state, boolean bodyVisible, boolean translucent, boolean glowing) {
        return state.deathTime > 0.0F ? (state.easterEgg ? EASTER_DISSOLVE : DISSOLVE)
                : super.getRenderType(state, bodyVisible, translucent, glowing);
    }

    @Override
    protected int getModelTint(State state) {
        return ARGB.white(1.0F - Mth.clamp(state.deathTime / 60.0F, 0.0F, 1.0F));
    }
}
