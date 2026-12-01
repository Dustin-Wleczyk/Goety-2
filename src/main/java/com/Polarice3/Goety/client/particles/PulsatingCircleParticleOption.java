package com.Polarice3.Goety.client.particles;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.Locale;

public record PulsatingCircleParticleOption(float size) implements ParticleOptions {
   public static final MapCodec<PulsatingCircleParticleOption> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
           Codec.FLOAT.fieldOf("size").forGetter(d -> d.size)
   ).apply(instance, PulsatingCircleParticleOption::new));


    static final StreamCodec<RegistryFriendlyByteBuf, PulsatingCircleParticleOption> STREAM_CODEC =
            StreamCodec.ofMember(PulsatingCircleParticleOption::writeToNetwork, PulsatingCircleParticleOption::readFromNetwork);

    private static PulsatingCircleParticleOption readFromNetwork(RegistryFriendlyByteBuf p_235965_) {
        return new PulsatingCircleParticleOption(p_235965_.readFloat());
    }

   public void writeToNetwork(RegistryFriendlyByteBuf p_235956_) {
      p_235956_.writeFloat(this.size);
   }

   public String writeToString() {
      return String.format(Locale.ROOT, "%s %.2f",
              BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()), this.size);
   }

   public ParticleType<PulsatingCircleParticleOption> getType() {
      return ModParticleTypes.MINE_PULSE.get();
   }
}