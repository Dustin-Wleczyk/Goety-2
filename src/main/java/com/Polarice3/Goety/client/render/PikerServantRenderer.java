package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.PikerModel;
import com.Polarice3.Goety.client.render.model.PikerModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.PikerServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class PikerServantRenderer<T extends PikerServant> extends MobRenderer<T, State, PikerModel> {
    private static final Identifier ORIGINAL = Goety.location("textures/entity/illagers/piker.png");
    private static final Identifier SERVANT = Goety.location("textures/entity/servants/illager/piker.png");

    public PikerServantRenderer(EntityRendererProvider.Context context) {
        super(context, new PikerModel(context.bakeLayer(ModModelLayer.PIKER)), 0.5F);
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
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
        state.deadOrDying = entity.isDeadOrDying();
        state.meleeAttacking = entity.isMeleeAttacking();
        state.aggressive = entity.aggressiveMode;
        state.riding = entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
        Vec3 velocity = entity.getDeltaMovement();
        state.groundSpeed = (float) velocity.horizontalDistance();
        state.texture = entity.isHostile() || !MobsConfig.PikerServantTexture.get() ? ORIGINAL : SERVANT;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }
}
