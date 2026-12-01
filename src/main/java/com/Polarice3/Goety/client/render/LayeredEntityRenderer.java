package com.Polarice3.Goety.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;

public abstract class LayeredEntityRenderer<T extends Entity, S extends ProjectileRotationState, M extends EntityModel<? super S>>
        extends EntityRenderer<T, S> implements RenderLayerParent<S, M> {
    protected final M model;
    private final List<RenderLayer<S, M>> layers = new ArrayList<>();

    protected LayeredEntityRenderer(EntityRendererProvider.Context context, M model) {
        super(context);
        this.model = model;
    }

    protected final void addLayer(RenderLayer<S, M> layer) {
        this.layers.add(layer);
    }

    @Override
    public void extractRenderState(T entity, S state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.extractRotation(entity, partialTicks);
    }

    @Override
    public void submit(S state, PoseStack poses, SubmitNodeCollector queue, CameraRenderState camera) {
        for (RenderLayer<S, M> layer : this.layers) {
            layer.submit(poses, queue, state.lightCoords, state, state.yaw, state.pitch);
        }
        super.submit(state, poses, queue, camera);
    }

    @Override
    public M getModel() {
        return this.model;
    }
}
