package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.ModSpiderModel;
import com.Polarice3.Goety.common.entities.ally.spider.IcySpiderServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class IcySpiderServantRenderer extends GoetySpiderRenderer<IcySpiderServant, ModSpiderModel> {
    public IcySpiderServantRenderer(EntityRendererProvider.Context context) {
        super(context, new ModSpiderModel(context.bakeLayer(ModModelLayer.ICY_SPIDER)), 0.8F, "icy_spider_servant_eyes", true,
                entity -> entity.isHostile() || !MobsConfig.IcySpiderServantTexture.get()
                        ? texture("icy_spider") : texture("icy_spider_servant"), entity -> null);
    }
}
