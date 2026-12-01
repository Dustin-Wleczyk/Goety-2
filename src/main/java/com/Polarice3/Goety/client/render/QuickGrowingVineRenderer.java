package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.VisibleEmissiveLayer;
import com.Polarice3.Goety.client.render.model.QuickGrowingVineModel;
import com.Polarice3.Goety.client.render.model.QuickGrowingVineModel.State;
import com.Polarice3.Goety.common.entities.neutral.QuickGrowingKelp;
import com.Polarice3.Goety.common.entities.neutral.QuickGrowingVine;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class QuickGrowingVineRenderer<T extends QuickGrowingVine> extends MobRenderer<T, State, QuickGrowingVineModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/monolith/quick_growing_vine/quick_growing_vine.png");
    private static final Identifier ORIGINAL = Goety.location("textures/entity/monolith/quick_growing_vine/quick_growing_vine_original.png");
    private static final Identifier ALTERNATE = Goety.location("textures/entity/monolith/quick_growing_vine/quick_growing_kelp.png");
    private static final RenderType GLOW = RenderTypes.eyes(Goety.location("textures/entity/monolith/quick_growing_vine/quick_growing_vine_glow.png"));
    private static final RenderType ORIGINAL_GLOW = RenderTypes.eyes(Goety.location("textures/entity/monolith/quick_growing_vine/quick_growing_vine_glow_original.png"));
    private static final RenderType ALTERNATE_GLOW = RenderTypes.eyes(Goety.location("textures/entity/monolith/quick_growing_vine/quick_growing_kelp_glow.png"));

    public QuickGrowingVineRenderer(EntityRendererProvider.Context context) {
        super(context, new QuickGrowingVineModel(context.bakeLayer(ModModelLayer.QUICK_GROWING_VINE)), 0.5F);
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
        state.alternate = entity instanceof QuickGrowingKelp;
        state.servant = !entity.isHostile() && MobsConfig.QuickGrowingVineTexture.get();
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.burstAnimationState.copyFrom(entity.burstAnimationState);
        state.burrowAnimationState.copyFrom(entity.burrowAnimationState);
        state.holdAnimationState.copyFrom(entity.holdAnimationState);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        if (state.alternate) {
            return ALTERNATE;
        }
        return state.servant ? TEXTURE : ORIGINAL;
    }
}
