package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.common.entities.projectiles.HellBolt;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class HellBoltRenderer extends BoltRenderer<HellBolt> {
    public HellBoltRenderer(EntityRendererProvider.Context context) {
        super(context, 1.0F, HellBolt::getResourceLocation);
    }

    @Override
    protected RenderType boltRenderType(State state) {
        return RenderTypes.entityCutout(state.texture);
    }

    @Override
    protected RenderType overlayRenderType(State state) {
        return GoetyEntityRenderTypes.wraith(state.texture);
    }
}
