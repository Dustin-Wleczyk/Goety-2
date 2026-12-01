package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ModWitchModel;
import com.Polarice3.Goety.client.render.model.ModWitchModel.State;
import com.Polarice3.Goety.client.render.model.VillagerArmorModel;
import com.Polarice3.Goety.common.entities.ally.illager.cultist.WitchServant;
import com.Polarice3.Goety.common.items.brew.BrewItem;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.utils.ItemHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;

public class WitchServantRenderer extends MobRenderer<WitchServant, State, ModWitchModel> {
   private static final Identifier SERVANT = Goety.location("textures/entity/servants/cultist/witch.png");
   private static final Identifier ORIGINAL = Identifier.withDefaultNamespace("textures/entity/witch/witch.png");

   public WitchServantRenderer(EntityRendererProvider.Context context) {
      super(context, new ModWitchModel(context.bakeLayer(ModModelLayer.MOD_WITCH)), 0.5F);
      this.addLayer(new HumanoidArmorLayer<>(this, VillagerArmorModel.<State>bake(context), context.getEquipmentRenderer()));
      this.addLayer(new ModWitchItemLayer(this));
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void extractRenderState(WitchServant entity, State state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTick, this.itemModelResolver);
      ItemStack held = entity.getMainHandItem();
      this.itemModelResolver.updateForLiving(state.heldItem, held, ItemDisplayContext.GROUND, entity);
      state.entityId = entity.getId();
      state.tickCount = entity.tickCount;
      state.holdingBrewOrPotion = held.getItem() instanceof BrewItem || held.getItem() instanceof PotionItem;
      state.holdingPotion = held.is(Items.POTION);
      state.armored = ItemHelper.isArmor(entity.getItemBySlot(EquipmentSlot.CHEST))
              || ItemHelper.isArmor(entity.getItemBySlot(EquipmentSlot.LEGS));
      state.originalTexture = entity.isHostile() || !MobsConfig.WitchServantTexture.get();
   }

   @Override
   protected void scale(State state, PoseStack pose) {
      pose.scale(0.9375F, 0.9375F, 0.9375F);
   }

   @Override
   public Identifier getTextureLocation(State state) {
      return state.originalTexture ? ORIGINAL : SERVANT;
   }

   private static class ModWitchItemLayer extends RenderLayer<State, ModWitchModel> {
      ModWitchItemLayer(RenderLayerParent<State, ModWitchModel> parent) {
         super(parent);
      }

      @Override
      public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State state, float yaw, float pitch) {
         if (state.heldItem.isEmpty()) {
            return;
         }
         pose.pushPose();
         if (state.holdingPotion) {
            this.getParentModel().getHead().translateAndRotate(pose);
            this.getParentModel().getNose().translateAndRotate(pose);
            pose.translate(0.0625F, 0.25F, 0.0F);
            pose.rotateDegrees(Axis.ZP, 180.0F);
            pose.rotateDegrees(Axis.XP, 140.0F);
            pose.rotateDegrees(Axis.ZP, 10.0F);
            pose.translate(0.0F, -0.4F, 0.4F);
         }
         pose.translate(0.0F, 0.4F, -0.4F);
         pose.rotateDegrees(Axis.XP, 180.0F);
         state.heldItem.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, 0);
         pose.popPose();
      }
   }
}
