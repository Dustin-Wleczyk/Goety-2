package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.RipperModel;
import com.Polarice3.Goety.client.render.model.RipperModel.State;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Mob;

public abstract class AbstractRipperRenderer<T extends Mob> extends AgeableMobRenderer<T, State, RipperModel> {
    protected AbstractRipperRenderer(EntityRendererProvider.Context context) {
        super(context, new RipperModel(context.bakeLayer(ModModelLayer.RIPPER), false),
                new RipperModel(context.bakeLayer(ModModelLayer.RIPPER_BABY), true), 0.5F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected void scale(State state, PoseStack poses) {
        float size = 1.0F + 0.15F * state.size;
        poses.scale(size, size, size);
    }

    @Override
    protected int getModelTint(State state) {
        return ARGB.colorFromFloat(1.0F, state.shade, state.shade, state.shade);
    }
}
