package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ItemSupplier;

public class ModFireballRenderer<T extends Entity & ItemSupplier> extends ThrownItemRenderer<T> {
    public ModFireballRenderer(EntityRendererProvider.Context p_174416_, float p_174417_, boolean p_174418_) {
        super(p_174416_, p_174417_, p_174418_);
    }

    public ModFireballRenderer(EntityRendererProvider.Context p_174414_) {
        super(p_174414_);
    }
}
