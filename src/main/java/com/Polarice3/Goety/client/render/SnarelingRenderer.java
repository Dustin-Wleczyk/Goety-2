package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.SnarelingModel;
import com.Polarice3.Goety.client.render.model.SnarelingModel.State;
import com.Polarice3.Goety.common.entities.neutral.ender.AbstractSnareling;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.client.render.layer.VisibleEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class SnarelingRenderer<T extends AbstractSnareling> extends MobRenderer<T, State, SnarelingModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/enderling/snareling.png");
    private static final Identifier SERVANT_TEXTURE = Goety.location("textures/entity/enderling/servants/snareling.png");
    private static final RenderType EYES = ModRenderType.wraith(Goety.location("textures/entity/enderling/snareling_glow.png"));
    private static final RenderType SERVANT_EYES = RenderTypes.eyes(Goety.location("textures/entity/enderling/servants/snareling_glow.png"));

    public SnarelingRenderer(EntityRendererProvider.Context context) {
        super(context, new SnarelingModel(context.bakeLayer(ModModelLayer.SNARELING)), 0.5F);
        this.addLayer(new VisibleEmissiveLayer<>(this, state -> state.servant ? SERVANT_EYES : EYES));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.dead = entity.isDeadOrDying();
        state.servant = !entity.isHostile() && MobsConfig.SnarelingServantTexture.get();
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.shootAnimationState.copyFrom(entity.shootAnimationState);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.servant ? SERVANT_TEXTURE : TEXTURE;
    }

}
