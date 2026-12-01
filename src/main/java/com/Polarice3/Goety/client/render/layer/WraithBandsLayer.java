package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.model.WraithModel;
import com.Polarice3.Goety.client.render.model.WraithModel.State;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class WraithBandsLayer extends RenderLayer<State, WraithModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/wraith/wraith_servant_bands.png");
    private final WraithModel model;

    public WraithBandsLayer(RenderLayerParent<State, WraithModel> renderer, EntityModelSet models) {
        super(renderer);
        this.model = new WraithModel(models.bakeLayer(ModModelLayer.WRAITH));
    }

    @Override
    public void submit(PoseStack poses, SubmitNodeCollector queue, int light, State state, float yaw, float pitch) {
        if (state.showBands) {
            coloredCutoutModelCopyLayerRender(this.model, TEXTURE, poses, queue, light, state, -1, 1);
        }
    }
}
