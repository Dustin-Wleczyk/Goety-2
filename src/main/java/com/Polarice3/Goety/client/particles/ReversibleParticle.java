package com.Polarice3.Goety.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public abstract class ReversibleParticle extends SingleQuadParticle {
    public boolean reversed;

    protected ReversibleParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
    }

    protected ReversibleParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd,
                                 TextureAtlasSprite sprite) {
        super(level, x, y, z, xd, yd, zd, sprite);
    }

    @Override
    protected float getU0() {
        return this.reversed ? super.getU1() : super.getU0();
    }

    @Override
    protected float getU1() {
        return this.reversed ? super.getU0() : super.getU1();
    }
}
