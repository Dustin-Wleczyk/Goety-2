package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.MagicFire;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class MagicFireRenderer extends GroundEffectRenderer<MagicFire> {
    public MagicFireRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Identifier texture(MagicFire entity) {
        return Goety.location("textures/entity/projectiles/magic_fire/" + entity.level().getGameTime() % 31 + ".png");
    }
}
