package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.SnapFungus;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class SnapFungusRenderer extends AbstractFungusRenderer<SnapFungus> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/snap_fungus.png");

    public SnapFungusRenderer(EntityRendererProvider.Context p_174426_) {
        super(p_174426_);
    }

    protected float scale() {
        return 0.5F;
    }

    @Override
    public Identifier getTextureLocation(SnapFungus p_114482_) {
        return TEXTURE;
    }
}
