package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

abstract class GoetySlimeRenderer<T extends Mob, M extends EntityModel<? super GoetySlimeRenderer.State>>
        extends MobRenderer<T, GoetySlimeRenderer.State, M> {
    private static final Identifier EYES = Goety.location("textures/entity/crypt_slime_eyes.png");

    GoetySlimeRenderer(EntityRendererProvider.Context context, M model) {
        super(context, model, 0.25F);
    }

    @Override
    protected float getShadowRadius(State state) {
        return state.size * 0.25F;
    }

    @Override
    protected void scale(State state, PoseStack poseStack) {
        poseStack.scale(0.999F, 0.999F, 0.999F);
        poseStack.translate(0.0F, 0.001F, 0.0F);
        this.scaleCube(state, poseStack);
    }

    protected void scaleCube(State state, PoseStack poseStack) {
        float squish = state.squish / (state.size * 0.5F + 1.0F);
        float width = 1.0F / (squish + 1.0F);
        poseStack.scale(width * state.size, state.size / width, width * state.size);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }

    protected void addEyes() {
        this.addLayer(new RenderLayer<State, M>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                nodes.order(1).submitModel(this.getParentModel(), state, pose, RenderTypes.eyes(EYES),
                        light, OverlayTexture.NO_OVERLAY, state.outlineColor);
            }
        });
    }

    protected void addDetails(M model) {
        this.addLayer(new RenderLayer<State, M>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (state.secretTexture != null) {
                    coloredCutoutModelCopyLayerRender(model, state.secretTexture, pose, nodes, light, state, -1, 1);
                }
                if (state.fishTexture != null) {
                    coloredCutoutModelCopyLayerRender(model, state.fishTexture, pose, nodes, light, state, -1, 1);
                }
            }
        });
    }

    protected void addOuterLayer(M model) {
        this.addLayer(new RenderLayer<State, M>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (!state.isInvisible || state.appearsGlowing()) {
                    var renderType = state.isInvisible
                            ? RenderTypes.outline(state.texture)
                            : RenderTypes.entityTranslucent(state.texture);
                    nodes.order(2).submitModel(model, state, pose, renderType, light,
                            LivingEntityRenderer.getOverlayCoords(state, 0.0F), state.outlineColor);
                }
            }
        });
    }

    public static final class State extends SlimeRenderState {
        Identifier texture;
        Identifier secretTexture;
        Identifier fishTexture;
    }
}
