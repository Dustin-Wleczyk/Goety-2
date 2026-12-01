package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.TormentorVisageLayer;
import com.Polarice3.Goety.client.render.model.TormentorModel;
import com.Polarice3.Goety.client.render.model.TormentorModel.State;
import com.Polarice3.Goety.common.entities.hostile.illagers.Tormentor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import com.Polarice3.Goety.utils.ItemHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class TormentorRenderer extends HumanoidMobRenderer<Tormentor, State, TormentorModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/illagers/tormentor.png");
    private static final Identifier TEXTURE_CHARGE = Goety.location("textures/entity/illagers/tormentor_charge.png");

    public TormentorRenderer(EntityRendererProvider.Context p_i47190_1_) {
        super(p_i47190_1_, new TormentorModel(p_i47190_1_.bakeLayer(ModModelLayer.TORMENTOR)), 0.5F);
        this.addLayer(new TormentorVisageLayer(this));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Tormentor entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.armPose = entity.getArmPose();
        state.charging = entity.isCharging();
        state.armored = ItemHelper.isArmor(entity.getItemBySlot(EquipmentSlot.CHEST))
                || ItemHelper.isArmor(entity.getItemBySlot(EquipmentSlot.LEGS));
    }

    protected int getBlockLightLevel(Tormentor pEntity, BlockPos pPos) {
        return 15;
    }

    public Identifier getTextureLocation(State state) {
        return state.charging ? TEXTURE_CHARGE : TEXTURE;
    }

    protected void scale(State state, PoseStack matrixStackIn) {
        matrixStackIn.scale(0.9375F, 0.9375F, 0.9375F);
    }
}
