package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.ModSpiderModel;
import com.Polarice3.Goety.common.entities.hostile.BoneSpider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class BoneSpiderRenderer extends GoetySpiderRenderer<BoneSpider, ModSpiderModel> {
    public BoneSpiderRenderer(EntityRendererProvider.Context context) {
        super(context, new ModSpiderModel(context.bakeLayer(ModModelLayer.MOD_SPIDER)), 0.6F, "bone_spider_servant_eyes", false,
                entity -> texture("bone_spider_original"), entity -> entity.attackAnimationState);
    }
}
