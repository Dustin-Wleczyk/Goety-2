package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.layer.HierarchicalArmorLayer;
import com.Polarice3.Goety.client.render.model.CrusherModel;
import com.Polarice3.Goety.common.entities.hostile.illagers.Crusher;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Mob;

public class CrusherRenderer extends MobRenderer<Crusher, CrusherRenderer.State, CrusherModel> {
    static final Identifier TEXTURE = Goety.location("textures/entity/illagers/crusher.png");
    static final Identifier STORM = Goety.location("textures/entity/illagers/crusher_storm.png");
    private final ItemModelResolver itemResolver;

    public CrusherRenderer(EntityRendererProvider.Context context) {
        super(context, new CrusherModel(context.bakeLayer(ModModelLayer.CRUSHER)), 0.5F);
        this.itemResolver = context.getItemModelResolver();
        this.addLayer(new HierarchicalArmorLayer<>(this, context));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Crusher entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.capture(entity, this.itemResolver, entity.isRunning, entity.isStorm());
        state.idle.copyFrom(entity.idleAnimationState);
        state.attack.copyFrom(entity.attackAnimationState);
        state.smith.stop();
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        scaleCrusher(state, pose);
    }

    static void scaleCrusher(State state, PoseStack pose) {
        float scale = state.storm ? 1.25F : 0.9375F;
        pose.scale(scale, scale, scale);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.storm ? STORM : TEXTURE;
    }

    public static class State extends HierarchicalArmorLayer.State {
        public final AnimationState idle = new AnimationState();
        public final AnimationState attack = new AnimationState();
        public final AnimationState smith = new AnimationState();
        public boolean deadOrDying;
        public boolean riding;
        public boolean running;
        boolean hostile;
        boolean storm;

        void capture(Mob entity, ItemModelResolver resolver, boolean running, boolean storm) {
            this.captureArmor(entity, resolver);
            this.deadOrDying = entity.isDeadOrDying();
            this.riding = entity.isPassenger();
            this.running = running;
            this.storm = storm;
        }
    }
}
