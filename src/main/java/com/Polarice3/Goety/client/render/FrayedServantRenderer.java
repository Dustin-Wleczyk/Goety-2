package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.ZombieServantModel;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class FrayedServantRenderer extends ZombieServantRenderer {
   protected static final Identifier TEXTURE = Goety.location("textures/entity/servants/zombie/frayed_servant.png");
   private static final Identifier ZOMBIE_LOCATION = Goety.location("textures/entity/servants/zombie/frayed_hostile.png");

   public FrayedServantRenderer(EntityRendererProvider.Context p_174180_) {
      super(p_174180_);
   }

   @Override
   protected boolean isShaking(ZombieServantModel.State p_113773_) {
      return super.isShaking(p_113773_) || (int) p_113773_.ageInTicks % 100 > 80;
   }

   public Identifier getTextureLocation(ZombieServant p_114905_) {
      if (p_114905_.isHostile() || !MobsConfig.HuskServantTexture.get()){
         return ZOMBIE_LOCATION;
      } else {
         return TEXTURE;
      }
   }
}