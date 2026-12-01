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
import com.Polarice3.Goety.client.render.model.RedstoneGolemModel;
import com.Polarice3.Goety.client.render.model.RedstoneGolemModel.State;
import com.Polarice3.Goety.common.entities.ally.golem.RedstoneGolem;
import com.Polarice3.Goety.client.render.layer.RGEmissiveLayer;
import com.Polarice3.Goety.common.entities.hostile.illagers.HostileRedstoneGolem;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.world.entity.Mob;

import java.util.Map;

public class RedstoneGolemRenderer<T extends Mob> extends MobRenderer<T, State, RedstoneGolemModel> {
    private static final String ROOT = "textures/entity/servants/redstone_golem/";
    private static final Identifier TEXTURE = Goety.location(ROOT + "redstone_golem.png");
    private static final Identifier BANDS = Goety.location(ROOT + "redstone_golem_bands.png");
    private static final RenderType EYES = RenderTypes.eyes(Goety.location(ROOT + "redstone_golem_eyes.png"));
    private static final RenderType FLASH = RenderTypes.entityTranslucentEmissive(Goety.location(ROOT + "redstone_golem_flash.png"));
    private static final RenderType SUPER_GLOW = RenderTypes.entityTranslucentEmissive(Goety.location(ROOT + "redstone_golem_glow_super.png"));
    private static final Map<RedstoneGolem.Crackiness, Identifier> CRACKS = Map.of(
            RedstoneGolem.Crackiness.LOW, Goety.location(ROOT + "redstone_golem_damage_minor.png"),
            RedstoneGolem.Crackiness.MEDIUM, Goety.location(ROOT + "redstone_golem_damage_moderate.png"),
            RedstoneGolem.Crackiness.HIGH, Goety.location(ROOT + "redstone_golem_damage_heavy.png"));

    public RedstoneGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new RedstoneGolemModel(context.bakeLayer(ModModelLayer.REDSTONE_GOLEM)), 1.5F);
        this.addLayer(new RenderLayer<State, RedstoneGolemModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (!state.isInvisible) {
                    if (state.cracks != null) {
                        renderColoredCutoutModel(getParentModel(), state.cracks, pose, nodes, light, state, -1, 1);
                    }
                    if (state.bands) {
                        renderColoredCutoutModel(getParentModel(), BANDS, pose, nodes, light, state, -1, 1);
                    }
                }
                nodes.order(2).submitModel(getParentModel(), state, pose, EYES, LightCoordsUtil.FULL_SKY,
                        OverlayTexture.NO_OVERLAY, state.outlineColor);
                if (state.summoning) {
                    if (state.flashes) {
                        nodes.order(3).submitModel(getParentModel(), state, pose, FLASH, LightCoordsUtil.FULL_SKY,
                                OverlayTexture.NO_OVERLAY, state.outlineColor);
                    } else if (state.showSuperGlow) {
                        nodes.order(3).submitModel(getParentModel(), state, pose, SUPER_GLOW, LightCoordsUtil.FULL_SKY,
                                OverlayTexture.NO_OVERLAY, state.outlineColor);
                    }
                }
            }
        });
        this.addLayer(new RGEmissiveLayer(this, new RedstoneGolemModel(context.bakeLayer(ModModelLayer.REDSTONE_GOLEM)),
                Goety.location(ROOT + "redstone_golem_glow.png")));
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
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.dying = entity.isDeadOrDying();
        state.cracks = null;
        state.bands = false;
        state.servant = entity instanceof RedstoneGolem;
        if (entity instanceof RedstoneGolem golem) {
            state.moving = golem.canAnimateMove();
            state.summoning = golem.isSummoning();
            state.showSuperGlow = golem.summonTick > 20;
            state.flashes = state.showSuperGlow && golem.isFlash;
            state.glow = golem.summonTick < 20 && !state.dying ? golem.getGlow : 0.0F;
            state.cracks = MobsConfig.RedstoneGolemCrack.get() ? CRACKS.get(golem.getCrackiness()) : null;
            state.bands = !golem.isHostile() && MobsConfig.RedstoneGolemTexture.get();
            state.activate.copyFrom(golem.activateAnimationState);
            state.novelty.copyFrom(golem.noveltyAnimationState);
            state.idle.copyFrom(golem.idleAnimationState);
            state.attack.copyFrom(golem.attackAnimationState);
            state.summon.copyFrom(golem.summonAnimationState);
            state.sit.copyFrom(golem.sitAnimationState);
            state.toSit.copyFrom(golem.toSitAnimationState);
            state.toStand.copyFrom(golem.toStandAnimationState);
            state.death.copyFrom(golem.deathAnimationState);
        } else if (entity instanceof HostileRedstoneGolem golem) {
            state.moving = golem.canAnimateMove();
            state.summoning = golem.isSummoning();
            state.showSuperGlow = golem.summonTick > 20;
            state.flashes = state.showSuperGlow && golem.isFlash;
            state.glow = golem.summonTick < 20 && !state.dying ? golem.getGlow : 0.0F;
            state.novelty.copyFrom(golem.noveltyAnimationState);
            state.idle.copyFrom(golem.idleAnimationState);
            state.attack.copyFrom(golem.attackAnimationState);
            state.summon.copyFrom(golem.summonAnimationState);
            state.death.copyFrom(golem.deathAnimationState);
            state.activate.stop();
            state.sit.stop();
            state.toSit.stop();
            state.toStand.stop();
        }
    }
}
