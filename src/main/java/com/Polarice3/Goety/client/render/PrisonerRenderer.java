package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.PrisonerModel;
import com.Polarice3.Goety.client.render.model.PrisonerModel.Chain;
import com.Polarice3.Goety.client.render.model.PrisonerModel.State;
import com.Polarice3.Goety.common.entities.ally.illager.raider.Prisoner;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

public class PrisonerRenderer extends MobRenderer<Prisoner, State, PrisonerModel> {
    private static final Identifier VILLAGER = Identifier.withDefaultNamespace("textures/entity/villager/villager.png");
    private static final Identifier TRADER = Identifier.withDefaultNamespace("textures/entity/wandering_trader.png");
    private static final RenderType SHACKLES = RenderTypes.entityCutout(Goety.location("textures/entity/servants/prisoner_shackles.png"));
    private final ItemModelResolver items;

    public PrisonerRenderer(EntityRendererProvider.Context context) {
        super(context, new PrisonerModel(context.bakeLayer(ModModelLayer.PRISONER)), 0.5F);
        this.items = context.getItemModelResolver();
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
        PrisonerModel noHat = new PrisonerModel(context.bakeLayer(ModModelLayer.PRISONER));
        noHat.hideHat();
        this.addLayer(new VillagerProfessionLayer<>(this, context.getResourceManager(), "villager", noHat, noHat));
        this.addLayer(new RenderLayer<State, PrisonerModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (!state.isInvisible) {
                    nodes.order(4).submitModel(getParentModel(), state, pose, SHACKLES, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                }
                if (!state.heldItem.isEmpty()) {
                    pose.pushPose();
                    getParentModel().translateToArms(state, pose);
                    pose.rotateDegrees(Axis.XP, -90.0F);
                    pose.rotateDegrees(Axis.YP, 180.0F);
                    pose.translate(0.0F, 0.0F, -0.125F);
                    state.heldItem.submit(pose, nodes, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
                    pose.popPose();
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
        return state.trader ? TRADER : VILLAGER;
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        float scale = state.isBaby && !state.trader ? 0.46875F : 0.9375F;
        pose.scale(scale, scale, scale);
    }

    @Override
    protected float getShadowRadius(State state) {
        return state.isBaby && !state.trader ? 0.25F : 0.5F;
    }

    @Override
    public boolean shouldRender(Prisoner entity, Frustum frustum, double x, double y, double z, float partialTick) {
        if (super.shouldRender(entity, frustum, x, y, z, partialTick)) {
            return true;
        }
        Entity leader = leader(entity);
        return leader != null && frustum.isVisible(leader.getBoundingBox());
    }

    @Override
    public void extractRenderState(Prisoner entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.trader = entity.isTrader();
        state.villagerData = state.trader ? null : entity.getVillagerData();
        state.mining.copyFrom(entity.miningAnimationState);
        this.items.updateForLiving(state.heldItem, entity.getMainHandItem(), ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, entity);
        state.chain = null;
        Entity leader = leader(entity);
        if (leader != null && entity.isChained && leader.distanceToSqr(entity) <= 32.0 * 32.0) {
            double yaw = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot) * Mth.DEG_TO_RAD + Math.PI / 2.0;
            Vec3 leash = entity.getLeashOffset();
            Vec3 offset = new Vec3(Math.cos(yaw) * leash.z + Math.sin(yaw) * leash.x, leash.y,
                    Math.sin(yaw) * leash.z - Math.cos(yaw) * leash.x);
            Vec3 start = entity.getPosition(partialTick).add(offset);
            Vec3 end = leader.getRopeHoldPosition(partialTick);
            BlockPos from = BlockPos.containing(entity.getEyePosition(partialTick));
            BlockPos to = BlockPos.containing(leader.getEyePosition(partialTick));
            state.chain = new Chain(offset, end.subtract(start), this.getBlockLightLevel(entity, from), this.getBlockLightLevel(entity, to),
                    entity.level().getBrightness(LightLayer.SKY, from), entity.level().getBrightness(LightLayer.SKY, to));
        }
    }

    private static Entity leader(Prisoner entity) {
        Entity leader = entity.getLeader();
        return leader == null ? entity.getTrueOwner() : leader;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        super.submit(state, pose, nodes, camera);
        Chain chain = state.chain;
        if (chain != null) {
            pose.pushPose();
            pose.translate(chain.offset());
            nodes.submitCustomGeometry(pose, RenderTypes.leash(), (matrix, vertices) -> drawChain(chain, matrix, vertices));
            pose.popPose();
        }
    }

    private static void drawChain(Chain chain, PoseStack.Pose pose, VertexConsumer vertices) {
        Vec3 span = chain.span();
        Vec3 side = new Vec3(span.z, 0.0, -span.x).normalize().scale(0.0125);
        for (int step = 0; step <= 24; step++) {
            segment(chain, pose, vertices, side, step, false);
        }
        for (int step = 24; step >= 0; step--) {
            segment(chain, pose, vertices, side, step, true);
        }
    }

    private static void segment(Chain chain, PoseStack.Pose pose, VertexConsumer vertices, Vec3 side, int step, boolean returning) {
        float progress = step / 24.0F;
        int light = LightCoordsUtil.pack((int) Mth.lerp(progress, (float) chain.startBlock(), (float) chain.endBlock()),
                (int) Mth.lerp(progress, (float) chain.startSky(), (float) chain.endSky()));
        int color = step % 2 == (returning ? 1 : 0) ? 0xFF668785 : 0xFF93AEAD;
        Vec3 span = chain.span();
        float x = (float) (span.x * progress);
        float y = (float) (span.y > 0.0 ? span.y * progress * progress : span.y - span.y * (1.0 - progress) * (1.0 - progress));
        float z = (float) (span.z * progress);
        float top = returning ? 0.0F : 0.025F;
        vertices.addVertex(pose.pose(), x - (float) side.x, y + top, z - (float) side.z).setColor(color).setLight(light);
        vertices.addVertex(pose.pose(), x + (float) side.x, y + 0.025F - top, z + (float) side.z).setColor(color).setLight(light);
    }
}
