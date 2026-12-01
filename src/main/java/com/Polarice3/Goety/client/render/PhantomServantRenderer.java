package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.PhantomServantModel;
import com.Polarice3.Goety.client.render.model.PhantomServantModel.State;
import com.Polarice3.Goety.common.entities.ally.undead.PhantomServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class PhantomServantRenderer extends MobRenderer<PhantomServant, State, PhantomServantModel> {
    private static final Identifier SERVANT = Goety.location("textures/entity/servants/phantom_servant.png");
    private static final Identifier ORIGINAL = Identifier.withDefaultNamespace("textures/entity/phantom/phantom.png");
    private static final RenderType EYES = RenderTypes.eyes(Identifier.withDefaultNamespace("textures/entity/phantom/phantom_eyes.png"));

    public PhantomServantRenderer(EntityRendererProvider.Context context) {
        super(context, new PhantomServantModel(context.bakeLayer(ModelLayers.PHANTOM)), 0.75F);
        this.addLayer(new EyesLayer<>(this) {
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
    public void extractRenderState(PhantomServant entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.flapTime = entity.getUniqueFlapTickOffset() + state.ageInTicks;
        state.size = entity.getPhantomSize();
        state.originalTexture = entity.isHostile() || !MobsConfig.PhantomServantTexture.get();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.originalTexture ? ORIGINAL : SERVANT;
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        float size = 1.0F + 0.15F * state.size;
        pose.scale(size, size, size);
        pose.translate(0.0F, 1.3125F, 0.1875F);
    }

    @Override
    protected void setupRotations(State state, PoseStack pose, float yaw, float scale) {
        super.setupRotations(state, pose, yaw, scale);
        pose.rotateDegrees(Axis.XP, state.xRot);
    }
}
