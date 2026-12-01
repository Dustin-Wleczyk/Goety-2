package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ReprobateModel;
import com.Polarice3.Goety.client.render.model.ReprobateModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.cultist.ReprobateServant;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.init.ModTags;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class ReprobateServantRenderer<T extends ReprobateServant> extends MobRenderer<T, State, ReprobateModel> {
    private static final Identifier ORIGINAL = Goety.location("textures/entity/cultist/reprobate.png");
    private static final Identifier SERVANT = Goety.location("textures/entity/servants/cultist/reprobate.png");

    public ReprobateServantRenderer(EntityRendererProvider.Context context) {
        super(context, new ReprobateModel(context.bakeLayer(ModModelLayer.REPROBATE)), 0.5F);
        this.addLayer(new ItemInHandLayer<State, ReprobateModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State state, float yaw, float pitch) {
                if (state.holdingCurrency) {
                    super.submit(pose, collector, light, state, yaw, pitch);
                }
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.itemModelResolver, partialTick);
        state.idle.copyFrom(entity.idleAnimationState);
        state.throwing.copyFrom(entity.throwAnimationState);
        state.entityId = entity.getId();
        state.tickCount = entity.tickCount;
        state.inspecting = entity.isCurrentAnimation(ReprobateServant.INSPECT);
        state.walking = state.inspecting || entity.isCurrentAnimation(ReprobateServant.IDLE);
        state.sprinting = entity.isSprinting();
        state.barrel = entity.isBarrel();
        state.holdingCurrency = entity.getMainHandItem().is(ModTags.Items.WITCH_CURRENCY);
        state.texture = entity.isHostile() || !MobsConfig.ReprobateServantTexture.get() ? ORIGINAL : SERVANT;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.texture;
    }
}
