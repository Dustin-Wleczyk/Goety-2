package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.GeomancerModel;
import com.Polarice3.Goety.common.entities.ally.illager.GeomancerServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.Identifier;

public class GeomancerServantRenderer extends MobRenderer<GeomancerServant, IllagerCasterRenderState, GeomancerModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/illager/geomancer.png");
    private static final Identifier ALTERNATE = Goety.location("textures/entity/servants/illager/geomancer_original.png");
    private static final RenderType NECKLACE = RenderTypes.eyes(Goety.location("textures/entity/servants/illager/geomancer_glow.png"));
    private final ItemModelResolver itemResolver;

    public GeomancerServantRenderer(EntityRendererProvider.Context context) {
        super(context, new GeomancerModel(context.bakeLayer(ModModelLayer.GEOMANCER)), 0.5F);
        this.itemResolver = context.getItemModelResolver();
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return NECKLACE;
            }
        });
    }

    @Override
    public IllagerCasterRenderState createRenderState() {
        return new IllagerCasterRenderState();
    }

    @Override
    public void extractRenderState(GeomancerServant entity, IllagerCasterRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.captureArmor(entity, this.itemResolver);
        state.idle.copyFrom(entity.idleAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
        state.casting = entity.getCurrentAnimation() == entity.getAnimationState("attack");
        state.hostile = entity.isHostile();
    }

    @Override
    protected void scale(IllagerCasterRenderState state, PoseStack pose) {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public Identifier getTextureLocation(IllagerCasterRenderState state) {
        return state.hostile || !MobsConfig.GeomancerServantTexture.get() ? ALTERNATE : TEXTURE;
    }
}
