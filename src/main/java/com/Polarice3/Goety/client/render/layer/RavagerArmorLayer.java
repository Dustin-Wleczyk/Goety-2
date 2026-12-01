package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.model.ModRavagerModel;
import com.Polarice3.Goety.client.render.model.ModRavagerModel.State;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class RavagerArmorLayer extends RenderLayer<State, ModRavagerModel> {
   private final ModRavagerModel model;

   public RavagerArmorLayer(RenderLayerParent<State, ModRavagerModel> parent, EntityModelSet models) {
      super(parent);
      this.model = new ModRavagerModel(models.bakeLayer(ModModelLayer.RAVAGER_ARMOR));
   }

   @Override
   public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State state, float yaw, float pitch) {
      if (state.armorTexture != null) {
         collector.submitModel(this.model, state, pose, RenderTypes.entityCutout(state.armorTexture),
                 light, OverlayTexture.NO_OVERLAY, state.outlineColor);
      }
   }
}
