package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.IllagerCasterModel;
import com.Polarice3.Goety.client.render.model.IllagerCasterModel.State;
import com.Polarice3.Goety.client.render.model.VillagerArmorModel;
import com.Polarice3.Goety.utils.ItemHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.illager.AbstractIllager;

public abstract class IllagerCasterRenderer<T extends AbstractIllager, M extends IllagerCasterModel>
        extends MobRenderer<T, State, M> {
    protected IllagerCasterRenderer(EntityRendererProvider.Context context, M model) {
        super(context, model, 0.5F);
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
        this.addLayer(new HumanoidArmorLayer<>(this, VillagerArmorModel.<State>bake(context), context.getEquipmentRenderer()));
        this.addLayer(new ItemInHandLayer<>(this) {
            @Override
            public void submit(PoseStack poses, SubmitNodeCollector queue, int light, State state, float yaw, float pitch) {
                if (state.armPose != AbstractIllager.IllagerArmPose.CROSSED) {
                    super.submit(poses, queue, light, state, yaw, pitch);
                }
            }
        });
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
        state.hideClothes = ItemHelper.isArmor(entity.getItemBySlot(EquipmentSlot.CHEST))
                || ItemHelper.isArmor(entity.getItemBySlot(EquipmentSlot.LEGS));
        state.hideHat = ItemHelper.isArmor(entity.getItemBySlot(EquipmentSlot.HEAD));
    }
}
