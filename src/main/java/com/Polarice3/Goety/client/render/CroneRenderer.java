package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.CroneModel;
import com.Polarice3.Goety.client.render.model.CultistModel.State;
import com.Polarice3.Goety.common.entities.hostile.cultists.Crone;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.client.render.layer.CroneItemLayer;
import com.Polarice3.Goety.common.items.brew.BrewItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.PotionItem;

public class CroneRenderer extends CultistRenderer<Crone> {
    private static final Identifier ORIGINAL = Goety.location("textures/entity/cultist/crone.png");

    public CroneRenderer(EntityRendererProvider.Context context) {
        super(context, new CroneModel(context.bakeLayer(ModModelLayer.CRONE)), true, false);
        this.addLayer(new CroneItemLayer(this));
    }

    @Override
    public void extractRenderState(Crone entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.holdingPotion = entity.getMainHandItem().getItem() instanceof BrewItem
                || entity.getMainHandItem().getItem() instanceof PotionItem;
    }

    @Override
    protected void scale(State state, PoseStack pose) {
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return ORIGINAL;
    }
}
