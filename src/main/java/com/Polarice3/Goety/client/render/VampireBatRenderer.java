package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.BatRenderer;
import net.minecraft.client.renderer.entity.state.BatRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class VampireBatRenderer extends BatRenderer {
   private static final Identifier BAT_LOCATION = Goety.location("textures/entity/servants/vampire_bat.png");

   public VampireBatRenderer(EntityRendererProvider.Context p_173929_) {
      super(p_173929_);
   }

   @Override
   public Identifier getTextureLocation(BatRenderState state) {
      return BAT_LOCATION;
   }

   @Override
   protected void scale(BatRenderState state, PoseStack p_113879_) {
      p_113879_.scale(0.35F, 0.35F, 0.35F);
   }

   @Override
   protected void setupRotations(BatRenderState state, PoseStack p_113883_, float yaw, float scale) {
      if (state.isResting) {
         p_113883_.translate(0.0D, (double)-0.1F, 0.0D);
      } else {
         p_113883_.translate(0.0D, (double)(Mth.cos(state.ageInTicks * 0.3F) * 0.1F), 0.0D);
      }

      super.setupRotations(state, p_113883_, yaw, scale);
   }
}