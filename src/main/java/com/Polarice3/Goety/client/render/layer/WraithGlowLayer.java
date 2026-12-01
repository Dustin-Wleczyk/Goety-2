package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.client.render.ModRenderType;
import com.Polarice3.Goety.client.render.model.WraithModel;
import com.Polarice3.Goety.client.render.model.WraithModel.State;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public class WraithGlowLayer extends EyesLayer<State, WraithModel> {
    private final RenderType glow;

    public WraithGlowLayer(RenderLayerParent<State, WraithModel> renderer, Identifier texture) {
        super(renderer);
        this.glow = ModRenderType.wraith(texture);
    }

    @Override
    public RenderType renderType() {
        return this.glow;
    }
}
