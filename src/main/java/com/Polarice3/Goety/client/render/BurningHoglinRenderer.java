package com.Polarice3.Goety.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.neutral.BurningHoglin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.hoglin.HoglinModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HoglinRenderState;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;

public class BurningHoglinRenderer extends MobRenderer<BurningHoglin, HoglinRenderState, HoglinModel> {
    private static final Identifier HOGLIN_LOCATION = Goety.location("textures/entity/servants/burning_hoglin.png");

    public BurningHoglinRenderer(EntityRendererProvider.Context p_174165_) {
        super(p_174165_, new HoglinModel(p_174165_.bakeLayer(ModelLayers.HOGLIN)), 0.7F);
    }

    @Override
    public HoglinRenderState createRenderState() {
        return new HoglinRenderState();
    }

    @Override
    public void extractRenderState(BurningHoglin entity, HoglinRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.attackAnimationRemainingTicks = entity.getAttackAnimationRemainingTicks();
    }

    @Override
    protected @Nullable RenderType getRenderType(HoglinRenderState p_115322_, boolean p_115323_, boolean p_115324_, boolean p_115325_) {
        Identifier resourcelocation = this.getTextureLocation(p_115322_);
        if (p_115324_) {
            return RenderTypes.entityTranslucentCull(resourcelocation);
        } else if (p_115323_) {
            return RenderTypes.entityTranslucent(resourcelocation);
        } else {
            return p_115325_ ? RenderTypes.outline(resourcelocation) : null;
        }
    }

    @Override
    protected void scale(HoglinRenderState p_115314_, PoseStack p_115315_) {
        p_115315_.scale(0.75F, 0.75F, 0.75F);
    }

    @Override
    public Identifier getTextureLocation(HoglinRenderState p_114862_) {
        return HOGLIN_LOCATION;
    }
}
