package com.Polarice3.Goety.common.world;

import com.Polarice3.Goety.Goety;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.common.world.ModifiableStructureInfo;
import net.neoforged.neoforge.common.world.StructureModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * Based of codes by @AlexModGuy
 */
public class ModMobSpawnStructureModifier implements StructureModifier {
    private static final DeferredRegister<MapCodec<? extends StructureModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.STRUCTURE_MODIFIER_SERIALIZERS, Goety.MOD_ID);
    private static final Supplier<MapCodec<? extends StructureModifier>> SERIALIZER =
            SERIALIZERS.register("mob_structure_spawns", () -> MapCodec.unit(ModMobSpawnStructureModifier::new));

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }

    public ModMobSpawnStructureModifier() {
    }

    @Override
    public void modify(RegistryAccess registries, Holder<Structure> structure, Phase phase, ModifiableStructureInfo.StructureInfo.Builder builder) {
        if (phase == Phase.ADD) {
            ModLevelRegistry.addStructureSpawns(structure, builder);
        }
    }

    @Override
    public MapCodec<? extends StructureModifier> codec() {
        return SERIALIZER.get();
    }
}
