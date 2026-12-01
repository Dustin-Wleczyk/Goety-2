package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.RavagedModel;
import com.Polarice3.Goety.client.render.model.RavagedModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.raider.Ravaged;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

public class RavagedRenderer extends MobRenderer<Ravaged, State, RavagedModel> {
   private static final Identifier TEXTURE = Goety.location("textures/entity/servants/ravager/ravaged.png");

   public RavagedRenderer(EntityRendererProvider.Context context) {
      super(context, new RavagedModel(context.bakeLayer(ModModelLayer.RAVAGED)), 1.0F);
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void extractRenderState(Ravaged entity, State state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      state.bitingTick = entity.getBitingTick();
      state.partialTick = partialTick;
      state.attackTime = entity.getSwingAnimation(partialTick);
      LivingEntity.SwingDescription swing = entity.getCurrentSwing();
      state.attackArm = swing == null ? entity.getMainArm() : swing.hand().asArm(entity.getMainArm());
      state.ravagedScale = 1.0F + 0.15F * entity.getRavagedSize();
      state.shaking = entity.isShaking();
   }

   @Override
   protected void scale(State state, PoseStack pose) {
      float scale = state.ravagedScale;
      pose.scale(scale, scale, scale);
   }

   @Override
   public Identifier getTextureLocation(State state) {
      return TEXTURE;
   }

   @Override
   protected boolean isShaking(State state) {
      return state.shaking;
   }
}
