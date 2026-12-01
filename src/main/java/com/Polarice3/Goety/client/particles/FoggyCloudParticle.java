package com.Polarice3.Goety.client.particles;

import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.util.RandomSource;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Based on Iron's Fog Particle: <a href="https://github.com/iron431/irons-spells-n-spellbooks/blob/1.19.2/src/main/java/io/redspace/ironsspellbooks/particle/FogParticle.java">...</a>
 */
public class FoggyCloudParticle extends GroundCircleParticle{
    private final int speed;

    public FoggyCloudParticle(ClientLevel pLevel, double pX, double pY, double pZ, double xd, double yd, double zd, FoggyCloudParticleOption options, SpriteSet sprites) {
        super(pLevel, pX, pY, pZ, 0, 0, 0, sprites);
        float magnitude = 0.3F;
        this.xd = xd + (Math.random() * 2.0D - 1.0D) * magnitude;
        this.yd = yd + (Math.random() * 2.0D - 1.0D) * magnitude;
        this.zd = zd + (Math.random() * 2.0D - 1.0D) * magnitude;
        double d0 = (Math.random() + Math.random() + 1.0D) * magnitude * 0.3F;
        double d1 = Math.sqrt(this.xd * this.xd + this.yd * this.yd + this.zd * this.zd);
        this.xd = (this.xd / d1 * d0 * magnitude) * 2.0F;
        this.yd = this.yd / d1 * d0 * magnitude + magnitude * 0.25F;
        this.zd = (this.zd / d1 * d0 * magnitude) * 2.0F;

        this.quadSize = options.getSize();
        this.lifetime = pLevel.getRandom().nextIntBetweenInclusive(40, 60);
        this.gravity = options.hasGravity() ? 0.1F : 0.0F;
        this.speed = options.getSpeed();

        float f = random.nextFloat() * 0.14F + 0.85F;
        this.rCol = options.getRed() * f;
        this.gCol = options.getGreen() * f;
        this.bCol = options.getBlue() * f;
        this.friction = 1;
    }

    @Override
    public float getQuadSize(float pScaleFactor) {
        return this.quadSize * (1.0F + Mth.clamp((this.age + pScaleFactor) / (float) this.lifetime * 0.75F, 0.0F, 1.0F)) * Mth.clamp(this.age / 5.0F, 0, 1);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.age++;
        this.age += this.speed;
        if (this.age >= this.lifetime) {
            this.remove();
        } else {
            if (this.gravity > 0.0F) {
                this.yd -= 0.04D * (double) this.gravity;
            }
            this.move(this.xd, this.yd, this.zd);
            this.xd *= 0.94F;
            this.yd *= 0.85F;
            this.zd *= 0.94F;
        }
    }

    private float noise(float offset) {
        return 10.0F * Mth.sin(offset * 0.01F);
    }

    @Override
    public void extract(QuadParticleRenderState p_233985_, Camera p_233986_, float p_233987_) {
        this.alpha = 1.0F - Mth.clamp(((float) this.age + p_233987_) / (float) this.lifetime, 0.0F, 1.0F);
        super.extract(p_233985_, p_233986_, p_233987_);
    }

    @Override
    protected Vec3 visualOffset(float partialTick) {
        Vec3 wiggle = new Vec3(noise((float)(this.age + this.x)), noise((float)(this.age - this.x)),
                noise((float)(this.age + this.z))).scale(0.02F);
        return new Vec3(wiggle.x, 0.08F + this.alpha * 0.125F, wiggle.z);
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Override
    protected int getLightCoords(float pPartialTick) {
        BlockPos blockpos = BlockPos.containing(this.x, this.y, this.z).above();
        return this.level.hasChunkAt(blockpos) ? LightCoordsUtil.getLightCoords(this.level, blockpos) : 0;
    }

    public static class Provider implements ParticleProvider<FoggyCloudParticleOption> {
        private final SpriteSet sprite;

        public Provider(SpriteSet pSprite) {
            this.sprite = pSprite;
        }

        public Particle createParticle(FoggyCloudParticleOption options, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, RandomSource providerRandom) {
            FoggyCloudParticle foggyCloudParticle = new FoggyCloudParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, options, this.sprite);
            foggyCloudParticle.setSprite(this.sprite.get(foggyCloudParticle.random));
            foggyCloudParticle.setAlpha(1.0F);
            return foggyCloudParticle;
        }
    }
}
