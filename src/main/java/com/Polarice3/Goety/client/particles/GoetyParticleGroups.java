package com.Polarice3.Goety.client.particles;

import com.Polarice3.Goety.Goety;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleGroupsEvent;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public final class GoetyParticleGroups {
    static final ParticleRenderType UNCULLED_QUADS = new ParticleRenderType("goety:unculled_quads", "GQ");

    private GoetyParticleGroups() {
    }

    @SubscribeEvent
    public static void registerGroups(RegisterParticleGroupsEvent event) {
        event.register(UNCULLED_QUADS, UnculledQuads::new);
    }

    private static final class UnculledQuads extends ParticleGroup<SingleQuadParticle> {
        private final QuadParticleRenderState state = new QuadParticleRenderState();

        private UnculledQuads(ParticleEngine engine) {
            super(engine);
        }

        @Override
        public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float partialTick) {
            // A large or offset quad can remain visible with its center outside the frustum.
            for (SingleQuadParticle particle : this.particles) {
                try {
                    particle.extract(this.state, camera, partialTick);
                } catch (RuntimeException ex) {
                    var report = CrashReport.forThrowable(ex, "Extracting Goety particle quad");
                    report.addCategory("Particle").setDetail("Particle", particle::toString);
                    throw new ReportedException(report);
                }
            }
            return this.state;
        }
    }
}
