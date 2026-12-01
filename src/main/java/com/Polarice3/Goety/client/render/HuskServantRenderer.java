package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.ZombieServantModel.State;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class HuskServantRenderer extends ZombieServantRenderer {
   protected static final Identifier TEXTURE = Goety.location("textures/entity/servants/zombie/husk_servant.png");
   private static final Identifier ZOMBIE_LOCATION = Identifier.parse("textures/entity/zombie/husk.png");

   public HuskServantRenderer(EntityRendererProvider.Context p_174180_) {
      super(p_174180_, ModelLayers.HUSK, ModelLayers.HUSK_ARMOR);
   }

   @Override
   protected void scale(State state, PoseStack pose) {
      pose.scale(1.0625F, 1.0625F, 1.0625F);
      super.scale(state, pose);
   }

   @Override
   protected Identifier selectTexture(ZombieServant p_114905_) {
      if (p_114905_.isHostile() || !MobsConfig.HuskServantTexture.get()){
         return ZOMBIE_LOCATION;
      } else {
         return TEXTURE;
      }
   }
}