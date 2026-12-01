package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.EnderKeeperModel;
import com.Polarice3.Goety.client.render.model.EnderKeeperModel.State;
import com.Polarice3.Goety.common.entities.boss.EnderKeeper;
import com.Polarice3.Goety.utils.ModelSnapshot;
import com.Polarice3.Goety.utils.ModelUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

public class EnderKeeperRenderer<T extends EnderKeeper> extends MobRenderer<T, State, EnderKeeperModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/enderling/keeper/keeper.png");
    private static final Identifier DEATH = Goety.location("textures/entity/enderling/keeper/keeper_death.png");
    private static final RenderType DISSOLVE = RenderTypes.entityCutoutDissolve(TEXTURE, DEATH);
    private static final RenderType GLOW = RenderTypes.eyes(Goety.location("textures/entity/enderling/keeper/keeper_glow.png"));
    private static final RenderType AFTERIMAGE = ModRenderType.entityTranslucentNoDepth(TEXTURE);
    private static final float SNAPSHOT_INTERVAL = 1.5F;
    private static final float SNAPSHOT_LIFESPAN = 4.5F;
    private final EnderKeeperModel snapshotModel;
    private final EnderKeeperModel shadowModel;

    public EnderKeeperRenderer(EntityRendererProvider.Context context) {
        super(context, new EnderKeeperModel(context.bakeLayer(ModModelLayer.ENDER_KEEPER)), 0.5F);
        this.snapshotModel = new EnderKeeperModel(context.bakeLayer(ModModelLayer.ENDER_KEEPER));
        this.shadowModel = new EnderKeeperModel(context.bakeLayer(ModModelLayer.ENDER_KEEPER_SHADOW));
        this.addLayer(new RenderLayer<State, EnderKeeperModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (!state.isInvisible && !state.dying) {
                    nodes.order(1).submitModel(getParentModel(), state, pose, GLOW, LightCoordsUtil.FULL_SKY,
                            OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected boolean affectedByCulling(T entity) {
        return false;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    @Override
    protected RenderType getRenderType(State state, boolean bodyVisible, boolean translucent, boolean glowing) {
        return state.deathTicks > 50 ? DISSOLVE : super.getRenderType(state, bodyVisible, translucent, glowing);
    }

    @Override
    protected int getModelTint(State state) {
        return ARGB.white(1.0F - Mth.clamp((state.deathTicks - 50) / 100.0F, 0.0F, 1.0F));
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.hidden = entity.isIntro() && entity.introTick < 5;
        state.dying = entity.isDeadOrDying();
        state.attacking = entity.isAttacking();
        state.deathTicks = entity.deathTime;
        state.swordX = state.swordY = state.swordZ = 0.0F;
        if (entity.shakeSword > 0) {
            state.swordX = swordShake(entity);
            state.swordY = swordShake(entity);
            state.swordZ = swordShake(entity);
        }
        state.intro.copyFrom(entity.introAnimationState);
        state.idle.copyFrom(entity.idleAnimationState);
        state.swing.copyFrom(entity.swingAnimationState);
        state.swingCombo.copyFrom(entity.swingComboAnimationState);
        state.swingComboTriple.copyFrom(entity.swingComboTripleAnimationState);
        state.rapidSwing.copyFrom(entity.rapidSwingAnimationState);
        state.charge.copyFrom(entity.chargeAnimationState);
        state.spell1.copyFrom(entity.spell1AnimationState);
        state.spell2.copyFrom(entity.spell2AnimationState);
        state.spell3.copyFrom(entity.spell3AnimationState);
        state.lifeSteal.copyFrom(entity.lifeStealAnimationState);
        state.groundPound.copyFrom(entity.groundPoundAnimationState);
        state.groundPoundSpin.copyFrom(entity.groundPoundSpinAnimationState);
        state.backAway.copyFrom(entity.backAwayAnimationState);
        state.slice1.copyFrom(entity.slice1AnimationState);
        state.slice2.copyFrom(entity.slice2AnimationState);
        state.death.copyFrom(entity.deathAnimationState);
        state.afterimages = List.of();
        state.aura = null;
        if (entity.isAlive() && !state.hidden) {
            state.aura = ChargeAuraRenderer.capture(entity, entity.chargeAura, partialTick);
            if (entity.trailSnapshots.isEmpty() || state.ageInTicks - entity.lastTrailTick > SNAPSHOT_INTERVAL) {
                if (entity.shouldAddTrailSnapshot()) {
                    this.snapshotModel.setupAnim(state);
                    var geometry = Map.copyOf(ModelUtil.saveModelSnapshot(this.snapshotModel.allPartNames,
                            name -> ModelUtil.findPart(this.snapshotModel.root(), name)));
                    var snapshot = new ModelSnapshot(0, state.bodyRot, state.ageInTicks, geometry);
                    entity.trailSnapshots.add(0, Pair.of(new Vec3(state.x, state.y, state.z), snapshot));
                    entity.lastTrailTick = state.ageInTicks;
                }
            }
            entity.trailSnapshots.removeIf(snapshot -> state.ageInTicks - snapshot.getSecond().timestamp() > SNAPSHOT_LIFESPAN);
            if (entity.trailSnapshots.size() > 32) {
                entity.trailSnapshots.subList(32, entity.trailSnapshots.size()).clear();
            }
            state.afterimages = List.copyOf(entity.trailSnapshots);
        }
    }

    private static float swordShake(EnderKeeper entity) {
        return (entity.getRandom().nextFloat() - 0.5F) * 2.5F * Mth.DEG_TO_RAD;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        if (state.hidden) {
            return;
        }
        super.submit(state, pose, nodes, camera);
        ChargeAuraRenderer.submit(state.aura, pose, nodes);
        for (var afterimage : state.afterimages) {
            ModelSnapshot snapshot = afterimage.getSecond();
            float alpha = (1.0F - Mth.clamp(state.ageInTicks - snapshot.timestamp(), 0.0F, SNAPSHOT_LIFESPAN) / SNAPSHOT_LIFESPAN) * 0.35F;
            if (alpha <= 0.0F) {
                continue;
            }
            Vec3 position = afterimage.getFirst();
            pose.pushPose();
            pose.translate(position.x - state.x, position.y - state.y, position.z - state.z);
            pose.rotateDegrees(Axis.YP, 180.0F - snapshot.yRot());
            pose.scale(-state.scale, -state.scale, state.scale);
            pose.translate(0.0F, -1.5F, 0.0F);
            State shadow = new State();
            shadow.snapshot = snapshot.poses();
            nodes.order(2).submitModel(this.shadowModel, shadow, pose, AFTERIMAGE, state.lightCoords,
                    OverlayTexture.NO_OVERLAY, ARGB.white(alpha), null, 0);
            pose.popPose();
        }
    }
}
