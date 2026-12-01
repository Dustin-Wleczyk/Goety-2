package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.HauntModel;
import com.Polarice3.Goety.common.entities.ally.undead.Haunt;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class HauntRenderer extends MobRenderer<Haunt, HauntRenderer.State, HauntModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/grave_golem/haunt.png");

    public HauntRenderer(EntityRendererProvider.Context p_174435_) {
        super(p_174435_, new HauntModel(p_174435_.bakeLayer(ModModelLayer.HAUNT)), 0.3F);
    }

    protected int getBlockLightLevel(Haunt p_116298_, BlockPos p_116299_) {
        return 15;
    }

    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Haunt entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.aggressive = entity.isAggressive();
        state.attackTime = entity.getSwingAnimation(partialTick);
    }

    public static class State extends LivingEntityRenderState {
        public boolean aggressive;
        public float attackTime;
    }
}
