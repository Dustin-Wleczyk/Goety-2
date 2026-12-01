package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.HauntedSkullModel;
import com.Polarice3.Goety.common.entities.ally.undead.HauntedSkull;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class HauntedSkullRenderer extends MobRenderer<HauntedSkull, HauntedSkullRenderer.State, HauntedSkullModel> {
    public HauntedSkullRenderer(EntityRendererProvider.Context context) {
        super(context, new HauntedSkullModel(context.bakeLayer(ModModelLayer.HAUNTED_SKULL)), 0.3F);
    }

    @Override
    protected int getBlockLightLevel(HauntedSkull entity, BlockPos pos) {
        return 15;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(HauntedSkull entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.texture = entity.getResourceLocation();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }

    public static final class State extends LivingEntityRenderState {
        private Identifier texture;
    }
}
