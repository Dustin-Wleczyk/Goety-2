package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.VillagerArmorModel;
import com.Polarice3.Goety.client.render.model.VillagerServantModel;
import com.Polarice3.Goety.common.entities.neutral.AbstractZombieVindicator;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import com.Polarice3.Goety.client.render.model.VillagerServantModel.State;
import net.minecraft.resources.Identifier;

public class ZombieVindicatorRenderer extends HumanoidMobRenderer<AbstractZombieVindicator, State, VillagerServantModel> {
    protected static final Identifier TEXTURE = Goety.location("textures/entity/servants/zombie/zombie_vindicator.png");
    protected static final Identifier HOSTILE = Goety.location("textures/entity/servants/zombie/zombie_vindicator_hostile.png");

    public ZombieVindicatorRenderer(EntityRendererProvider.Context entityRendererManager) {
        super(entityRendererManager, new VillagerServantModel(entityRendererManager.bakeLayer(ModModelLayer.ZOMBIE_VILLAGER_SERVANT)),0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this, VillagerArmorModel.<State>bake(entityRendererManager),
                entityRendererManager.getEquipmentRenderer()));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AbstractZombieVindicator entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.extractServant(entity);
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    protected boolean isShaking(State state) {
        return super.isShaking(state) || state.converting;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.hostile ? HOSTILE : TEXTURE;
    }
}
