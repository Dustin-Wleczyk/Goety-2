package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.BearServantModel;
import com.Polarice3.Goety.client.render.model.BearServantModel.State;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.BearServant;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class BearServantRenderer extends AgeableMobRenderer<BearServant, State, BearServantModel> {
    private static final Identifier BEAR = Goety.location("textures/entity/servants/bear_servant/bear_servant.png");
    private static final Identifier CAVE_BEAR = Goety.location("textures/entity/servants/bear_servant/cave_bear_servant.png");
    private static final Identifier POLAR_BEAR = Goety.location("textures/entity/servants/bear_servant/polar_bear_servant.png");
    private static final Identifier RUNES = Goety.location("textures/entity/servants/bear_servant/bear_servant_runes.png");

    public BearServantRenderer(EntityRendererProvider.Context context) {
        super(context, new BearServantModel(context.bakeLayer(ModModelLayer.BEAR)),
                new BearServantModel(context.bakeLayer(ModModelLayer.BEAR_BABY)), 0.9F);
        this.addLayer(new RenderLayer<State, BearServantModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (state.upgraded) {
                    coloredCutoutModelCopyLayerRender(getParentModel(), RUNES, pose, nodes, light, state, -1, 1);
                }
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        pose.scale(1.2F, 1.2F, 1.2F);
    }

    @Override
    public void extractRenderState(BearServant bear, State state, float partialTick) {
        super.extractRenderState(bear, state, partialTick);
        state.standScale = bear.getStandingAnimationScale(partialTick);
        state.upgraded = bear.isUpgraded();
        state.texture = bear.getType() == ModEntityType.POLAR_BEAR_SERVANT.get() ? POLAR_BEAR
                : bear.isCave() ? CAVE_BEAR : BEAR;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }
}
