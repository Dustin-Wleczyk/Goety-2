package com.Polarice3.Goety.api.entities;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Optional;

public interface GoetyMobLoot {
    Optional<ResourceKey<LootTable>> goety$getDefaultLootTable();
}
