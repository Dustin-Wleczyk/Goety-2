package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ally.spider.SpiderServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.spider.SpiderModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

public class SpiderServantRenderer<T extends SpiderServant>
        extends MobRenderer<T, SpiderServantRenderer.State, SpiderModel> {
    private static final Identifier SPIDER_LOCATION = Goety.location("textures/entity/servants/spider/spider_servant.png");
    private static final Identifier ORIGINAL = Identifier.parse("textures/entity/spider/spider.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location("textures/entity/servants/spider/spider_servant_eyes.png"));

    public SpiderServantRenderer(EntityRendererProvider.Context context) {
        this(context, ModelLayers.SPIDER);
    }

    public SpiderServantRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer) {
        super(context, new SpiderModel(context.bakeLayer(layer)), 0.8F);
        this.addLayer(new RenderLayer<State, SpiderModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State state, float yaw, float pitch) {
                collector.submitModel(getParentModel(), state, pose, EYES, LightCoordsUtil.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY, state.outlineColor);
            }
        });
    }

    @Override
    protected float getFlipDegrees() {
        return 180.0F;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.texture = selectTexture(entity);
    }

    protected Identifier selectTexture(T entity) {
        return entity.isHostile() || !MobsConfig.SpiderServantTexture.get() ? ORIGINAL : SPIDER_LOCATION;
    }

    public static class State extends LivingEntityRenderState {
        private Identifier texture;
    }
}
