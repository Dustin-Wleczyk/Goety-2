package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.NetherMeteor;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class NetherMeteorRenderer extends SpellBillboardRenderer<NetherMeteor> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Goety.MOD_ID,"textures/entity/projectiles/nether_meteor.png");

    public NetherMeteorRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn);
    }

    public Identifier getTextureLocation(NetherMeteor entity) {
        return TEXTURE;
    }
}
