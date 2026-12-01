package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.AbstractSkeletonServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class WitherSkeletonServantRenderer extends SkeletonServantRenderer {
   private static final Identifier TEXTURE = Goety.location("textures/entity/servants/skeleton/wither_skeleton_servant.png");
   private static final Identifier ORIGINAL = Identifier.withDefaultNamespace("textures/entity/skeleton/wither_skeleton.png");

   public WitherSkeletonServantRenderer(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   protected Identifier selectTexture(AbstractSkeletonServant servant) {
      return servant.isHostile() || !MobsConfig.WitherSkeletonServantTexture.get() ? ORIGINAL : TEXTURE;
   }

   @Override
   protected void scale(State state, PoseStack pose) {
      pose.scale(1.2F, 1.2F, 1.2F);
   }
}
