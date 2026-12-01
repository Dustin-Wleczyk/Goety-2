package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ZombieServantModel.State;
import com.Polarice3.Goety.client.render.model.ZombieVillagerServantModel;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieVillagerServant;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.resources.Identifier;

public class ZombieVillagerServantRenderer extends AbstractZombieServantRenderer<ZombieVillagerServant, ZombieVillagerServantModel> {
   private static final Identifier TEXTURE = Goety.location("textures/entity/servants/zombie/zombie_villager_servant.png");

   public ZombieVillagerServantRenderer(EntityRendererProvider.Context context) {
      super(context, new ZombieVillagerServantModel(context.bakeLayer(ModelLayers.ZOMBIE_VILLAGER)),
            ArmorModelSet.bake(ModelLayers.ZOMBIE_VILLAGER_ARMOR, context.getModelSet(), ZombieVillagerServantModel::new));
      ZombieVillagerServantModel noHat = new ZombieVillagerServantModel(context.bakeLayer(ModelLayers.ZOMBIE_VILLAGER_NO_HAT));
      this.addLayer(new VillagerProfessionLayer<>(this, context.getResourceManager(), "zombie_villager", noHat, noHat));
   }

   @Override
   public void extractRenderState(ZombieVillagerServant entity, State state, float partialTicks) {
      super.extractRenderState(entity, state, partialTicks);
      state.villagerData = entity.getVillagerData();
      state.converting = entity.isConverting();
   }

   @Override
   protected Identifier selectTexture(ZombieVillagerServant entity) {
      return TEXTURE;
   }
}
