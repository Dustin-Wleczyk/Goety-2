package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.LeapleafModel;
import com.Polarice3.Goety.client.render.model.LeapleafModel.State;
import com.Polarice3.Goety.common.entities.ally.Leapleaf;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.client.render.layer.VisibleEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class LeapleafRenderer<T extends Leapleaf> extends MobRenderer<T, State, LeapleafModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/leapleaf/leapleaf.png");
    private static final Identifier ORIGINAL = Goety.location("textures/entity/servants/leapleaf/leapleaf_original.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location("textures/entity/servants/leapleaf/leapleaf_glow.png"));
    private static final RenderType ORIGINAL_EYES = RenderTypes.eyes(Goety.location("textures/entity/servants/leapleaf/leapleaf_original_glow.png"));

    public LeapleafRenderer(EntityRendererProvider.Context context) {
        super(context, new LeapleafModel(context.bakeLayer(ModModelLayer.LEAPLEAF)), 1.0F);
        this.addLayer(new VisibleEmissiveLayer<>(this, state -> state.servant ? EYES : ORIGINAL_EYES));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.dead = entity.isDeadOrDying();
        state.resting = entity.isResting();
        state.walking = entity.canAnimateMove() && entity.isMoving();
        state.servant = !entity.isHostile() && MobsConfig.LeapleafTexture.get();
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.smashAnimationState.copyFrom(entity.smashAnimationState);
        state.chargeAnimationState.copyFrom(entity.chargeAnimationState);
        state.leapAnimationState.copyFrom(entity.leapAnimationState);
        state.restAnimationState.copyFrom(entity.restAnimationState);
        state.alertAnimationState.copyFrom(entity.alertAnimationState);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.servant ? TEXTURE : ORIGINAL;
    }

}
