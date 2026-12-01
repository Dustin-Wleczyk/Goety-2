package com.Polarice3.Goety.client.render.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.VillagerLikeModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;

public class ZombieVillagerServantModel extends ZombieServantModel implements VillagerLikeModel<ZombieServantModel.State> {
   public ZombieVillagerServantModel(ModelPart root) {
      super(root);
   }

   @Override
   public void translateToArms(State state, PoseStack poses) {
      this.translateToHand(state, HumanoidArm.RIGHT, poses);
   }
}
