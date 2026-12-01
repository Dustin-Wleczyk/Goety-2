package com.Polarice3.Goety.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

public class ArrowItemRenderer<T extends AbstractArrow> extends EntityRenderer<T, ArrowItemRenderer.State> {
    private final ItemModelResolver models;
    private final Function<T, ItemStack> item;
    private final float scale;
    private final boolean fullBright;
    private final int minimumAge;

    public ArrowItemRenderer(EntityRendererProvider.Context context, Function<T, ItemStack> item,
                             float scale, boolean fullBright, int minimumAge) {
        super(context);
        this.models = context.getItemModelResolver();
        this.item = item;
        this.scale = scale;
        this.fullBright = fullBright;
        this.minimumAge = minimumAge;
    }

    public static final class State extends ArrowRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected int getBlockLightLevel(T entity, BlockPos pos) {
        return this.fullBright ? 15 : super.getBlockLightLevel(entity, pos);
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yRot = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
        state.xRot = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        state.shake = entity.shakeTime - partialTick;
        this.models.updateForTopItem(state.item, entity.tickCount >= this.minimumAge ? this.item.apply(entity) : ItemStack.EMPTY,
                ItemDisplayContext.GROUND, entity.level(), null, 0);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.item.isEmpty()) {
            return;
        }
        pose.pushPose();
        pose.scale(this.scale, this.scale, this.scale);
        pose.rotateDegrees(Axis.YP, state.yRot - 90.0F);
        pose.rotateDegrees(Axis.ZP, state.xRot - 45.0F);
        if (state.shake > 0.0F) {
            pose.rotateDegrees(Axis.ZP, -Mth.sin(state.shake * 5.0F) * state.shake);
        }
        state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }
}
