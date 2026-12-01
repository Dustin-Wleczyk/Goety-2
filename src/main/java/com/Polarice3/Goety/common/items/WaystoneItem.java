package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.api.items.IPosHolder;
import com.Polarice3.Goety.api.items.IShowOutlines;
import com.Polarice3.Goety.common.blocks.entities.PlinthHooks;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class WaystoneItem extends ItemBase implements IShowOutlines {

    public WaystoneItem(Properties properties) {
        super(properties);
    }
    public static final String TAG_OWNER = IPosHolder.TAG_OWNER;
    public static final String TAG_OWNER_NAME = IPosHolder.TAG_OWNER_NAME;
    public static final String TAG_POS = IPosHolder.TAG_POS;
    public static final String TAG_DIRECTION = IPosHolder.TAG_DIRECTION;
    public static final String TAG_FACING = IPosHolder.TAG_FACING;
    public static final String TAG_DIMENSION = IPosHolder.TAG_DIMENSION;

    public boolean isFoil(ItemStack pStack) {
        return hasBlock(pStack);
    }

    public static boolean hasBlock(ItemStack stack) {
        return IPosHolder.hasBlock(stack);
    }

    @Nullable
    public static GlobalPos getPosition(ItemStack stack) {
        return IPosHolder.getPosition(stack);
    }

    @Nullable
    public static GlobalPos getPosition(CompoundTag tag) {
        return IPosHolder.getPosition(tag);
    }

    @Nullable
    public static BlockPos getBlockPos(ItemStack stack) {
        return IPosHolder.getBlockPos(stack);
    }

    @Nullable
    public static BlockEntity getBlockEntity(ItemStack stack, Level level) {
        return IPosHolder.getBlockEntity(stack, level);
    }

    @Nullable
    public static Direction getDirection(ItemStack stack) {
        return IPosHolder.getDirection(stack);
    }

    @Nullable
    public static Direction getDirection(CompoundTag tag) {
        return IPosHolder.getDirection(tag);
    }

    @Nullable
    public static Direction getFacing(CompoundTag tag) {
        return IPosHolder.getFacing(tag);
    }

    public static boolean isSameDimension(LivingEntity entity, ItemStack stack) {
        return IPosHolder.isSameDimension(entity, stack);
    }

    public static boolean isSameDimension(BlockEntity blockEntity, ItemStack stack) {
        return IPosHolder.isSameDimension(blockEntity, stack);
    }

    public static boolean isInRange(Vec3 origin, ItemStack stack, int increase) {
        return IPosHolder.isInRange(origin, stack, increase);
    }

    public static boolean canAffect(LivingEntity livingEntity, ItemStack stack, Vec3 origin, int increase){
        return stack.getItem() instanceof WaystoneItem && WaystoneItem.getPosition(stack) != null && isSameDimension(livingEntity, stack) && isInRange(origin, stack, increase);
    }

    public @NotNull InteractionResult interactLivingEntity(@NotNull ItemStack stack, Player player, @NotNull LivingEntity entity, @NotNull InteractionHand hand) {
        if (!player.level().isClientSide()) {
            if (stack.getItem() instanceof WaystoneItem) {
                InteractionResult plinthResult = PlinthHooks.tryBindToPlinth(stack, player, entity);
                if (plinthResult.consumesAction()) {
                    return plinthResult;
                }
                if (entity instanceof IServant owned) {
                    if (owned.getTrueOwner() == player) {
                        GlobalPos globalPos = getPosition(stack);
                        if (globalPos != null) {
                            if (globalPos.dimension() == player.level().dimension()) {
                                owned.setBoundPos(globalPos.pos());
                                owned.setWandering(false);
                                owned.setStaying(false);
                                player.sendOverlayMessage(Component.translatable("info.goety.servant.guard", entity.getDisplayName()));
                                player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                                ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F));
                                return InteractionResult.SUCCESS;
                            }
                        }
                    }
                }
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        InteractionHand hand = context.getHand();
        BlockPos blockpos = context.getClickedPos();
        Direction side = context.getClickedFace();
        if (player != null) {
            ItemStack held = player.getItemInHand(hand);
            if (!held.isEmpty() && held.getItem() instanceof WaystoneItem) {
                player.swing(hand, SwingAnimation.DEFAULT, false);
                IPosHolder.bind(held, player, player.level().dimension(), blockpos, side);
                player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                player.level().playLocalSound(blockpos.getX(), blockpos.getY(), blockpos.getZ(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 1.0F, 0.45F, false);
                return (player.level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
            }
        }
        return InteractionResult.PASS;
    }

    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || player.isCrouching()){
            if (itemstack.getItem() instanceof WaystoneItem){
                if (hasBlock(itemstack)) {
                    itemstack.remove(DataComponents.CUSTOM_DATA);
                }
            }
            return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        IPosHolder.addHolderText(stack, tooltip);
    }

    public static void addWaystoneText(ItemStack stack, List<Component> tooltip) {
        IPosHolder.addHolderText(stack, tooltip);
    }
}
