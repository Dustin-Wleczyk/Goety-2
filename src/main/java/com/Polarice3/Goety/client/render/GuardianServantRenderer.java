package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.utils.RenderBlockUtils;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.GuardianServantModel;
import com.Polarice3.Goety.client.render.model.GuardianServantModel.State;
import com.Polarice3.Goety.common.entities.ally.GuardianServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class GuardianServantRenderer extends MobRenderer<GuardianServant, State, GuardianServantModel> {
   private static final Identifier GUARDIAN_LOCATION = Identifier.parse("textures/entity/guardian/guardian.png");
   private static final Identifier SERVANT_LOCATION = Goety.location("textures/entity/servants/guardian_servant.png");
   private static final Identifier GUARDIAN_BEAM_LOCATION = Identifier.parse("textures/entity/guardian/guardian_beam.png");
   private static final RenderType BEAM_RENDER_TYPE = RenderTypes.entityCutout(GUARDIAN_BEAM_LOCATION);

   public GuardianServantRenderer(EntityRendererProvider.Context p_174159_) {
      this(p_174159_, 0.5F, ModelLayers.GUARDIAN);
   }

   protected GuardianServantRenderer(EntityRendererProvider.Context p_174161_, float p_174162_, ModelLayerLocation p_174163_) {
      super(p_174161_, new GuardianServantModel(p_174161_.bakeLayer(p_174163_)), p_174162_);
   }

   public boolean shouldRender(GuardianServant p_114836_, Frustum p_114837_, double p_114838_, double p_114839_, double p_114840_, float partialTick) {
      if (super.shouldRender(p_114836_, p_114837_, p_114838_, p_114839_, p_114840_, partialTick)) {
         return true;
      } else {
         if (p_114836_.hasActiveAttackTarget()) {
            LivingEntity livingentity = p_114836_.getActiveAttackTarget();
            if (livingentity != null) {
               Vec3 vec3 = this.getPosition(livingentity, (double)livingentity.getBbHeight() * 0.5D, 1.0F);
               Vec3 vec31 = this.getPosition(p_114836_, (double)p_114836_.getEyeHeight(), 1.0F);
               return p_114837_.isVisible(new AABB(vec31.x, vec31.y, vec31.z, vec3.x, vec3.y, vec3.z));
            }
         }

         return false;
      }
   }

   private Vec3 getPosition(LivingEntity p_114803_, double p_114804_, float p_114805_) {
      double d0 = Mth.lerp((double)p_114805_, p_114803_.xOld, p_114803_.getX());
      double d1 = Mth.lerp((double)p_114805_, p_114803_.yOld, p_114803_.getY()) + p_114804_;
      double d2 = Mth.lerp((double)p_114805_, p_114803_.zOld, p_114803_.getZ());
      return new Vec3(d0, d1, d2);
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void extractRenderState(GuardianServant entity, State state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      LivingEntity target = entity.getActiveAttackTarget();
      Entity lookTarget = entity.hasActiveAttackTarget() ? target : Minecraft.getInstance().getCameraEntity();
      state.eye = entity.getEyePosition(0.0F);
      state.view = entity.getViewVector(0.0F);
      state.lookAt = lookTarget == null ? null : lookTarget.getEyePosition(0.0F);
      state.eyeHeight = entity.getEyeHeight();
      state.spikes = entity.getSpikesAnimation(partialTick);
      state.tail = entity.getTailAnimation(partialTick);
      state.attackTime = entity.getClientSideAttackTime() + partialTick;
      state.attackScale = entity.getAttackAnimationScale(partialTick);
      state.beamAlternateFrame = entity.tickCount % 2 == 0;
      state.originalTexture = entity.isHostile() || !MobsConfig.GuardianServantTexture.get();
      state.beam = target == null ? null : this.getPosition(target, target.getBbHeight() * 0.5D, partialTick)
              .subtract(this.getPosition(entity, state.eyeHeight, partialTick));
   }

   @Override
   public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
      super.submit(state, pose, collector, camera);
      if (state.beam != null) {
         float f = state.attackScale;
         float f1 = state.attackTime;
         float f2 = f1 * 0.5F % 1.0F;
         pose.pushPose();
         pose.translate(0.0F, state.eyeHeight, 0.0F);
         Vec3 vec32 = state.beam;
         float f4 = (float)(vec32.length() + 1.0D);
         vec32 = vec32.normalize();
         float f5 = (float)Math.acos(vec32.y);
         float f6 = (float)Math.atan2(vec32.z, vec32.x);
         pose.rotateDegrees(Axis.YP, (((float)Math.PI / 2F) - f6) * (180F / (float)Math.PI));
         pose.rotateDegrees(Axis.XP, f5 * (180F / (float)Math.PI));
         float f7 = f1 * 0.05F * -1.5F;
         float f8 = f * f;
         int j = 64 + (int)(f8 * 191.0F);
         int k = 32 + (int)(f8 * 191.0F);
         int l = 128 - (int)(f8 * 64.0F);
         float f11 = Mth.cos(f7 + 2.3561945F) * 0.282F;
         float f12 = Mth.sin(f7 + 2.3561945F) * 0.282F;
         float f13 = Mth.cos(f7 + ((float)Math.PI / 4F)) * 0.282F;
         float f14 = Mth.sin(f7 + ((float)Math.PI / 4F)) * 0.282F;
         float f15 = Mth.cos(f7 + 3.926991F) * 0.282F;
         float f16 = Mth.sin(f7 + 3.926991F) * 0.282F;
         float f17 = Mth.cos(f7 + 5.4977875F) * 0.282F;
         float f18 = Mth.sin(f7 + 5.4977875F) * 0.282F;
         float f19 = Mth.cos(f7 + (float)Math.PI) * 0.2F;
         float f20 = Mth.sin(f7 + (float)Math.PI) * 0.2F;
         float f21 = Mth.cos(f7 + 0.0F) * 0.2F;
         float f22 = Mth.sin(f7 + 0.0F) * 0.2F;
         float f23 = Mth.cos(f7 + ((float)Math.PI / 2F)) * 0.2F;
         float f24 = Mth.sin(f7 + ((float)Math.PI / 2F)) * 0.2F;
         float f25 = Mth.cos(f7 + ((float)Math.PI * 1.5F)) * 0.2F;
         float f26 = Mth.sin(f7 + ((float)Math.PI * 1.5F)) * 0.2F;
         float f29 = -1.0F + f2;
         float f30 = f4 * 2.5F + f29;
         float frame = state.beamAlternateFrame ? 0.5F : 0.0F;
         collector.submitCustomGeometry(pose, BEAM_RENDER_TYPE, (transform, vertexconsumer) -> {
            Matrix4f matrix4f = transform.pose();
            Matrix3f matrix3f = transform.normal();
            vertex(vertexconsumer, matrix4f, matrix3f, f19, f4, f20, j, k, l, 0.4999F, f30);
            vertex(vertexconsumer, matrix4f, matrix3f, f19, 0.0F, f20, j, k, l, 0.4999F, f29);
            vertex(vertexconsumer, matrix4f, matrix3f, f21, 0.0F, f22, j, k, l, 0.0F, f29);
            vertex(vertexconsumer, matrix4f, matrix3f, f21, f4, f22, j, k, l, 0.0F, f30);
            vertex(vertexconsumer, matrix4f, matrix3f, f23, f4, f24, j, k, l, 0.4999F, f30);
            vertex(vertexconsumer, matrix4f, matrix3f, f23, 0.0F, f24, j, k, l, 0.4999F, f29);
            vertex(vertexconsumer, matrix4f, matrix3f, f25, 0.0F, f26, j, k, l, 0.0F, f29);
            vertex(vertexconsumer, matrix4f, matrix3f, f25, f4, f26, j, k, l, 0.0F, f30);
            vertex(vertexconsumer, matrix4f, matrix3f, f11, f4, f12, j, k, l, 0.5F, frame + 0.5F);
            vertex(vertexconsumer, matrix4f, matrix3f, f13, f4, f14, j, k, l, 1.0F, frame + 0.5F);
            vertex(vertexconsumer, matrix4f, matrix3f, f17, f4, f18, j, k, l, 1.0F, frame);
            vertex(vertexconsumer, matrix4f, matrix3f, f15, f4, f16, j, k, l, 0.5F, frame);
         });
         pose.popPose();
      }

   }

   private static void vertex(VertexConsumer p_253637_, Matrix4f p_253920_, Matrix3f p_253881_, float p_253994_, float p_254492_, float p_254474_, int p_254080_, int p_253655_, int p_254133_, float p_254233_, float p_253939_) {
      RenderBlockUtils.setNormal(p_253637_.addVertex(p_253920_, p_253994_, p_254492_, p_254474_).setColor(p_254080_, p_253655_, p_254133_, 255).setUv(p_254233_, p_253939_).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880), p_253881_, 0.0F, 1.0F, 0.0F);
   }

   @Override
   public Identifier getTextureLocation(State state) {
      return state.originalTexture ? GUARDIAN_LOCATION : SERVANT_LOCATION;
   }
}
