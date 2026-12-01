package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.WebSpiderModel;
import com.Polarice3.Goety.common.entities.hostile.WebSpider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class WebSpiderRenderer extends GoetySpiderRenderer<WebSpider, WebSpiderModel> {
    public WebSpiderRenderer(EntityRendererProvider.Context context) {
        super(context, new WebSpiderModel(context.bakeLayer(ModModelLayer.WEB_SPIDER)), 0.8F, "spider_servant_eyes", false,
                entity -> texture("web_spider"), entity -> entity.shootAnimationState);
    }
}
