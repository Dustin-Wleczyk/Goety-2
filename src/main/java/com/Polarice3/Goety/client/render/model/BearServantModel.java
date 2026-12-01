package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.BabyModelTransform;
import net.minecraft.client.renderer.entity.state.PolarBearRenderState;
import net.minecraft.resources.Identifier;

import java.util.Set;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class BearServantModel extends QuadrupedModel<BearServantModel.State> {
   private static final float BABY_HEAD_SCALE = 2.25F;
   private static final float BABY_BODY_SCALE = 2.0F;
   private static final BabyModelTransform BABY = new BabyModelTransform(true, 16.0F, 4.0F,
           BABY_HEAD_SCALE, BABY_BODY_SCALE, 24.0F, Set.of("head"));
   public BearServantModel(ModelPart p_170829_) {
      super(p_170829_);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.0F, -3.0F, 7.0F, 7.0F, 7.0F).texOffs(0, 44).addBox("mouth", -2.5F, 1.0F, -6.0F, 5.0F, 3.0F, 3.0F).texOffs(26, 0).addBox("right_ear", -4.5F, -4.0F, -1.0F, 2.0F, 2.0F, 1.0F).texOffs(26, 0).mirror().addBox("left_ear", 2.5F, -4.0F, -1.0F, 2.0F, 2.0F, 1.0F), PartPose.offset(0.0F, 10.0F, -16.0F));
      partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 19).addBox(-5.0F, -13.0F, -7.0F, 14.0F, 14.0F, 11.0F).texOffs(39, 0).addBox(-4.0F, -25.0F, -7.0F, 12.0F, 12.0F, 10.0F), PartPose.offsetAndRotation(-2.0F, 9.0F, 12.0F, ((float)Math.PI / 2F), 0.0F, 0.0F));
      int i = 10;
      CubeListBuilder cubelistbuilder = CubeListBuilder.create().texOffs(50, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 8.0F);
      partdefinition.addOrReplaceChild("right_hind_leg", cubelistbuilder, PartPose.offset(-4.5F, 14.0F, 6.0F));
      partdefinition.addOrReplaceChild("left_hind_leg", cubelistbuilder, PartPose.offset(4.5F, 14.0F, 6.0F));
      CubeListBuilder cubelistbuilder1 = CubeListBuilder.create().texOffs(50, 40).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 6.0F);
      partdefinition.addOrReplaceChild("right_front_leg", cubelistbuilder1, PartPose.offset(-3.5F, 14.0F, -8.0F));
      partdefinition.addOrReplaceChild("left_front_leg", cubelistbuilder1, PartPose.offset(3.5F, 14.0F, -8.0F));
      return LayerDefinition.create(meshdefinition, 128, 64);
   }

   public static LayerDefinition createBabyLayer() {
      return createBodyLayer().apply(BABY);
   }

   @Override
   public void setupAnim(State state) {
      super.setupAnim(state);
      float stand = state.standScale * state.standScale;
      float bodyScale = state.isBaby ? 1.0F / BABY_BODY_SCALE : 1.0F;
      float headScale = state.isBaby ? 1.5F / BABY_HEAD_SCALE : 1.0F;
      this.body.xRot -= stand * (float) Math.PI * 0.35F;
      this.body.y += 2.0F * stand * bodyScale;
      this.rightFrontLeg.y -= 20.0F * stand * bodyScale;
      this.rightFrontLeg.z += 4.0F * stand * bodyScale;
      this.rightFrontLeg.xRot -= stand * (float) Math.PI * 0.45F;
      this.leftFrontLeg.y = this.rightFrontLeg.y;
      this.leftFrontLeg.z = this.rightFrontLeg.z;
      this.leftFrontLeg.xRot -= stand * (float) Math.PI * 0.45F;
      this.head.y -= (state.isBaby ? 19.0F : 24.0F) * stand * headScale;
      this.head.z += (state.isBaby ? 9.0F : 13.0F) * stand * headScale;
      this.head.xRot += stand * (float) Math.PI * 0.15F;
   }

   public static final class State extends PolarBearRenderState {
      public Identifier texture;
      public boolean upgraded;
   }
}
