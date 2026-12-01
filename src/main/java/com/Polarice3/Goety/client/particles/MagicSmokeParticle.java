package com.Polarice3.Goety.client.particles;

import com.Polarice3.Goety.utils.ColorUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.particle.*;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public class MagicSmokeParticle extends SingleQuadParticle {
    public int colorFrom;
    public int colorTo;

    public MagicSmokeParticle(ClientLevel clientLevel, double x, double y, double z, double xd, double yd, double zd, int colorFrom, int colorTo, int duration, float size, float gravity, SpriteSet sprites) {
        super(clientLevel, x, y, z, xd, yd, zd, sprites.first());
        this.friction = 0.96F;
        this.gravity = gravity;
        this.speedUpWhenYMotionIsBlocked = true;
        this.xd = xd == 0.0D ? (this.random.nextDouble() * 2 - 1) / 10 : xd;
        this.yd = yd == 0.0D ? 0.1D + this.random.nextDouble() / 10 : yd;
        this.zd = zd == 0.0D ? (this.random.nextDouble() * 2 - 1) / 10 : zd;
        this.xd *= 0.5F;
        this.zd *= 0.5F;
        ColorUtil colorUtil = new ColorUtil(colorFrom);
        this.rCol = colorUtil.red();
        this.gCol = colorUtil.green();
        this.bCol = colorUtil.blue();
        this.colorFrom = colorFrom;
        this.colorTo = colorTo;
        this.quadSize = size;
        this.lifetime = duration;
        this.hasPhysics = true;
    }

    protected Layer getLayer() {
        return Layer.OPAQUE;
    }

    public float getQuadSize(float p_105642_) {
        return this.quadSize * Mth.clamp(((float)this.age + p_105642_) / (float)this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        ++this.age;
        if (this.age >= this.lifetime) {
            this.remove();
        } else {
            this.yd -= 0.04D * (double)this.gravity;
            this.move(this.xd, this.yd, this.zd);
            if (this.speedUpWhenYMotionIsBlocked && this.y == this.yo) {
                this.xd *= 1.1D;
                this.zd *= 1.1D;
            }

            this.xd *= (double)this.friction;
            this.yd *= (double)this.friction;
            this.zd *= (double)this.friction;
            if (this.onGround) {
                this.xd *= (double)0.7F;
                this.zd *= (double)0.7F;
            }
        }
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
        float lerp = Mth.clamp((this.age + partialTick) / this.lifetime, 0.0F, 1.0F);
        int newColor = ARGB.srgbLerp(lerp, this.colorFrom, this.colorTo);
        ColorUtil colorUtil = new ColorUtil(newColor);
        this.rCol = colorUtil.red();
        this.gCol = colorUtil.green();
        this.bCol = colorUtil.blue();
        super.extract(state, camera, partialTick);
    }

    @Override
    public int getLightCoords(float f) {
        return LightCoordsUtil.FULL_BRIGHT;
    }

    public static class Provider implements ParticleProvider<MagicSmokeParticleOption> {
        private final SpriteSet sprite;

        public Provider(SpriteSet spriteSet) {
            this.sprite = spriteSet;
        }

        public Particle createParticle(MagicSmokeParticleOption option, ClientLevel clientLevel, double d, double e, double f, double g, double h, double i, RandomSource providerRandom) {
            MagicSmokeParticle trailParticle = new MagicSmokeParticle(clientLevel, d, e, f, g, h, i, option.getColorFrom(), option.getColorTo(), option.getDuration(), option.getSize(), option.getGravity(), this.sprite);
            trailParticle.setSprite(this.sprite.get(trailParticle.random));
            return trailParticle;
        }
    }
}
