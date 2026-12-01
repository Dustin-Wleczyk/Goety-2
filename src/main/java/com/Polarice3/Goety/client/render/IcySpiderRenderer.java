package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.ModSpiderModel;
import com.Polarice3.Goety.common.entities.hostile.IcySpider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class IcySpiderRenderer extends GoetySpiderRenderer<IcySpider, ModSpiderModel> {
    public IcySpiderRenderer(EntityRendererProvider.Context context) {
        super(context, new ModSpiderModel(context.bakeLayer(ModModelLayer.ICY_SPIDER)), 0.8F, "icy_spider_servant_eyes", true,
                entity -> texture("icy_spider"), entity -> null);
    }
}
