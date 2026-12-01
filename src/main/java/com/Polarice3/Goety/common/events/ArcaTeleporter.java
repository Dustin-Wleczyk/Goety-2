package com.Polarice3.Goety.common.events;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class ArcaTeleporter {
    private ArcaTeleporter() {
    }

    public static @Nullable Entity teleport(Entity entity, ServerLevel destination, Vec3 position) {
        return entity.teleport(new TeleportTransition(destination, position, Vec3.ZERO,
                entity.getYRot(), entity.getXRot(), TeleportTransition.DO_NOTHING));
    }
}
