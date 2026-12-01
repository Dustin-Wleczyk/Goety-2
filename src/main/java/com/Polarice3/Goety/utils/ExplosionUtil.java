package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SFungusExplosionPacket;
import com.Polarice3.Goety.common.network.server.SLootingExplosionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

import javax.annotation.Nullable;

public class ExplosionUtil {
    private static int explosionDepth = 0;
    private static final int MAX_EXPLOSION_DEPTH = 8;

    public static @Nullable LootingExplosion lootExplode(Level world, @Nullable Entity source, double x, double y, double z,
                                                         float radius, boolean fire, Explosion.BlockInteraction interaction, LootingExplosion.Mode lootMode) {
        if (!(world instanceof ServerLevel level)) {
            LootingExplosion.playEffects(world, x, y, z, radius, interaction != Explosion.BlockInteraction.KEEP);
            return null;
        }
        var explosion = new LootingExplosion(level, source, new Vec3(x, y, z), radius, fire, interaction, lootMode);
        if (!EventHooks.onExplosionStart(level, explosion)) {
            explosion.explode();
            for (ServerPlayer player : level.getPlayers(candidate -> candidate.distanceToSqr(x, y, z) < 4096.0)) {
                ModNetwork.sendTo(player, new SLootingExplosionPacket(x, y, z, radius, explosion.getHitPlayers().get(player)));
            }
        }
        return explosion;
    }

    public static @Nullable FungusExplosion fungusExplode(Level world, @Nullable Entity source, double x, double y, double z,
                                                          float radius, boolean fire) {
        if (!(world instanceof ServerLevel level)) {
            FungusExplosion.playEffects(world, x, y, z, radius);
            return null;
        }
        var explosion = new FungusExplosion(level, source, new Vec3(x, y, z), radius, fire);
        if (!EventHooks.onExplosionStart(level, explosion)) {
            explosion.explode();
            for (ServerPlayer player : level.getPlayers(candidate -> candidate.distanceToSqr(x, y, z) < 4096.0)) {
                ModNetwork.sendTo(player, new SFungusExplosionPacket(x, y, z, radius, explosion.getHitPlayers().get(player)));
            }
        }
        return explosion;
    }

    public static boolean enterExplosion() {
        if (explosionDepth >= MAX_EXPLOSION_DEPTH) {
            return false;
        }
        explosionDepth++;
        return true;
    }

    public static void exitExplosion() {
        if (explosionDepth > 0) {
            explosionDepth--;
        }
    }
}
