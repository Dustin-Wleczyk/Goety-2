package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.HeresiarchModel;
import com.Polarice3.Goety.client.render.model.HeresiarchModel.State;
import com.Polarice3.Goety.common.entities.hostile.cultists.Heresiarch;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.ModelSnapshot;
import com.Polarice3.Goety.utils.ModelUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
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

public class HeresiarchRenderer<T extends Heresiarch> extends MobRenderer<T, State, HeresiarchModel> {
    private static final Identifier TEXTURE = Goety.location("textures/entity/cultist/heresiarch.png");
    private static final RenderType RUNE = RenderTypes.entityCutout(Goety.location("textures/entity/cultist/spell_rune.png"));
    private static final RenderType AFTERIMAGE = ModRenderType.entityTranslucentNoDepth(TEXTURE);
    private static final float SNAPSHOT_INTERVAL = 10.0F;
    private static final float SNAPSHOT_LIFESPAN = 20.0F;
    private final HeresiarchModel snapshotModel;
    private final HeresiarchModel shadowModel;
    private final ItemModelResolver items;

    public HeresiarchRenderer(EntityRendererProvider.Context context) {
        super(context, new HeresiarchModel(context.bakeLayer(ModModelLayer.HERESIARCH)), 0.5F);
        this.snapshotModel = new HeresiarchModel(context.bakeLayer(ModModelLayer.HERESIARCH));
        this.shadowModel = new HeresiarchModel(context.bakeLayer(ModModelLayer.HERESIARCH_SHADOW));
        this.items = context.getItemModelResolver();
        this.addLayer(new ItemInHandLayer<State, HeresiarchModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (state.currency) {
                    super.submit(pose, nodes, light, state, yRot, xRot);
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
    protected void scale(State state, PoseStack pose) {
        pose.scale(1.25F, 1.25F, 1.25F);
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.items, partialTick);
        state.entityId = entity.getId();
        state.tick = entity.tickCount;
        state.inspecting = entity.isCurrentAnimation(Heresiarch.INSPECT);
        state.walking = entity.isCurrentAnimation(Heresiarch.IDLE) || state.inspecting;
        state.attacking = entity.isCurrentAnimation(Heresiarch.MELEE);
        state.currency = entity.getMainHandItem().is(ModTags.Items.WITCH_CURRENCY);
        state.runeHeight = entity.getBbHeight() * 1.65F;
        state.runeScale = Mth.lerp(partialTick, entity.prevRuneScale, entity.runeScale) * 2.0F;
        state.idle.copyFrom(entity.idleAnimationState);
        state.bless.copyFrom(entity.blessAnimationState);
        state.summon.copyFrom(entity.summonAnimationState);
        state.blast.copyFrom(entity.blastAnimationState);
        state.shoot.copyFrom(entity.shootAnimationState);
        state.barrage.copyFrom(entity.barrageAnimationState);
        state.melee.copyFrom(entity.meleeAnimationState);
        state.chant.copyFrom(entity.chantAnimationState);
        state.afterimages = List.of();
        if (entity.isAlive()) {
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

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        super.submit(state, pose, nodes, camera);
        if (state.runeScale > 0.0F) {
            pose.pushPose();
            pose.translate(0.0F, state.runeHeight, 0.0F);
            pose.scale(state.runeScale, state.runeScale, state.runeScale);
            pose.rotate(camera.orientation);
            pose.rotateDegrees(Axis.YP, 180.0F);
            pose.rotateDegrees(Axis.ZP, state.ageInTicks);
            nodes.submitCustomGeometry(pose, RUNE, (matrix, vertices) -> {
                vertex(vertices, matrix, -0.5F, -0.5F, 0.0F, 1.0F);
                vertex(vertices, matrix, 0.5F, -0.5F, 1.0F, 1.0F);
                vertex(vertices, matrix, 0.5F, 0.5F, 1.0F, 0.0F);
                vertex(vertices, matrix, -0.5F, 0.5F, 0.0F, 0.0F);
            });
            pose.popPose();
        }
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
            this.scale(state, pose);
            pose.translate(0.0F, -1.5F, 0.0F);
            State shadow = new State();
            shadow.snapshot = snapshot.poses();
            nodes.order(2).submitModel(this.shadowModel, shadow, pose, AFTERIMAGE, state.lightCoords,
                    OverlayTexture.NO_OVERLAY, ARGB.white(alpha), null, 0);
            pose.popPose();
        }
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float u, float v) {
        consumer.addVertex(pose, x, y, 0.0F).setColor(-1).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }
}
