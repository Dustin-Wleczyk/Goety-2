package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

public abstract class GoetySpiderRenderer<T extends Mob, M extends EntityModel<GoetySpiderRenderer.State>>
        extends MobRenderer<T, GoetySpiderRenderer.State, M> {
    private final Function<T, Identifier> texture;
    private final Function<T, AnimationState> attack;
    private final boolean translucent;

    protected GoetySpiderRenderer(EntityRendererProvider.Context context, M model, float shadow, String eyes,
                                  boolean translucent, Function<T, Identifier> texture, Function<T, AnimationState> attack) {
        super(context, model, shadow);
        this.texture = texture;
        this.attack = attack;
        this.translucent = translucent;
        RenderType eyesType = RenderTypes.eyes(texture(eyes));
        this.addLayer(new EyesLayer<State, M>(this) {
            @Override
            public RenderType renderType() {
                return eyesType;
            }
        });
    }

    protected static Identifier texture(String name) {
        return Goety.location("textures/entity/servants/spider/" + name + ".png");
    }

    @Override
    protected float getFlipDegrees() {
        return 180.0F;
    }

    @Override
    protected @Nullable RenderType getRenderType(State state, boolean bodyVisible, boolean transparent, boolean glowing) {
        if (!this.translucent) {
            return super.getRenderType(state, bodyVisible, transparent, glowing);
        }
        if (transparent) {
            return RenderTypes.entityTranslucentCull(state.texture);
        }
        if (bodyVisible) {
            return RenderTypes.entityTranslucent(state.texture);
        }
        return glowing ? RenderTypes.outline(state.texture) : null;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.texture = this.texture.apply(entity);
        AnimationState attackState = this.attack.apply(entity);
        if (attackState == null) {
            state.attack.stop();
        } else {
            state.attack.copyFrom(attackState);
        }
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }

    public static final class State extends LivingEntityRenderState {
        public final AnimationState attack = new AnimationState();
        private Identifier texture;
    }
}
