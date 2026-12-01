package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.BroodMotherModel;
import com.Polarice3.Goety.client.render.model.BroodMotherModel.State;
import com.Polarice3.Goety.common.entities.neutral.AbstractBroodMother;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class BroodMotherRenderer<T extends AbstractBroodMother> extends MobRenderer<T, State, BroodMotherModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/spider/brood_mother_servant.png");
    private static final Identifier HOSTILE = Goety.location("textures/entity/servants/spider/brood_mother.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location("textures/entity/servants/spider/brood_mother_eyes.png"));

    public BroodMotherRenderer(EntityRendererProvider.Context context) {
        super(context, new BroodMotherModel(context.bakeLayer(ModModelLayer.BROOD_MOTHER)), 1.6F);
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return EYES;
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
        state.hostile = entity.isHostile();
        state.tickCount = entity.tickCount;
        state.mouthPhase = 0.01F * (entity.getId() % 10);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.shootAnimationState.copyFrom(entity.shootAnimationState);
        state.layEggsAnimationState.copyFrom(entity.layEggsAnimationState);
        state.chargeAnimationState.copyFrom(entity.chargeAnimationState);
        state.backOffAnimationState.copyFrom(entity.backOffAnimationState);
        state.jumpAnimationState.copyFrom(entity.jumpAnimationState);
        state.deathAnimationState.copyFrom(entity.deathAnimationState);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.hostile ? HOSTILE : TEXTURE;
    }
    @Override
    protected float getFlipDegrees() {
        return 180.0F;
    }
}
