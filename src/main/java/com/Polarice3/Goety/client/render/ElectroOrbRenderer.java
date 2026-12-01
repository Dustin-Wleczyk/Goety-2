package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.ElectroOrb;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class ElectroOrbRenderer extends SpellBillboardRenderer<ElectroOrb> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/electro_orb.png");

    public ElectroOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public Identifier getTextureLocation(ElectroOrb orb) {
        return TEXTURE;
    }

    @Override
    public float scale(ElectroOrb orb) {
        return 1.2F + Mth.sin(orb.tickCount / 5.0F) * 0.2F;
    }

    @Override
    public void extractRenderState(ElectroOrb orb, State state, float partialTick) {
        super.extractRenderState(orb, state, partialTick);
        state.verticalOffset = 0.25F;
        state.bottom = -0.5F;
        state.minU = (orb.tickCount % 16) / 16.0F;
        state.maxU = state.minU + 0.0625F;
        state.translucent = true;
    }
}
