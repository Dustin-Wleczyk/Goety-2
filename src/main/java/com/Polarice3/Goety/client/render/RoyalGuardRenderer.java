package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import com.Polarice3.Goety.client.render.model.RoyalGuardModel;
import com.Polarice3.Goety.common.entities.ally.illager.RoyalGuardServant;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class RoyalGuardRenderer extends MobRenderer<RoyalGuardServant, GuardRenderState, RoyalGuardModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/illager/royal_guard.png");
    private static final Identifier HOSTILE = Goety.location("textures/entity/illagers/royal_guard.png");
    private final ItemModelResolver itemResolver;

    public RoyalGuardRenderer(EntityRendererProvider.Context context) {
        super(context, new RoyalGuardModel(context.bakeLayer(ModModelLayer.ROYAL_GUARD)), 0.5F);
        this.itemResolver = context.getItemModelResolver();
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
    }

    @Override
    public GuardRenderState createRenderState() {
        return new GuardRenderState();
    }

    @Override
    public void extractRenderState(RoyalGuardServant entity, GuardRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.captureArmor(entity, this.itemResolver);
        state.idle.copyFrom(entity.idleAnimationState);
        state.stand.copyFrom(entity.standAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
        state.deadOrDying = entity.isDeadOrDying();
        state.shield = entity.hasShield();
        state.hostile = entity.isHostile();
    }

    @Override
    public Identifier getTextureLocation(GuardRenderState state) {
        return state.hostile ? HOSTILE : TEXTURE;
    }
}
