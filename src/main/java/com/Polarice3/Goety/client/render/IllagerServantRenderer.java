package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.IllagerServantModel;
import com.Polarice3.Goety.client.render.model.IllagerServantModel.State;
import com.Polarice3.Goety.client.render.model.IllagerServantModel.UsePose;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.Polarice3.Goety.utils.ItemHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.SpyglassItem;

public abstract class IllagerServantRenderer<T extends AbstractIllagerServant, M extends IllagerServantModel>
        extends AgeableMobRenderer<T, State, M> {
    protected IllagerServantRenderer(EntityRendererProvider.Context context, M model) {
        this(context, model, model);
    }

    protected IllagerServantRenderer(EntityRendererProvider.Context context, M model, M babyModel) {
        super(context, model, babyModel, 0.5F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTicks, this.itemModelResolver);
        state.captureArmor(entity, this.itemModelResolver);
        state.armPose = entity.getArmPose();
        state.shakeHead = entity.cantDo > 0;
        state.hideClothes = ItemHelper.isArmor(entity.getItemBySlot(EquipmentSlot.CHEST))
                || ItemHelper.isArmor(entity.getItemBySlot(EquipmentSlot.LEGS));
        state.texture = this.selectTexture(entity);
        state.usePose = UsePose.NONE;
        if (entity.isUsingItem()) {
            if (entity.getUseItem().getItem() instanceof SpyglassItem) {
                state.usePose = UsePose.SPYGLASS;
            } else if (entity.getUseItem().getItem() instanceof InstrumentItem) {
                state.usePose = UsePose.INSTRUMENT;
            }
        }
    }

    protected abstract Identifier selectTexture(T entity);

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }

    @Override
    protected void scale(State state, PoseStack poses) {
        poses.scale(0.9375F, 0.9375F, 0.9375F);
    }
}
