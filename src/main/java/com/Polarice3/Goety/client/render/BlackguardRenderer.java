package com.Polarice3.Goety.client.render;

import net.minecraft.world.entity.AnimationState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.BlackguardModel;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.BlackguardServant;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class BlackguardRenderer extends MobRenderer<BlackguardServant, BlackguardRenderer.State, BlackguardModel> {
   private static final Identifier TEXTURE = Goety.location("textures/entity/servants/zombie/blackguard.png");
   private static final Identifier HOSTILE = Goety.location("textures/entity/servants/zombie/blackguard_hostile.png");

   public BlackguardRenderer(EntityRendererProvider.Context p_174443_) {
      super(p_174443_, new BlackguardModel(p_174443_.bakeLayer(ModModelLayer.BLACKGUARD)), 0.5F);
   }

   public Identifier getTextureLocation(State state) {
      if (state.hostile){
         return HOSTILE;
      }
      return TEXTURE;
   }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BlackguardServant entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.deadOrDying = entity.isDeadOrDying();
        state.shield = entity.hasShield();
        state.hostile = entity.isHostile();
        state.idleAnimation.copyFrom(entity.idleAnimationState);
        state.standAnimation.copyFrom(entity.standAnimationState);
        state.attackAnimation.copyFrom(entity.attackAnimationState);
    }

    public static class State extends LivingEntityRenderState {
        public boolean deadOrDying;
        public boolean shield;
        public boolean hostile;
        public final AnimationState idleAnimation = new AnimationState();
        public final AnimationState standAnimation = new AnimationState();
        public final AnimationState attackAnimation = new AnimationState();
    }
}
