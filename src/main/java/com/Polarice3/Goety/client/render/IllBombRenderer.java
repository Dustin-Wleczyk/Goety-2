package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.IllBomb;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class IllBombRenderer extends SpellBillboardRenderer<IllBomb> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Goety.MOD_ID,"textures/item/ill_bomb.png");

    public IllBombRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn);
    }

    @Override
    public float scale(IllBomb illBomb) {
        return 1.0F;
    }

    public Identifier getTextureLocation(IllBomb entity) {
        return TEXTURE;
    }
}
