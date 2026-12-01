package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ModRavagerModel.State;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieRavager;
import com.Polarice3.Goety.common.entities.neutral.IRavager;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

public class ZombieRavagerRenderer<T extends Mob & IRavager> extends ModRavagerRenderer<T> {
   private static final Identifier TEXTURE = Goety.location("textures/entity/servants/ravager/zombie_saddled_ravager.png");
   private static final Identifier UNARMORED = Goety.location("textures/entity/servants/ravager/zombie_ravager.png");

   public ZombieRavagerRenderer(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void extractRenderState(T entity, State state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      state.converting = entity instanceof ZombieRavager ravager && ravager.isConverting();
   }

   @Override
   protected Identifier getEntityTexture(T entity) {
      return entity instanceof ZombieRavager ravager && ravager.hasSaddle() ? TEXTURE : UNARMORED;
   }

   @Override
   protected boolean isShaking(State state) {
      return state.converting || super.isShaking(state);
   }
}
