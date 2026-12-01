package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ModGhastModel;
import com.Polarice3.Goety.common.entities.hostile.servants.Malghast;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class MalghastRenderer extends MobRenderer<Malghast, MalghastRenderer.State, ModGhastModel> {
    private static final Identifier GHAST_LOCATION = Goety.location("textures/entity/malghast/malghast.png");
    private static final Identifier GHAST_SHOOTING_LOCATION = Goety.location("textures/entity/malghast/malghast_shooting.png");
    private static final Identifier GHAST_SCREAMING_LOCATION = Goety.location("textures/entity/malghast/malghast_scream.png");

    public MalghastRenderer(EntityRendererProvider.Context p_i50961_1_) {
        super(p_i50961_1_, new ModGhastModel(p_i50961_1_.bakeLayer(ModModelLayer.MALGHAST)), 1.0F);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        if (state.charging){
            return GHAST_SHOOTING_LOCATION;
        } else if (state.screaming){
            return GHAST_SCREAMING_LOCATION;
        }
        return GHAST_LOCATION;
    }

    protected void scale(State state, PoseStack pMatrixStack) {
        float f = state.swelling;
        if (f < 0.0F) {
            f = 0.0F;
        }
        f = 1.0F / (f * f * f * f * f * 2.0F + 1.0F);
        float var5 = (3.0F + f) / 2.0F;
        float var6 = (3.0F + 1.0F / f) / 2.0F;
        pMatrixStack.scale(var6, var5, var6);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Malghast entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.charging = entity.isCharging();
        state.screaming = entity.hurtTime > 0 || entity.deathTime > 0;
        state.swelling = entity.getSwelling(partialTick);
    }

    public static class State extends LivingEntityRenderState {
        public boolean charging;
        public boolean screaming;
        public float swelling;
    }
}
