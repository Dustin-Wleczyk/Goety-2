package com.Polarice3.Goety.client.render.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.util.Arrays;

public class MagmaCubeServantModel extends EntityModel<SlimeRenderState> {
   private static final int SEGMENT_COUNT = 8;
   private final ModelPart[] bodyCubes = new ModelPart[8];

   public MagmaCubeServantModel(ModelPart p_170703_) {
      super(p_170703_);
      Arrays.setAll(this.bodyCubes, (p_170709_) -> {
         return p_170703_.getChild(getSegmentName(p_170709_));
      });
   }

   private static String getSegmentName(int p_170706_) {
      return "cube" + p_170706_;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();

      for(int i = 0; i < 8; ++i) {
         int j = 0;
         int k = i;
         if (i == 2) {
            j = 24;
            k = 10;
         } else if (i == 3) {
            j = 24;
            k = 19;
         }

         partdefinition.addOrReplaceChild(getSegmentName(i), CubeListBuilder.create().texOffs(j, k).addBox(-4.0F, (float)(16 + i), -4.0F, 8.0F, 1.0F, 8.0F), PartPose.ZERO);
      }

      partdefinition.addOrReplaceChild("inside_cube", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 18.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.ZERO);
      return LayerDefinition.create(meshdefinition, 64, 32);
   }

   @Override
   public void setupAnim(SlimeRenderState state) {
      super.setupAnim(state);
      float squish = Math.max(state.squish, 0.0F);
      for (int i = 0; i < this.bodyCubes.length; ++i) {
         this.bodyCubes[i].y = (i - 4) * squish * 1.7F;
      }
   }
}
