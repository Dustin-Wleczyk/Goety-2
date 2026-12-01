package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.SkeletonServantClothingLayer;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.AbstractSkeletonServant;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.MossySkeletonServant;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.RattledServant;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.StrayServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BowItem;

public class SkeletonServantRenderer extends HumanoidMobRenderer<AbstractSkeletonServant, SkeletonServantRenderer.State, SkeletonModel<SkeletonServantRenderer.State>> {
   private static final Identifier TEXTURES = Goety.location("textures/entity/servants/skeleton/skeleton_servant.png");
   private static final Identifier SKELETON_LOCATION = Identifier.parse("textures/entity/skeleton/skeleton.png");
   private static final Identifier STRAY = Goety.location("textures/entity/servants/skeleton/stray_servant.png");
   private static final Identifier STRAY_ORIGINAL = Identifier.parse("textures/entity/skeleton/stray.png");
   private static final Identifier MOSSY = Goety.location("textures/entity/servants/skeleton/mossy_skeleton_servant.png");
   private static final Identifier MOSSY_ORIGINAL = Goety.location("textures/entity/servants/skeleton/mossy_skeleton.png");
   private static final Identifier RATTLED = Goety.location("textures/entity/servants/skeleton/rattled_servant.png");
   private static final Identifier RATTLED_ORIGINAL = Goety.location("textures/entity/servants/skeleton/rattled.png");


   public SkeletonServantRenderer(EntityRendererProvider.Context context) {
      super(context, new SkeletonModel<>(context.bakeLayer(ModelLayers.SKELETON)), 0.5F);
      this.addLayer(new HumanoidArmorLayer<>(this,
              ArmorModelSet.bake(ModelLayers.SKELETON_ARMOR, context.getModelSet(), SkeletonModel<State>::new),
              context.getEquipmentRenderer()));
      this.addLayer(new SkeletonServantClothingLayer(this, context.getModelSet()));
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void extractRenderState(AbstractSkeletonServant entity, State state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      state.isAggressive = entity.isAggressive();
      state.isHoldingBow = entity.getMainHandItem().getItem() instanceof BowItem;
      state.isShaking = entity.isShaking() || entity instanceof RattledServant && entity.tickCount % 100 > 80;
      state.texture = this.selectTexture(entity);
      state.clothing = SkeletonServantClothingLayer.texture(entity);
   }

   @Override
   protected HumanoidModel.ArmPose getArmPose(AbstractSkeletonServant entity, HumanoidArm arm) {
      return entity.getMainArm() == arm && entity.isAggressive() && entity.getMainHandItem().getItem() instanceof BowItem
              ? HumanoidModel.ArmPose.BOW_AND_ARROW : super.getArmPose(entity, arm);
   }

   @Override
   public Identifier getTextureLocation(State state) {
      return state.texture;
   }

   @Override
   protected boolean isShaking(State state) {
      return state.isShaking;
   }

   protected Identifier selectTexture(AbstractSkeletonServant servant) {
      if (servant instanceof RattledServant){
         if (servant.isHostile() || !MobsConfig.RattledServantTexture.get()){
            return RATTLED_ORIGINAL;
         }
         return RATTLED;
      } else if (servant instanceof MossySkeletonServant){
         if (servant.isHostile() || !MobsConfig.MossySkeletonServantTexture.get()){
            return MOSSY_ORIGINAL;
         }
         return MOSSY;
      } else if (servant instanceof StrayServant){
         if (servant.isHostile() || !MobsConfig.StrayServantTexture.get()){
            return STRAY_ORIGINAL;
         }
         return STRAY;
      } else if (servant.isHostile() || !MobsConfig.SkeletonServantTexture.get()){
         return SKELETON_LOCATION;
      } else {
         return TEXTURES;
      }
   }

   public static final class State extends SkeletonRenderState {
      private Identifier texture;
      public Identifier clothing;
   }
}
