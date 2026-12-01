package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.client.render.ModRenderType;
import com.Polarice3.Goety.common.blocks.entities.HoleBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;

public class HoleBlockEntityRenderer<T extends HoleBlockEntity> implements BlockEntityRenderer<T, HoleBlockEntityRenderer.State> {

    public HoleBlockEntityRenderer(BlockEntityRendererProvider.Context p_173529_) {
    }

    public static final class State extends BlockEntityRenderState {
        int visibleFaces;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, camera, crumbling);
        state.visibleFaces = 0;
        for (Direction face : Direction.values()) {
            if (entity.shouldRenderFace(face)) {
                state.visibleFaces |= 1 << face.ordinal();
            }
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        int faces = state.visibleFaces;
        if (faces != 0) {
            collector.submitCustomGeometry(pose, this.renderType(),
                    (transform, consumer) -> this.renderCube(faces, transform.pose(), consumer));
        }
    }

    private void renderCube(int visibleFaces, Matrix4f matrix4f, VertexConsumer consumer) {
        this.renderFace(visibleFaces, matrix4f, consumer, 0.0F, 1.0F, 0.0F, 1.0F, 0.9995F, 0.9995F, 0.9995F, 0.9995F, Direction.SOUTH);
        this.renderFace(visibleFaces, matrix4f, consumer, 0.0F, 1.0F, 1.0F, 0.0F, 0.0005F, 0.0005F, 0.0005F, 0.0005F, Direction.NORTH);
        this.renderFace(visibleFaces, matrix4f, consumer, 0.9995F, 0.9995F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, Direction.EAST);
        this.renderFace(visibleFaces, matrix4f, consumer, 0.0005F, 0.0005F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F, Direction.WEST);
        this.renderFace(visibleFaces, matrix4f, consumer, 0.0F, 1.0F, 0.0005F, 0.0005F, 0.0F, 0.0F, 1.0F, 1.0F, Direction.DOWN);
        this.renderFace(visibleFaces, matrix4f, consumer, 0.0F, 1.0F, 0.9995F, 0.9995F, 1.0F, 1.0F, 0.0F, 0.0F, Direction.UP);
    }

    private void renderFace(int visibleFaces, Matrix4f matrix4f, VertexConsumer consumer, float x1, float x2, float y1, float y2, float z1, float z2, float z3, float z4, Direction direction) {
        if ((visibleFaces & (1 << direction.ordinal())) != 0) {
            consumer.addVertex(matrix4f, x1, y1, z1);
            consumer.addVertex(matrix4f, x2, y1, z2);
            consumer.addVertex(matrix4f, x2, y2, z3);
            consumer.addVertex(matrix4f, x1, y2, z4);
        }
    }

    protected RenderType renderType() {
        return ModRenderType.hole();
    }

    public int getViewDistance() {
        return 256;
    }
}
