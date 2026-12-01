package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.WhispererModel;
import com.Polarice3.Goety.client.render.model.WhispererModel.State;
import com.Polarice3.Goety.common.entities.ally.Whisperer;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.common.entities.ally.Wavewhisperer;
import com.Polarice3.Goety.client.render.layer.VisibleEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class WhispererRenderer<T extends Whisperer> extends MobRenderer<T, State, WhispererModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/whisperer/whisperer.png");
    private static final Identifier ORIGINAL = Goety.location("textures/entity/servants/whisperer/whisperer_original.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location("textures/entity/servants/whisperer/whisperer_glow.png"));
    private static final RenderType ORIGINAL_EYES = RenderTypes.eyes(Goety.location("textures/entity/servants/whisperer/whisperer_original_glow.png"));
    private static final Identifier WAVE = Goety.location("textures/entity/servants/whisperer/wavewhisperer.png");
    private static final RenderType WAVE_EYES = RenderTypes.eyes(Goety.location("textures/entity/servants/whisperer/wavewhisperer_glow.png"));

    public WhispererRenderer(EntityRendererProvider.Context context) {
        super(context, new WhispererModel(context.bakeLayer(ModModelLayer.WHISPERER)), 0.5F);
        this.addLayer(new VisibleEmissiveLayer<>(this, state -> {
            if (state.wave) {
                return WAVE_EYES;
            }
            return state.servant ? EYES : ORIGINAL_EYES;
        }));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.dead = entity.isDeadOrDying();
        state.summoning = entity.isSummoning();
        state.walking = entity.isCurrentAnimation(Whisperer.IDLE);
        state.servant = !entity.isHostile() && MobsConfig.WhispererTexture.get();
        state.wave = entity instanceof Wavewhisperer;
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.summonAnimationState.copyFrom(entity.summonAnimationState);
        state.summonPoisonAnimationState.copyFrom(entity.summonPoisonAnimationState);
        state.summonThornsAnimationState.copyFrom(entity.summonThornsAnimationState);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        if (state.wave) {
            return WAVE;
        }
        return state.servant ? TEXTURE : ORIGINAL;
    }

}
