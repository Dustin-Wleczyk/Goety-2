package com.Polarice3.Goety.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

abstract class SpinningBlockItemsRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, SpinningBlockItemsRenderer.State> {
    private final ItemModelResolver itemModels;

    protected SpinningBlockItemsRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModels = context.itemModelResolver();
    }

    protected abstract List<ItemStack> items(T blockEntity);

    protected float itemHeight() {
        return 0.5F;
    }

    protected float rotationSpeed(T blockEntity) {
        return 3.0F;
    }

    public static final class State extends BlockEntityRenderState {
        final List<ItemStackRenderState> items = new ArrayList<>();
        float spin;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T blockEntity, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, camera, crumbling);
        var level = blockEntity.getLevel();
        state.spin = level == null ? 0.0F : this.rotationSpeed(blockEntity) * (level.getGameTime() % 360 + partialTick);
        state.items.clear();
        for (ItemStack stack : this.items(blockEntity)) {
            if (!stack.isEmpty()) {
                ItemStackRenderState item = new ItemStackRenderState();
                this.itemModels.updateForTopItem(item, stack, ItemDisplayContext.GROUND, level, null, 0);
                state.items.add(item);
            }
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.items.isEmpty()) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, this.itemHeight(), 0.5F);
        pose.rotateDegrees(Axis.YP, state.spin);
        for (ItemStackRenderState item : state.items) {
            item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        }
        pose.popPose();
    }
}
