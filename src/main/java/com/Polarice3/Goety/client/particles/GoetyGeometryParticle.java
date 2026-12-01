package com.Polarice3.Goety.client.particles;

import com.Polarice3.Goety.utils.ColorUtil;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;

abstract class GoetyGeometryParticle extends Particle implements GoetyGeometryParticleGroup.Drawable {
    protected float rCol = 1.0F;
    protected float gCol = 1.0F;
    protected float bCol = 1.0F;
    protected float alpha = 1.0F;
    protected float roll;
    protected float oRoll;

    protected GoetyGeometryParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    protected void setHdrColor(float red, float green, float blue) {
        float[] color = ColorUtil.toLdr(red, green, blue);
        this.setColor(color[0], color[1], color[2]);
    }

    protected void setColor(float red, float green, float blue) {
        this.rCol = red;
        this.gCol = green;
        this.bCol = blue;
    }

}
