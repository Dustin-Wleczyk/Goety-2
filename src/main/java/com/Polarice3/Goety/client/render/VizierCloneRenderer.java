package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.VizierCloneModel;
import com.Polarice3.Goety.client.render.model.VizierCloneModel.State;
import com.Polarice3.Goety.common.entities.hostile.servants.VizierClone;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class VizierCloneRenderer extends MobRenderer<VizierClone, State, VizierCloneModel> {
    protected static final Identifier TEXTURE = Goety.location("textures/entity/illagers/vizier_clone.png");

    public VizierCloneRenderer(EntityRendererProvider.Context context) {
        super(context, new VizierCloneModel(context.bakeLayer(ModModelLayer.VIZIER_CLONE)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(VizierClone entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.itemModelResolver, partialTick);
        state.armPose = entity.getArmPose();
        float speed = entity.getFallFlyingTicks() > 4 ? (float) entity.getDeltaMovement().lengthSqr() / 0.2F : 1.0F;
        state.speedFactor = Math.max(1.0F, speed * speed * speed);
    }

    @Override
    protected int getBlockLightLevel(VizierClone entity, BlockPos pos) {
        return 15;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }
}
