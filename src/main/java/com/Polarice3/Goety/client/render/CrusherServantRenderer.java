package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.CrusherModel;
import com.Polarice3.Goety.common.entities.ally.illager.CrusherServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.Identifier;

public class CrusherServantRenderer extends MobRenderer<CrusherServant, CrusherRenderer.State, CrusherModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/illager/crusher.png");
    private static final Identifier STORM = Goety.location("textures/entity/servants/illager/crusher_storm.png");
    private final ItemModelResolver itemResolver;

    public CrusherServantRenderer(EntityRendererProvider.Context context) {
        super(context, new CrusherModel(context.bakeLayer(ModModelLayer.CRUSHER)), 0.5F);
        this.itemResolver = context.getItemModelResolver();
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
    }

    @Override
    public CrusherRenderer.State createRenderState() {
        return new CrusherRenderer.State();
    }

    @Override
    public void extractRenderState(CrusherServant entity, CrusherRenderer.State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.capture(entity, this.itemResolver, entity.isRunning, entity.isStorm());
        state.idle.copyFrom(entity.idleAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
        state.smith.copyFrom(entity.smithAnimationState);
        state.hostile = entity.isHostile();
    }

    @Override
    protected void scale(CrusherRenderer.State state, PoseStack pose) {
        CrusherRenderer.scaleCrusher(state, pose);
    }

    @Override
    public Identifier getTextureLocation(CrusherRenderer.State state) {
        if (state.hostile || !MobsConfig.CrusherServantTexture.get()) {
            return state.storm ? CrusherRenderer.STORM : CrusherRenderer.TEXTURE;
        }
        return state.storm ? STORM : TEXTURE;
    }
}
