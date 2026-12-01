package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.VisibleEmissiveLayer;
import com.Polarice3.Goety.client.render.model.PoisonQuillVineModel;
import com.Polarice3.Goety.client.render.model.PoisonQuillVineModel.State;
import com.Polarice3.Goety.common.entities.neutral.PoisonAnemone;
import com.Polarice3.Goety.common.entities.neutral.PoisonQuillVine;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class PoisonQuillVineRenderer<T extends PoisonQuillVine> extends MobRenderer<T, State, PoisonQuillVineModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/monolith/poison_quill_vine/poison_quill_vine.png");
    private static final Identifier ORIGINAL = Goety.location("textures/entity/monolith/poison_quill_vine/poison_quill_vine_original.png");
    private static final Identifier ALTERNATE = Goety.location("textures/entity/monolith/poison_quill_vine/poison_anemone.png");
    private static final RenderType GLOW = RenderTypes.eyes(Goety.location("textures/entity/monolith/poison_quill_vine/poison_quill_vine_glow.png"));
    private static final RenderType ORIGINAL_GLOW = RenderTypes.eyes(Goety.location("textures/entity/monolith/poison_quill_vine/poison_quill_vine_glow_original.png"));
    private static final RenderType ALTERNATE_GLOW = RenderTypes.eyes(Goety.location("textures/entity/monolith/poison_quill_vine/poison_anemone_glow.png"));

    public PoisonQuillVineRenderer(EntityRendererProvider.Context context) {
        super(context, new PoisonQuillVineModel(context.bakeLayer(ModModelLayer.POISON_QUILL_VINE)), 0.5F);
        this.addLayer(new VisibleEmissiveLayer<>(this, state -> {
            if (state.alternate) {
                return ALTERNATE_GLOW;
            }
            return state.servant ? GLOW : ORIGINAL_GLOW;
        }));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.alternate = entity instanceof PoisonAnemone;
        state.servant = !entity.isHostile() && MobsConfig.PoisonQuillVineTexture.get();
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.shootAnimationState.copyFrom(entity.shootAnimationState);
        state.burstAnimationState.copyFrom(entity.burstAnimationState);
        state.burrowAnimationState.copyFrom(entity.burrowAnimationState);
        state.holdAnimationState.copyFrom(entity.holdAnimationState);
        state.openAnimationState.copyFrom(entity.openAnimationState);
        state.closeAnimationState.copyFrom(entity.closeAnimationState);
        state.targetAnimationState.copyFrom(entity.targetAnimationState);
        state.docileAnimationState.copyFrom(entity.docileAnimationState);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        if (state.alternate) {
            return ALTERNATE;
        }
        return state.servant ? TEXTURE : ORIGINAL;
    }
}
