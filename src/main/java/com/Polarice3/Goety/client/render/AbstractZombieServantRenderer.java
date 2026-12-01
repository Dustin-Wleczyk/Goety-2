package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.ZombieServantModel;
import com.Polarice3.Goety.client.render.model.ZombieServantModel.State;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieServant;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.Identifier;

public abstract class AbstractZombieServantRenderer<T extends ZombieServant, M extends ZombieServantModel>
        extends HumanoidMobRenderer<T, State, M> {
   protected AbstractZombieServantRenderer(EntityRendererProvider.Context context, M model,
                                            ArmorModelSet<? extends HumanoidModel<State>> armor) {
      super(context, model, 0.5F);
      this.addLayer(new HumanoidArmorLayer<>(this, armor, context.getEquipmentRenderer()));
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void extractRenderState(T entity, State state, float partialTicks) {
      super.extractRenderState(entity, state, partialTicks);
      state.aggressive = entity.isAggressive();
      state.converting = entity.isUnderWaterConverting();
      state.texture = this.selectTexture(entity);
   }

   protected abstract Identifier selectTexture(T entity);

   @Override
   public Identifier getTextureLocation(State state) {
      return state.texture;
   }

   @Override
   protected boolean isShaking(State state) {
      return super.isShaking(state) || state.converting;
   }
}
