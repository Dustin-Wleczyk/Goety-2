package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.RavagerArmorLayer;
import com.Polarice3.Goety.client.render.model.ModRavagerModel;
import com.Polarice3.Goety.client.render.model.ModRavagerModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.raider.ModRavager;
import com.Polarice3.Goety.common.entities.hostile.ArmoredRavager;
import com.Polarice3.Goety.common.entities.neutral.IRavager;
import com.Polarice3.Goety.common.items.RavagerArmorItem;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

public class ModRavagerRenderer<T extends Mob & IRavager> extends MobRenderer<T, State, ModRavagerModel> {
   private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/illager/ravager.png");
   private static final Identifier UNARMORED = Goety.location("textures/entity/servants/ravager/unarmored_ravager.png");

   public ModRavagerRenderer(EntityRendererProvider.Context context) {
      super(context, new ModRavagerModel(context.bakeLayer(ModModelLayer.RAVAGER)), 1.1F);
      this.addLayer(new RavagerArmorLayer(this, context.getModelSet()));
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void extractRenderState(T entity, State state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      state.partialTick = partialTick;
      state.texture = this.getEntityTexture(entity);
      state.armorTexture = entity.getArmor().getItem() instanceof RavagerArmorItem armor ? armor.getTexture() : null;
      if (entity instanceof ArmoredRavager ravager) {
         state.stunTicks = ravager.getStunnedTick();
         state.roarTicks = ravager.getRoarTick();
         state.attackTicks = ravager.getAttackTick();
      } else if (entity instanceof ModRavager ravager) {
         state.stunTicks = ravager.getStunnedTick();
         state.roarTicks = ravager.getRoarTick();
         state.attackTicks = ravager.getAttackTick();
      } else {
         state.stunTicks = 0;
         state.roarTicks = 0;
         state.attackTicks = 0;
      }
   }

   @Override
   public Identifier getTextureLocation(State state) {
      return state.texture;
   }

   protected Identifier getEntityTexture(T entity) {
      return entity instanceof ArmoredRavager || (entity instanceof ModRavager ravager && ravager.hasSaddle())
              ? TEXTURE : UNARMORED;
   }
}
