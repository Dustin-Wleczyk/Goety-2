package com.Polarice3.Goety.utils;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.SharedConstants;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.storage.ValueInput;

import java.util.List;
import java.util.Optional;

public final class LegacySaveData {
    // Vanilla cannot locate items and effects under Goety's custom save keys.
    private static final int FORGE_DATA_VERSION = 3465;

    private LegacySaveData() {
    }

    public static ItemStack readItem(ValueInput input, String key) {
        return input.read(key, CompoundTag.CODEC)
                .map(tag -> readItem(input, tag)).orElse(ItemStack.EMPTY);
    }

    public static ItemStack readItem(ValueInput input, CompoundTag tag) {
        Tag item = tag.contains("Count") || tag.contains("tag")
                ? DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, tag),
                        FORGE_DATA_VERSION, currentVersion()).getValue()
                : tag;
        return ItemStack.CODEC.parse(input.lookup().createSerializationContext(NbtOps.INSTANCE), item)
                .result().orElse(ItemStack.EMPTY);
    }

    public static void restoreForgeMobData(ValueInput input, Mob mob) {
        // Vanilla does not migrate common equipment and names for unknown mob IDs.
        boolean legacyHands = restoreEquipment(input, mob, "HandItems", "HandDropChances",
                EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND);
        boolean legacyArmor = restoreEquipment(input, mob, "ArmorItems", "ArmorDropChances",
                EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD);
        if (legacyHands || legacyArmor) {
            input.getString("CustomName").ifPresent(name -> {
                try {
                    ComponentSerialization.CODEC.parse(input.lookup().createSerializationContext(JsonOps.INSTANCE),
                            JsonParser.parseString(name)).result().ifPresent(mob::setCustomName);
                } catch (JsonParseException ignored) {
                    // Keep the name already loaded by vanilla for malformed legacy JSON.
                }
            });
        }
    }

    private static boolean restoreEquipment(ValueInput input, Mob mob, String itemsKey, String chancesKey,
                                            EquipmentSlot... slots) {
        var items = input.listOrEmpty(itemsKey, CompoundTag.CODEC).stream().toList();
        if (items.isEmpty()) {
            return false;
        }
        var chances = input.listOrEmpty(chancesKey, Codec.FLOAT).stream().toList();
        for (int index = 0; index < Math.min(slots.length, items.size()); index++) {
            EquipmentSlot slot = slots[index];
            if (!mob.getItemBySlot(slot).isEmpty()) {
                continue;
            }
            ItemStack stack = readItem(input, items.get(index));
            if (!stack.isEmpty()) {
                mob.setItemSlot(slot, stack);
                if (index < chances.size()) {
                    mob.setDropChance(slot, chances.get(index));
                }
            }
        }
        return true;
    }

    public static Optional<ParticleOptions> readParticle(ValueInput input, Tag stored) {
        if (stored == null) {
            return Optional.empty();
        }
        Tag migrated = stored instanceof StringTag
                ? DataFixers.getDataFixer().update(References.PARTICLE, new Dynamic<>(NbtOps.INSTANCE, stored),
                        FORGE_DATA_VERSION, currentVersion()).getValue()
                : stored;
        return ParticleTypes.CODEC.parse(input.lookup().createSerializationContext(NbtOps.INSTANCE), migrated).result();
    }

    public static Optional<MerchantOffers> readMerchantOffers(ValueInput input) {
        return input.read("Offers", CompoundTag.CODEC).map(stored -> {
            var ops = input.lookup().createSerializationContext(NbtOps.INSTANCE);
            MerchantOffers offers = new MerchantOffers();
            for (Tag value : stored.getListOrEmpty("Recipes")) {
                if (value instanceof CompoundTag recipe) {
                    Tag migrated = recipe;
                    if (isForgeTradeItem(recipe.getCompoundOrEmpty("buy"))
                            || isForgeTradeItem(recipe.getCompoundOrEmpty("buyB"))
                            || isForgeTradeItem(recipe.getCompoundOrEmpty("sell"))) {
                        migrated = DataFixers.getDataFixer().update(References.VILLAGER_TRADE,
                                new Dynamic<>(NbtOps.INSTANCE, recipe), FORGE_DATA_VERSION, currentVersion()).getValue();
                    }
                    MerchantOffer.CODEC.parse(ops, migrated).result().ifPresent(offers::add);
                }
            }
            return offers;
        });
    }

    private static boolean isForgeTradeItem(CompoundTag tag) {
        return tag.contains("Count") || tag.contains("tag");
    }

    public static List<MobEffectInstance> readEffects(ValueInput input, String key) {
        return input.listOrEmpty(key, CompoundTag.CODEC).stream()
                .map(effect -> readEffect(input, effect))
                .flatMap(Optional::stream)
                .toList();
    }

    public static Optional<MobEffectInstance> readEffect(ValueInput input, String key) {
        return input.read(key, CompoundTag.CODEC).flatMap(effect -> readEffect(input, effect));
    }

    private static Optional<MobEffectInstance> readEffect(ValueInput input, CompoundTag effect) {
        var ops = input.lookup().createSerializationContext(NbtOps.INSTANCE);
        if (effect.contains("Id") || effect.contains("forge:id")) {
            return upgradeEffect(effect).flatMap(updated -> MobEffectInstance.CODEC.parse(ops, updated).result());
        }
        return MobEffectInstance.CODEC.parse(ops, effect).result();
    }

    private static Optional<Tag> upgradeEffect(CompoundTag effect) {
        CompoundTag wrapper = new CompoundTag();
        wrapper.putString("id", "minecraft:pig");
        ListTag list = new ListTag();
        list.add(effect);
        wrapper.put("ActiveEffects", list);
        Tag updated = DataFixers.getDataFixer().update(References.ENTITY_TREE, new Dynamic<>(NbtOps.INSTANCE, wrapper),
                FORGE_DATA_VERSION, currentVersion()).getValue();
        if (updated instanceof CompoundTag entity) {
            return entity.getList("active_effects").filter(effects -> !effects.isEmpty())
                    .map(effects -> effects.getFirst());
        }
        return Optional.empty();
    }

    private static int currentVersion() {
        return SharedConstants.getCurrentVersion().dataVersion().version();
    }
}
