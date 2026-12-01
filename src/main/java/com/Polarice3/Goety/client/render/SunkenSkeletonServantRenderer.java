package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.SunkenSkeletonModel;
import com.Polarice3.Goety.client.render.model.SunkenSkeletonModel.State;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.SunkenSkeletonServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;

public class SunkenSkeletonServantRenderer extends HumanoidMobRenderer<SunkenSkeletonServant, State, SunkenSkeletonModel> {
   private static final Identifier TEXTURE = Goety.location("textures/entity/servants/skeleton/sunken_skeleton_servant.png");
   private static final Identifier ORIGINAL = Goety.location("textures/entity/servants/skeleton/sunken_skeleton.png");
   private static final Identifier OVERLAY = Goety.location("textures/entity/servants/skeleton/sunken_skeleton_servant_overlay.png");

   public SunkenSkeletonServantRenderer(EntityRendererProvider.Context context) {
      super(context, new SunkenSkeletonModel(context.bakeLayer(ModModelLayer.SUNKEN_SKELETON)), 0.5F);
      this.addLayer(new HumanoidArmorLayer<>(this,
              ArmorModelSet.bake(ModelLayers.SKELETON_ARMOR, context.getModelSet(), HumanoidModel<State>::new),
              context.getEquipmentRenderer()));
      this.addLayer(new RenderLayer<State, SunkenSkeletonModel>(this) {
         @Override
         public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
            if (state.overlay) {
               coloredCutoutModelCopyLayerRender(getParentModel(), OVERLAY, pose, nodes, light, state, -1, 1);
            }
         }
      });
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void extractRenderState(SunkenSkeletonServant entity, State state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      state.aggressive = entity.isAggressive();
      state.shaking = entity.isShaking();
      state.overlay = MobsConfig.SunkenSkeletonServantTexture.get() && !entity.isHostile();
      state.texture = state.overlay ? TEXTURE : ORIGINAL;
   }

   @Override
   public Identifier getTextureLocation(State state) {
      return state.texture;
   }

   @Override
   protected HumanoidModel.ArmPose getArmPose(SunkenSkeletonServant entity, HumanoidArm arm) {
      if (entity.isAggressive() && entity.getMainArm() == arm) {
         var item = entity.getMainHandItem().getItem();
         if (item instanceof BowItem) {
            return HumanoidModel.ArmPose.BOW_AND_ARROW;
         }
         if (item instanceof CrossbowItem) {
            return entity.isChargingCrossbow() ? HumanoidModel.ArmPose.CROSSBOW_CHARGE : HumanoidModel.ArmPose.CROSSBOW_HOLD;
         }
      }
      return HumanoidModel.ArmPose.EMPTY;
   }

   @Override
   protected void setupRotations(State state, PoseStack pose, float bodyRot, float scale) {
      super.setupRotations(state, pose, bodyRot, scale);
      if (state.swimAmount > 0.0F) {
         pose.rotateDegrees(Axis.XP, Mth.lerp(state.swimAmount, state.xRot, -10.0F - state.xRot));
      }
   }

   @Override
   protected boolean isShaking(State state) {
      return state.shaking;
   }
}
