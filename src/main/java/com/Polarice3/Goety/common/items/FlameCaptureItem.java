package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.blocks.entities.CursedCageBlockEntity;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

/**
 * Code based off @stal111
 */
public class FlameCaptureItem extends Item {

    public FlameCaptureItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Nonnull
    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        Player player = context.getPlayer();

        EntityType<?> captured = getEntityType(stack);
        if (captured != null) {
            if (level.getBlockState(pos).getBlock() == ModBlocks.CURSED_CAGE_BLOCK.get()){
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof CursedCageBlockEntity cursedCageBlock){
                    if (!cursedCageBlock.getItem().isEmpty()){
                        return InteractionResult.PASS;
                    } else {
                        if (!level.isClientSide()) {
                            level.setBlockAndUpdate(pos, Blocks.SPAWNER.defaultBlockState());
                            BlockEntity blockentity = level.getBlockEntity(pos);
                            if (blockentity instanceof SpawnerBlockEntity) {
                                ((SpawnerBlockEntity) blockentity).getSpawner().setEntityId(captured, level, level.getRandom(), pos);
                            }
                        }
                        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove("mob"));
                        if (player != null) {
                            player.playSound(ModSounds.FLAME_CAPTURE_RELEASE.get());
                        }
                        stack.shrink(1);

                        return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
                    }
                }
            }
        } else {
            if (ItemConfig.FireSpawnCage.get()) {
                if (level.getBlockState(pos).getBlock() == Blocks.SPAWNER) {
                    if (!level.isClientSide()) {
                        BlockEntity blockentity = level.getBlockEntity(pos);
                        if (blockentity instanceof SpawnerBlockEntity spawnerBlockEntity) {
                            Entity entity = spawnerBlockEntity.getSpawner().getOrCreateDisplayEntity(level, blockentity.getBlockPos());
                            if (entity != null) {
                                this.setEntity(entity, stack);
                                level.destroyBlock(pos, false);
                            }
                        }
                    }
                    if (player != null) {
                        player.playSound(ModSounds.FLAME_CAPTURE_CATCH.get());
                    }
                    return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
                }
            }
        }

        return super.useOn(context);
    }

    @Override
    public void appendHoverText(@Nonnull ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, @Nonnull TooltipFlag flag) {
        if (!ItemConfig.FireSpawnCage.get()) {
            tooltip.accept(Component.translatable("tooltip.goety.disabled").withStyle(ChatFormatting.DARK_RED));
            return;
        }
        EntityType<?> captured = getEntityType(stack);
        if (captured != null) {
            Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(captured);
            tooltip.accept(Component.translatable("tooltip.goety.entity")
                    .append(": ")
                    .append(Component.literal(id.toString()))
                    .withStyle(ChatFormatting.GREEN));
        }
    }

    public static boolean hasEntity(ItemStack stack) {
        return getEntityType(stack) != null;
    }

    private void setEntity(Entity entity, ItemStack stack) {
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.store("mob", Identifier.CODEC, id));
    }

    private static EntityType<?> getEntityType(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()
                .read("mob", Identifier.CODEC)
                .flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional)
                .orElse(null);
    }
}
