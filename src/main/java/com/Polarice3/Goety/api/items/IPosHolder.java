package com.Polarice3.Goety.api.items;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

public interface IPosHolder {
    String TAG_OWNER = "Owner";
    String TAG_OWNER_NAME = "Owner_Name";
    String TAG_POS = "Pos";
    String TAG_DIRECTION = "Direction";
    String TAG_FACING = "Facing";
    String TAG_DIMENSION = "Dimension";

    static boolean hasBlock(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return data.contains(TAG_DIMENSION) || data.contains(TAG_POS);
    }

    static Optional<ResourceKey<Level>> getBlockDimension(CompoundTag tag) {
        return tag.read(TAG_DIMENSION, Level.RESOURCE_KEY_CODEC);
    }

    @Nullable
    static GlobalPos getPosition(ItemStack stack) {
        return stack.isEmpty() ? null : getPosition(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag());
    }

    @Nullable
    static GlobalPos getPosition(@Nullable CompoundTag tag) {
        if (tag == null) {
            return null;
        }
        Optional<BlockPos> position = tag.read(TAG_POS, BlockPos.CODEC).or(() -> tag.getCompound(TAG_POS).flatMap(IPosHolder::readLegacyPos));
        return getBlockDimension(tag).flatMap(dimension -> position.map(pos -> GlobalPos.of(dimension, pos))).orElse(null);
    }

    private static Optional<BlockPos> readLegacyPos(CompoundTag tag) {
        return tag.getInt("X").flatMap(x -> tag.getInt("Y")
                .flatMap(y -> tag.getInt("Z").map(z -> new BlockPos(x, y, z))));
    }

    @Nullable
    static BlockPos getBlockPos(ItemStack itemStack){
        GlobalPos globalPos = getPosition(itemStack);
        if (globalPos != null){
            return globalPos.pos();
        } else {
            return null;
        }
    }

    @Nullable
    static BlockEntity getBlockEntity(ItemStack itemStack, Level level) {
        BlockPos blockPos = getBlockPos(itemStack);
        if (blockPos == null) {
            return null;
        }
        BlockState blockState = level.getBlockState(blockPos);
        if (blockState.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            if (level.getBlockEntity(blockPos) == null && blockState.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
                return level.getBlockEntity(blockPos.below());
            }
        }
        return level.getBlockEntity(blockPos);
    }

    @Nullable
    static Direction getDirection(ItemStack stack) {
        return getDirection(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag());
    }

    @Nullable
    static Direction getDirection(CompoundTag tag) {
        return readDirection(tag, TAG_DIRECTION);
    }

    @Nullable
    static Direction getFacing(CompoundTag tag) {
        return readDirection(tag, TAG_FACING);
    }

    @Nullable
    private static Direction readDirection(CompoundTag tag, String key) {
        int index = tag.getIntOr(key, -1);
        Direction[] directions = Direction.values();
        return index >= 0 && index < directions.length ? directions[index] : null;
    }

    static boolean isSameDimension(LivingEntity livingEntity, ItemStack stack){
        GlobalPos globalPos = getPosition(stack);
        return globalPos != null && globalPos.dimension() == livingEntity.level().dimension();
    }

    static boolean isSameDimension(BlockEntity blockEntity, ItemStack stack){
        GlobalPos globalPos = getPosition(stack);
        return globalPos != null && blockEntity.getLevel() != null && globalPos.dimension() == blockEntity.getLevel().dimension();
    }

    static boolean isInRange(Vec3 origin, ItemStack stack, int increase){
        GlobalPos globalPos = getPosition(stack);
        if (globalPos != null) {
            double scale = 6.0D * (increase + 1.0F);
            double trueRange = Mth.square(scale) * 2.0D;
            return globalPos.pos().distToCenterSqr(origin) <= Mth.square(trueRange);
        } else {
            return false;
        }
    }

    static boolean canAffect(LivingEntity livingEntity, ItemStack stack, Vec3 origin, int increase){
        return stack.getItem() instanceof IPosHolder && IPosHolder.getPosition(stack) != null && isSameDimension(livingEntity, stack) && isInRange(origin, stack, increase);
    }

    @Nullable
    static UUID getOwner(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().read(TAG_OWNER, UUIDUtil.CODEC).orElse(null);
    }

    default void addBlockTags(ResourceKey<Level> dimension, BlockPos pos, CompoundTag tag) {
        writeBlockTags(dimension, pos, tag);
    }

    private static void writeBlockTags(ResourceKey<Level> dimension, BlockPos pos, CompoundTag tag) {
        CompoundTag legacyPosition = new CompoundTag();
        legacyPosition.putInt("X", pos.getX());
        legacyPosition.putInt("Y", pos.getY());
        legacyPosition.putInt("Z", pos.getZ());
        tag.put(TAG_POS, legacyPosition);
        tag.store(TAG_DIMENSION, Level.RESOURCE_KEY_CODEC, dimension);
    }

    default void addBlockEntityTags(ItemStack stack, @Nullable LivingEntity owner, ResourceKey<Level> dimension, BlockPos pos, @Nullable Direction side) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            writeOwnershipTags(owner, side, tag);
            this.addBlockTags(dimension, pos, tag);
        });
    }

    static void bind(ItemStack stack, @Nullable LivingEntity owner, ResourceKey<Level> dimension, BlockPos pos, @Nullable Direction side) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            writeOwnershipTags(owner, side, tag);
            writeBlockTags(dimension, pos, tag);
        });
    }

    private static void writeOwnershipTags(@Nullable LivingEntity owner, @Nullable Direction side, CompoundTag tag) {
        if (owner != null) {
            tag.store(TAG_OWNER, UUIDUtil.CODEC, owner.getUUID());
            tag.putString(TAG_OWNER_NAME, owner.getDisplayName().getString());
        }
        if (side != null) {
            tag.putInt(TAG_DIRECTION, side.ordinal());
            tag.putInt(TAG_FACING, (owner == null ? side : owner.getDirection()).ordinal());
        }
    }

    static void addHolderText(ItemStack stack, List<Component> tooltip) {
        addHolderText(stack, tooltip::add);
    }

    static void addHolderText(ItemStack stack, Consumer<Component> tooltip) {
        if (stack.has(DataComponents.CUSTOM_DATA)) {
            if (!hasBlock(stack)) {
                tooltip.accept(Component.translatable("info.goety.focus.noPos2"));
            } else {
                GlobalPos globalPos = getPosition(stack);
                if (globalPos != null) {
                    tooltip.accept(Component.translatable("info.goety.focus.Pos2").append(" ").append(Component.translatable("info.goety.focus.PosNum", globalPos.pos().getX(), globalPos.pos().getY(), globalPos.pos().getZ())));
                    tooltip.accept(Component.translatable("info.goety.focus.PosDim", globalPos.dimension().identifier().toString()));
                }
                Direction direction = getDirection(stack);
                if (direction != null){
                    tooltip.accept(Component.translatable("info.goety.focus.PosDirection", direction.getName()));
                }
            }
        }
    }
}
