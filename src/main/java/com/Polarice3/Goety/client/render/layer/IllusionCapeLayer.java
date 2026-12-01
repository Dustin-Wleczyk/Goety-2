package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.client.render.DoppelgangerRenderer.State;
import com.Polarice3.Goety.common.entities.ally.Doppelganger;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerCapeModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.Items;

public class IllusionCapeLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private final PlayerCapeModel model;

    public IllusionCapeLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityModelSet models) {
        super(parent);
        this.model = new PlayerCapeModel(models.bakeLayer(ModelLayers.PLAYER_CAPE));
    }

    public static void extract(Doppelganger entity, State state, float partialTick) {
        state.capeTexture = entity.isCapeLoaded() && entity.isModelPartShown(PlayerModelPart.CAPE)
                && !state.chestEquipment.is(Items.ELYTRA) ? entity.getCloakTextureLocation() : null;
        if (state.capeTexture == null) {
            return;
        }
        double x = Mth.lerp(partialTick, entity.xCloakO, entity.xCloak) - state.x;
        double y = Mth.lerp(partialTick, entity.yCloakO, entity.yCloak) - state.y;
        double z = Mth.lerp(partialTick, entity.zCloakO, entity.zCloak) - state.z;
        float yaw = entity.yBodyRot * Mth.DEG_TO_RAD;
        double sin = Mth.sin(yaw);
        double minusCos = -Mth.cos(yaw);
        float bob = Mth.lerp(partialTick, entity.oBob, entity.bob);
        state.capeFlap = Mth.clamp((float) y * 10.0F, -6.0F, 32.0F) + Mth.sin(state.walkAnimationPos * 6.0F) * 32.0F * bob;
        if (state.isCrouching) {
            state.capeFlap += 25.0F;
        }
        state.capeLean = Mth.clamp((float) (x * sin + z * minusCos) * 100.0F, 0.0F, 150.0F);
        state.capeLean2 = Mth.clamp((float) (x * minusCos - z * sin) * 100.0F, -20.0F, 20.0F);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, AvatarRenderState avatar, float yRot, float xRot) {
        State state = (State) avatar;
        if (!state.isInvisible && state.capeTexture != null) {
            nodes.order(1).submitModel(this.model, state, pose, RenderTypes.entitySolid(state.capeTexture),
                    light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }
}
