package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ModGhastModel;
import com.Polarice3.Goety.common.entities.ally.GhastServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class GhastServantRenderer extends MobRenderer<GhastServant, GhastServantRenderer.State, ModGhastModel> {
    private static final Identifier GHAST_LOCATION = Identifier.parse("textures/entity/ghast/ghast.png");
    private static final Identifier GHAST_SHOOTING_LOCATION = Identifier.parse("textures/entity/ghast/ghast_shooting.png");

    public GhastServantRenderer(EntityRendererProvider.Context p_i50961_1_) {
        super(p_i50961_1_, new ModGhastModel(p_i50961_1_.bakeLayer(ModModelLayer.MALGHAST)), 1.0F);
        this.addLayer(new ServantBandsLayer(this));
    }

    @Override
    public Identifier getTextureLocation(State state) {
        if (state.charging){
            return GHAST_SHOOTING_LOCATION;
        }
        return GHAST_LOCATION;
    }

    protected void scale(State state, PoseStack pMatrixStack) {
        float f = state.swelling;
        if (f < 0.0F) {
            f = 0.0F;
        }
        f = 1.0F / (f * f * f * f * f * 2.0F + 1.0F);
        float var5 = (8.0F + f) / 2.0F;
        float var6 = (8.0F + 1.0F / f) / 2.0F;
        pMatrixStack.scale(var6, var5, var6);
    }

    private static class ServantBandsLayer extends RenderLayer<State, ModGhastModel> {
        private static final Identifier TEXTURE = Goety.location("textures/entity/servants/ghast_servant_bands.png");

        ServantBandsLayer(RenderLayerParent<State, ModGhastModel> renderer) {
            super(renderer);
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State state,
                           float yRot, float xRot) {
            if (MobsConfig.GhastServantTexture.get() && !state.hostile) {
                coloredCutoutModelCopyLayerRender(this.getParentModel(), TEXTURE, pose, collector, light, state, -1, 1);
            }
        }
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(GhastServant entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.charging = entity.isCharging();
        state.hostile = entity.isHostile();
        state.swelling = entity.getSwelling(partialTick);
    }

    public static class State extends LivingEntityRenderState {
        public boolean charging;
        public boolean hostile;
        public float swelling;
    }
}
