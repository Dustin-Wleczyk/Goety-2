package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ReprobateCarryModel;
import com.Polarice3.Goety.common.entities.projectiles.ReprobateCarry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.projectile.Projectile;

public class ReprobateCarryRenderer<T extends Projectile> extends EntityRenderer<T, ReprobateCarryRenderer.State> {
    private static final RenderType TEXTURE = RenderTypes.entityCutout(Goety.location("textures/entity/cultist/reprobate.png"));
    private final ReprobateCarryModel potionCase;
    private final ReprobateCarryModel barrel;

    public ReprobateCarryRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.potionCase = new ReprobateCarryModel(context.bakeLayer(ModModelLayer.POTION_CASE));
        this.barrel = new ReprobateCarryModel(context.bakeLayer(ModModelLayer.POTION_BARREL));
        this.shadowRadius = 0.5F;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.extractRotation(entity, partialTicks);
        state.barrel = entity instanceof ReprobateCarry carry && carry.isBarrel();
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector queue, CameraRenderState camera) {
        poses.pushPose();
        poses.scale(-1.0F, -1.0F, 1.0F);
        poses.translate(0.0F, -0.35F, 0.0F);
        ReprobateCarryModel model = state.barrel ? this.barrel : this.potionCase;
        queue.submitModel(model, state, poses, TEXTURE, state.lightCoords, OverlayTexture.NO_OVERLAY, 0x80FFFFFF, null, state.outlineColor);
        poses.popPose();
        super.submit(state, poses, queue, camera);
    }

    public static final class State extends ProjectileRotationState {
        public boolean barrel;
    }
}
