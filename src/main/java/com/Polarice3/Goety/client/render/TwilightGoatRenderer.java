package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ally.TwilightGoat;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.animal.goat.GoatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.GoatRenderState;
import net.minecraft.resources.Identifier;

public class TwilightGoatRenderer extends MobRenderer<TwilightGoat, TwilightGoatRenderer.State, GoatModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/twilight_goat/twilight_goat.png");

    public TwilightGoatRenderer(EntityRendererProvider.Context context) {
        super(context, new GoatModel(context.bakeLayer(ModelLayers.GOAT)), 0.7F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TwilightGoat entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.hasLeftHorn = entity.hasLeftHorn();
        state.hasRightHorn = entity.hasRightHorn();
        state.rammingXHeadRot = entity.getRammingXHeadRot();
        state.upgraded = entity.isUpgraded();
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        if (state.upgraded) {
            pose.scale(1.25F, 1.25F, 1.25F);
        }
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    public static class State extends GoatRenderState {
        boolean upgraded;
    }
}
