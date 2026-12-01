package com.Polarice3.Goety.client.events;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.ModRenderType;
import com.Polarice3.Goety.utils.ColorUtil;
import com.Polarice3.Goety.utils.MiscCapHelper;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public class EnchantBeamEvent {
    public static final Identifier BEAM_TEXTURE = Goety.location("textures/particle/enchanted_beam.png");
    private static final int SEGMENTS = 24;
    private static final float TETHER_WIDTH = 0.35F;
    private static final int TETHER_COLOR = 0xff9f34cd;
    private static final float ARC_PERIOD = 50.0F;
    private static final float ARC_AMOUNT = 0.35F;
    private static final float UV_TILING = 1.5F;

    private record Beam(Vec3 source, Vec3 target, float phase) {
    }

    private static final ContextKey<List<Beam>> ENCHANT_BEAMS = new ContextKey<>(Goety.location("enchant_beams"));

    @SubscribeEvent
    public static void extractBeams(ExtractLevelRenderStateEvent event) {
        float partialTick = event.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        List<Beam> beams = new ArrayList<>();
        for (Entity entity : event.getLevel().entitiesForRendering()) {
            if (!(entity instanceof LivingEntity enchanted) || enchanted.isRemoved()) {
                continue;
            }
            Entity enchanter = MiscCapHelper.getEnchanter(enchanted);
            if (enchanter == null || enchanter.isRemoved()) {
                continue;
            }
            Vec3 target = getTargetPos(enchanted, partialTick);
            Vec3 source = getSourcePos(enchanter, partialTick);
            if (event.getFrustum().isVisible(beamBounds(source, target))) {
                float time = enchanted.tickCount + partialTick + enchanted.getId() * 7.0F;
                beams.add(new Beam(source, target, time % ARC_PERIOD / ARC_PERIOD));
            }
        }
        event.getRenderState().setRenderData(ENCHANT_BEAMS, List.copyOf(beams));
    }

    @SubscribeEvent
    public static void submitBeams(SubmitCustomGeometryEvent event) {
        var state = event.getLevelRenderState();
        List<Beam> beams = state.getRenderData(ENCHANT_BEAMS);
        if (beams == null || beams.isEmpty()) {
            return;
        }
        Vec3 camera = state.cameraRenderState.pos;
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), ModRenderType.enchantedBeam(BEAM_TEXTURE),
                (pose, vertices) -> {
                    for (Beam beam : beams) {
                        renderRibbon(camera, beam.source, beam.target, beam.phase, TETHER_WIDTH, TETHER_COLOR,
                                pose.pose(), vertices);
                    }
                });
    }

    private static AABB beamBounds(Vec3 source, Vec3 target) {
        double pad = ARC_AMOUNT * source.distanceTo(target) + TETHER_WIDTH;
        return new AABB(source, target).inflate(pad);
    }

    private static Vec3 getTargetPos(LivingEntity enchanted, float partialTick) {
        return lerpPosition(enchanted, partialTick).add(0.0D, enchanted.getBbHeight() * 0.5D, 0.0D);
    }

    private static Vec3 lerpPosition(Entity entity, float partialTick) {
        return new Vec3(
                Mth.lerp(partialTick, entity.xo, entity.getX()),
                Mth.lerp(partialTick, entity.yo, entity.getY()),
                Mth.lerp(partialTick, entity.zo, entity.getZ()));
    }

    public static Vec3 getSourcePos(Entity enchanter, float partialTick) {
        double d0 = Mth.lerp(partialTick, enchanter.xo, enchanter.getX());
        double d1 = Mth.lerp(partialTick, enchanter.yo, enchanter.getY()) + (double)enchanter.getBbHeight() * 0.5D;
        double d2 = Mth.lerp(partialTick, enchanter.zo, enchanter.getZ());
        return new Vec3(d0, d1, d2);
    }

    private static Vec3 hermite(Vec3 p0, Vec3 p1, Vec3 t0, Vec3 t1, float t) {
        float t2 = t * t;
        float t3 = t2 * t;
        float h00 = 2.0F * t3 - 3.0F * t2 + 1.0F;
        float h10 = t3 - 2.0F * t2 + t;
        float h01 = -2.0F * t3 + 3.0F * t2;
        float h11 = t3 - t2;
        return p0.scale(h00).add(t0.scale(h10)).add(p1.scale(h01)).add(t1.scale(h11));
    }

    private static void renderRibbon(Vec3 origin, Vec3 from, Vec3 to, float arcPhase, float width, int argb, Matrix4f pose, VertexConsumer consumer) {
        double distance = to.distanceTo(from);
        if (distance < 1.0E-4D) {
            return;
        }

        double arc = Mth.sin(arcPhase * Mth.PI) * ARC_AMOUNT * distance;
        Vec3 tangent0 = new Vec3(0.0D, arc, 0.0D);
        Vec3 tangent1 = new Vec3(0.0D, -0.125D * distance, 0.0D);

        float half = width * 0.5F;
        Vec3 previous = from;

        for (int i = 0; i < SEGMENTS; ++i) {
            float t0 = (float) i / SEGMENTS;
            float t1 = (float) (i + 1) / SEGMENTS;
            Vec3 current = hermite(from, to, tangent0, tangent1, t1);

            Vec3 segment = current.subtract(previous);
            Vec3 toCamera = previous.subtract(origin);
            if (segment.lengthSqr() < 1.0E-8D || toCamera.lengthSqr() < 1.0E-8D) {
                previous = current;
                continue;
            }

            Vec3 side = segment.normalize().cross(toCamera.normalize());
            if (side.lengthSqr() < 1.0E-8D) {
                previous = current;
                continue;
            }
            side = side.normalize().scale(half);

            float v0 = t0 * (float) distance * UV_TILING;
            float v1 = t1 * (float) distance * UV_TILING;

            vertexAt(consumer, pose, previous.add(side).subtract(origin), 0.0F, v0, argb);
            vertexAt(consumer, pose, previous.subtract(side).subtract(origin), 1.0F, v0, argb);
            vertexAt(consumer, pose, current.subtract(side).subtract(origin), 1.0F, v1, argb);
            vertexAt(consumer, pose, current.add(side).subtract(origin), 0.0F, v1, argb);

            previous = current;
        }
    }

    private static void vertexAt(VertexConsumer consumer, Matrix4f pose, Vec3 position, float u, float v, int argb) {
        consumer.addVertex(pose, (float) position.x, (float) position.y, (float) position.z)
                .setColor(ColorUtil.ARGB.red(argb), ColorUtil.ARGB.green(argb), ColorUtil.ARGB.blue(argb), ColorUtil.ARGB.alpha(argb))
                .setUv(u, v);
    }
}
