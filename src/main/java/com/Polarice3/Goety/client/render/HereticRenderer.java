package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.HereticModel;
import com.Polarice3.Goety.client.render.model.HereticModel.State;
import com.Polarice3.Goety.common.entities.hostile.cultists.Heretic;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CrossedArmsItemLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.resources.Identifier;

public class HereticRenderer extends MobRenderer<Heretic, State, HereticModel> {
   static final Identifier ORIGINAL = Goety.location("textures/entity/cultist/heretic.png");

   public HereticRenderer(EntityRendererProvider.Context context) {
      super(context, new HereticModel(context.bakeLayer(ModModelLayer.HERETIC)), 0.5F);
      this.addLayer(new HereticItemLayer(this));
      this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void extractRenderState(Heretic entity, State state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      State.extractHoldingEntityRenderState(entity, state, this.itemModelResolver);
      state.extractPose(entity, partialTick);
      state.texture = ORIGINAL;
   }

   @Override
   public Identifier getTextureLocation(State state) {
      return state.texture;
   }

   @Override
   protected void scale(State state, PoseStack pose) {
      pose.scale(0.9375F, 0.9375F, 0.9375F);
   }

   static class HereticItemLayer extends CrossedArmsItemLayer<State, HereticModel> {
      HereticItemLayer(RenderLayerParent<State, HereticModel> parent) {
         super(parent);
      }

      @Override
      protected void applyTranslation(State state, PoseStack pose) {
         this.getParentModel().translateToArms(state, pose);
         pose.rotateDegrees(Axis.XP, 180.0F);
      }
   }
}
