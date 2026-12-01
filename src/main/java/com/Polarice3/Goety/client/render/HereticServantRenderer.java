package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.HereticModel;
import com.Polarice3.Goety.client.render.model.HereticModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.cultist.HereticServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.resources.Identifier;

public class HereticServantRenderer extends MobRenderer<HereticServant, State, HereticModel> {
   static final Identifier ORIGINAL = Goety.location("textures/entity/cultist/heretic.png");
   private static final Identifier SERVANT = Goety.location("textures/entity/servants/cultist/heretic.png");

   public HereticServantRenderer(EntityRendererProvider.Context context) {
      super(context, new HereticModel(context.bakeLayer(ModModelLayer.HERETIC)), 0.5F);
      this.addLayer(new HereticRenderer.HereticItemLayer(this));
      this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void extractRenderState(HereticServant entity, State state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      State.extractHoldingEntityRenderState(entity, state, this.itemModelResolver);
      state.extractPose(entity, partialTick);
      state.texture = entity.isHostile() || !MobsConfig.HereticServantTexture.get() ? ORIGINAL : SERVANT;
   }

   @Override
   public Identifier getTextureLocation(State state) {
      return state.texture;
   }

   @Override
   protected void scale(State state, PoseStack pose) {
      pose.scale(0.9375F, 0.9375F, 0.9375F);
   }
}
