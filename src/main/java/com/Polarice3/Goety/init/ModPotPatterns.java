package com.Polarice3.Goety.init;

import com.Polarice3.Goety.Goety;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;

public final class ModPotPatterns {
    public static final ResourceKey<DecoratedPotPattern> CROSS = key("cross_pottery_pattern");
    public static final ResourceKey<DecoratedPotPattern> DEAD = key("dead_pottery_pattern");
    public static final ResourceKey<DecoratedPotPattern> HAUNT = key("haunt_pottery_pattern");
    public static final ResourceKey<DecoratedPotPattern> NIGHT = key("night_pottery_pattern");
    public static final ResourceKey<DecoratedPotPattern> SOUL = key("soul_pottery_pattern");

    private static ResourceKey<DecoratedPotPattern> key(String path) {
        return ResourceKey.create(Registries.DECORATED_POT_PATTERN, Goety.location(path));
    }

    private ModPotPatterns() {
    }
}
