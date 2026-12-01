package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.BoundIllagerModel;
import com.Polarice3.Goety.client.render.model.BoundIllagerModel.State;
import com.Polarice3.Goety.common.entities.ally.undead.bound.AbstractBoundIllager;
import com.Polarice3.Goety.utils.ItemHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;

public abstract class BoundIllagerRenderer<T extends AbstractBoundIllager> extends MobRenderer<T, State, BoundIllagerModel> {
    protected BoundIllagerRenderer(EntityRendererProvider.Context context, BoundIllagerModel model, float shadow) {
        super(context, model, shadow);
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache(), CustomHeadLayer.Transforms.DEFAULT));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTicks, this.itemModelResolver);
        state.armPose = entity.getArmPose();
        state.showClothes = !ItemHelper.isArmor(entity.getItemBySlot(EquipmentSlot.CHEST))
                && !ItemHelper.isArmor(entity.getItemBySlot(EquipmentSlot.LEGS));
        state.casting = entity.isCastingSpell();
        state.swimPitch = entity.getXRot();
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    protected void setupRotations(State state, PoseStack pose, float bodyRot, float entityScale) {
        super.setupRotations(state, pose, bodyRot, entityScale);
        if (state.swimAmount > 0.0F) {
            pose.rotateDegrees(Axis.XP, Mth.lerp(state.swimAmount, state.swimPitch, -10.0F - state.swimPitch));
        }
    }
}
