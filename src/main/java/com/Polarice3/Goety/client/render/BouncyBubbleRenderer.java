package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.BouncyBubble;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class BouncyBubbleRenderer extends BoltRenderer<BouncyBubble> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/projectiles/bouncy_bubble.png");

    public BouncyBubbleRenderer(EntityRendererProvider.Context context) {
        super(context, 1.0F, bubble -> TEXTURE);
    }

    @Override
    public void extractRenderState(BouncyBubble bubble, State state, float partialTick) {
        super.extractRenderState(bubble, state, partialTick);
        state.scale = 1.0F + bubble.getSize();
    }

    @Override
    protected int getBlockLightLevel(BouncyBubble bubble, BlockPos pos) {
        return bubble.level().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos);
    }
}
