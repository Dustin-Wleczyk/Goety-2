package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.MonolithModel.State;
import com.Polarice3.Goety.common.entities.neutral.AbstractMonolith;
import com.Polarice3.Goety.utils.MathHelper;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;


public class TotemicBombRenderer<T extends AbstractMonolith> extends AbstractMonolithRenderer<T>{
    private static final Identifier TEXTURE_LOCATION = Goety.location("textures/entity/monolith/totemic_bomb.png");
    private static final RenderType RENDER_TYPE = RenderTypes.eyes(Goety.location("textures/entity/monolith/totemic_bomb_glow.png"));
    private static final RenderType RENDER_TYPE_2 = RenderTypes.eyes(Goety.location("textures/entity/monolith/totemic_bomb_glow2.png"));
    private static final RenderType RENDER_TYPE_3 = RenderTypes.eyes(Goety.location("textures/entity/monolith/totemic_bomb_glow3.png"));

    public TotemicBombRenderer(EntityRendererProvider.Context p_i47208_1_) {
        super(p_i47208_1_);
    }

    @Override
    public RenderType getActivatedTextureLocation(AbstractMonolith monolith) {
        if (monolith.tickCount >= MathHelper.secondsToTicks(1) && monolith.tickCount < MathHelper.secondsToTicks(monolith.getLifeSpan() - 2)){
            return RENDER_TYPE_2;
        } else if (monolith.tickCount >= MathHelper.secondsToTicks(monolith.getLifeSpan() - 2)){
            return RENDER_TYPE_3;
        } else {
            return RENDER_TYPE;
        }
    }

    public Identifier getTextureLocation(State state) {
        return TEXTURE_LOCATION;
    }
}
