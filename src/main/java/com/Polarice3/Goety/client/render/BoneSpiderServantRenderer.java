package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.ModSpiderModel;
import com.Polarice3.Goety.common.entities.ally.spider.BoneSpiderServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class BoneSpiderServantRenderer extends GoetySpiderRenderer<BoneSpiderServant, ModSpiderModel> {
    public BoneSpiderServantRenderer(EntityRendererProvider.Context context) {
        super(context, new ModSpiderModel(context.bakeLayer(ModModelLayer.MOD_SPIDER)), 0.6F, "bone_spider_servant_eyes", false,
                entity -> entity.isHostile() || !MobsConfig.BoneSpiderServantTexture.get()
                        ? texture("bone_spider_original") : texture("bone_spider_servant"), entity -> entity.attackAnimationState);
    }
}
