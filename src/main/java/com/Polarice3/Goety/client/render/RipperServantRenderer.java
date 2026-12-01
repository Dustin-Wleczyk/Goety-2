package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.RipperModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RipperServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class RipperServantRenderer extends AbstractRipperRenderer<RipperServant> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/illagers/ripper.png");
    private static final Identifier SERVANT = Goety.location("textures/entity/servants/illager/ripper.png");

    public RipperServantRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void extractRenderState(RipperServant entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.partialTicks = partialTicks;
        state.bitingTicks = entity.getBitingTick();
        state.tailAngle = entity.getTailAngle();
        state.upperRoll = entity.getBodyRollAngle(partialTicks, -0.08F);
        state.bodyRoll = entity.getBodyRollAngle(partialTicks, -0.16F);
        state.tailRoll = entity.getBodyRollAngle(partialTicks, -0.2F);
        state.size = entity.getRipperSize();
        state.shade = entity.isWet() ? entity.getWetShade(partialTicks) : 1.0F;
        state.servantPose = true;
        state.staying = entity.isStaying();
        state.servantTexture = !entity.isHostile() && MobsConfig.RipperServantTexture.get();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.servantTexture ? SERVANT : TEXTURE;
    }
}
