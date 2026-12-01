package com.Polarice3.Goety.client.render.block;

import net.minecraft.world.phys.AABB;
import com.Polarice3.Goety.common.blocks.entities.AnimatorBlockEntity;
import com.Polarice3.Goety.common.items.WaystoneItem;
import com.Polarice3.Goety.utils.ColorUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class AnimatorRenderer implements BlockEntityRenderer<AnimatorBlockEntity, AnimatorRenderer.State> {
    private static final ColorUtil COLOR = new ColorUtil(ChatFormatting.LIGHT_PURPLE);
    private final ItemModelResolver itemModels;

    public AnimatorRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModels = context.itemModelResolver();
    }

    public static final class State extends BlockEntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        BlockPos origin;
        float spin;
        List<BlockPos> previews = List.of();
        List<BlockPos> beams = List.of();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AnimatorBlockEntity animator, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(animator, state, partialTick, camera, crumbling);
        var level = animator.getLevel();
        var item = animator.getItem();
        state.origin = animator.getBlockPos().immutable();
        state.previews = List.of();
        state.beams = List.of();
        this.itemModels.updateForTopItem(state.item, item, ItemDisplayContext.GROUND, level, null, 0);
        if (level == null || item.isEmpty()) {
            return;
        }
        state.spin = (animator.getSpinning() > 0 ? 12.0F : 3.0F) * (level.getGameTime() % 360 + partialTick);
        if (animator.isShowBlock()) {
            GlobalPos preview = WaystoneItem.getPosition(item);
            GlobalPos target = animator.getPosition();
            if (preview != null && preview.dimension().equals(level.dimension())) {
                state.previews = List.of(preview.pos().immutable());
            }
            if (target != null && target.dimension().equals(level.dimension())) {
                state.beams = List.of(target.pos().immutable());
            }
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.item.isEmpty()) {
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.rotateDegrees(Axis.YP, state.spin);
            state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
        BlockTargetOverlay.submit(collector, pose, state.origin, state.previews, state.beams, camera.pos, COLOR);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
    @Override
    public AABB getRenderBoundingBox(AnimatorBlockEntity entity) {
        return AABB.INFINITE;
    }
}
