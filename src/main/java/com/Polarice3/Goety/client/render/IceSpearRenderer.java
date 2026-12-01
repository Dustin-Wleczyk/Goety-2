package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.common.entities.projectiles.IceSpear;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class IceSpearRenderer<T extends IceSpear> extends IceSpikeRenderer<T> {
    public IceSpearRenderer(EntityRendererProvider.Context context) {
        super(context, 0.1F);
    }
}
