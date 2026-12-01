package com.Polarice3.Goety.client.particles;

import net.minecraft.util.RandomSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import org.jetbrains.annotations.Nullable;

public class SpirallingParticle extends SingleQuadParticle {
    private final float rotSpeed;

    public SpirallingParticle(ClientLevel p_106610_, double p_106611_, double p_106612_, double p_106613_, float size, float red, float green, float blue, int life, SpriteSet p_106617_) {
        super(p_106610_, p_106611_, p_106612_, p_106613_, p_106617_.first());
        this.xd = 0.0F;
        this.yd = 0.0F;
        this.zd = 0.0F;
        this.rCol = red;
        this.gCol = green;
        this.bCol = blue;
        this.hasPhysics = false;
        this.quadSize = size;
        this.lifetime = life;
        this.setSpriteFromAge(p_106617_);
        this.rotSpeed = -(1.0F / life);
        this.roll = life;
    }

    @Override
    public float getQuadSize(float partialTicks) {
        return this.quadSize * (this.lifetime - this.age + 1.0F) / (float) this.lifetime;
    }

    public int getLightCoords(final float partialTicks) {
        return 240;
    }

    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (++this.age >= this.lifetime) {
            this.remove();
        }
        this.oRoll = this.roll;
        this.roll += (float)Math.PI * this.rotSpeed * 2.0F;
    }

    @Override
    protected Layer getLayer() {
        return GoetyParticleLayers.ADDITIVE;
    }

    public static class Provider implements ParticleProvider<SpirallingParticleOption> {
        private final SpriteSet sprite;

        public Provider(SpriteSet p_106884_) {
            this.sprite = p_106884_;
        }

        @Nullable
        @Override
        public Particle createParticle(SpirallingParticleOption p_107421_, ClientLevel p_107422_, double p_107423_, double p_107424_, double p_107425_, double p_107426_, double p_107427_, double p_107428_, RandomSource providerRandom) {
            return new SpirallingParticle(p_107422_, p_107423_, p_107424_, p_107425_, p_107421_.size, p_107421_.r, p_107421_.g, p_107421_.b, p_107421_.life, this.sprite);
        }
    }
}
