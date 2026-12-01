package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import com.Polarice3.Goety.client.render.model.RedstoneMonstrosityModel;
import com.Polarice3.Goety.client.render.model.RedstoneMonstrosityModel.State;
import com.Polarice3.Goety.common.entities.ally.golem.RedstoneMonstrosity;
import com.Polarice3.Goety.api.entities.IRM;
import com.Polarice3.Goety.common.entities.hostile.illagers.HostileRedstoneMonstrosity;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

public class RedstoneMonstrosityRenderer<T extends Mob & IRM> extends MobRenderer<T, State, RedstoneMonstrosityModel> {
    private static final String ROOT = "textures/entity/servants/redstone_monstrosity/";
    private static final Identifier TEXTURE = Goety.location(ROOT + "redstone_monstrosity.png");
    private static final Identifier BANDS = Goety.location(ROOT + "redstone_monstrosity_bands.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location(ROOT + "redstone_monstrosity_eyes.png"));
    private static final RenderType LINES = RenderTypes.entityCutout(Goety.location(ROOT + "redstone_monstrosity_lines.png"));
    private static final RenderType NON_ACTIVE = RenderTypes.entityCutout(Goety.location(ROOT + "redstone_monstrosity_non_active.png"));
    private static final RenderType GLOW = RenderTypes.entityTranslucentEmissive(Goety.location(ROOT + "redstone_monstrosity_glow.png"));
    private static final RenderType ACTIVE = RenderTypes.entityTranslucentEmissive(Goety.location(ROOT + "redstone_monstrosity_active.png"));
    private static final RenderType DISSOLVE = RenderTypes.entityCutoutDissolve(TEXTURE, TEXTURE);

    public RedstoneMonstrosityRenderer(EntityRendererProvider.Context context) {
        super(context, new RedstoneMonstrosityModel(context.bakeLayer(ModModelLayer.REDSTONE_MONSTROSITY)), 2.0F);
        this.addLayer(new RenderLayer<State, RedstoneMonstrosityModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                nodes.order(1).submitModel(getParentModel(), state, pose, EYES, LightCoordsUtil.FULL_SKY,
                        OverlayTexture.NO_OVERLAY, state.outlineColor);
                if (state.activating) {
                    nodes.order(2).submitModel(getParentModel(), state, pose, NON_ACTIVE, light,
                            OverlayTexture.NO_OVERLAY, state.outlineColor);
                } else if (!state.dying) {
                    nodes.order(2).submitModel(getParentModel(), state, pose, LINES, LightCoordsUtil.pack(15, 0),
                            OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
                if (state.bands) {
                    renderColoredCutoutModel(getParentModel(), BANDS, pose, nodes, light, state, -1, 3);
                }
                if (!state.isInvisible && !state.dying) {
                    if (state.bigGlow > 0.0F) {
                        nodes.order(4).submitModel(getParentModel(), state, pose, GLOW, light, LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                                ARGB.white(state.bigGlow), null, state.outlineColor);
                    } else if (!state.activating && state.minorGlow > 0.0F) {
                        nodes.order(4).submitModel(getParentModel(), state, pose, ACTIVE, light, LivingEntityRenderer.getOverlayCoords(state, 0.0F),
                                ARGB.white(state.minorGlow), null, state.outlineColor);
                    }
                }
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    @Override
    protected RenderType getRenderType(State state, boolean bodyVisible, boolean translucent, boolean glowing) {
        return state.deathTicks >= 24 ? DISSOLVE : super.getRenderType(state, bodyVisible, translucent, glowing);
    }

    @Override
    protected int getModelTint(State state) {
        return ARGB.white(1.0F - Mth.clamp((state.deathTicks - 24) / 50.0F, 0.0F, 1.0F));
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.summoning = entity.isSummoning();
        state.belching = entity.isBelching();
        state.dying = entity.isDeadOrDying();
        state.moving = entity.canAnimateMove();
        state.activating = entity.isActivating();
        state.bands = !entity.isHostile() && MobsConfig.RedstoneMonstrosityTexture.get();
        state.bigGlow = entity.getBigGlow();
        state.minorGlow = entity.getMinorGlow();
        state.deathTicks = entity.getDeathTime();
        if (entity instanceof RedstoneMonstrosity golem) {
            state.activate.copyFrom(golem.activateAnimationState);
            state.idle.copyFrom(golem.idleAnimationState);
            state.attack.copyFrom(golem.attackAnimationState);
            state.summon.copyFrom(golem.summonAnimationState);
            state.sit.copyFrom(golem.sitAnimationState);
            state.toSit.copyFrom(golem.toSitAnimationState);
            state.toStand.copyFrom(golem.toStandAnimationState);
            state.belch.copyFrom(golem.belchAnimationState);
            state.death.copyFrom(golem.deathAnimationState);
        } else if (entity instanceof HostileRedstoneMonstrosity golem) {
            state.activate.copyFrom(golem.activateAnimationState);
            state.idle.copyFrom(golem.idleAnimationState);
            state.attack.copyFrom(golem.attackAnimationState);
            state.summon.copyFrom(golem.summonAnimationState);
            state.belch.copyFrom(golem.belchAnimationState);
            state.death.copyFrom(golem.deathAnimationState);
            state.sit.stop();
            state.toSit.stop();
            state.toStand.stop();
        }
    }
}
