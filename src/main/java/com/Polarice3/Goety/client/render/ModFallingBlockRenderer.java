package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.common.entities.util.ModFallingBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;

public class ModFallingBlockRenderer extends EntityRenderer<ModFallingBlock, ModFallingBlockRenderer.State> {
    public ModFallingBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ModFallingBlock entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        BlockPos pos = BlockPos.containing(entity.getX(), entity.getBoundingBox().maxY, entity.getZ());
        MovingBlockRenderState block = state.block;
        block.blockPos = pos;
        block.blockState = entity.getBlock() != null ? entity.getBlock() : Blocks.AIR.defaultBlockState();
        block.randomSeedPos = entity.blockPosition();
        if (entity.level() instanceof ClientLevel level) {
            block.biome = level.getBiome(pos);
            block.cardinalLighting = level.cardinalLighting();
            block.lightEngine = level.getLightEngine();
        }
        state.mobile = entity.getMode() == ModFallingBlock.FallingBlockMode.MOBILE;
        state.yaw = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
        state.pitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        state.verticalOffset = Mth.lerp(partialTick, entity.prevAnimY, entity.animY);
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.block.blockState.getRenderShape() != RenderShape.MODEL) {
            return;
        }
        poses.pushPose();
        poses.translate(0, 0.5F, 0);
        if (state.mobile) {
            poses.rotateDegrees(Axis.YP, state.yaw);
            poses.rotateDegrees(Axis.XP, state.pitch);
        } else {
            poses.translate(0, state.verticalOffset - 1.0F, 0);
        }
        poses.translate(-0.5F, -0.5F, -0.5F);
        collector.submitMovingBlock(poses, state.block, state.outlineColor);
        poses.popPose();
    }

    public static class State extends EntityRenderState {
        final MovingBlockRenderState block = new MovingBlockRenderState();
        boolean mobile;
        float yaw;
        float pitch;
        float verticalOffset;
    }
}
