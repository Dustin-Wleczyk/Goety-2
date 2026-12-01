package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.MinistrosityModel;
import com.Polarice3.Goety.client.render.model.MinistrosityModel.State;
import com.Polarice3.Goety.common.entities.ally.golem.StoneMinistrosity;
import com.Polarice3.Goety.client.render.layer.VisibleEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class RedstoneMinistrosityRenderer<T extends StoneMinistrosity> extends MobRenderer<T, State, MinistrosityModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/ministrosity/redstone.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location("textures/entity/servants/ministrosity/eyes.png"));

    public RedstoneMinistrosityRenderer(EntityRendererProvider.Context context) {
        super(context, new MinistrosityModel(context.bakeLayer(ModModelLayer.MINISTROSITY)), 0.5F);
        this.addLayer(new VisibleEmissiveLayer<>(this, state -> EYES));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);

        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.sitAnimationState.copyFrom(entity.sitAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

}
