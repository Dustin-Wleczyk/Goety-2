package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.SnarelingGoop;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class SnarelingGoopRenderer extends EntangleVinesRenderer<SnarelingGoop> {
    public SnarelingGoopRenderer(EntityRendererProvider.Context context) {
        super(context, Goety.location("textures/entity/projectiles/snareling_goop.png"), true);
    }
}
