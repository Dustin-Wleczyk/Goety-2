package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.entities.IEnchanter;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.EnchanterModel;
import com.Polarice3.Goety.common.entities.ally.illager.EnchanterServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;

public class EnchanterRenderer extends MobRenderer<EnchanterServant, EnchanterRenderer.State, EnchanterModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/servants/illager/enchanter.png");
    private static final Identifier ORIGINAL = Goety.location("textures/entity/illagers/enchanter.png");
    private static final RenderType GLOW = RenderTypes.eyes(Goety.location("textures/entity/servants/illager/enchanter_glow.png"));
    private final ItemModelResolver itemResolver;

    public EnchanterRenderer(EntityRendererProvider.Context context) {
        super(context, new EnchanterModel(context.bakeLayer(ModModelLayer.ENCHANTER)), 0.5F);
        this.itemResolver = context.getItemModelResolver();
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return GLOW;
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(EnchanterServant entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.captureArmor(entity, this.itemResolver);
        state.idle.copyFrom(entity.idleAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
        state.enchant.copyFrom(entity.enchantAnimationState);
        state.novelty.copyFrom(entity.noveltyAnimationState);
        state.deadOrDying = entity.isDeadOrDying();
        state.riding = entity.isPassenger();
        state.showArms = entity.showArms();
        state.casting = entity.isCurrentAnimation(IEnchanter.ENCHANT) || entity.isCurrentAnimation(IEnchanter.NOVELTY);
        state.hostile = entity.isHostile();
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        pose.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.hostile || !MobsConfig.IceologerServantTexture.get() ? ORIGINAL : TEXTURE;
    }

    public static class State extends HierarchicalArmorLayer.State {
        public final AnimationState idle = new AnimationState();
        public final AnimationState attack = new AnimationState();
        public final AnimationState enchant = new AnimationState();
        public final AnimationState novelty = new AnimationState();
        public boolean deadOrDying;
        public boolean riding;
        public boolean showArms;
        public boolean casting;
        boolean hostile;
    }
}
