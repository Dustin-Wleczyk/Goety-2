package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.GnasherModel;
import com.Polarice3.Goety.client.render.model.GnasherModel.State;
import com.Polarice3.Goety.common.entities.ally.Gnasher;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class GnasherRenderer extends MobRenderer<Gnasher, State, GnasherModel> {
    protected static final Identifier TEXTURE = Goety.location("textures/entity/servants/gnasher/gnasher.png");

    public GnasherRenderer(EntityRendererProvider.Context context) {
        super(context, new GnasherModel(context.bakeLayer(ModModelLayer.GNASHER)), 0.5F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Gnasher entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.finAnimation = entity.getFinAnimation(partialTick);
        state.aggressive = entity.isAggressive();
        state.attackTime = entity.getSwingAnimation(partialTick);
        float size = entity.isUpgraded() ? 1.35F : 1.2F;
        state.gnasherScale = entity.isBaby() ? size / 2.0F : size;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        pose.scale(state.gnasherScale, state.gnasherScale, state.gnasherScale);
    }

    @Override
    protected void setupRotations(State state, PoseStack pose, float yaw, float scale) {
        super.setupRotations(state, pose, yaw, scale);
        pose.rotateDegrees(Axis.YP, 4.3F * Mth.sin(0.6F * state.ageInTicks));
    }
}
