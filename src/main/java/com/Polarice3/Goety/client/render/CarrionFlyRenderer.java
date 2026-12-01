package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.CarrionFlyModel;
import com.Polarice3.Goety.client.render.model.CarrionFlyModel.State;
import com.Polarice3.Goety.common.entities.neutral.CarrionFly;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class CarrionFlyRenderer extends MobRenderer<CarrionFly, State, CarrionFlyModel> {
    private static final Identifier TEXTURES = Goety.location("textures/entity/wight/carrion_fly.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location("textures/entity/wight/carrion_fly_eyes.png"));

    public CarrionFlyRenderer(EntityRendererProvider.Context context) {
        super(context, new CarrionFlyModel(context.bakeLayer(ModModelLayer.FLY)), 0.3F);
        this.addLayer(new EyesLayer<State, CarrionFlyModel>(this) {
            @Override
            public RenderType renderType() {
                return EYES;
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CarrionFly entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.resting = entity.onGround() && entity.getDeltaMovement().lengthSqr() < 1.0E-7D;
    }

    @Override
    protected float getFlipDegrees() {
        return 180.0F;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURES;
    }
}
