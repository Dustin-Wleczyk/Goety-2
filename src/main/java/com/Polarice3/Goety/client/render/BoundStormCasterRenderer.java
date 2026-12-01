package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.StormCasterModel;
import com.Polarice3.Goety.common.entities.ally.undead.bound.BoundStormCaster;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.Identifier;

public class BoundStormCasterRenderer extends MobRenderer<BoundStormCaster, IllagerCasterRenderState, StormCasterModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/bound_illager/bound_storm_caster.png");
    private static final Identifier ALTERNATE = Goety.location("textures/entity/servants/bound_illager/bound_storm_caster_casting.png");
    private final ItemModelResolver itemResolver;

    public BoundStormCasterRenderer(EntityRendererProvider.Context context) {
        super(context, new StormCasterModel(context.bakeLayer(ModModelLayer.STORM_CASTER)), 0.5F);
        this.itemResolver = context.getItemModelResolver();
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
    }

    @Override
    public IllagerCasterRenderState createRenderState() {
        return new IllagerCasterRenderState();
    }

    @Override
    public void extractRenderState(BoundStormCaster entity, IllagerCasterRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.captureArmor(entity, this.itemResolver);
        state.idle.copyFrom(entity.idleAnimationState);
        state.shock.copyFrom(entity.shockAnimationState);
        state.discharge.copyFrom(entity.dischargeAnimationState);
        state.cloud.copyFrom(entity.cloudAnimationState);
        state.casting = entity.isAttacking();
        var head = entity.getItemBySlot(EquipmentSlot.HEAD);
        state.showHair = head.isEmpty() || head.is(ItemTags.BANNERS);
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
