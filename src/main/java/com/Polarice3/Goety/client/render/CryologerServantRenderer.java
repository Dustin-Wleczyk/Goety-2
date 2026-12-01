package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.CryologerModel;
import com.Polarice3.Goety.common.entities.ally.illager.CryologerServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.Identifier;

public class CryologerServantRenderer extends MobRenderer<CryologerServant, IllagerCasterRenderState, CryologerModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/illager/cryologer.png");
    private static final Identifier ALTERNATE = Goety.location("textures/entity/illagers/cryologer.png");
    private final ItemModelResolver itemResolver;

    public CryologerServantRenderer(EntityRendererProvider.Context context) {
        super(context, new CryologerModel(context.bakeLayer(ModModelLayer.CRYOLOGER)), 0.5F);
        this.itemResolver = context.getItemModelResolver();
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
        this.addLayer(new ItemInHandLayer<>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, IllagerCasterRenderState state, float yRot, float xRot) {
                if (state.showHeldItems) {
                    super.submit(pose, collector, light, state, yRot, xRot);
                }
            }
        });
    }

    @Override
    public IllagerCasterRenderState createRenderState() {
        return new IllagerCasterRenderState();
    }

    @Override
    public void extractRenderState(CryologerServant entity, IllagerCasterRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.captureArmor(entity, this.itemResolver);
        state.idle.copyFrom(entity.idleAnimationState);
        ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.itemResolver, partialTick);
        state.breath.copyFrom(entity.breathAnimationState);
        state.hail.copyFrom(entity.cloudAnimationState);
        state.wall.copyFrom(entity.wallAnimationState);
        state.chunk.copyFrom(entity.chunkAnimationState);
        state.deadOrDying = entity.isDeadOrDying();
        state.riding = entity.isPassenger();
        state.armsFolded = entity.getCurrentAnimation() == entity.getAnimationState("idle");
        float flightSpeed = entity.getFallFlyingTicks() > 4 ? (float) entity.getDeltaMovement().lengthSqr() / 0.2F : 1.0F;
        state.capeMotionScale = Math.max(1.0F, flightSpeed * flightSpeed * flightSpeed);
        state.showHeldItems = entity.getArmPose() != AbstractIllagerServant.IllagerServantArmPose.CROSSED;
        state.hostile = entity.isHostile();
    }

    @Override
    protected void scale(IllagerCasterRenderState state, PoseStack pose) {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public Identifier getTextureLocation(IllagerCasterRenderState state) {
        return state.hostile || !MobsConfig.CryologerServantTexture.get() ? ALTERNATE : TEXTURE;
    }
}
