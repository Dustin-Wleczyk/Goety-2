package com.Polarice3.Goety.client.particles;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import org.joml.Vector3fc;

public class DustCloudParticleOption implements ParticleOptions {
    public static final MapCodec<DustCloudParticleOption> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ExtraCodecs.VECTOR3F.fieldOf("color").forGetter(DustCloudParticleOption::getColor),
            Codec.FLOAT.fieldOf("scale").forGetter(DustCloudParticleOption::getScale)
    ).apply(instance, DustCloudParticleOption::new));

    static final StreamCodec<RegistryFriendlyByteBuf, DustCloudParticleOption> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VECTOR3F, DustCloudParticleOption::getColor,
            ByteBufCodecs.FLOAT, DustCloudParticleOption::getScale,
            DustCloudParticleOption::new
    );

    private final Vector3fc color;
    private final float scale;

    public DustCloudParticleOption(Vector3fc color, float scale) {
        this.color = color;
        this.scale = Mth.clamp(scale, 0.01F, 4.0F);
    }

    @Override
    public ParticleType<DustCloudParticleOption> getType() {
        return ModParticleTypes.DUST_CLOUD.get();
    }

    public Vector3fc getColor() {
        return this.color;
    }

    public float getScale() {
        return this.scale;
    }
}
