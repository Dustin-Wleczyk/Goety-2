package com.Polarice3.Goety.client.particles;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;

/**
 * Based on AbstractTrailParticle code from L_Ender's Cataclysm:<a href="https://github.com/lender544/new1.20.1/blob/master/src/main/java/com/github/L_Ender/cataclysm/client/particle/AbstractTrailParticle.java">...</a>;
 */
public abstract class WindTrailParticle extends Particle implements GoetyGeometryParticleGroup.Drawable {
    private final float red;
    private final float green;
    private final float blue;
    public final Vec3[] trailPositions = new Vec3[64];
    public int trailPointer = -1;
    public float trailA = 1.0F;

    public WindTrailParticle(ClientLevel world, double x, double y, double z, double xd, double yd, double zd, float red, float green, float blue) {
        super(world, x, y, z);
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.red = red;
        this.green = green;
        this.blue = blue;
    }

    public void tick() {
        this.trail();
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.xd *= 0.99D;
        this.yd *= 0.99D;
        this.zd *= 0.99D;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.move(this.xd, this.yd, this.zd);
            this.yd -= (double)this.gravity;
        }
    }

    public void trail() {
        Vec3 trailAt = new Vec3(this.x, this.y, this.z);
        if (this.trailPointer == -1) {
            Arrays.fill(this.trailPositions, trailAt);
        }

        if (++this.trailPointer == this.trailPositions.length) {
            this.trailPointer = 0;
        }

        this.trailPositions[this.trailPointer] = trailAt;
    }

    @Override
    public void render(VertexConsumer vertices, Camera camera, float partialTick) {
        if (this.trailPointer < 0) {
            return;
        }
        Vec3 origin = camera.position();
        Vec3 start = new Vec3(Mth.lerp(partialTick, this.xo, this.x),
                Mth.lerp(partialTick, this.yo, this.y), Mth.lerp(partialTick, this.zo, this.z)).subtract(origin);
        Vec3 top = new Vec3(0.0, this.getTrailHeight() / 2.0, 0.0).zRot(-camera.xRot() * Mth.DEG_TO_RAD);
        int samples = this.sampleSize();
        int step = this.sampleStep();
        int light = this.getLightCoords(partialTick);
        int color = ARGB.colorFromFloat(Mth.clamp(this.trailA, 0.0F, 1.0F), this.red, this.green, this.blue);
        for (int index = 0; index < samples; index++) {
            Vec3 end = this.getTrailPosition(index * step, partialTick).subtract(origin);
            float u0 = (float) index / samples;
            float u1 = (float) (index + 1) / samples;
            vertex(vertices, start.subtract(top), u0, 1.0F, color, light);
            vertex(vertices, end.subtract(top), u1, 1.0F, color, light);
            vertex(vertices, end.add(top), u1, 0.0F, color, light);
            vertex(vertices, start.add(top), u0, 0.0F, color, light);
            start = end;
        }
    }

    private static void vertex(VertexConsumer vertices, Vec3 point, float u, float v, int color, int light) {
        vertices.addVertex((float) point.x, (float) point.y, (float) point.z).setColor(color).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
    }

    public float getTrailHeight() {
        return 0.5F;
    }

    public int sampleSize() {
        return 1;
    }

    public int sampleStep() {
        return 1;
    }

    public Vec3 getTrailPosition(int pointer, float partialTick) {
        if (this.removed) {
            partialTick = 1.0F;
        }

        int i = this.trailPointer - pointer & 63;
        int j = this.trailPointer - pointer - 1 & 63;
        Vec3 d0 = this.trailPositions[j];
        Vec3 d1 = this.trailPositions[i].subtract(d0);
        return d0.add(d1.scale(partialTick));
    }

    @Override
    public boolean shouldCull() {
        return false;
    }

    @Override
    public ParticleRenderType getGroup() {
        return GoetyGeometryParticleGroup.WIND_TRAIL;
    }
}
