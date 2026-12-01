package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.HauntedSkullModel;
import com.Polarice3.Goety.common.entities.projectiles.HauntedSkullProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class HauntedSkullProjectileRenderer extends EntityRenderer<HauntedSkullProjectile, HauntedSkullProjectileRenderer.State> {
    private static final Identifier CHARGE = Goety.location("textures/entity/servants/haunted_skull/attack/skull_charge.png");
    private final HauntedSkullModel skull;
    private final HauntedSkullModel charge;

    public HauntedSkullProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.skull = new HauntedSkullModel(context.bakeLayer(ModModelLayer.HAUNTED_SKULL));
        this.charge = new HauntedSkullModel(context.bakeLayer(ModModelLayer.HAUNTED_SKULL_FIRELESS));
    }

    @Override
    protected int getBlockLightLevel(HauntedSkullProjectile entity, BlockPos pos) {
        return 15;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(HauntedSkullProjectile entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.extractRotation(entity, partialTick);
        state.texture = entity.getResourceLocation();
        state.powered = entity.isPowered();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.5F, 0.0F);
        nodes.submitModel(this.skull, state, pose, state.texture, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        if (state.powered) {
            float u = Mth.cos(state.ageInTicks * 0.02F) * 3.0F % 1.0F;
            float v = state.ageInTicks * 0.01F % 1.0F;
            nodes.order(1).submitModel(this.charge, state, pose, RenderTypes.energySwirl(CHARGE, u, v),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, 0xFF808080, null, state.outlineColor);
        }
        pose.popPose();
        super.submit(state, pose, nodes, camera);
    }

    public static final class State extends ProjectileRotationState {
        private boolean powered;
    }
}
