package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.StormCasterModel;
import com.Polarice3.Goety.common.entities.ally.illager.StormCasterServant;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.Identifier;

public class StormCasterServantRenderer extends MobRenderer<StormCasterServant, IllagerCasterRenderState, StormCasterModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/illager/storm_caster.png");
    private static final Identifier ALTERNATE = Goety.location("textures/entity/illagers/storm_caster.png");
    private final ItemModelResolver itemResolver;

    public StormCasterServantRenderer(EntityRendererProvider.Context context) {
        super(context, new StormCasterModel(context.bakeLayer(ModModelLayer.STORM_CASTER)), 0.5F);
        this.itemResolver = context.getItemModelResolver();
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
    }

    @Override
    public IllagerCasterRenderState createRenderState() {
        return new IllagerCasterRenderState();
    }

    @Override
    public void extractRenderState(StormCasterServant entity, IllagerCasterRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.captureArmor(entity, this.itemResolver);
        state.idle.copyFrom(entity.idleAnimationState);
        state.shock.copyFrom(entity.shockAnimationState);
        state.discharge.copyFrom(entity.dischargeAnimationState);
        state.cloud.copyFrom(entity.cloudAnimationState);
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
        return state.hostile || !MobsConfig.StormCasterServantTexture.get() ? ALTERNATE : TEXTURE;
    }
}
