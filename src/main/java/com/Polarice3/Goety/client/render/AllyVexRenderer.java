package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.MinionModel;
import com.Polarice3.Goety.client.render.model.MinionModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.raider.AllyVex;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class AllyVexRenderer extends MobRenderer<AllyVex, State, MinionModel> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/illager/vex.png");
    private static final Identifier CHARGING = Identifier.withDefaultNamespace("textures/entity/illager/vex_charging.png");
    private static final Identifier BANDS = Goety.location("textures/entity/servants/ally_vex_bands.png");

    public AllyVexRenderer(EntityRendererProvider.Context context) {
        super(context, new MinionModel(context.bakeLayer(ModModelLayer.MINION)), 0.3F);
        this.addLayer(new ItemInHandLayer<>(this));
        this.addLayer(new RenderLayer<State, MinionModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (state.showBands) {
                    coloredCutoutModelCopyLayerRender(getParentModel(), BANDS, pose, nodes, light, state, -1, 1);
                }
            }
        });
    }

    @Override
    protected int getBlockLightLevel(AllyVex entity, BlockPos pos) {
        return 15;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.isCharging ? CHARGING : TEXTURE;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AllyVex entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.itemModelResolver, partialTick);
        state.isCharging = entity.isCharging();
        state.showBands = MobsConfig.VexTexture.get() && !entity.isHostile();
    }
}
