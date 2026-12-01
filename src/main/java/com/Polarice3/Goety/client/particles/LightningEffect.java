package com.Polarice3.Goety.client.particles;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.ModRenderType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.context.ContextKey;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;

import java.util.*;

/***
 * This class is based of BoltRenderer Code from Botania: "<a href="https://github.com/VazkiiMods/Botania/blob/1.19.x/Xplat/src/main/java/vazkii/botania/client/fx/BoltRenderer.java">...</a>">...</a>
 */
@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public class LightningEffect {
    private static final ContextKey<List<BoltQuad>> LIGHTNING_RENDER_STATE = new ContextKey<>(Goety.location("lightning"));

    public static final LightningEffect INSTANCE = new LightningEffect();
    private static final float REFRESH_TIME = 3F;
    private static final double LIFETIME_AFTER_LAST_BOLT = 100;
    private ClientLevel level;
    private Timestamp refreshTimestamp = Timestamp.ZERO;

    private final Random random = new Random();

    private final List<BoltEmitter> boltEmitters = new LinkedList<>();

    @SubscribeEvent
    public static void extract(ExtractLevelRenderStateEvent event) {
        INSTANCE.setLevel(event.getLevel());
        float partialTick = event.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        event.getRenderState().setRenderData(LIGHTNING_RENDER_STATE, INSTANCE.capture(partialTick));
    }

    @SubscribeEvent
    public static void submit(SubmitCustomGeometryEvent event) {
        var state = event.getLevelRenderState();
        List<BoltQuad> quads = state.getRenderData(LIGHTNING_RENDER_STATE);
        if (quads == null || quads.isEmpty()) {
            return;
        }
        Vec3 camera = state.cameraRenderState.pos;
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), ModRenderType.LIGHTNING,
                (pose, vertices) -> {
                    for (BoltQuad quad : quads) {
                        for (Vec3 corner : quad.corners) {
                            Vec3 point = corner.subtract(camera);
                            vertices.addVertex(pose, (float) point.x, (float) point.y, (float) point.z).setColor(quad.color);
                        }
                    }
                });
    }

    private void setLevel(ClientLevel level) {
        if (this.level != level) {
            this.level = level;
            this.refreshTimestamp = Timestamp.ZERO;
            this.boltEmitters.clear();
        }
    }

    private List<BoltQuad> capture(float partialTick) {
        var quads = new ArrayList<BoltQuad>();
        Timestamp timestamp = new Timestamp(this.level.getGameTime(), partialTick);
        boolean refresh = timestamp.isPassed(this.refreshTimestamp, 1 / REFRESH_TIME);
        if (refresh) {
            this.refreshTimestamp = timestamp;
        }
        for (Iterator<BoltEmitter> iterator = this.boltEmitters.iterator(); iterator.hasNext();) {
            BoltEmitter emitter = iterator.next();
            emitter.capture(timestamp, refresh, quads);
            if (emitter.shouldRemove(timestamp)) {
                iterator.remove();
            }
        }
        return List.copyOf(quads);
    }

    private record BoltQuad(List<Vec3> corners, int color) {
    }

    public void add(Level level, LightningParticleOptions options, float partialTicks) {
        if (!(level instanceof ClientLevel clientLevel)) {
            return;
        }
        this.setLevel(clientLevel);
        BoltEmitter emitter = new BoltEmitter(options);
        Timestamp timestamp = new Timestamp(level.getGameTime(), partialTicks);
        if ((!emitter.options.getSpawnFunction().isConsecutive() || emitter.bolts.isEmpty()) && timestamp.isPassed(emitter.lastBoltTimestamp, emitter.lastBoltDelay)) {
            emitter.addBolt(new BoltInstance(options, timestamp), timestamp);
        }
        emitter.lastUpdateTimestamp = timestamp;
        this.boltEmitters.add(emitter);
    }

    public class BoltEmitter {

        private final Set<BoltInstance> bolts = new ObjectOpenHashSet<>();
        private final LightningParticleOptions options;
        private Timestamp lastBoltTimestamp = Timestamp.ZERO;
        private Timestamp lastUpdateTimestamp = Timestamp.ZERO;
        private double lastBoltDelay;

        public BoltEmitter(LightningParticleOptions options) {
            this.options = options;
        }

        private void addBolt(BoltInstance instance, Timestamp timestamp) {
            this.bolts.add(instance);
            this.lastBoltDelay = instance.options.getSpawnFunction().getSpawnDelay(random);
            this.lastBoltTimestamp = timestamp;
        }

        public void capture(Timestamp timestamp, boolean refresh, List<BoltQuad> quads) {
            if (refresh) {
                this.bolts.removeIf(bolt -> bolt.tick(timestamp));
            }
            if (this.bolts.isEmpty() && this.options != null && this.options.getSpawnFunction().isConsecutive()) {
                addBolt(new BoltInstance(this.options, timestamp), timestamp);
            }
            this.bolts.forEach(bolt -> bolt.capture(quads, timestamp));
        }

        public boolean shouldRemove(Timestamp timestamp) {
            return this.bolts.isEmpty() && timestamp.isPassed(this.lastUpdateTimestamp, LIFETIME_AFTER_LAST_BOLT);
        }
    }

    private static class BoltInstance {

        private final LightningParticleOptions options;
        private final List<LightningParticleOptions.BoltQuads> renderQuads;
        private final Timestamp createdTimestamp;

        public BoltInstance(LightningParticleOptions options, Timestamp timestamp) {
            this.options = options;
            this.renderQuads = options.generate();
            this.createdTimestamp = timestamp;
        }

        public void capture(List<BoltQuad> quads, Timestamp timestamp) {
            float lifeScale = timestamp.subtract(this.createdTimestamp).value() / this.options.getLifespan();
            Pair<Integer, Integer> bounds = options.getFadeFunction().getRenderBounds(this.renderQuads.size(), lifeScale);
            for (int i = bounds.getLeft(); i < bounds.getRight(); i++) {
                var color = this.options.getColor();
                quads.add(new BoltQuad(List.copyOf(this.renderQuads.get(i).getVecs()),
                        ARGB.colorFromFloat(color.alpha(), color.red(), color.green(), color.blue())));
            }
        }

        public boolean tick(Timestamp timestamp) {
            return timestamp.isPassed(this.createdTimestamp, this.options.getLifespan());
        }
    }

    private record Timestamp(long ticks, float partial) {

            public static final Timestamp ZERO = new Timestamp(0, 0);

        public Timestamp subtract(Timestamp other) {
                long newTicks = this.ticks - other.ticks;
                float newPartial = this.partial - other.partial;
                if (newPartial < 0) {
                    newPartial += 1;
                    newTicks -= 1;
                }
                return new Timestamp(newTicks, newPartial);
            }

            public float value() {
                return this.ticks + this.partial;
            }

            public boolean isPassed(Timestamp prev, double duration) {
                long ticksPassed = this.ticks - prev.ticks;
                if (ticksPassed > duration) {
                    return true;
                }
                duration -= ticksPassed;
                if (duration >= 1) {
                    return false;
                }
                return (this.partial - prev.partial) >= duration;
            }
        }
}
