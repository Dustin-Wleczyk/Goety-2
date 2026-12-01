package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.LichCuriosLayer;
import com.Polarice3.Goety.client.render.model.LichModeModel;
import com.Polarice3.Goety.utils.LichdomHelper;
import com.Polarice3.Goety.init.ClientInitEvents;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

import java.util.List;

/**
 * Based and modified from @TeamLapen's Werewolf Rendering codes: <a href="https://github.com/TeamLapen/werewolves/blob/1.20/src/main/java/de/teamlapen/werewolves/client/render/player/WerewolfPlayerBeastRenderer.java">...</a>
 */
public class LichModeRenderer extends AvatarRenderer<AbstractClientPlayer> {
    public static final Identifier TEXTURE = Goety.location("textures/entity/lich.png");
    private static final Identifier EYES = Goety.location("textures/entity/lich_eyes.png");
    private static final Identifier CUSTOM_EYES = Goety.location("textures/entity/lich_eyes_custom.png");

    public LichModeRenderer(EntityRendererProvider.Context context) {
        super(context, false);
        this.model = new LichModeModel(context.bakeLayer(ModModelLayer.LICH));
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack poses, SubmitNodeCollector collector, int light, AvatarRenderState state, float yaw, float pitch) {
                if (state instanceof State lich) {
                    boolean dyed = lich.eyeColor >= 0;
                    collector.submitModel(this.getParentModel(), state, poses, RenderTypes.eyes(dyed ? CUSTOM_EYES : EYES),
                            LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                            dyed ? 0xFF000000 | lich.eyeColor : -1, null, state.outlineColor);
                }
            }
        });
        this.addLayer(new LichCuriosLayer(this, context));
        ClientInitEvents.addPlayerLayers(this, context.getModelSet());
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AbstractClientPlayer player, AvatarRenderState state, float partialTick) {
        super.extractRenderState(player, state, partialTick);
        if (state instanceof State lich) {
            lich.hasLegs = LichdomHelper.hasLegs(player);
            lich.eyeColor = LichdomHelper.lichModeColor(player);
            lich.curios = LichCuriosLayer.extractCurios(player);
        }
    }

    @Override
    public Identifier getTextureLocation(AvatarRenderState state) {
        return TEXTURE;
    }

    public static class State extends AvatarRenderState {
        public boolean hasLegs;
        public List<LichCuriosLayer.WornCurio> curios = List.of();
        int eyeColor = -1;
    }
}
