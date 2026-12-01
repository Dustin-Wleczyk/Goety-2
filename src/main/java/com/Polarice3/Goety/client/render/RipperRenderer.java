package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.RipperModel.State;
import com.Polarice3.Goety.common.entities.hostile.illagers.Ripper;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class RipperRenderer extends AbstractRipperRenderer<Ripper> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/illagers/ripper.png");

    public RipperRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void extractRenderState(Ripper entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.partialTicks = partialTicks;
        state.bitingTicks = entity.getBitingTick();
        state.tailAngle = entity.getTailAngle();
        state.upperRoll = entity.getBodyRollAngle(partialTicks, -0.08F);
        state.bodyRoll = entity.getBodyRollAngle(partialTicks, -0.16F);
        state.tailRoll = entity.getBodyRollAngle(partialTicks, -0.2F);
        state.size = entity.getRipperSize();
        state.shade = entity.isWet() ? entity.getWetShade(partialTicks) : 1.0F;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }
}
