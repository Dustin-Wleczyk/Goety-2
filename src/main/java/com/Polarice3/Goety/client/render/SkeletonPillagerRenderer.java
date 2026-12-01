package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.SkeletonVillagerModel;
import com.Polarice3.Goety.client.render.model.VillagerArmorModel;
import com.Polarice3.Goety.common.entities.neutral.AbstractSkeletonPillager;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import com.Polarice3.Goety.client.render.model.VillagerServantModel.State;
import net.minecraft.resources.Identifier;

public class SkeletonPillagerRenderer extends HumanoidMobRenderer<AbstractSkeletonPillager, State, SkeletonVillagerModel> {
    protected static final Identifier TEXTURE = Goety.location("textures/entity/servants/skeleton/skeleton_pillager.png");
    protected static final Identifier HOSTILE = Goety.location("textures/entity/servants/skeleton/skeleton_pillager_hostile.png");

    public SkeletonPillagerRenderer(EntityRendererProvider.Context entityRendererManager) {
        super(entityRendererManager, new SkeletonVillagerModel(entityRendererManager.bakeLayer(ModModelLayer.SKELETON_VILLAGER_SERVANT)),0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, VillagerArmorModel.<State>bake(entityRendererManager),
                entityRendererManager.getEquipmentRenderer()));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AbstractSkeletonPillager entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.extractServant(entity);
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.hostile ? HOSTILE : TEXTURE;
    }
}
