package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.DrownedServantOuterLayer;
import com.Polarice3.Goety.client.render.model.DrownedServantModel;
import com.Polarice3.Goety.client.render.model.ZombieServantModel.State;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.DrownedServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Items;

public class DrownedServantRenderer extends AbstractZombieServantRenderer<DrownedServant, DrownedServantModel> {
   private static final Identifier TEXTURE = Goety.location("textures/entity/servants/zombie/drowned_servant.png");
   private static final Identifier ORIGINAL_TEXTURE = Identifier.withDefaultNamespace("textures/entity/zombie/drowned.png");

   public DrownedServantRenderer(EntityRendererProvider.Context context) {
      super(context, new DrownedServantModel(context.bakeLayer(ModelLayers.DROWNED)),
            ArmorModelSet.bake(ModelLayers.DROWNED_ARMOR, context.getModelSet(), DrownedServantModel::new));
      this.addLayer(new DrownedServantOuterLayer(this, context.getModelSet()));
   }

   @Override
   protected Identifier selectTexture(DrownedServant entity) {
      return entity.isHostile() || !MobsConfig.DrownedServantTexture.get() ? ORIGINAL_TEXTURE : TEXTURE;
   }

   @Override
   public void extractRenderState(DrownedServant entity, State state, float partialTicks) {
      super.extractRenderState(entity, state, partialTicks);
      state.customTexture = TEXTURE.equals(state.texture);
   }

   @Override
   protected ArmPose getArmPose(DrownedServant entity, HumanoidArm arm) {
      if (entity.getMainArm() == arm && entity.isAggressive() && entity.getItemHeldByArm(arm).is(Items.TRIDENT)) {
         return ArmPose.THROW_TRIDENT;
      }
      return super.getArmPose(entity, arm);
   }

   @Override
   protected void setupRotations(State state, PoseStack poses, float bodyRotation, float scale) {
      super.setupRotations(state, poses, bodyRotation, scale);
      if (state.swimAmount > 0.0F) {
         poses.rotateDegrees(Axis.XP, Mth.lerp(state.swimAmount, state.xRot, -10.0F - state.xRot));
      }
   }
}
