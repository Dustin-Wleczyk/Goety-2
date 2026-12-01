package com.Polarice3.Goety.client.render.layer;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.EntityEffectsRenderState;
import com.Polarice3.Goety.client.render.ModModelLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class PlayerProtectionLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier SOUL_ARMOR = Goety.location("textures/entity/soul_armor.png");
    private static final Identifier SOUL_SHIELD = Identifier.withDefaultNamespace("textures/entity/wither/wither_armor.png");
    private static final Identifier SPELL_SHIELD = Goety.location("textures/entity/grand_robe_armor.png");
    private final PlayerModel armor;
    private final PlayerModel shield;

    public PlayerProtectionLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityModelSet models) {
        super(parent);
        this.armor = new PlayerModel(models.bakeLayer(ModModelLayer.SOUL_ARMOR), false);
        this.shield = new PlayerModel(models.bakeLayer(ModModelLayer.SOUL_SHIELD), false);
    }

    @Override
    public void submit(PoseStack poses, SubmitNodeCollector collector, int light, AvatarRenderState state, float yaw, float pitch) {
        EntityEffectsRenderState effects = state.getRenderData(EntityEffectsRenderState.KEY);
        if (effects == null) {
            return;
        }
        if (effects.soulArmor()) {
            submitSwirl(this.armor, SOUL_ARMOR, poses, collector, light, state);
        }
        if (effects.soulShield() || effects.spellShield()) {
            submitSwirl(this.shield, effects.soulShield() ? SOUL_SHIELD : SPELL_SHIELD, poses, collector, light, state);
        }
    }

    private static void submitSwirl(PlayerModel model, Identifier texture, PoseStack poses, SubmitNodeCollector collector,
                                    int light, AvatarRenderState state) {
        float offset = state.ageInTicks * 0.01F;
        collector.submitModel(model, state, poses, RenderTypes.energySwirl(texture, offset, offset),
                light, OverlayTexture.NO_OVERLAY, 0xFF7F7F7F, null, state.outlineColor);
    }
}
