package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.common.entities.projectiles.SoulBolt;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class SoulBoltRenderer extends BoltRenderer<SoulBolt> {
    public SoulBoltRenderer(EntityRendererProvider.Context context) {
        super(context, 1.25F, SoulBolt::getResourceLocation);
    }

    @Override
    public void extractRenderState(SoulBolt bolt, State state, float partialTick) {
        super.extractRenderState(bolt, state, partialTick);
        if (bolt.hasTrail()) {
            this.extractTrail(bolt, state, bolt.getTrailPosition(0, partialTick), bolt.getTrailPosition(8, partialTick), 0xDAFDFF);
        }
    }
}
