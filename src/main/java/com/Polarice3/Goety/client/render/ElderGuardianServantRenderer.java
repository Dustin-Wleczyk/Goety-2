package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.GuardianServantModel.State;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.ElderGuardian;

public class ElderGuardianServantRenderer extends GuardianServantRenderer {
   public static final Identifier GUARDIAN_ELDER_LOCATION = Identifier.parse("textures/entity/guardian/guardian_elder.png");
   public static final Identifier SERVANT_LOCATION = Goety.location("textures/entity/servants/elder_guardian_servant.png");

   public ElderGuardianServantRenderer(EntityRendererProvider.Context p_173966_) {
      super(p_173966_, 1.2F, ModelLayers.ELDER_GUARDIAN);
   }

   @Override
   protected void scale(State state, PoseStack pose) {
      pose.scale(ElderGuardian.ELDER_SIZE_SCALE, ElderGuardian.ELDER_SIZE_SCALE, ElderGuardian.ELDER_SIZE_SCALE);
   }

   @Override
   public Identifier getTextureLocation(State state) {
      return state.originalTexture ? GUARDIAN_ELDER_LOCATION : SERVANT_LOCATION;
   }
}
