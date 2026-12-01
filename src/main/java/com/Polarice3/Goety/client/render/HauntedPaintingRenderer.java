package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.HauntedPaintingModel;
import com.Polarice3.Goety.common.entities.deco.HauntedPainting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.PaintingRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.util.Unit;

/**
 * Based on @Terrarium's codes: <a href="https://github.com/terrarium-earth/Handcrafted/blob/1.19.2/common/src/main/java/earth/terrarium/handcrafted/client/entity/fancypainting/FancyPaintingRenderer.java">...</a>
 * */
public class HauntedPaintingRenderer extends EntityRenderer<HauntedPainting, PaintingRenderState> {
   public static final Identifier SMALL_FRAME_TEXTURE = Goety.location("textures/painting/frame/small.png");
   public static final Identifier MEDIUM_FRAME_TEXTURE = Goety.location("textures/painting/frame/medium.png");
   public static final Identifier LARGE_FRAME_TEXTURE = Goety.location("textures/painting/frame/large.png");
   public static final Identifier WIDE_FRAME_TEXTURE = Goety.location("textures/painting/frame/wide.png");
   public static final Identifier TALL_FRAME_TEXTURE = Goety.location("textures/painting/frame/tall.png");

   private final HauntedPaintingModel small;
   private final HauntedPaintingModel medium;
   private final HauntedPaintingModel large;
   private final HauntedPaintingModel wide;
   private final HauntedPaintingModel tall;

   public HauntedPaintingRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.small = new HauntedPaintingModel(context.bakeLayer(ModModelLayer.SMALL_PAINTING));
      this.medium = new HauntedPaintingModel(context.bakeLayer(ModModelLayer.MEDIUM_PAINTING));
      this.large = new HauntedPaintingModel(context.bakeLayer(ModModelLayer.LARGE_PAINTING));
      this.wide = new HauntedPaintingModel(context.bakeLayer(ModModelLayer.WIDE_PAINTING));
      this.tall = new HauntedPaintingModel(context.bakeLayer(ModModelLayer.TALL_PAINTING));
   }

   @Override
   public PaintingRenderState createRenderState() {
      return new PaintingRenderState();
   }

   @Override
   public void extractRenderState(HauntedPainting entity, PaintingRenderState state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      state.variant = entity.getVariant().value();
      state.direction = entity.getDirection();
   }

   @Override
   public void submit(PaintingRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
      super.submit(state, poseStack, collector, camera);
      PaintingVariant variant = state.variant;
      if (variant == null) {
         return;
      }
      Direction direction = state.direction;
      poseStack.pushPose();
      int width = variant.width() * 16;
      int height = variant.height() * 16;
      HauntedPaintingModel model;
      Identifier frameTexture;
      if (width == 32 && height == 32) {
         model = this.medium;
         frameTexture = MEDIUM_FRAME_TEXTURE;
         poseStack.translate(0.0F, -0.4F, 0.0F);
         if (direction == Direction.NORTH) poseStack.translate(-0.4F, 0.0F, 0.0F);
         if (direction == Direction.SOUTH) poseStack.translate(0.4F, 0.0F, 0.0F);
      } else if (width == 48 && height == 32) {
         model = this.large;
         frameTexture = LARGE_FRAME_TEXTURE;
         poseStack.translate(0.0F, -0.4F, 0.0F);
         if (direction == Direction.EAST) poseStack.translate(0.0F, 0.0F, 0.4F);
         if (direction == Direction.WEST) poseStack.translate(0.0F, 0.0F, -0.4F);
      } else if (width == 16 && height == 32) {
         model = this.tall;
         frameTexture = TALL_FRAME_TEXTURE;
         poseStack.translate(0.0F, -0.4F, 0.0F);
         if (direction == Direction.EAST) poseStack.translate(0.0F, 0.0F, 0.4F);
         if (direction == Direction.WEST) poseStack.translate(0.0F, 0.0F, -0.4F);
      } else if (width == 32 && height == 16) {
         model = this.wide;
         frameTexture = WIDE_FRAME_TEXTURE;
         if (direction == Direction.NORTH) poseStack.translate(-0.4F, 0.0F, 0.0F);
         if (direction == Direction.SOUTH) poseStack.translate(0.4F, 0.0F, 0.0F);
      } else {
         model = this.small;
         frameTexture = SMALL_FRAME_TEXTURE;
         if (direction == Direction.EAST) poseStack.translate(0.0F, 0.0F, 0.4F);
         if (direction == Direction.WEST) poseStack.translate(0.0F, 0.0F, -0.4F);
      }

      poseStack.scale(0.8F, 0.8F, 0.8F);
      switch (direction) {
         case NORTH -> poseStack.translate(0.0F, 0.0F, -0.023F);
         case EAST -> poseStack.translate(0.023F, 0.0F, -0.5F);
         case SOUTH -> poseStack.translate(0.0F, 0.0F, 0.023F);
         case WEST -> poseStack.translate(-0.023F, 0.0F, 0.5F);
      }

      poseStack.translate(0.0F, 0.875F, 0.0F);
      poseStack.rotateDegrees(Axis.YN, direction.getOpposite().toYRot());
      poseStack.rotateDegrees(Axis.XP, 180);
      collector.submitModel(model, Unit.INSTANCE, poseStack, frameTexture, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);

      poseStack.translate(0.0F, 0.0F, 0.01F);
      poseStack.scale(width / 16.0F, height / 16.0F, 1.0F);

      if (width == 32 && height == 32) {
         poseStack.translate(12.0F / 16.0F, -5.0F / 16.0F, 0.0F);
      } else if (width == 48 && height == 32) {
         poseStack.translate(8.0F / 16.0F, -5.0F / 16.0F, 0.0F);
      } else if (width == 16 && height == 32) {
         poseStack.translate(8.0F / 16.0F, -5.0F / 16.0F, 0.0F);
      } else if (width == 32 && height == 16) {
         poseStack.translate(12.0F / 16.0F, 6.0F / 16.0F, 0.0F);
      } else {
         poseStack.translate(8.0F / 16.0F, 6.0F / 16.0F, 0.0F);
      }

      Identifier asset = variant.assetId();
      Identifier texture = asset.withPath("textures/painting/" + asset.getPath() + ".png");
      int light = state.lightCoords;
      collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(texture),
            (pose, consumer) -> renderPainting(pose, consumer, direction, light));
      poseStack.popPose();
   }

   private static void renderPainting(PoseStack.Pose pose, VertexConsumer consumer, Direction direction, int light) {
      Vec3i normal = direction.getStep();
      vertex(pose, consumer, 0, 0, 0, 0, light, normal);
      vertex(pose, consumer, 0, 1, 0, 1, light, normal);
      vertex(pose, consumer, -1, 1, 1, 1, light, normal);
      vertex(pose, consumer, -1, 0, 1, 0, light, normal);
   }

   private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float u, float v, int light, Vec3i normal) {
      consumer.addVertex(pose, x, y, 0).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(light).setNormal(pose, normal.getX(), normal.getY(), normal.getZ());
   }
}
