package com.Polarice3.Goety.utils;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Lists;
import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public final class BrewPotionData {
    private static final int LEGACY_VERSION = 3465;
    private static final List<String> LEGACY_FIELDS = List.of("Potion", "CustomPotionColor", "CustomPotionEffects", "custom_potion_effects");
    private static final LoadingCache<CustomData, PotionContents> LEGACY_CONTENTS = CacheBuilder.newBuilder()
            .maximumSize(128).build(CacheLoader.from(data -> decodeLegacy(data.copyTag())));

    private BrewPotionData() {
    }

    public static PotionContents contents(ItemStack stack) {
        var contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents != null) {
            return contents;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && LEGACY_FIELDS.stream().anyMatch(data::contains)
                ? LEGACY_CONTENTS.getUnchecked(data) : PotionContents.EMPTY;
    }

    public static boolean hasWaterBase(ItemStack stack) {
        return contents(stack).potion().filter(Potions.WATER::equals).isPresent();
    }

    public static boolean hasInstantBase(ItemStack stack) {
        return contents(stack).potion().map(holder -> holder.value().hasInstantEffects()).orElse(false);
    }

    public static List<MobEffectInstance> effects(ItemStack stack) {
        return Lists.newArrayList(contents(stack).getAllEffects());
    }

    public static List<MobEffectInstance> customEffects(ItemStack stack) {
        return contents(stack).customEffects();
    }

    public static Optional<Integer> customColor(ItemStack stack) {
        return contents(stack).customColor();
    }

    public static int color(ItemStack stack) {
        return contents(stack).getColor();
    }

    public static void applyInstant(MobEffectInstance effect, @Nullable Entity source, @Nullable Entity indirectSource,
                                    LivingEntity target, double scale) {
        if (target.level() instanceof ServerLevel level) {
            effect.getEffect().value().applyInstantaneousEffect(level, source, indirectSource, target, effect.getAmplifier(), scale);
        }
    }

    public static void appendEffects(ItemStack stack, Collection<MobEffectInstance> effects) {
        if (!effects.isEmpty()) {
            var current = contents(stack);
            var combined = new ArrayList<>(current.customEffects());
            effects.forEach(effect -> combined.add(new MobEffectInstance(effect)));
            setContents(stack, new PotionContents(current.potion(), current.customColor(), List.copyOf(combined), current.customName()));
        }
    }

    public static void setCustomColor(ItemStack stack, int color) {
        var current = contents(stack);
        setContents(stack, new PotionContents(current.potion(), Optional.of(color), List.copyOf(current.customEffects()), current.customName()));
    }

    public static int effectColor(Optional<Holder<Potion>> base, Collection<MobEffectInstance> effects) {
        return new PotionContents(base, Optional.empty(), List.copyOf(effects), Optional.empty()).getColor();
    }

    public static List<MobEffectInstance> baseEffects(Optional<Holder<Potion>> base) {
        return base.map(potion -> potion.value().getEffects()).orElseGet(List::of);
    }

    public static Optional<MobEffectInstance> decodeEffect(Tag tag) {
        var result = MobEffectInstance.CODEC.parse(NbtOps.INSTANCE, tag).result();
        if (result.isPresent() || !(tag instanceof CompoundTag legacy) || !legacy.contains("Id") && !legacy.contains("forge:id")) {
            return result;
        }
        var effectList = new ListTag();
        effectList.add(legacy);
        var potionTag = new CompoundTag();
        potionTag.put("CustomPotionEffects", effectList);
        return decodeLegacy(potionTag).customEffects().stream().findFirst();
    }

    private static void setContents(ItemStack stack, PotionContents contents) {
        stack.set(DataComponents.POTION_CONTENTS, contents);
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null && LEGACY_FIELDS.stream().anyMatch(data::contains)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> LEGACY_FIELDS.forEach(tag::remove));
        }
    }

    private static PotionContents decodeLegacy(CompoundTag saved) {
        // The vanilla fixer only recognizes its own potion items, so supply a potion wrapper for Goety's legacy fields.
        CompoundTag potionTag = new CompoundTag();
        for (String key : LEGACY_FIELDS) {
            Tag value = saved.get(key);
            if (value != null) {
                potionTag.put(key, value.copy());
            }
        }
        var wrapper = new CompoundTag();
        wrapper.putString("id", "minecraft:potion");
        wrapper.putByte("Count", (byte)1);
        wrapper.put("tag", potionTag);
        int version = SharedConstants.getCurrentVersion().dataVersion().version();
        Tag fixed = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, wrapper), LEGACY_VERSION, version).getValue();
        return fixed instanceof CompoundTag item ? item.getCompoundOrEmpty("components").read("minecraft:potion_contents", PotionContents.CODEC)
                .orElse(PotionContents.EMPTY) : PotionContents.EMPTY;
    }
}
