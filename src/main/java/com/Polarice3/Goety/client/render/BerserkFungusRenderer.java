package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.BerserkFungus;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class BerserkFungusRenderer extends AbstractFungusRenderer<BerserkFungus> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/berserk_fungus.png");

    public BerserkFungusRenderer(EntityRendererProvider.Context p_174426_) {
        super(p_174426_);
    }

    protected float scale() {
        return 0.5F;
    }

    @Override
    public Identifier getTextureLocation(BerserkFungus p_114482_) {
        return TEXTURE;
    }
}
