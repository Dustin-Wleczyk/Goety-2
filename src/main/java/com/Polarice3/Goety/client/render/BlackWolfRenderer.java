package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.BlackWolfModel;
import com.Polarice3.Goety.common.entities.ally.BlackWolf;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class BlackWolfRenderer extends MobRenderer<BlackWolf, BlackWolfRenderer.State, BlackWolfModel> {
    private final Identifier texture;
    private final Identifier fur;
    private final Identifier hostileTexture;
    private final Identifier hostileFur;

    public BlackWolfRenderer(EntityRendererProvider.Context context) {
        this(context, "black_wolf", "black_wolf", true);
    }

    protected BlackWolfRenderer(EntityRendererProvider.Context context, String variant, String chainVariant, boolean hasHostileSkin) {
        super(context, new BlackWolfModel(context.bakeLayer(ModModelLayer.BLACK_WOLF)), 0.5F);
        this.texture = texture(variant);
        this.fur = texture(variant + "_fur");
        this.hostileTexture = hasHostileSkin ? texture(variant + "_hostile") : this.texture;
        this.hostileFur = hasHostileSkin ? texture(variant + "_fur_hostile") : this.fur;
        RenderType eyes = RenderTypes.eyes(texture(variant + "_eyes"));
        Identifier chains = texture(chainVariant + "_chains");
        BlackWolfModel overlay = new BlackWolfModel(context.bakeLayer(ModModelLayer.BLACK_WOLF));
        this.addLayer(new RenderLayer<State, BlackWolfModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                nodes.order(1).submitModel(getParentModel(), state, pose, eyes, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                if (!state.natural) {
                    coloredCutoutModelCopyLayerRender(overlay, chains, pose, nodes, light, state, -1, 2);
                }
                if (state.upgraded) {
                    coloredCutoutModelCopyLayerRender(overlay, state.fur, pose, nodes, light, state, -1, 3);
                }
            }
        });
    }

    private static Identifier texture(String name) {
        return Goety.location("textures/entity/servants/black_wolf/" + name + ".png");
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BlackWolf wolf, State state, float partialTick) {
        super.extractRenderState(wolf, state, partialTick);
        state.isSitting = wolf.isSitting();
        state.headRollAngle = wolf.getHeadRollAngle(partialTick);
        state.shakeAnim = wolf.getShakeAnim(partialTick);
        state.wetShade = wolf.isWet() ? wolf.getWetShade(partialTick) : 1.0F;
        state.upgraded = wolf.isUpgraded();
        state.natural = wolf.isNatural();
        state.texture = wolf.isHostile() ? this.hostileTexture : this.texture;
        state.fur = wolf.isHostile() ? this.hostileFur : this.fur;
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        if (state.upgraded) {
            pose.scale(1.15F, 1.15F, 1.15F);
        }
    }

    @Override
    protected int getModelTint(State state) {
        return ARGB.colorFromFloat(1.0F, state.wetShade, state.wetShade, state.wetShade);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }

    public static final class State extends WolfRenderState {
        private boolean upgraded;
        private boolean natural;
        private Identifier fur;
    }
}
