package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.PlushieModel;
import com.Polarice3.Goety.common.blocks.PlushieBlock;
import com.Polarice3.Goety.common.blocks.entities.PlushieBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class PlushieBlockEntityRenderer implements BlockEntityRenderer<PlushieBlockEntity, PlushieBlockEntityRenderer.State> {
    private final PlushieModel model;

    public PlushieBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new PlushieModel(context.bakeLayer(ModBlockLayer.PLUSHIE));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PlushieBlockEntity entity, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, camera, crumbling);
        BlockState block = entity.getBlockState();
        state.texture = getTexture(block);
        state.pose = new PlushieModel.Pose(entity.getAnimation(partialTick), 22.5F * block.getValue(PlushieBlock.ROTATION));
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        poses.pushPose();
        poses.translate(0.5D, 0.0D, 0.5D);
        poses.scale(-1.0F, -1.0F, 1.0F);
        collector.submitModel(this.model, state.pose, poses, state.texture, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poses.popPose();
    }

    public static Identifier getTexture(BlockState blockState) {
        int type = blockState.getBlock() instanceof PlushieBlock plushie ? plushie.getPlushieType() : 0;
        return Goety.location("textures/entity/plushie/" + type + ".png");
    }

    public static class State extends BlockEntityRenderState {
        Identifier texture;
        PlushieModel.Pose pose;
    }
}
