package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.common.blocks.entities.ArcaBlockEntity;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;

public class ArcaCompassItem extends Item {
    public static final String TAG_PLAYER = "TrackedPlayer";
    public static final String TAG_PLAYER_NAME = "TrackedPlayerName";
    public static final String TAG_ARCA_POS = "ArcaPos";
    public static final String TAG_ARCA_DIMENSION = "ArcaDimension";
    public static final String TAG_ARCA_TRACKED = "ArcaTracked";

    public ArcaCompassItem(Properties properties) {
        super(properties.fireResistant());
    }

    private static CompoundTag trackingData(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static Optional<GlobalPos> legacyTarget(CompoundTag tag) {
        var pos = tag.read(TAG_ARCA_POS, BlockPos.CODEC).or(() -> tag.getCompound(TAG_ARCA_POS)
                .filter(value -> value.contains("X") && value.contains("Y") && value.contains("Z"))
                .map(value -> new BlockPos(value.getIntOr("X", 0), value.getIntOr("Y", 0), value.getIntOr("Z", 0))));
        return tag.read(TAG_ARCA_DIMENSION, Level.RESOURCE_KEY_CODEC)
                .flatMap(dimension -> pos.map(position -> GlobalPos.of(dimension, position)));
    }

    private static Optional<GlobalPos> target(ItemStack stack, CompoundTag tag) {
        LodestoneTracker tracker = stack.get(DataComponents.LODESTONE_TRACKER);
        return tracker == null ? legacyTarget(tag) : tracker.target();
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return trackingData(stack).contains(TAG_PLAYER) || super.isFoil(stack);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        CompoundTag tag = trackingData(stack);
        if (!entity.isAlive()) {
            stack.remove(DataComponents.LODESTONE_TRACKER);
            if (tag.contains(TAG_PLAYER) || tag.contains(TAG_PLAYER_NAME) || tag.contains(TAG_ARCA_POS)) {
                CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> {
                    data.remove(TAG_PLAYER);
                    data.remove(TAG_PLAYER_NAME);
                    data.remove(TAG_ARCA_POS);
                    data.remove(TAG_ARCA_DIMENSION);
                    data.remove(TAG_ARCA_TRACKED);
                });
            }
            return;
        }

        var trackedPlayer = tag.read(TAG_PLAYER, UUIDUtil.CODEC);
        var previousTarget = target(stack, tag);
        var nextTarget = previousTarget;
        boolean legacyTracked = tag.getBooleanOr(TAG_ARCA_TRACKED, true);
        if (trackedPlayer.isPresent()) {
            Player player = level.getPlayerByUUID(trackedPlayer.get());
            if (player != null) {
                if (nextTarget.isEmpty()) {
                    var pos = SEHelper.getArcaBlock(player);
                    var dimension = SEHelper.getArcaDimension(player);
                    if (pos != null && dimension != null) {
                        nextTarget = Optional.of(GlobalPos.of(dimension, pos));
                    }
                }
                if (legacyTracked) {
                    nextTarget = nextTarget.filter(pos -> !pos.dimension().equals(level.dimension())
                            || (level.isInWorldBounds(pos.pos()) && level.getBlockEntity(pos.pos()) instanceof ArcaBlockEntity));
                }
            }
        }
        if (tag.contains(TAG_ARCA_POS) || tag.contains(TAG_ARCA_DIMENSION)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> {
                data.remove(TAG_ARCA_POS);
                data.remove(TAG_ARCA_DIMENSION);
            });
        }
        if (trackedPlayer.isEmpty() && tag.contains(TAG_PLAYER_NAME)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> data.remove(TAG_PLAYER_NAME));
        }
        if (!nextTarget.equals(previousTarget) || (!nextTarget.isEmpty() && !stack.has(DataComponents.LODESTONE_TRACKER))) {
            if (nextTarget.isPresent()) {
                // The native compass render property reads this target. Arca validity is checked above.
                stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(nextTarget, false));
            } else {
                stack.remove(DataComponents.LODESTONE_TRACKER);
            }
        }
    }

    public static void addPlayer(Player player, ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> {
            data.store(TAG_PLAYER, UUIDUtil.CODEC, player.getUUID());
            data.putString(TAG_PLAYER_NAME, player.getDisplayName().getString());
            data.putBoolean(TAG_ARCA_TRACKED, true);
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = trackingData(stack);
        tag.getString(TAG_PLAYER_NAME).ifPresent(name ->
                tooltip.accept(Component.translatable("tooltip.goety.arca_compass_track", name).withStyle(ChatFormatting.AQUA)));
        target(stack, tag).ifPresent(pos -> {
            BlockPos block = pos.pos();
            tooltip.accept(Component.translatable("tooltip.goety.arca").withStyle(ChatFormatting.GOLD)
                    .append(Component.translatable("tooltip.goety.arcaCoords", block.getX(), block.getY(), block.getZ())));
            tooltip.accept(Component.translatable("tooltip.goety.arcaDimension", pos.dimension().identifier().toString()));
        });
        if (tag.isEmpty() && !stack.has(DataComponents.LODESTONE_TRACKER)) {
            tooltip.accept(Component.translatable("tooltip.goety.arca_compass").withStyle(ChatFormatting.GOLD));
        }
        super.appendHoverText(stack, context, display, tooltip, flag);
    }
}
