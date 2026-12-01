package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.MinisterModel;
import com.Polarice3.Goety.client.render.model.MinisterModel.State;
import com.Polarice3.Goety.common.entities.hostile.illagers.Minister;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.utils.HolidayUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class MinisterRenderer<T extends Minister> extends MobRenderer<T, State, MinisterModel> {
    private static final Identifier CHRISTMAS = Goety.location("textures/entity/illagers/minister/minister_christmas.png");

    public MinisterRenderer(EntityRendererProvider.Context context) {
        super(context, new MinisterModel(context.bakeLayer(ModModelLayer.MINISTER)), 0.5F);
        this.addLayer(new ItemInHandLayer<State, MinisterModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State state, float yaw, float pitch) {
                if (state.aggressive) {
                    super.submit(pose, collector, light, state, yaw, pitch);
                }
            }
        });
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.itemModelResolver, partialTick);
        state.armPose = entity.getArmPose();
        state.aggressive = entity.isAggressive();
        state.casting = entity.isCasting();
        state.deadOrDying = entity.isDeadOrDying();
        state.hasStaff = entity.hasStaff();
        state.texture = HolidayUtil.isChristmasMonth() && MobsConfig.HolidaySkins.get() ? CHRISTMAS : entity.getResourceLocation();
        float speed = entity.getFallFlyingTicks() > 4 ? (float) entity.getDeltaMovement().lengthSqr() / 0.2F : 1.0F;
        state.flightSpeed = Math.max(1.0F, speed * speed * speed);
        state.swimAmount = entity.getSwimAmount(partialTick);
        state.swimPitch = entity.getXRot();
        state.attack.copyFrom(entity.attackAnimationState);
        state.cast.copyFrom(entity.castAnimationState);
        state.laugh.copyFrom(entity.laughAnimationState);
        state.laughTarget.copyFrom(entity.laughTargetAnimationState);
        state.command.copyFrom(entity.commandAnimationState);
        state.block.copyFrom(entity.blockAnimationState);
        state.smashed.copyFrom(entity.smashedAnimationState);
        state.speech.copyFrom(entity.speechAnimationState);
        state.death.copyFrom(entity.deathAnimationState);
    }

    @Override
    protected void setupRotations(State state, PoseStack pose, float yaw, float scale) {
        super.setupRotations(state, pose, yaw, scale);
        if (state.swimAmount > 0.0F) {
            pose.rotateDegrees(Axis.XP, Mth.lerp(state.swimAmount, state.swimPitch, -10.0F - state.swimPitch));
        }
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }
}
