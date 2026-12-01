package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.PlayerZombieModel;
import com.Polarice3.Goety.client.render.model.ZombieServantModel.State;
import net.minecraft.client.model.HumanoidModel;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.FrozenZombieServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class FrozenZombieRenderer extends AbstractZombieServantRenderer<FrozenZombieServant, PlayerZombieModel> {
   private static final Identifier TEXTURE = Goety.location("textures/entity/servants/zombie/frozen_zombie_servant.png");
   private static final Identifier ORIGINAL_TEXTURE = Goety.location("textures/entity/servants/zombie/frozen_zombie_original.png");

   public FrozenZombieRenderer(EntityRendererProvider.Context context) {
      super(context, new PlayerZombieModel(context.bakeLayer(ModModelLayer.PLAYER_ZOMBIE)),
            ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel<State>::new));
   }

   @Override
   protected Identifier selectTexture(FrozenZombieServant entity) {
      return entity.isHostile() || !MobsConfig.FrozenZombieServantTexture.get() ? ORIGINAL_TEXTURE : TEXTURE;
   }
}
