package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.SpiderEggModel;
import com.Polarice3.Goety.common.entities.neutral.SpiderEgg;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class SpiderEggRenderer extends MobRenderer<SpiderEgg, SpiderEggRenderer.State, SpiderEggModel> {
    private static final Identifier TEXTURES = Goety.location("textures/entity/spider_egg.png");
    private static final Identifier HATCH = Goety.location("textures/entity/spider_egg_hatch.png");

    public SpiderEggRenderer(EntityRendererProvider.Context p_174452_) {
        super(p_174452_, new SpiderEggModel(p_174452_.bakeLayer(ModModelLayer.SPIDER_EGG)), 0.5F);
    }

    protected void scale(State state, PoseStack p_114047_) {
        float f = state.swelling;
        float f1 = 1.0F + Mth.sin(f * 100.0F) * f * 0.01F;
        f = Mth.clamp(f, 0.0F, 1.0F);
        f *= f;
        f *= f;
        float f2 = (1.0F + f * 0.1F) * f1;
        float f3 = f2 - 0.15F;
        p_114047_.scale(f3, f2, f3);
    }

    public Identifier getTextureLocation(State state) {
        if (state.hatching){
            return HATCH;
        }
        return TEXTURES;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SpiderEgg entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.hatching = entity.isHatching();
        state.swelling = entity.getSwelling(partialTick);
    }

    public static class State extends LivingEntityRenderState {
        public boolean hatching;
        public float swelling;
    }
}
