package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.common.entities.projectiles.ModDragonFireball;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class ModDragonFireballRenderer extends SpellBillboardRenderer<ModDragonFireball> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon_fireball.png");

    public ModDragonFireballRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public Identifier getTextureLocation(ModDragonFireball projectile) {
        return TEXTURE;
    }

    @Override
    public float scale(ModDragonFireball projectile) {
        return 2.0F;
    }
}
