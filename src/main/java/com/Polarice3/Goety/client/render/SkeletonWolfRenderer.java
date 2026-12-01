package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.SkeletonWolfModel;
import com.Polarice3.Goety.client.render.model.SkeletonWolfModel.State;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.SkeletonWolf;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class SkeletonWolfRenderer extends MobRenderer<SkeletonWolf, State, SkeletonWolfModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/skeleton/skeleton_wolf.png");
    private static final Identifier HOSTILE = Goety.location("textures/entity/servants/skeleton/skeleton_wolf_angry.png");
    private static final Identifier COLLAR = Identifier.withDefaultNamespace("textures/entity/wolf/wolf_collar.png");

    public SkeletonWolfRenderer(EntityRendererProvider.Context context) {
        super(context, new SkeletonWolfModel(context.bakeLayer(ModelLayers.WOLF)), 0.5F);
        this.addLayer(new RenderLayer<State, SkeletonWolfModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (state.collarColor != null) {
                    coloredCutoutModelCopyLayerRender(getParentModel(), COLLAR, pose, nodes, light, state,
                            state.collarColor.getTextureDiffuseColor(), 1);
                }
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SkeletonWolf wolf, State state, float partialTick) {
        super.extractRenderState(wolf, state, partialTick);
        state.isAngry = wolf.isAggressive();
        state.isSitting = wolf.isSitting();
        state.tailAngle = wolf.getTailAngle();
        state.headRollAngle = wolf.getHeadRollAngle(partialTick);
        state.shakeAnim = wolf.getShakeAnim(partialTick);
        state.wetShade = wolf.isWet() ? wolf.getWetShade(partialTick) : 1.0F;
        state.howl.copyFrom(wolf.howlAnimationState);
        state.texture = state.isAngry ? HOSTILE : TEXTURE;
        state.collarColor = !wolf.isHostile() && wolf.getTrueOwner() != null ? wolf.getCollarColor() : null;
    }

    @Override
    protected int getModelTint(State state) {
        return ARGB.colorFromFloat(1.0F, state.wetShade, state.wetShade, state.wetShade);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }
}
