package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.BlastlingModel;
import com.Polarice3.Goety.client.render.model.BlastlingModel.State;
import com.Polarice3.Goety.common.entities.neutral.ender.AbstractBlastling;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.client.render.layer.VisibleEmissiveLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class BlastlingRenderer<T extends AbstractBlastling> extends MobRenderer<T, State, BlastlingModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/enderling/blastling.png");
    private static final Identifier SERVANT_TEXTURE = Goety.location("textures/entity/enderling/servants/blastling.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location("textures/entity/enderling/blastling_glow.png"));
    private static final RenderType SERVANT_EYES = RenderTypes.eyes(Goety.location("textures/entity/enderling/servants/blastling_glow.png"));
    private static final List<RenderType> FIRE_TYPES = IntStream.range(0, 31)
            .mapToObj(frame -> ModRenderType.wraith(Goety.location("textures/entity/enderling/fire/" + frame + ".png")))
            .toList();

    public BlastlingRenderer(EntityRendererProvider.Context context) {
        super(context, new BlastlingModel(context.bakeLayer(ModModelLayer.BLASTLING)), 0.5F);
        this.addLayer(new VisibleEmissiveLayer<>(this, state -> state.servant ? SERVANT_EYES : EYES));
        this.addLayer(new VisibleEmissiveLayer<>(this, state -> FIRE_TYPES.get(state.fireFrame)));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.dead = entity.isDeadOrDying();
        state.servant = !entity.isHostile() && MobsConfig.BlastlingServantTexture.get();
        state.fireFrame = entity.tickCount % 31;
        state.scaleAnimationState.start(entity.tickCount);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.preAttackAnimationState.copyFrom(entity.preAttackAnimationState);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.postAttackAnimationState.copyFrom(entity.postAttackAnimationState);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.servant ? SERVANT_TEXTURE : TEXTURE;
    }

}
