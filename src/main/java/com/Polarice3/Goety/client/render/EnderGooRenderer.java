package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.projectile.Projectile;

public class EnderGooRenderer<T extends Projectile> extends WebShotRenderer<T> {
    public EnderGooRenderer(EntityRendererProvider.Context context) {
        super(context, RenderTypes.eyes(Goety.location("textures/entity/projectiles/ender_goo.png")), true);
    }
}
