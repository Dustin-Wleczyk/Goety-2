package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.VanguardModel;
import com.Polarice3.Goety.client.render.model.VanguardModel.State;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.VanguardServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class VanguardRenderer<T extends VanguardServant> extends MobRenderer<T, State, VanguardModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/skeleton/vanguard.png");
    private static final Identifier ORIGINAL = Goety.location("textures/entity/servants/skeleton/vanguard_original.png");

    public VanguardRenderer(EntityRendererProvider.Context context) {
        super(context, new VanguardModel(context.bakeLayer(ModModelLayer.VANGUARD)), 0.5F);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.idle.copyFrom(entity.idleAnimationState);
        state.walk.copyFrom(entity.walkAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
        state.staying.copyFrom(entity.stayingAnimationState);
        state.deadOrDying = entity.isDeadOrDying();
        state.meleeAttacking = entity.isMeleeAttacking();
        state.riding = entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
        state.shield = entity.hasShield();
        state.groundSpeed = (float) entity.getDeltaMovement().horizontalDistance();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return MobsConfig.VanguardServantTexture.get() ? TEXTURE : ORIGINAL;
    }
}
