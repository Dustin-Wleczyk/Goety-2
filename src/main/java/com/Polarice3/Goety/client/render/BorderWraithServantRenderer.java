package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.neutral.AbstractWraith;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class BorderWraithServantRenderer<T extends AbstractWraith> extends AbstractWraithRenderer<T> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/wraith/border_wraith.png");
    private static final Identifier GLOW = Goety.location("textures/entity/wraith/border_wraith_glow.png");

    public BorderWraithServantRenderer(EntityRendererProvider.Context context) {
        super(context, TEXTURE, GLOW, true);
    }
}
