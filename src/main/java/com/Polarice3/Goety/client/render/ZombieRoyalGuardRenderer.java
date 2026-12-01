package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.RoyalGuardModel;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieRoyalGuardServant;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class ZombieRoyalGuardRenderer extends MobRenderer<ZombieRoyalGuardServant, GuardRenderState, RoyalGuardModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/zombie/blackguard_illager.png");
    private static final Identifier HOSTILE = Goety.location("textures/entity/servants/zombie/blackguard_illager_hostile.png");

    public ZombieRoyalGuardRenderer(EntityRendererProvider.Context context) {
        super(context, new RoyalGuardModel(context.bakeLayer(ModModelLayer.ROYAL_GUARD)), 0.5F);
    }

    @Override
    public GuardRenderState createRenderState() {
        return new GuardRenderState();
    }

    @Override
    public void extractRenderState(ZombieRoyalGuardServant entity, GuardRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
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
