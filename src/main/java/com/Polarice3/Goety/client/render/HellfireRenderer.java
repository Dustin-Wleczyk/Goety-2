package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.Hellfire;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class HellfireRenderer extends GroundEffectRenderer<Hellfire> {
    public HellfireRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Identifier texture(Hellfire entity) {
        return Goety.location("textures/entity/projectiles/hellfire/" + entity.level().getGameTime() % 31 + ".png");
    }
}
