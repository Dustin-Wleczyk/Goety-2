package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;

public final class GoetyEntityRenderData {
    public static final ContextKey<Boolean> SHAKING = new ContextKey<>(Goety.location("shaking"));
    public static final ContextKey<Identifier> SPIN_TEXTURE = new ContextKey<>(Goety.location("spin_texture"));

    private GoetyEntityRenderData() {
    }
}
