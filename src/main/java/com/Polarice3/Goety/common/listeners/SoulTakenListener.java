package com.Polarice3.Goety.common.listeners;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.Optional;

public class SoulTakenListener extends SimpleJsonResourceReloadListener<SoulTakenListener.SoulTakenDataType> {
    public static Map<Identifier, SoulTakenDataType> ENTITY_LIST = Map.of();

    public SoulTakenListener() {
        super(SoulTakenDataType.CODEC, FileToIdConverter.json("soul_taken"));
    }

    @Override
    protected void apply(Map<Identifier, SoulTakenDataType> entries, ResourceManager resources, ProfilerFiller profiler) {
        ENTITY_LIST = java.util.Collections.unmodifiableMap(entries);
    }

    public static int getSoulAmount(LivingEntity victim){
        if (victim != null) {
            if (!ENTITY_LIST.isEmpty()) {
                for (SoulTakenDataType dataType : ENTITY_LIST.values()) {
                    boolean flag = false;
                    if (dataType.entityType().isPresent()) {
                        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getValue(dataType.entityType().orElseThrow());
                        if (entityType != null && entityType != EntityTypes.PIG) {
                            flag = victim.getType() == entityType;
                        }
                    } else if (dataType.entityTag().isPresent()) {
                        TagKey<EntityType<?>> tagKey = TagKey.create(BuiltInRegistries.ENTITY_TYPE.key(), dataType.entityTag().orElseThrow());
                        flag = victim.getType().builtInRegistryHolder().is(tagKey);
                    }
                    if (flag) {
                        return dataType.soulAmount();
                    }
                }
            }
        }
        return 0;
    }

    public record SoulTakenDataType(Optional<Identifier> entityType, Optional<Identifier> entityTag, int soulAmount) {
        static final Codec<SoulTakenDataType> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Identifier.CODEC.optionalFieldOf("entity_type").forGetter(SoulTakenDataType::entityType),
                Identifier.CODEC.optionalFieldOf("tag").forGetter(SoulTakenDataType::entityTag),
                Codec.INT.fieldOf("soul_amount").forGetter(SoulTakenDataType::soulAmount)
        ).apply(instance, SoulTakenDataType::new));
    }
}
