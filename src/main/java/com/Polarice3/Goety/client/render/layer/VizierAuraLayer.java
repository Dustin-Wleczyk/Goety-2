package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.Polarice3.Goety.client.render.model.VizierModel;
import com.Polarice3.Goety.client.render.model.VizierModel.State;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class VizierAuraLayer extends EnergySwirlLayer<State, VizierModel> {
    private static final Identifier VIZIER_ARMOR = Identifier.fromNamespaceAndPath(Goety.MOD_ID, "textures/entity/illagers/vizierarmor.png");
    private final VizierModel model;

    public VizierAuraLayer(RenderLayerParent<State, VizierModel> p_174554_, EntityModelSet p_174555_) {
        super(p_174554_);
        this.model = new VizierModel(p_174555_.bakeLayer(ModModelLayer.VIZIER_ARMOR));
    }

    @Override
    protected boolean isPowered(State state) {
        return state.powered;
    }

    @Override
    protected float xOffset(float p_225634_1_) {
        return Mth.cos(p_225634_1_ * 0.02F) * 3.0F;
    }

    @Override
    protected Identifier getTextureLocation() {
        return VIZIER_ARMOR;
    }

    @Override
    protected VizierModel model() {
        return this.model;
    }
}
