package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.client.render.model.CultistModel;
import com.Polarice3.Goety.client.render.model.CultistModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.cultist.CultistServant;
import com.Polarice3.Goety.common.entities.hostile.cultists.Cultist;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TridentItem;

public abstract class CultistRenderer<T extends Mob> extends MobRenderer<T, State, CultistModel> {
    private final ItemModelResolver items;
    private final boolean swimRotation;

    protected CultistRenderer(EntityRendererProvider.Context context, CultistModel model, boolean customHead, boolean swimRotation) {
        super(context, model, 0.5F);
        this.items = context.getItemModelResolver();
        this.swimRotation = swimRotation;
        if (customHead) {
            this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
        }
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTick, this.items);
        state.cultistPose = entity instanceof Cultist cultist ? cultist.getArmPose()
                : Cultist.CultistArmPose.valueOf(((CultistServant) entity).getArmPose().name());
        state.dying = entity.isDeadOrDying();
        state.entityId = entity.getId();
        state.tick = entity.tickCount;
        state.deathTicks = entity.deathTime;
        state.leftArmPose = armPose(entity, state, HumanoidArm.LEFT);
        state.rightArmPose = armPose(entity, state, HumanoidArm.RIGHT);
        this.items.updateForLiving(state.crossedItem, entity.getMainHandItem(), ItemDisplayContext.GROUND, entity);
    }

    private static ArmPose armPose(Mob entity, State state, HumanoidArm arm) {
        ItemStack item = entity.getItemHeldByArm(arm);
        if ((state.mainArm == arm && entity.isAggressive() && item.getItem() instanceof TridentItem)
                || (state.cultistPose != Cultist.CultistArmPose.CROSSED && item.getUseAnimation() == ItemUseAnimation.SPEAR)) {
            return ArmPose.THROW_TRIDENT;
        }
        return ArmPose.EMPTY;
    }

    protected final void addHeldItems(boolean hideCrossedItems) {
        this.addLayer(new ItemInHandLayer<State, CultistModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (!hideCrossedItems || state.cultistPose != Cultist.CultistArmPose.CROSSED) {
                    super.submit(pose, nodes, light, state, yRot, xRot);
                }
            }
        });
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    protected void setupRotations(State state, PoseStack pose, float bodyRot, float entityScale) {
        super.setupRotations(state, pose, bodyRot, entityScale);
        if (this.swimRotation && state.swimAmount > 0.0F) {
            pose.rotateDegrees(Axis.XP, Mth.lerp(state.swimAmount, state.xRot, -10.0F - state.xRot));
        }
    }
}
