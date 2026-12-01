package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.common.entities.projectiles.SteamMissile;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class SteamMissileRenderer extends BoltRenderer<SteamMissile> {
    public SteamMissileRenderer(EntityRendererProvider.Context context) {
        super(context, 1.25F, SteamMissile::getResourceLocation);
    }
}
