package com.Polarice3.Goety.client.particles;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.util.function.Consumer;

public abstract class GroundCircleParticle extends SingleQuadParticle {
    protected GroundCircleParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z, sprites.first());
    }

    protected GroundCircleParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, SpriteSet sprites) {
        super(level, x, y, z, xd, yd, zd, sprites.first());
    }

    @Override
    public ParticleRenderType getGroup() {
        return GoetyParticleGroups.UNCULLED_QUADS;
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
        float spin = Mth.lerp(partialTick, this.oRoll, this.roll);
        this.extractRotatedParticle(state, camera, partialTick, rotation -> rotation.rotationX(-Mth.HALF_PI).rotateZ(spin));
        this.extractRotatedParticle(state, camera, partialTick, rotation -> rotation.rotationYXZ(-Mth.PI, Mth.HALF_PI, 0.0F).rotateZ(-spin));
    }

    protected void extractRotatedParticle(QuadParticleRenderState state, Camera camera, float partialTick, Consumer<Quaternionf> rotation) {
        Vec3 offset = this.visualOffset(partialTick);
        Vec3 cameraPos = camera.position();
        float x = (float)(Mth.lerp(partialTick, this.xo, this.x) - cameraPos.x + offset.x);
        float y = (float)(Mth.lerp(partialTick, this.yo, this.y) - cameraPos.y + offset.y);
        float z = (float)(Mth.lerp(partialTick, this.zo, this.z) - cameraPos.z + offset.z);
        Quaternionf orientation = new Quaternionf();
        rotation.accept(orientation);
        this.extractRotatedQuad(state, orientation, x, y, z, partialTick);
    }

    protected Vec3 visualOffset(float partialTick) {
        return Vec3.ZERO;
    }
}
