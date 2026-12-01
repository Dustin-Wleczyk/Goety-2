package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

public class ModRavagerModel extends EntityModel<ModRavagerModel.State> {
   private final ModelPart head;
   private final ModelPart mouth;
   private final ModelPart rightHindLeg;
   private final ModelPart leftHindLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart leftFrontLeg;
   private final ModelPart neck;

   public ModRavagerModel(ModelPart p_170889_) {
      super(p_170889_);
      this.neck = p_170889_.getChild("neck");
      this.head = this.neck.getChild("head");
      this.mouth = this.head.getChild("mouth");
      this.rightHindLeg = p_170889_.getChild("right_hind_leg");
      this.leftHindLeg = p_170889_.getChild("left_hind_leg");
      this.rightFrontLeg = p_170889_.getChild("right_front_leg");
      this.leftFrontLeg = p_170889_.getChild("left_front_leg");
   }

   public static MeshDefinition createMesh(CubeDeformation p_170682_) {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition partdefinition1 = partdefinition.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(68, 73).addBox(-5.0F, -1.0F, -18.0F, 10.0F, 10.0F, 18.0F, p_170682_), PartPose.offset(0.0F, -7.0F, 5.5F));
      PartDefinition partdefinition2 = partdefinition1.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -20.0F, -14.0F, 16.0F, 20.0F, 16.0F, p_170682_).texOffs(0, 0).addBox(-2.0F, -6.0F, -18.0F, 4.0F, 8.0F, 4.0F, p_170682_), PartPose.offset(0.0F, 16.0F, -17.0F));
      partdefinition2.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(74, 55).addBox(0.0F, -14.0F, -2.0F, 2.0F, 14.0F, 4.0F, p_170682_), PartPose.offsetAndRotation(-10.0F, -14.0F, -8.0F, 1.0995574F, 0.0F, 0.0F));
      partdefinition2.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(74, 55).mirror().addBox(0.0F, -14.0F, -2.0F, 2.0F, 14.0F, 4.0F, p_170682_), PartPose.offsetAndRotation(8.0F, -14.0F, -8.0F, 1.0995574F, 0.0F, 0.0F));
      partdefinition2.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(0, 36).addBox(-8.0F, 0.0F, -16.0F, 16.0F, 3.0F, 16.0F, p_170682_), PartPose.offset(0.0F, -2.0F, 2.0F));
      partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 55).addBox(-7.0F, -10.0F, -7.0F, 14.0F, 16.0F, 20.0F, p_170682_).texOffs(0, 91).addBox(-6.0F, 6.0F, -7.0F, 12.0F, 13.0F, 18.0F, p_170682_), PartPose.offsetAndRotation(0.0F, 1.0F, 2.0F, ((float)Math.PI / 2F), 0.0F, 0.0F));
      partdefinition.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(96, 0).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F, p_170682_), PartPose.offset(-8.0F, -13.0F, 18.0F));
      partdefinition.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(96, 0).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F, p_170682_), PartPose.offset(8.0F, -13.0F, 18.0F));
      partdefinition.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(64, 0).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F, p_170682_), PartPose.offset(-8.0F, -13.0F, -5.0F));
      partdefinition.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(64, 0).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F, p_170682_), PartPose.offset(8.0F, -13.0F, -5.0F));
      return meshdefinition;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = createMesh(new CubeDeformation(0.0F));
      return LayerDefinition.create(meshdefinition, 128, 128);
   }

   public static LayerDefinition createArmorLayer() {
      MeshDefinition meshdefinition = createMesh(new CubeDeformation(0.5F));
      return LayerDefinition.create(meshdefinition, 128, 128);
   }

   @Override
   public void setupAnim(State state) {
      super.setupAnim(state);
      this.animateHead(state);
      float walk = state.walkAnimationPos;
      this.head.xRot = state.xRot * ((float)Math.PI / 180F);
      this.head.yRot = state.yRot * ((float)Math.PI / 180F);
      float f = 0.4F * state.walkAnimationSpeed;
      this.rightHindLeg.xRot = Mth.cos(walk * 0.6662F) * f;
      this.leftHindLeg.xRot = Mth.cos(walk * 0.6662F + (float)Math.PI) * f;
      this.rightFrontLeg.xRot = Mth.cos(walk * 0.6662F + (float)Math.PI) * f;
      this.leftFrontLeg.xRot = Mth.cos(walk * 0.6662F) * f;
   }

   private void animateHead(State state) {
      int stunTicks = state.stunTicks;
      int roarTicks = state.roarTicks;
      int attackTicks = state.attackTicks;
      float partialTick = state.partialTick;
      if (attackTicks > 0) {
         float f = Mth.triangleWave((float)attackTicks - partialTick, 10.0F);
         float f1 = (1.0F + f) * 0.5F;
         float f2 = f1 * f1 * f1 * 12.0F;
         float f3 = f2 * Mth.sin(this.neck.xRot);
         this.neck.z = -6.5F + f2;
         this.neck.y = -7.0F - f3;
         if (attackTicks > 5) {
            this.mouth.xRot = Mth.sin(((float)(-4 + attackTicks) - partialTick) / 4.0F) * (float)Math.PI * 0.4F;
         } else {
            this.mouth.xRot = 0.15707964F * Mth.sin((float)Math.PI * ((float)attackTicks - partialTick) / 10.0F);
         }
      } else {
         float f6 = -1.0F * Mth.sin(this.neck.xRot);
         this.neck.x = 0.0F;
         this.neck.y = -7.0F - f6;
         this.neck.z = 5.5F;
         boolean flag = stunTicks > 0;
         this.neck.xRot = flag ? 0.21991149F : 0.0F;
         this.mouth.xRot = (float)Math.PI * (flag ? 0.05F : 0.01F);
         if (flag) {
            double d0 = (double)stunTicks / 40.0D;
            this.neck.x = (float)Math.sin(d0 * 10.0D) * 3.0F;
         } else if (roarTicks > 0) {
            float f7 = Mth.sin(((float)(20 - roarTicks) - partialTick) / 20.0F * (float)Math.PI * 0.25F);
            this.mouth.xRot = ((float)Math.PI / 2F) * f7;
         }
      }

   }
   public static class State extends LivingEntityRenderState {
      public int stunTicks;
      public int roarTicks;
      public int attackTicks;
      public float partialTick;
      public Identifier texture;
      public @Nullable Identifier armorTexture;
      public boolean converting;
   }
}
