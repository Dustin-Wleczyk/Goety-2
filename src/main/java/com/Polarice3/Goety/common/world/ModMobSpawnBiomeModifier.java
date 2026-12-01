package com.Polarice3.Goety.common.world;

import net.minecraft.core.RegistryAccess;
import com.Polarice3.Goety.Goety;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * Based of codes by @AlexModGuy
 */
public class ModMobSpawnBiomeModifier implements BiomeModifier {
    private static final DeferredRegister<MapCodec<? extends BiomeModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, Goety.MOD_ID);
    private static final Supplier<MapCodec<? extends BiomeModifier>> SERIALIZER =
            SERIALIZERS.register("mob_spawns", () -> MapCodec.unit(ModMobSpawnBiomeModifier::new));

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }

    public ModMobSpawnBiomeModifier() {
    }

    @Override
    public void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.ADD) {
            ModLevelRegistry.addBiomeSpawns(biome, builder);
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return SERIALIZER.get();
    }
}
