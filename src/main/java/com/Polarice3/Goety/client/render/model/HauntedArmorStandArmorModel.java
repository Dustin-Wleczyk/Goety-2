package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import com.Polarice3.Goety.client.render.ModModelLayer;
import net.minecraft.client.model.object.armorstand.ArmorStandArmorModel;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EquipmentSlot;

public class HauntedArmorStandArmorModel extends ArmorStandArmorModel {
   public HauntedArmorStandArmorModel(ModelPart p_170346_) {
      super(p_170346_);
   }

   public static LayerDefinition createBodyLayer(CubeDeformation p_170348_) {
      MeshDefinition meshdefinition = HumanoidModel.createMesh(p_170348_, 0.0F);
      PartDefinition partdefinition = meshdefinition.getRoot();
      partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, p_170348_), PartPose.offset(0.0F, 1.0F, 0.0F));
      partdefinition.getChild("head").addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, p_170348_.extend(0.5F)), PartPose.ZERO);
      partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, p_170348_), PartPose.offset(-1.9F, 11.0F, 0.0F));
      partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, p_170348_), PartPose.offset(1.9F, 11.0F, 0.0F));
      return LayerDefinition.create(meshdefinition, 64, 32);
   }

   private HauntedArmorStandArmorModel(ModelPart root, EquipmentSlot slot) {
      this(root);
      this.head.visible = slot == EquipmentSlot.HEAD;
      this.body.visible = slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS;
      this.leftArm.visible = this.rightArm.visible = slot == EquipmentSlot.CHEST;
      this.leftLeg.visible = this.rightLeg.visible = slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
   }

   public static ArmorModelSet<HauntedArmorStandArmorModel> bake(EntityRendererProvider.Context context) {
      return new ArmorModelSet<>(
              new HauntedArmorStandArmorModel(context.bakeLayer(ModModelLayer.HAS_OUTER), EquipmentSlot.HEAD),
              new HauntedArmorStandArmorModel(context.bakeLayer(ModModelLayer.HAS_OUTER), EquipmentSlot.CHEST),
              new HauntedArmorStandArmorModel(context.bakeLayer(ModModelLayer.HAS_INNER), EquipmentSlot.LEGS),
              new HauntedArmorStandArmorModel(context.bakeLayer(ModModelLayer.HAS_OUTER), EquipmentSlot.FEET));
   }
}
