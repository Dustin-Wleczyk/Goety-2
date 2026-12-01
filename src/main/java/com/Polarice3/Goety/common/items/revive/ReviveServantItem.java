package com.Polarice3.Goety.common.items.revive;

import com.mojang.serialization.Dynamic;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class ReviveServantItem extends Item {
    private static final int FORGE_1_20_1_DATA_VERSION = 3465;

    public ReviveServantItem(Properties properties) {
        super(properties);
    }

    public static void setSummon(Entity entity, ItemStack stack) {
        entity.stopRiding();
        entity.ejectPassengers();

        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        output.store("entity", EntityType.CODEC, entity.getType());
        Component name = entity.getCustomName();
        if (name != null) {
            output.putString("name", name.getString());
        }
        entity.save(output);
        NbtUtils.addCurrentDataVersion(output);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put("entity", output.buildResult()));
    }

    @Nullable
    public static Entity getSummon(ItemStack stack, Level level) {
        CompoundTag entityTag = readReviveData(stack).getCompoundOrEmpty("entity");
        if (level instanceof ServerLevel serverLevel) {
            CompoundTag fixedTag = upgradeSavedEntity(entityTag, serverLevel);
            var input = TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), fixedTag);
            return fixedTag.read("id", EntityType.CODEC)
                    .flatMap(type -> EntityType.create(type, input, level, EntitySpawnReason.LOAD)).orElse(null);
        }
        return entityTag.read("entity", EntityType.CODEC)
                .map(type -> type.create(level, EntitySpawnReason.LOAD)).orElse(null);
    }

    private static CompoundTag upgradeSavedEntity(CompoundTag entityTag, ServerLevel level) {
        if (!entityTag.contains("id")) {
            entityTag.getString("entity").ifPresent(id -> entityTag.putString("id", id));
        }
        int currentVersion = SharedConstants.getCurrentVersion().dataVersion().version();
        int savedVersion = NbtUtils.getDataVersion(entityTag, FORGE_1_20_1_DATA_VERSION);
        Identifier savedType = entityTag.read("id", Identifier.CODEC).orElse(null);
        if (savedVersion >= currentVersion || savedType == null) {
            return entityTag;
        }

        CompoundTag fixerInput = entityTag;
        boolean modded = !savedType.getNamespace().equals("minecraft");
        if (modded) {
            if (!BuiltInRegistries.ENTITY_TYPE.containsKey(savedType)) {
                return entityTag;
            }
            // The vanilla fixer has no entity schema for mod IDs. Use its common mob field
            // conversions and restore the original type before the mod reads its own fields.
            fixerInput = entityTag.copy();
            fixerInput.putString("id", "minecraft:zombie");
        }
        var fixed = level.getServer().getFixerUpper().update(References.ENTITY_TREE,
                new Dynamic<>(NbtOps.INSTANCE, fixerInput), savedVersion, currentVersion).getValue();
        if (!(fixed instanceof CompoundTag upgraded)) {
            return entityTag;
        }
        if (modded) {
            upgraded.putString("id", savedType.toString());
        }
        return NbtUtils.addCurrentDataVersion(upgraded);
    }

    protected static void upgradeCapturedEntity(ItemStack stack, ServerLevel level) {
        var captured = readReviveData(stack).getCompound("entity");
        if (captured.isEmpty()) {
            return;
        }
        CompoundTag original = captured.get();
        int savedVersion = NbtUtils.getDataVersion(original, FORGE_1_20_1_DATA_VERSION);
        if (savedVersion >= SharedConstants.getCurrentVersion().dataVersion().version()) {
            return;
        }
        CompoundTag upgraded = upgradeSavedEntity(original, level);
        if (NbtUtils.getDataVersion(upgraded, FORGE_1_20_1_DATA_VERSION) > savedVersion) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put("entity", upgraded));
        }
    }

    public static void setOwnerName(@Nullable LivingEntity entity, ItemStack stack) {
        if (entity != null) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack,
                    tag -> tag.putString("owner_name", entity.getDisplayName().getString()));
        }
    }

    protected static CompoundTag readReviveData(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        CompoundTag itemData = readReviveData(stack);
        itemData.getCompound("entity").ifPresent(entity -> {
            itemData.getString("owner_name").ifPresent(owner -> tooltip.accept(
                    Component.translatable("tooltip.goety.arcaPlayer").append(owner).withStyle(ChatFormatting.GRAY)));
            entity.getString("name").ifPresent(name -> tooltip.accept(
                    Component.translatable("tooltip.goety.customName").append(name).withStyle(ChatFormatting.GRAY)));
        });
    }
}
