package com.Polarice3.Goety.client.render;

import net.minecraft.world.entity.AnimationState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.CarrionMaggotModel;
import com.Polarice3.Goety.common.entities.neutral.CarrionMaggot;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class CarrionMaggotRenderer extends MobRenderer<CarrionMaggot, CarrionMaggotRenderer.State, CarrionMaggotModel> {
   private static final Identifier TEXTURES = Goety.location("textures/entity/wight/carrion_maggot.png");
   private static final Identifier COCOON = Goety.location("textures/entity/wight/carrion_maggot_cocoon.png");

   public CarrionMaggotRenderer(EntityRendererProvider.Context p_173994_) {
      super(p_173994_, new CarrionMaggotModel(p_173994_.bakeLayer(ModModelLayer.MAGGOT)), 0.3F);
   }

   protected float getFlipDegrees() {
      return 180.0F;
   }

   public Identifier getTextureLocation(State state) {
      if (state.cocoon){
         return COCOON;
      }
      return TEXTURES;
   }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CarrionMaggot entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.alive = entity.isAlive();
        state.cocoon = entity.isCocoon();
        state.idleAnimation.copyFrom(entity.idleAnimationState);
        state.emergeAnimation.copyFrom(entity.emergeAnimationState);
    }

    public static class State extends LivingEntityRenderState {
        public boolean alive;
        public boolean cocoon;
        public final AnimationState idleAnimation = new AnimationState();
        public final AnimationState emergeAnimation = new AnimationState();
    }
}
