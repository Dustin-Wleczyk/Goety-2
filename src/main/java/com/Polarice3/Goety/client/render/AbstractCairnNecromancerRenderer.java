package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.NecromancerModel;
import com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class AbstractCairnNecromancerRenderer extends AbstractNecromancerRenderer<AbstractNecromancer, NecromancerModel> {
    private static final Identifier ORIGINAL = Goety.location("textures/entity/necromancer/frost_necromancer.png");
    private static final Identifier SERVANT = Goety.location("textures/entity/necromancer/frost_necromancer_servant.png");
    private static final Identifier GLOW = Goety.location("textures/entity/necromancer/frost_necromancer_glow.png");

    public AbstractCairnNecromancerRenderer(EntityRendererProvider.Context context) {
        super(context, new NecromancerModel(context.bakeLayer(ModModelLayer.NECROMANCER)), 1.25F, ORIGINAL, SERVANT, GLOW);
    }
}
