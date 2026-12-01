package com.Polarice3.Goety.client.render;

import net.minecraft.client.model.geom.ModelLayerLocation;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ZombieServantModel;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class ZombieServantRenderer extends AbstractZombieServantRenderer<ZombieServant, ZombieServantModel> {
   private static final Identifier TEXTURE = Goety.location("textures/entity/servants/zombie/zombie_servant.png");
   private static final Identifier ORIGINAL_TEXTURE = Identifier.withDefaultNamespace("textures/entity/zombie/zombie.png");

   public ZombieServantRenderer(EntityRendererProvider.Context context) {
      this(context, ModelLayers.ZOMBIE, ModelLayers.ZOMBIE_ARMOR);
   }

   protected ZombieServantRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer,
                                    ArmorModelSet<ModelLayerLocation> armorLayers) {
      super(context, new ZombieServantModel(context.bakeLayer(layer)),
            ArmorModelSet.bake(armorLayers, context.getModelSet(), ZombieServantModel::new));
   }

   @Override
   protected Identifier selectTexture(ZombieServant entity) {
      return entity.isHostile() || !MobsConfig.ZombieServantTexture.get() ? ORIGINAL_TEXTURE : TEXTURE;
   }
}
