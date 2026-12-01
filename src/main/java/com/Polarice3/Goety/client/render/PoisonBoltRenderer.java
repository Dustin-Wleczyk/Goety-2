package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.common.entities.projectiles.PoisonBolt;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class PoisonBoltRenderer extends BoltRenderer<PoisonBolt> {
    public PoisonBoltRenderer(EntityRendererProvider.Context context) {
        super(context, 1.25F, PoisonBolt::getResourceLocation);
    }

    @Override
    public void extractRenderState(PoisonBolt bolt, State state, float partialTick) {
        super.extractRenderState(bolt, state, partialTick);
        if (bolt.hasTrail()) {
            this.extractTrail(bolt, state, bolt.getTrailPosition(0, partialTick), bolt.getTrailPosition(8, partialTick), 2735172);
        }
    }
}
