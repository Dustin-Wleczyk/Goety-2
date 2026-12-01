package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.FireTornado;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class FireTornadoRenderer extends CycloneRenderer<FireTornado> {
    public FireTornadoRenderer(EntityRendererProvider.Context context) {
        super(context, RenderTypes.entityCutout(Goety.location("textures/entity/projectiles/fire_tornado.png")), 0x26FFFFFF);
    }
}
