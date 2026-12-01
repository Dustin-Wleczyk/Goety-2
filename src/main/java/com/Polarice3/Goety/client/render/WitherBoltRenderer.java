package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.common.entities.projectiles.WitherBolt;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class WitherBoltRenderer extends BoltRenderer<WitherBolt> {
    public WitherBoltRenderer(EntityRendererProvider.Context context) {
        super(context, 1.25F, WitherBolt::getResourceLocation);
    }
}
