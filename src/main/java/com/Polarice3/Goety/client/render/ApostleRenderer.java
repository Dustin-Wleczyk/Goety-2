package com.Polarice3.Goety.client.render;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.model.ApostleModel;
import com.Polarice3.Goety.client.render.model.CultistModel;
import com.Polarice3.Goety.client.render.model.CultistModel.State;
import com.Polarice3.Goety.client.render.model.VillagerArmorModel;
import com.Polarice3.Goety.common.entities.boss.Apostle;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.utils.MobUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;

import java.util.Random;

public class ApostleRenderer extends CultistRenderer<Apostle> {
    private static final Identifier FIRST = Goety.location("textures/entity/cultist/apostle.png");
    private static final Identifier SECOND = Goety.location("textures/entity/cultist/apostle_second.png");
    private static final Identifier AURA = Goety.location("textures/entity/cultist/apostle_aura.png");
    private static final Identifier DEATH_MASK = Goety.location("textures/entity/cultist/apostle_explode.png");
    private static final RenderType FIRST_DEATH = RenderTypes.entityCutoutDissolve(FIRST, DEATH_MASK);
    private static final RenderType SECOND_DEATH = RenderTypes.entityCutoutDissolve(SECOND, DEATH_MASK);
    private static final RenderType FIRST_GLOW = ModRenderType.wraith(Goety.location("textures/entity/cultist/apostle_glow.png"));
    private static final RenderType SECOND_GLOW = ModRenderType.wraith(Goety.location("textures/entity/cultist/apostle_second_glow.png"));
    private static final float HALF_SQRT_3 = (float) (Math.sqrt(3.0D) / 2.0D);

    public ApostleRenderer(EntityRendererProvider.Context context) {
        super(context, new ApostleModel(context.bakeLayer(ModModelLayer.APOSTLE)), true, true);
        ApostleModel auraModel = new ApostleModel(context.bakeLayer(ModModelLayer.APOSTLE)) {
            @Override
            public void setupAnim(State state) {
                super.setupAnim(state);
                this.halo.visible = false;
            }
        };
        this.addLayer(new RenderLayer<State, CultistModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yRot, float xRot) {
                if (!state.dying) {
                    nodes.order(1).submitModel(getParentModel(), state, pose, state.secondPhase ? SECOND_GLOW : FIRST_GLOW,
                            LightCoordsUtil.FULL_SKY, OverlayTexture.NO_OVERLAY, ARGB.white(0.15F), null, state.outlineColor);
                    if (state.monolith) {
                        float u = Mth.cos(state.ageInTicks * 0.02F) * 3.0F % 1.0F;
                        float v = state.ageInTicks * 0.01F % 1.0F;
                        nodes.order(2).submitModel(auraModel, state, pose, RenderTypes.energySwirl(AURA, u, v), light,
                                OverlayTexture.NO_OVERLAY, 0xFF808080, null, state.outlineColor);
                    }
                }
            }
        });
        this.addLayer(new HumanoidArmorLayer<>(this, VillagerArmorModel.<State>bake(context), context.getEquipmentRenderer()));
        this.addHeldItems(true);
    }

    @Override
    public void extractRenderState(Apostle entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.secondPhase = entity.isSecondPhase();
        state.healthHalved = MobUtil.healthIsHalved(entity);
        state.fancyDeath = MobsConfig.FancierApostleDeath.get() || entity.level().dimension() == Level.NETHER;
        state.monolith = entity.isMonolithPower();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        super.submit(state, pose, nodes, camera);
        if (state.fancyDeath && state.deathTicks > 20) {
            float progress = state.deathTime / 200.0F;
            pose.pushPose();
            pose.translate(0.0D, 1.0D, 0.0D);
            nodes.submitCustomGeometry(pose, RenderTypes.lightning(), (matrix, vertices) -> drawDeathRays(matrix.copy(), vertices, progress));
            pose.popPose();
        }
    }

    private static void drawDeathRays(PoseStack.Pose pose, VertexConsumer vertices, float progress) {
        float fade = Mth.clamp((progress - 0.8F) / 0.2F, 0.0F, 1.0F);
        Random random = new Random(432L);
        for (int i = 0; i < (progress + progress * progress) * 5.0F; ++i) {
            pose.rotate(Axis.XP, random.nextFloat() * Mth.TWO_PI);
            pose.rotate(Axis.YP, random.nextFloat() * Mth.TWO_PI);
            pose.rotate(Axis.ZP, random.nextFloat() * Mth.TWO_PI);
            pose.rotate(Axis.XP, random.nextFloat() * Mth.TWO_PI);
            pose.rotate(Axis.YP, random.nextFloat() * Mth.TWO_PI);
            pose.rotate(Axis.ZP, random.nextFloat() * Mth.TWO_PI + progress * Mth.HALF_PI);
            float f3 = random.nextFloat() * 2.0F + 5.0F + fade * 10.0F;
            float f4 = random.nextFloat() + 1.0F + fade;
            Matrix4f matrix4f = pose.pose();
            int j = (int) (255.0F * (1.0F - fade));
            vertex01(vertices, matrix4f, j);
            vertex2(vertices, matrix4f, f3, f4);
            vertex3(vertices, matrix4f, f3, f4);
            vertex01(vertices, matrix4f, j);
            vertex3(vertices, matrix4f, f3, f4);
            vertex4(vertices, matrix4f, f3, f4);
            vertex01(vertices, matrix4f, j);
            vertex4(vertices, matrix4f, f3, f4);
            vertex2(vertices, matrix4f, f3, f4);
        }
    }

    private static void vertex01(VertexConsumer p_229061_0_, Matrix4f p_229061_1_, int p_229061_2_) {
        p_229061_0_.addVertex(p_229061_1_, 0.0F, 0.0F, 0.0F).setColor(255, 255, 255, p_229061_2_);
        p_229061_0_.addVertex(p_229061_1_, 0.0F, 0.0F, 0.0F).setColor(255, 255, 255, p_229061_2_);
    }

    private static void vertex2(VertexConsumer p_229060_0_, Matrix4f p_229060_1_, float pY, float p_229060_3_) {
        p_229060_0_.addVertex(p_229060_1_, -HALF_SQRT_3 * p_229060_3_, pY, -0.5F * p_229060_3_).setColor(255, 0, 0, 0);
    }

    private static void vertex3(VertexConsumer p_229062_0_, Matrix4f p_229062_1_, float pY, float p_229062_3_) {
        p_229062_0_.addVertex(p_229062_1_, HALF_SQRT_3 * p_229062_3_, pY, -0.5F * p_229062_3_).setColor(255, 0, 0, 0);
    }

    private static void vertex4(VertexConsumer p_229063_0_, Matrix4f p_229063_1_, float pY, float p_229063_3_) {
        p_229063_0_.addVertex(p_229063_1_, 0.0F, pY, 1.0F * p_229063_3_).setColor(255, 0, 0, 0);
    }

    @Override
    protected RenderType getRenderType(State state, boolean bodyVisible, boolean translucent, boolean glowing) {
        return state.deathTicks > 0 ? (state.secondPhase ? SECOND_DEATH : FIRST_DEATH)
                : super.getRenderType(state, bodyVisible, translucent, glowing);
    }

    @Override
    protected int getModelTint(State state) {
        return ARGB.white(1.0F - Mth.clamp(state.deathTime / (state.fancyDeath ? 300.0F : 30.0F), 0.0F, 1.0F));
    }

    @Override
    protected boolean isShaking(State state) {
        return state.dying && state.deathTicks < 180;
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return state.secondPhase ? SECOND : FIRST;
    }
}
