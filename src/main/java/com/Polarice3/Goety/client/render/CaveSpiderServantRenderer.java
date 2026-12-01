package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ally.spider.CaveSpiderServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class CaveSpiderServantRenderer extends SpiderServantRenderer<CaveSpiderServant> {
   private static final Identifier CAVE_SPIDER_LOCATION = Goety.location("textures/entity/servants/spider/cave_spider_servant.png");
   private static final Identifier ORIGINAL = Identifier.parse("textures/entity/spider/cave_spider.png");

   public CaveSpiderServantRenderer(EntityRendererProvider.Context p_173946_) {
      super(p_173946_, ModelLayers.CAVE_SPIDER);
      this.shadowRadius *= 0.7F;
   }

   @Override
   protected void scale(State state, PoseStack pose) {
      pose.scale(0.7F, 0.7F, 0.7F);
   }

   @Override
   protected Identifier selectTexture(CaveSpiderServant entity) {
      return entity.isHostile() || !MobsConfig.CaveSpiderServantTexture.get() ? ORIGINAL : CAVE_SPIDER_LOCATION;
   }
}
