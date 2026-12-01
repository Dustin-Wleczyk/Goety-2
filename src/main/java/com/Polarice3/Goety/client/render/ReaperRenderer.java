package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ReaperModel;
import com.Polarice3.Goety.client.render.model.ReaperModel.State;
import com.Polarice3.Goety.common.entities.neutral.AbstractReaper;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;

public class ReaperRenderer<T extends AbstractReaper> extends MobRenderer<T, State, ReaperModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/specter/reaper.png");
    private static final Identifier BANDS = Goety.location("textures/entity/specter/reaper_servant_bands.png");
    private static final RenderType GLOW = ModRenderType.wraith(Goety.location("textures/entity/specter/reaper_glow.png"));
    public ReaperRenderer(EntityRendererProvider.Context context) {
        super(context, new ReaperModel(context.bakeLayer(ModModelLayer.REAPER)), 0.0F);
        this.addLayer(new RenderLayer<State, ReaperModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (state.deathTicks < 12) {
                    nodes.order(1).submitModel(getParentModel(), state, pose, GLOW, LightCoordsUtil.FULL_SKY,
                            OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
                if (state.bands && !state.isInvisible) {
                    renderColoredCutoutModel(getParentModel(), BANDS, pose, nodes, light, state, -1, 2);
                }
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.bands = MobsConfig.ReaperServantTexture.get() && !entity.isHostile();
        state.deathTicks = entity.deathTime;
        state.idle.copyFrom(entity.idleAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
        state.death.copyFrom(entity.deathAnimationState);
    }
}
