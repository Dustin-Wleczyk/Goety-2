package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.DrownedNecromancerModel;
import com.Polarice3.Goety.common.entities.neutral.DrownedNecromancer;
import com.Polarice3.Goety.client.render.model.NecromancerModel.State;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class DrownedNecromancerRenderer extends AbstractNecromancerRenderer<DrownedNecromancer, DrownedNecromancerModel> {
    private static final Identifier ORIGINAL = Goety.location("textures/entity/necromancer/drowned_necromancer.png");
    private static final Identifier SERVANT = Goety.location("textures/entity/necromancer/drowned_necromancer_servant.png");
    private static final Identifier GLOW = Goety.location("textures/entity/necromancer/drowned_necromancer_glow.png");

    public DrownedNecromancerRenderer(EntityRendererProvider.Context context) {
        super(context, new DrownedNecromancerModel(context.bakeLayer(ModModelLayer.DROWNED_NECROMANCER)), 1.45F, ORIGINAL, SERVANT, GLOW);
    }

    @Override
    public void extractRenderState(DrownedNecromancer entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.inWater = entity.isInWater();
        state.swim = entity.getSwimAmount(partialTicks);
        state.stormAnimationState.copyFrom(entity.stormAnimationState);
        state.rapidAnimationState.copyFrom(entity.rapidAnimationState);
    }

    @Override
    protected void setupRotations(State state, PoseStack poses, float bodyRotation, float scale) {
        super.setupRotations(state, poses, bodyRotation, scale);
        if (state.swim > 0.0F) {
            poses.rotateDegrees(Axis.XP, Mth.lerp(state.swim, state.xRot, -10.0F - state.xRot));
        }
    }
}
