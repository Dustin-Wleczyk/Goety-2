package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.EnviokerModel;
import com.Polarice3.Goety.client.render.model.IllagerCasterModel.State;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;

public class EnviokerRenderer<T extends SpellcasterIllager> extends IllagerCasterRenderer<T, EnviokerModel> {
   private static final Identifier TEXTURE = Goety.location("textures/entity/illagers/envioker.png");

   public EnviokerRenderer(EntityRendererProvider.Context context) {
      super(context, new EnviokerModel(context.bakeLayer(ModModelLayer.ENVIOKER)));
   }

   @Override
   public Identifier getTextureLocation(State state) {
      return TEXTURE;
   }
}
