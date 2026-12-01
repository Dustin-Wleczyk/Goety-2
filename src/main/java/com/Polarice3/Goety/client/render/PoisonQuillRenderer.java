package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.PoisonQuillModel;
import com.Polarice3.Goety.common.entities.projectiles.PoisonQuill;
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

public class PoisonQuillRenderer extends EntityRenderer<PoisonQuill, PoisonQuillRenderer.State> {
   public static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/poison_quill.png");
   public static final Identifier AQUA = Goety.location("textures/entity/projectiles/poison_quill_aqua.png");
   private final PoisonQuillModel model;

   public PoisonQuillRenderer(EntityRendererProvider.Context p_174420_) {
      super(p_174420_);
      this.model = new PoisonQuillModel(p_174420_.bakeLayer(ModModelLayer.POISON_QUILL));
   }

   public static final class State extends ArrowRenderState {
      Identifier texture;
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void extractRenderState(PoisonQuill arrow, State state, float partialTick) {
      super.extractRenderState(arrow, state, partialTick);
      state.yRot = Mth.lerp(partialTick, arrow.yRotO, arrow.getYRot());
      state.xRot = Mth.lerp(partialTick, arrow.xRotO, arrow.getXRot());
      state.shake = arrow.shakeTime - partialTick;
      state.texture = arrow.isAqua() ? AQUA : TEXTURE;
   }

   @Override
   public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
      pose.pushPose();
      pose.rotateDegrees(Axis.YP, state.yRot - 90.0F);
      pose.rotateDegrees(Axis.ZP, state.xRot + 90.0F);
      if (state.shake > 0.0F) {
         pose.rotateDegrees(Axis.ZP, -Mth.sin(state.shake * 3.0F) * state.shake);
      }
      collector.submitModel(this.model, state, pose, RenderTypes.entityTranslucent(state.texture),
              state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
      pose.popPose();
      super.submit(state, pose, collector, camera);
   }
}
