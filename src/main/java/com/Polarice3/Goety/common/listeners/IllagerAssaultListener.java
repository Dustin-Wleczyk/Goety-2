package com.Polarice3.Goety.common.listeners;

import com.Polarice3.Goety.common.events.IllagerSpawner.IllagerDataType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;
import java.util.Optional;

public class IllagerAssaultListener extends SimpleJsonResourceReloadListener<IllagerAssaultListener.Entry> {
    public static Map<Identifier, IllagerDataType> ILLAGER_LIST = Map.of();

    public IllagerAssaultListener() {
        super(Entry.CODEC, FileToIdConverter.json("illager_assault"));
    }

    @Override
    protected void apply(Map<Identifier, Entry> entries, ResourceManager resources, ProfilerFiller profiler) {
        var raids = new java.util.HashMap<Identifier, IllagerDataType>();
        entries.forEach((id, entry) -> {
            SpawnData data = entry.data();
            Mount mount = data.mount().orElse(null);
            Identifier mountType = mount != null && BuiltInRegistries.ENTITY_TYPE.containsKey(mount.type())
                    ? mount.type() : null;
            raids.put(id, new IllagerDataType(entry.raider(), data.threshold(), data.max(), data.extra(),
                    data.chance(), mountType, mount == null ? 0.0F : mount.chance()));
        });
        ILLAGER_LIST = java.util.Collections.unmodifiableMap(raids);
    }

    record Entry(Identifier raider, SpawnData data) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Identifier.CODEC.fieldOf("entity_type").forGetter(Entry::raider),
                SpawnData.CODEC.fieldOf("registry").forGetter(Entry::data)
        ).apply(instance, Entry::new));
    }

    record SpawnData(float threshold, int max, int extra, float chance, Optional<Mount> mount) {
        static final Codec<SpawnData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.FLOAT.fieldOf("threshold_times").forGetter(SpawnData::threshold),
                Codec.INT.fieldOf("max").forGetter(SpawnData::max),
                Codec.INT.fieldOf("extra").forGetter(SpawnData::extra),
                Codec.FLOAT.fieldOf("chance").forGetter(SpawnData::chance),
                Mount.CODEC.optionalFieldOf("riding").forGetter(SpawnData::mount)
        ).apply(instance, SpawnData::new));
    }

    record Mount(Identifier type, float chance) {
        static final Codec<Mount> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Identifier.CODEC.fieldOf("mount_type").forGetter(Mount::type),
                Codec.FLOAT.fieldOf("ride_chance").forGetter(Mount::chance)
        ).apply(instance, Mount::new));
    }
}
