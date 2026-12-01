package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.BioMineModel;
import com.Polarice3.Goety.common.entities.projectiles.BioMine;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.stream.IntStream;

public class BioMineRenderer<T extends BioMine> extends LayeredEntityRenderer<T, ProjectileRotationState, BioMineModel> {
    private static final List<Identifier> FRAMES = IntStream.range(0, 19)
            .mapToObj(frame -> Goety.location("textures/entity/projectiles/biomine/" + frame + ".png"))
            .toList();
    private static final RenderType GLOW = RenderTypes.eyes(Goety.location("textures/entity/projectiles/biomine/glow.png"));

    public BioMineRenderer(EntityRendererProvider.Context context) {
        super(context, new BioMineModel(context.bakeLayer(ModModelLayer.BIOMINE)));
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poses, SubmitNodeCollector queue, int light, ProjectileRotationState state, float yaw, float pitch) {
                poses.pushPose();
                placeMine(poses);
                queue.order(1).submitModel(this.getParentModel(), state, poses, GLOW, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                poses.popPose();
            }
        });
    }

    @Override
    public ProjectileRotationState createRenderState() {
        return new ProjectileRotationState();
    }

    @Override
    public void extractRenderState(T entity, ProjectileRotationState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.texture = FRAMES.get(Math.floorMod(entity.level().getGameTime(), FRAMES.size()));
    }

    @Override
    public void submit(ProjectileRotationState state, PoseStack poses, SubmitNodeCollector queue, CameraRenderState camera) {
        poses.pushPose();
        placeMine(poses);
        queue.submitModel(this.model, state, poses, this.model.renderType(state.texture), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poses.popPose();
        super.submit(state, poses, queue, camera);
    }

    private static void placeMine(PoseStack poses) {
        poses.scale(-1.0F, -1.0F, 1.0F);
        poses.translate(0.0, -1.5, 0.0);
    }
}
