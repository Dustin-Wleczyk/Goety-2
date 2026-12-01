package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.InquillagerModel;
import com.Polarice3.Goety.client.render.model.VillagerArmorModel;
import com.Polarice3.Goety.common.entities.hostile.illagers.Inquillager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import com.Polarice3.Goety.client.render.model.IllagerArmorRenderState;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class InquillagerRenderer<T extends Inquillager> extends MobRenderer<T, IllagerArmorRenderState, InquillagerModel> {

    public InquillagerRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new InquillagerModel(renderManagerIn.bakeLayer(ModModelLayer.INQUILLAGER)), 0.5F);
        this.addLayer(new ItemInHandLayer<IllagerArmorRenderState, InquillagerModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, IllagerArmorRenderState state, float yaw, float pitch) {
                if (state.aggressive) {
                    super.submit(pose, collector, light, state, yaw, pitch);
                }
            }
        });
        this.addLayer(new CustomHeadLayer<>(this, renderManagerIn.getModelSet(), renderManagerIn.getPlayerSkinRenderCache(), CustomHeadLayer.Transforms.DEFAULT));
        this.addLayer(new HumanoidArmorLayer<>(this, VillagerArmorModel.<IllagerArmorRenderState>bake(renderManagerIn),
                renderManagerIn.getEquipmentRenderer()));
    }

    @Override
    public IllagerArmorRenderState createRenderState() {
        return new IllagerArmorRenderState();
    }

    @Override
    public void extractRenderState(T entity, IllagerArmorRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTicks, this.itemModelResolver);
        state.extractIllager(entity);
        state.texture = entity.getResourceLocation();
    }

    @Override
    protected void scale(IllagerArmorRenderState state, PoseStack pose) {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    protected void setupRotations(IllagerArmorRenderState state, PoseStack pose, float bodyRot, float entityScale) {
        super.setupRotations(state, pose, bodyRot, entityScale);
        if (state.swimAmount > 0.0F) {
            pose.rotateDegrees(Axis.XP, Mth.lerp(state.swimAmount, state.swimPitch, -10.0F - state.swimPitch));
        }
    }

    @Override
    public Identifier getTextureLocation(IllagerArmorRenderState state) {
        return state.texture;
    }
}
