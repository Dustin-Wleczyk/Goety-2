package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.WitherNecromancerModel;
import com.Polarice3.Goety.common.entities.neutral.AbstractWitherNecromancer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class WitherNecromancerRenderer extends AbstractNecromancerRenderer<AbstractWitherNecromancer, WitherNecromancerModel> {
    private static final Identifier ORIGINAL = Goety.location("textures/entity/necromancer/wither_necromancer.png");
    private static final Identifier SERVANT = Goety.location("textures/entity/necromancer/wither_necromancer_servant.png");
    private static final Identifier GLOW = Goety.location("textures/entity/necromancer/wither_necromancer_glow.png");

    public WitherNecromancerRenderer(EntityRendererProvider.Context context) {
        super(context, new WitherNecromancerModel(context.bakeLayer(ModModelLayer.WITHER_NECROMANCER)), 1.45F, ORIGINAL, SERVANT, GLOW);
    }
}
