package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.GeomancerModel;
import com.Polarice3.Goety.common.entities.ally.undead.bound.BoundGeomancer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.Identifier;

public class BoundGeomancerRenderer extends MobRenderer<BoundGeomancer, IllagerCasterRenderState, GeomancerModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/bound_illager/bound_geomancer.png");
    private static final Identifier ALTERNATE = Goety.location("textures/entity/servants/bound_illager/bound_geomancer_casting.png");
    private static final RenderType NECKLACE = RenderTypes.eyes(Goety.location("textures/entity/servants/illager/geomancer_glow.png"));
    private final ItemModelResolver itemResolver;

    public BoundGeomancerRenderer(EntityRendererProvider.Context context) {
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
    public void extractRenderState(BoundGeomancer entity, IllagerCasterRenderState state, float partialTick) {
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
