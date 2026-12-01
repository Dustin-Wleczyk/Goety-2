package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.BlossomBall;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class BlossomBallRenderer extends AbstractFungusRenderer<BlossomBall> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/blossom_ball.png");

    public BlossomBallRenderer(EntityRendererProvider.Context p_174426_) {
        super(p_174426_);
    }

    protected float scale() {
        return 1.5F;
    }

    @Override
    public Identifier getTextureLocation(BlossomBall p_114482_) {
        return TEXTURE;
    }
}
