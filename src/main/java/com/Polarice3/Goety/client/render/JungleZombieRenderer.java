package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.PlayerZombieModel;
import com.Polarice3.Goety.client.render.model.ZombieServantModel.State;
import net.minecraft.client.model.HumanoidModel;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.JungleZombieServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class JungleZombieRenderer extends AbstractZombieServantRenderer<JungleZombieServant, PlayerZombieModel> {
   private static final Identifier TEXTURE = Goety.location("textures/entity/servants/zombie/jungle_zombie_servant.png");
   private static final Identifier ORIGINAL_TEXTURE = Goety.location("textures/entity/servants/zombie/jungle_zombie_original.png");

   public JungleZombieRenderer(EntityRendererProvider.Context context) {
      super(context, new PlayerZombieModel(context.bakeLayer(ModModelLayer.PLAYER_ZOMBIE)),
            ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel<State>::new));
   }

   @Override
   protected Identifier selectTexture(JungleZombieServant entity) {
      return entity.isHostile() || !MobsConfig.JungleZombieServantTexture.get() ? ORIGINAL_TEXTURE : TEXTURE;
   }
}
