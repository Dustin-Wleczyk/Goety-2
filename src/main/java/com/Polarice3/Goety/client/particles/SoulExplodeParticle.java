package com.Polarice3.Goety.client.particles;

import net.minecraft.util.RandomSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

public class SoulExplodeParticle extends SingleQuadParticle {
    SoulExplodeParticle(ClientLevel p_105733_, double p_105734_, double p_105735_, double p_105736_, double p_105737_, double p_105738_, double p_105739_, SpriteSet sprites) {
        super(p_105733_, p_105734_, p_105735_, p_105736_, sprites.first());
        this.gravity = -0.25F;
        this.friction = 0.85F;
        this.setSize(0.02F, 0.02F);
        this.quadSize *= this.random.nextFloat() * 1.2F + 0.2F;
        this.xd = p_105737_ * (double)0.2F + (Math.random() * 2.0D - 1.0D) * (double)0.02F;
        this.yd = p_105738_ * (double)0.2F + (Math.random() * 2.0D - 1.0D) * (double)0.02F;
        this.zd = p_105739_ * (double)0.2F + (Math.random() * 2.0D - 1.0D) * (double)0.02F;
        this.lifetime = (int)(20.0D / (Math.random() * 0.8D + 0.2D));
    }

    public void tick() {
        super.tick();
    }

    protected Layer getLayer() {
        return Layer.OPAQUE;
    }

    public int getLightCoords(float p_106821_) {
        return 255;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(SpriteSet p_105753_) {
            this.sprite = p_105753_;
        }

        public Particle createParticle(SimpleParticleType p_105764_, ClientLevel p_105765_, double p_105766_, double p_105767_, double p_105768_, double p_105769_, double p_105770_, double p_105771_, RandomSource providerRandom) {
            SoulExplodeParticle bubblecolumnupparticle = new SoulExplodeParticle(p_105765_, p_105766_, p_105767_, p_105768_, p_105769_, p_105770_, p_105771_, this.sprite);
            bubblecolumnupparticle.setSprite(this.sprite.get(bubblecolumnupparticle.random));
            return bubblecolumnupparticle;
        }
    }

    public static class SummonProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public SummonProvider(SpriteSet p_105753_) {
            this.sprite = p_105753_;
        }

        public Particle createParticle(SimpleParticleType p_105764_, ClientLevel p_105765_, double p_105766_, double p_105767_, double p_105768_, double p_105769_, double p_105770_, double p_105771_, RandomSource providerRandom) {
            SoulExplodeParticle bubblecolumnupparticle = new SoulExplodeParticle(p_105765_, p_105766_, p_105767_, p_105768_, p_105769_, p_105770_, p_105771_, this.sprite);
            bubblecolumnupparticle.setSprite(this.sprite.get(bubblecolumnupparticle.random));
            bubblecolumnupparticle.scale(0.5F);
            bubblecolumnupparticle.lifetime = (int)(8.0D / (Math.random() * 0.8D + 0.2D));
            return bubblecolumnupparticle;
        }
    }
}
