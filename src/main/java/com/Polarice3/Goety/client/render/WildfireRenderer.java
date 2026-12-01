package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.WildfireModel;
import com.Polarice3.Goety.client.render.model.WildfireModel.State;
import com.Polarice3.Goety.common.entities.neutral.Wildfire;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class WildfireRenderer<T extends Wildfire> extends MobRenderer<T, State, WildfireModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/blaze/wildfire.png");
    private static final Identifier OVERLAY = Goety.location("textures/entity/servants/blaze/wildfire_servant_bands.png");

    public WildfireRenderer(EntityRendererProvider.Context context) {
        super(context, new WildfireModel(context.bakeLayer(ModModelLayer.WILDFIRE)), 0.5F);
        WildfireModel overlayModel = new WildfireModel(context.bakeLayer(ModModelLayer.WILDFIRE));
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poses, SubmitNodeCollector queue, int light, State state, float yaw, float pitch) {
                if (state.showBands) {
                    coloredCutoutModelCopyLayerRender(overlayModel, OVERLAY, poses, queue, light, state, -1, 1);
                }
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
        state.dead = entity.isDeadOrDying();
        state.walking = entity.canAnimateMove();
        state.shields = entity.getShields();
        state.showBands = MobsConfig.WildfireTexture.get() && !entity.isHostile();
        state.spinAnimationState.copyFrom(entity.spinAnimationState);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.shockwaveAnimationState.copyFrom(entity.shockwaveAnimationState);
        state.shootAnimationState.copyFrom(entity.shootAnimationState);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }
    @Override
    protected void scale(State state, PoseStack poses) {
        poses.scale(1.4F, 1.4F, 1.4F);
    }

    @Override
    protected int getBlockLightLevel(T entity, BlockPos pos) {
        return 15;
    }
}
