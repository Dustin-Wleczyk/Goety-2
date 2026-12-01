package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.SpiderWeb;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class SpiderWebRenderer extends EntangleVinesRenderer<SpiderWeb> {
    public SpiderWebRenderer(EntityRendererProvider.Context context) {
        super(context, Goety.location("textures/entity/projectiles/spider_web.png"), false);
    }
}
