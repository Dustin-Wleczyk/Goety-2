package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.MagmaBomb;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class MagmaBombRenderer extends AbstractFungusRenderer<MagmaBomb> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/pyroclast.png");

    public MagmaBombRenderer(EntityRendererProvider.Context p_174426_) {
        super(p_174426_);
    }

    protected float scale() {
        return 1.5F;
    }

    @Override
    public Identifier getTextureLocation(MagmaBomb p_114482_) {
        return TEXTURE;
    }
}
