package com.Polarice3.Goety.client.render.block;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.entities.HookBellBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class HookBellRenderer implements BlockEntityRenderer<HookBellBlockEntity, HookBellRenderer.State> {
    public static Identifier TEXTURE = Goety.location("textures/entity/hook_bell/bell_body.png");
    private final Model<State> bell;

    public HookBellRenderer(BlockEntityRendererProvider.Context p_173554_) {
        ModelPart modelpart = p_173554_.bakeLayer(ModelLayers.BELL);
        ModelPart body = modelpart.getChild("bell_body");
        this.bell = new Model<>(body, RenderTypes::entitySolid) {
            @Override
            public void setupAnim(State state) {
                body.xRot = state.xRotation;
                body.zRot = state.zRotation;
            }
        };
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition partdefinition1 = partdefinition.addOrReplaceChild("bell_body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 7.0F, 6.0F), PartPose.offset(8.0F, 12.0F, 8.0F));
        partdefinition1.addOrReplaceChild("bell_base", CubeListBuilder.create().texOffs(0, 13).addBox(4.0F, 4.0F, 4.0F, 8.0F, 2.0F, 8.0F), PartPose.offset(-8.0F, -12.0F, -8.0F));
        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    public static final class State extends BlockEntityRenderState {
        float xRotation;
        float zRotation;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(HookBellBlockEntity block, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(block, state, partialTick, camera, crumbling);
        state.xRotation = 0.0F;
        state.zRotation = 0.0F;
        if (block.shaking) {
            float tick = block.ticks + partialTick;
            float swing = Mth.sin(tick / Mth.PI) / (4.0F + tick / 3.0F);
            Direction direction = block.clickDirection;
            if (direction != null) {
                state.xRotation = direction.getStepZ() * swing;
                state.zRotation = -direction.getStepX() * swing;
            }
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        collector.submitModel(this.bell, state, pose, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
    }
}
