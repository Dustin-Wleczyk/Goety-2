package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class FungusExplosion extends GoetyExplosion {
    public FungusExplosion(ServerLevel level, @Nullable Entity source, Vec3 center, float radius, boolean fire) {
        super(level, source, center, radius, fire, BlockInteraction.KEEP, null);
    }

    @Override
    protected boolean canAffect(Entity entity) {
        return entity instanceof LivingEntity;
    }

    public static void playEffects(Level level, double x, double y, double z, float radius) {
        var random = level.getRandom();
        level.playLocalSound(x, y, z, ModSounds.BLAST_FUNGUS_EXPLODE.get(), SoundSource.BLOCKS,
                4.0F, (1.0F + (random.nextFloat() - random.nextFloat()) * 0.2F) * 0.7F, false);
        level.addParticle(radius > 2.0F ? ModParticleTypes.FUNGUS_EXPLOSION_EMITTER.get() : ModParticleTypes.FUNGUS_EXPLOSION.get(),
                x, y, z, 1.0, 0.0, 0.0);
    }
}
