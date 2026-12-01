package com.Polarice3.Goety.utils;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRule;

public final class WorldRules {
    private WorldRules() {
    }

    public static <T> T get(Level level, GameRule<T> rule) {
        return level instanceof ServerLevel serverLevel ? serverLevel.getGameRules().get(rule) : rule.defaultValue();
    }

    public static boolean isDay(Level level) {
        return level.dimensionType().defaultClock().isPresent() && level.getSkyDarken() < 4;
    }
}
