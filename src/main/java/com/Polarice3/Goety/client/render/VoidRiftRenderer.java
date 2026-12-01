package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.common.entities.util.VoidRift;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class VoidRiftRenderer extends SpellBillboardRenderer<VoidRift> {
    public VoidRiftRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public Identifier getTextureLocation(VoidRift rift) {
        return rift.getResourceLocation();
    }

    @Override
    public float scale(VoidRift rift) {
        float size = 4.0F + rift.getSize();
        return rift.isActivated() ? size * 1.5F : size;
    }
}
