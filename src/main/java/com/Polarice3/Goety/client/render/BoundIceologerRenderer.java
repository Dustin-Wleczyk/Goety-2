package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.IceologerModel;
import com.Polarice3.Goety.common.entities.ally.undead.bound.BoundIceologer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.Identifier;

public class BoundIceologerRenderer extends MobRenderer<BoundIceologer, IllagerCasterRenderState, IceologerModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/bound_illager/bound_iceologer.png");
    private static final Identifier ALTERNATE = Goety.location("textures/entity/servants/bound_illager/bound_iceologer_casting.png");
    private final ItemModelResolver itemResolver;

    public BoundIceologerRenderer(EntityRendererProvider.Context context) {
        super(context, new IceologerModel(context.bakeLayer(ModModelLayer.ICEOLOGER)), 0.5F);
        this.itemResolver = context.getItemModelResolver();
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
    }

    @Override
    public IllagerCasterRenderState createRenderState() {
        return new IllagerCasterRenderState();
    }

    @Override
    public void extractRenderState(BoundIceologer entity, IllagerCasterRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.captureArmor(entity, this.itemResolver);
        state.idle.copyFrom(entity.idleAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
        state.casting = entity.getCurrentAnimation() == entity.getAnimationState("attack");
    }

    @Override
    protected void scale(IllagerCasterRenderState state, PoseStack pose) {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public Identifier getTextureLocation(IllagerCasterRenderState state) {
        return state.casting ? ALTERNATE : TEXTURE;
    }
}
