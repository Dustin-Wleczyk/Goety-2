package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.common.blocks.entities.VoidSpawnerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class VoidSpawnerRenderer implements BlockEntityRenderer<VoidSpawnerBlockEntity, VoidSpawnerRenderer.State> {
    private final EntityRenderDispatcher entityRenderer;

    public VoidSpawnerRenderer(BlockEntityRendererProvider.Context context) {
        this.entityRenderer = context.entityRenderer();
    }

    public static final class State extends BlockEntityRenderState {
        EntityRenderState entity;
        float spin;
        float scale;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(VoidSpawnerBlockEntity block, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(block, state, partialTick, camera, crumbling);
        state.entity = null;
        var level = block.getLevel();
        if (level == null) {
            return;
        }
        var spawner = block.getVoidSpawner();
        var data = spawner.getData();
        var entity = data.getOrCreateDisplayEntity(spawner, level, spawner.getState());
        if (entity != null) {
            state.entity = this.entityRenderer.extractEntity(entity, partialTick);
            state.entity.lightCoords = state.lightCoords;
            state.spin = (float) Mth.lerp(partialTick, data.getOSpin(), data.getSpin()) * 10.0F;
            state.scale = 0.53125F / Math.max(1.0F, Math.max(entity.getBbWidth(), entity.getBbHeight()));
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.entity == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0.4F, 0.5F);
        pose.rotateDegrees(Axis.YP, state.spin);
        pose.translate(0.0F, -0.2F, 0.0F);
        pose.rotateDegrees(Axis.XP, -30.0F);
        pose.scale(state.scale, state.scale, state.scale);
        this.entityRenderer.submit(state.entity, camera, 0.0, 0.0, 0.0, pose, collector);
        pose.popPose();
    }
}
