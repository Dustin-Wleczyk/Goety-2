package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.model.ZPiglinModel;
import com.Polarice3.Goety.client.render.model.ZPiglinModel.State;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

public class ZPiglinBandsLayer extends RenderLayer<AvatarRenderState, ZPiglinModel> {
    private static final Identifier BANDS = Goety.location("textures/entity/servants/zombie/zpiglin_servant_bands.png");
    private final ZPiglinModel layerModel;

    public ZPiglinBandsLayer(RenderLayerParent<AvatarRenderState, ZPiglinModel> parent, EntityModelSet models) {
        super(parent);
        this.layerModel = new ZPiglinModel(models.bakeLayer(ModModelLayer.ZPIGLIN_SERVANT));
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, AvatarRenderState avatar, float yRot, float xRot) {
        if (((State) avatar).bands) {
            coloredCutoutModelCopyLayerRender(this.layerModel, BANDS, pose, nodes, light, avatar, -1, 1);
        }
    }
}
