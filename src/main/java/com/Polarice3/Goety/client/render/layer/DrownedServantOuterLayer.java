package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.DrownedServantModel;
import com.Polarice3.Goety.client.render.model.ZombieServantModel.State;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class DrownedServantOuterLayer extends RenderLayer<State, DrownedServantModel> {
   private static final Identifier ORIGINAL_TEXTURE = Identifier.withDefaultNamespace("textures/entity/zombie/drowned_outer_layer.png");
   private static final Identifier TEXTURE = Goety.location("textures/entity/servants/zombie/drowned_servant_outer_layer.png");
   private final DrownedServantModel model;

   public DrownedServantOuterLayer(RenderLayerParent<State, DrownedServantModel> renderer, EntityModelSet models) {
      super(renderer);
      this.model = new DrownedServantModel(models.bakeLayer(ModelLayers.DROWNED_OUTER_LAYER));
   }

   @Override
   public void submit(PoseStack poses, SubmitNodeCollector queue, int light, State state, float yaw, float pitch) {
      Identifier texture = state.customTexture ? TEXTURE : ORIGINAL_TEXTURE;
      coloredCutoutModelCopyLayerRender(this.model, texture, poses, queue, light, state, -1, 1);
   }
}
