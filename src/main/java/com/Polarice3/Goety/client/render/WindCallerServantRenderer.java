package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.WindCallerModel;
import com.Polarice3.Goety.common.entities.ally.illager.WindCallerServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.Identifier;

public class WindCallerServantRenderer extends MobRenderer<WindCallerServant, IllagerCasterRenderState, WindCallerModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/illager/wind_caller.png");
    private static final Identifier ALTERNATE = Goety.location("textures/entity/servants/illager/wind_caller_original.png");
    private final ItemModelResolver itemResolver;

    public WindCallerServantRenderer(EntityRendererProvider.Context context) {
        super(context, new WindCallerModel(context.bakeLayer(ModModelLayer.WIND_CALLER)), 0.5F);
        this.itemResolver = context.getItemModelResolver();
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
    }

    @Override
    public IllagerCasterRenderState createRenderState() {
        return new IllagerCasterRenderState();
    }

    @Override
    public void extractRenderState(WindCallerServant entity, IllagerCasterRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.captureArmor(entity, this.itemResolver);
        state.idle.copyFrom(entity.idleAnimationState);
        state.blast.copyFrom(entity.blastAnimationState);
        state.updraft.copyFrom(entity.updraftAnimationState);
        state.casting = entity.isAttacking();
        var head = entity.getItemBySlot(EquipmentSlot.HEAD);
        state.showHair = head.isEmpty() || head.is(ItemTags.BANNERS);
        state.hostile = entity.isHostile();
    }

    @Override
    protected void scale(IllagerCasterRenderState state, PoseStack pose) {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public Identifier getTextureLocation(IllagerCasterRenderState state) {
        return state.hostile || !MobsConfig.WindCallerServantTexture.get() ? ALTERNATE : TEXTURE;
    }
}
