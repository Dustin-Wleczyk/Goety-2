package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.HarpoonModel;
import com.Polarice3.Goety.common.entities.projectiles.Harpoon;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class HarpoonRenderer extends EntityRenderer<Harpoon, HarpoonRenderer.State> {
   public static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/harpoon.png");
   private final HarpoonModel model;

   public HarpoonRenderer(EntityRendererProvider.Context p_174420_) {
      super(p_174420_);
      this.model = new HarpoonModel(p_174420_.bakeLayer(ModModelLayer.HARPOON));
   }

   public static final class State extends ArrowRenderState {
      Identifier texture;
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void extractRenderState(Harpoon arrow, State state, float partialTick) {
      super.extractRenderState(arrow, state, partialTick);
      state.yRot = Mth.lerp(partialTick, arrow.yRotO, arrow.getYRot());
      state.xRot = Mth.lerp(partialTick, arrow.xRotO, arrow.getXRot());
      state.shake = arrow.shakeTime - partialTick;
      state.texture = TEXTURE;
   }

   @Override
   public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
      pose.pushPose();
      pose.rotateDegrees(Axis.YP, state.yRot - 90.0F);
      pose.rotateDegrees(Axis.ZP, state.xRot + 90.0F);
      if (state.shake > 0.0F) {
         pose.rotateDegrees(Axis.ZP, -Mth.sin(state.shake * 3.0F) * state.shake);
      }
      collector.submitModel(this.model, state, pose, this.model.renderType(state.texture),
              state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
      pose.popPose();
      super.submit(state, pose, collector, camera);
   }
}
