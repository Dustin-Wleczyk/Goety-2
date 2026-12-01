package com.Polarice3.Goety.client.particles;

import com.Polarice3.Goety.utils.Easing;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.RandomSource;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class GodRayParticle extends GoetyGeometryParticle {
    private final float halfLife;

    public GodRayParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z);
        this.lifetime = 15;
        this.halfLife = lifetime / 2.0F;
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.xd = 0.0D;
        this.yd = 0.0D;
        this.zd = 0.0D;
        this.alpha = 0.0F;
        // don't be too shiny
        this.rCol = (float) xSpeed * 0.3F;
        this.gCol = (float) ySpeed * 0.3F;
        this.bCol = (float) zSpeed * 0.3F;
    }

    @Override
    public void tick() {
        super.tick();
        float agePercent = (float) this.age / this.lifetime;
        if (agePercent <= 0.2F) {
            float t = agePercent / 0.2F;
            this.alpha = t * t * (3.0F - 2.0F * t);
        } else if (agePercent >= 0.7F) {
            float t = (agePercent - 0.7F) / 0.3F;
            this.alpha = 1.0F - (t * t * (3.0F - 2.0F * t));
        } else {
            this.alpha = 1.0F;
        }
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        Vec3 camPos = camera.position();
        PoseStack stack = new PoseStack();
        stack.pushPose();
        stack.translate(x - camPos.x, y - camPos.y, z - camPos.z);
        float smoothAge = (age + partialTicks);
        PoseStack.Pose pose = stack.last();
        if (smoothAge < lifetime) {
            float flashProgress = Easing.IN_OUT_SINE.calculate(1 - Math.abs(smoothAge - halfLife) / halfLife);
            float flashDistFromCenter = Mth.lerp(flashProgress, smoothAge < halfLife ? 0.75f : 0.9f, 0.65f);
            float flashHeight = 2.5f * flashProgress;

            int baseColor = ARGB.color(Math.round(Mth.lerp(flashProgress, 0.5F, 1.0F) * 255), Math.round(rCol * 255), Math.round(gCol * 255), Math.round(bCol * 255));
            int topColor = ARGB.color(0, Math.round(rCol * 255), Math.round(gCol * 255), Math.round(bCol * 255));

            buffer.addVertex(pose.pose(), -flashDistFromCenter, 0, -flashDistFromCenter).setColor(baseColor);
            buffer.addVertex(pose.pose(), -flashDistFromCenter, 0, flashDistFromCenter).setColor(baseColor);
            buffer.addVertex(pose.pose(), -flashDistFromCenter, flashHeight, flashDistFromCenter).setColor(topColor);
            buffer.addVertex(pose.pose(), -flashDistFromCenter, flashHeight, -flashDistFromCenter).setColor(topColor);

            buffer.addVertex(pose.pose(), -flashDistFromCenter, 0, -flashDistFromCenter).setColor(baseColor);
            buffer.addVertex(pose.pose(), flashDistFromCenter, 0, -flashDistFromCenter).setColor(baseColor);
            buffer.addVertex(pose.pose(), flashDistFromCenter, flashHeight, -flashDistFromCenter).setColor(topColor);
            buffer.addVertex(pose.pose(), -flashDistFromCenter, flashHeight, -flashDistFromCenter).setColor(topColor);

            buffer.addVertex(pose.pose(), flashDistFromCenter, 0, -flashDistFromCenter).setColor(baseColor);
            buffer.addVertex(pose.pose(), flashDistFromCenter, 0, flashDistFromCenter).setColor(baseColor);
            buffer.addVertex(pose.pose(), flashDistFromCenter, flashHeight, flashDistFromCenter).setColor(topColor);
            buffer.addVertex(pose.pose(), flashDistFromCenter, flashHeight, -flashDistFromCenter).setColor(topColor);

            buffer.addVertex(pose.pose(), -flashDistFromCenter, 0, flashDistFromCenter).setColor(baseColor);
            buffer.addVertex(pose.pose(), flashDistFromCenter, 0, flashDistFromCenter).setColor(baseColor);
            buffer.addVertex(pose.pose(), flashDistFromCenter, flashHeight, flashDistFromCenter).setColor(topColor);
            buffer.addVertex(pose.pose(), -flashDistFromCenter, flashHeight, flashDistFromCenter).setColor(topColor);
        }
        stack.popPose();
    }

    @Override
    public boolean shouldCull() {
        return false;
    }

    @Override
    public ParticleRenderType getGroup() {
        return GoetyGeometryParticleGroup.GOD_RAY;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource providerRandom) {
            GodRayParticle particle = new GodRayParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
            return particle;
        }
    }
}
