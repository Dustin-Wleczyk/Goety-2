package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.entity.state.UndeadRenderState;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.IrkModel;
import com.Polarice3.Goety.common.entities.neutral.Minion;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class IrkRenderer extends MobRenderer<Minion, IrkRenderer.State, IrkModel> {
    private static final Identifier VEX_TEXTURE = Goety.location("textures/entity/illagers/irk.png");
    private static final Identifier VEX_CHARGING_TEXTURE = Goety.location("textures/entity/illagers/irk_charging.png");

    public IrkRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new IrkModel(renderManagerIn.bakeLayer(ModModelLayer.IRK)), 0.3F);
    }

    protected int getBlockLightLevel(Minion entityIn, BlockPos partialTicks) {
        return 15;
    }

    public Identifier getTextureLocation(State state) {
        return state.charging ? VEX_CHARGING_TEXTURE : VEX_TEXTURE;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Minion entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.charging = entity.isCharging();
        state.swingAnimation = entity.getSwingAnimation(partialTick);
    }

    public static class State extends UndeadRenderState {
        public boolean charging;
    }
}
