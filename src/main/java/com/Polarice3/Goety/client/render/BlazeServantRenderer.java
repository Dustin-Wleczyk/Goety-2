package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.neutral.BlazeServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.blaze.BlazeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class BlazeServantRenderer extends MobRenderer<BlazeServant, BlazeServantRenderer.State, BlazeModel> {
    private static final Identifier ORIGINAL = Identifier.withDefaultNamespace("textures/entity/blaze/blaze.png");
    private static final Identifier BANDS = Goety.location("textures/entity/servants/blaze/blaze_servant_bands.png");

    public BlazeServantRenderer(EntityRendererProvider.Context context) {
        super(context, new BlazeModel(context.bakeLayer(ModelLayers.BLAZE)), 0.5F);
        this.addLayer(new RenderLayer<State, BlazeModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (state.showBands) {
                    coloredCutoutModelCopyLayerRender(getParentModel(), BANDS, pose, nodes, light, state, -1, 1);
                }
            }
        });
    }

    @Override
    protected int getBlockLightLevel(BlazeServant entity, BlockPos pos) {
        return 15;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return ORIGINAL;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BlazeServant entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.showBands = MobsConfig.BlazeServantTexture.get() && !entity.isHostile();
    }

    public static final class State extends LivingEntityRenderState {
        private boolean showBands;
    }
}
