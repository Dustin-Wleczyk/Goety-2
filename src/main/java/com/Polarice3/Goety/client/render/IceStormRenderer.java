package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.projectiles.IceStorm;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;

public class IceStormRenderer extends EntityRenderer<IceStorm, IceStormRenderer.State> {
    private static final Identifier ICE_STORM_LOCATION = Goety.location("textures/entity/projectiles/ice_storm.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityTranslucentCull(ICE_STORM_LOCATION);
    private static final float SIN_45 = (float)Math.sin((Math.PI / 4D));
    private final ModelPart cube;
    private final ModelPart glass;

    public IceStormRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn);
        this.shadowRadius = 0.0F;
        ModelPart modelpart = renderManagerIn.bakeLayer(ModModelLayer.CRYSTAL_EFFECT);
        this.glass = modelpart.getChild("glass");
        this.cube = modelpart.getChild("cube");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("glass", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
        partdefinition.addOrReplaceChild("cube", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
        partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 16).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 4.0F, 12.0F), PartPose.ZERO);
        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    public static final class State extends EntityRenderState {
        float rotation;
        float stormScale;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(IceStorm storm, State state, float partialTick) {
        super.extractRenderState(storm, state, partialTick);
        state.rotation = (storm.tickCount + partialTick) * 3.0F;
        state.stormScale = 1.0F + storm.getSize() / 8.0F;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        float scale = 2.0F * state.stormScale;
        pose.scale(scale, scale, scale);
        pose.rotateDegrees(Axis.YP, state.rotation);
        pose.translate(0.0D, 0.25F, 0.0D);
        Quaternionf tilt = new Quaternionf().setAngleAxis((float) Math.PI / 3.0F, SIN_45, 0.0F, SIN_45);
        pose.rotate(tilt);
        collector.submitModelPart(this.glass, pose, RENDER_TYPE, state.lightCoords, OverlayTexture.NO_OVERLAY, null, 0x3FFFFFFF);

        pose.scale(0.875F, 0.875F, 0.875F);
        pose.rotate(tilt);
        pose.rotateDegrees(Axis.YP, state.rotation);
        collector.submitModelPart(this.glass, pose, RENDER_TYPE, state.lightCoords, OverlayTexture.NO_OVERLAY, null, 0x7FFFFFFF);

        pose.scale(0.875F, 0.875F, 0.875F);
        pose.rotate(tilt);
        pose.rotateDegrees(Axis.YP, state.rotation);
        collector.submitModelPart(this.cube, pose, RENDER_TYPE, state.lightCoords, OverlayTexture.NO_OVERLAY, null, 0xBFFFFFFF);
        pose.popPose();
        super.submit(state, pose, collector, camera);
    }
}
