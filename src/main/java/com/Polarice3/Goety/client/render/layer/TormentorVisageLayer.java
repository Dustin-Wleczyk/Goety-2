package com.Polarice3.Goety.client.render.layer;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.TormentorModel;
import com.Polarice3.Goety.client.render.model.TormentorModel.State;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.Identifier;

public class TormentorVisageLayer extends EyesLayer<State, TormentorModel> {
    private static final RenderType VISAGE = RenderTypes.eyes(Identifier.fromNamespaceAndPath(Goety.MOD_ID, "textures/entity/illagers/tormentor_visage.png"));

    public TormentorVisageLayer(RenderLayerParent<State, TormentorModel> p_i50921_1_) {
        super(p_i50921_1_);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State state, float yaw, float pitch) {
        if (!state.charging) {
            super.submit(pose, collector, light, state, yaw, pitch);
        }
    }

    @Override
    public RenderType renderType() {
        return VISAGE;
    }
}