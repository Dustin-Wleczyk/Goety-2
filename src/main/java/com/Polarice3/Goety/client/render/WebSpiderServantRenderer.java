package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.WebSpiderModel;
import com.Polarice3.Goety.common.entities.ally.spider.WebSpiderServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class WebSpiderServantRenderer extends GoetySpiderRenderer<WebSpiderServant, WebSpiderModel> {
    public WebSpiderServantRenderer(EntityRendererProvider.Context context) {
        super(context, new WebSpiderModel(context.bakeLayer(ModModelLayer.WEB_SPIDER)), 0.8F, "spider_servant_eyes", false,
                entity -> entity.isHostile() || !MobsConfig.WebSpiderServantTexture.get()
                        ? texture("web_spider") : texture("web_spider_servant"), entity -> entity.shootAnimationState);
    }
}
