package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;

public class SwordProjectileRenderer<T extends AbstractArrow & ItemSupplier> extends ArrowItemRenderer<T> {
    public SwordProjectileRenderer(EntityRendererProvider.Context context, float scale, boolean fullBright) {
        super(context, ItemSupplier::getItem, scale, fullBright, 2);
    }
}
