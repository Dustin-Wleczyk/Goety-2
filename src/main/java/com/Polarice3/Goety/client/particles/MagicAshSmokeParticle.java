package com.Polarice3.Goety.client.particles;

import com.Polarice3.Goety.utils.ColorUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BaseAshSmokeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public class MagicAshSmokeParticle extends BaseAshSmokeParticle {
    public int colorFrom;
    public int colorTo;
    private final SpriteSet sprites;

    public MagicAshSmokeParticle(ClientLevel clientLevel, double x, double y, double z, double xd, double yd, double zd, int colorFrom, int colorTo, SpriteSet spriteSet) {
        super(clientLevel, x, y, z, 0.1F, 0.1F, 0.1F, xd, yd, zd, 1.0F, spriteSet, 0.3F, 8, -0.1F, true);
        this.sprites = spriteSet;
        ColorUtil colorUtil = new ColorUtil(colorFrom);
        this.rCol = colorUtil.red();
        this.gCol = colorUtil.green();
        this.bCol = colorUtil.blue();
        this.colorFrom = colorFrom;
        this.colorTo = colorTo;
    }

    @Override
    public void tick() {
        this.setSpriteFromAge(this.sprites);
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

            this.xd *= this.friction;
            this.yd *= this.friction;
            this.zd *= this.friction;
            if (this.onGround) {
                this.xd *= 0.7F;
                this.zd *= 0.7F;
            }

        }
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
        float progress = Mth.clamp((this.age + partialTick) / this.lifetime, 0.0F, 1.0F);
        ColorUtil color = new ColorUtil(ARGB.srgbLerp(progress, this.colorFrom, this.colorTo));
        this.rCol = color.red();
        this.gCol = color.green();
        this.bCol = color.blue();
        super.extract(state, camera, partialTick);
    }

    @Override
    protected int getLightCoords(float partialTick) {
        return LightCoordsUtil.FULL_BRIGHT;
    }

    public static class Provider implements ParticleProvider<MagicAshSmokeParticleOption> {
        private final SpriteSet sprite;

        public Provider(SpriteSet spriteSet) {
            this.sprite = spriteSet;
        }

        public Particle createParticle(MagicAshSmokeParticleOption option, ClientLevel clientLevel, double d, double e, double f, double g, double h, double i, RandomSource providerRandom) {
            MagicAshSmokeParticle trailParticle = new MagicAshSmokeParticle(clientLevel, d, e, f, g, h, i, option.getColorFrom(), option.getColorTo(), this.sprite);
            trailParticle.setSprite(this.sprite.get(trailParticle.random));
            return trailParticle;
        }
    }
}
