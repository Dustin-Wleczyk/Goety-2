package com.Polarice3.Goety.client.render.block;

import com.Polarice3.Goety.common.blocks.entities.VoidVaultBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.void_vault.VoidVaultClientData;
import com.Polarice3.Goety.utils.MathHelper;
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
import net.minecraft.world.phys.Vec3;

public class VoidVaultRenderer implements BlockEntityRenderer<VoidVaultBlockEntity, VoidVaultRenderer.State> {
    private final ItemModelResolver itemModels;

    public VoidVaultRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModels = context.itemModelResolver();
    }

    public static final class State extends BlockEntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        float rotation;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(VoidVaultBlockEntity vault, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(vault, state, partialTick, camera, crumbling);
        state.item.clear();
        var level = vault.getLevel();
        if (level == null || !VoidVaultBlockEntity.Client.hasDisplayItem(vault.getSharedData())) {
            return;
        }
        ItemStack stack = vault.getSharedData().getDisplayItem();
        if (!stack.isEmpty()) {
            VoidVaultClientData rotation = vault.getClientData();
            state.rotation = MathHelper.lerpAngleDegrees(partialTick, rotation.getPreviousDisplayRotation(),
                    rotation.getDisplayRotation());
            this.itemModels.updateForTopItem(state.item, stack.copyWithCount(1), ItemDisplayContext.GROUND, level, null, 0);
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.item.isEmpty()) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0.4F, 0.5F);
        pose.rotateDegrees(Axis.YP, state.rotation);
        state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
