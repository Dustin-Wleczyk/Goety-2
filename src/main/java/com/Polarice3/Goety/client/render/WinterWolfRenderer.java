package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class WinterWolfRenderer extends BlackWolfRenderer {
    public WinterWolfRenderer(EntityRendererProvider.Context context) {
        super(context, "winter_wolf", "black_wolf", false);
    }
}
