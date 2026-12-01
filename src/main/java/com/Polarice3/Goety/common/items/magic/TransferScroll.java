package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.common.items.ItemBase;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.common.ritual.RitualRequirements;
import com.Polarice3.Goety.utils.EntityFinder;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class TransferScroll extends ItemBase {

    public TransferScroll(Properties properties) {
        super(properties);
    }
    public static final String TAG_ENTITY = "Servant";

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (hasSummon(stack)) {
            LivingEntity servant = getSummon(stack);
            if (servant == null || servant.isDeadOrDying()) {
                clearSummon(stack);
            }
        }
        super.inventoryTick(stack, level, owner, slot);
    }

    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (!player.level().isClientSide()) {
            if (entity instanceof LivingEntity target) {
                if (stack.getItem() == this) {
                    if (entity instanceof IOwned owned) {
                        if (owned.getTrueOwner() == player) {
                            if (!hasSummon(stack)) {
                                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> setSummon(tag, target));
                                player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                                ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F));
                            }
                        }
                    }
                }
            }
        }
        return true;
    }

    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (itemstack.getItem() == this){
            if (hasSummon(itemstack)){
                LivingEntity summon = getSummon(itemstack);
                if (itemstack.has(DataComponents.CUSTOM_DATA)) {
                    if (summon instanceof IOwned owned) {
                        if (!level.isClientSide()) {
                            if (owned.getTrueOwner() == player) {
                                if (player.isShiftKeyDown() || player.isCrouching()){
                                    clearSummon(itemstack);
                                    return InteractionResult.SUCCESS;
                                }
                            } else if (RitualRequirements.canSummon(level, player, summon.getType())){
                                owned.setTrueOwner(player);
                                if (summon instanceof RaiderServant servant && servant.isLeader()) {
                                    ItemStack newBanner = servant.getLeaderBannerWithNameInstance();
                                    if (!newBanner.isEmpty()) {
                                        servant.setItemSlot(EquipmentSlot.HEAD, newBanner);
                                    }
                                }
                                player.playSound(SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, 1.0F, 1.0F);
                                ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, 1.0F, 1.0F));
                                itemstack.shrink(1);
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
    public @NotNull InteractionResult interactLivingEntity(ItemStack itemStack, Player player, LivingEntity target, InteractionHand hand) {
        if (!player.level().isClientSide()) {
            if (itemStack.getItem() == this){
                if (target instanceof Mob mob) {
                    if (hasSummon(itemStack)) {
                        LivingEntity summon = getSummon(itemStack);
                        if (itemStack.has(DataComponents.CUSTOM_DATA)) {
                            if (summon instanceof IOwned owned) {
                                if (owned.getTrueOwner() == player) {
                                    owned.setTrueOwner(mob);
                                    mob.playSound(SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, 1.0F, 1.0F);
                                    itemStack.shrink(1);
                                    return InteractionResult.SUCCESS;
                                }
                            }
                        }
                    }
                }
            }
        }
        return super.interactLivingEntity(itemStack, player, target, hand);
    }

    public static boolean hasSummon(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(TAG_ENTITY);
    }

    public static void setSummon(CompoundTag tag, LivingEntity servant) {
        if (tag != null && servant != null) {
            tag.store(TAG_ENTITY, UUIDUtil.CODEC, servant.getUUID());
        }
    }

    private static void clearSummon(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_ENTITY));
    }

    public static LivingEntity getSummon(ItemStack stack) {
        return getSummon(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag());
    }

    public static LivingEntity getSummon(CompoundTag tag) {
        return tag.read(TAG_ENTITY, UUIDUtil.CODEC).map(EntityFinder::getLivingEntityByUuiD).orElse(null);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        addTransferText(stack, tooltip);
    }

    public static void addTransferText(ItemStack stack, Consumer<Component> tooltip){
        if (stack.has(DataComponents.CUSTOM_DATA)) {
            if (!hasSummon(stack)) {
                tooltip.accept(Component.translatable("info.goety.focus.noServant"));
            } else {
                LivingEntity livingEntity = getSummon(stack);
                if (livingEntity != null){
                    tooltip.accept(Component.translatable("info.goety.focus.servant").append(" ")
                            .append(livingEntity.getCustomName() != null ? livingEntity.getCustomName() : livingEntity.getDisplayName())
                            .withStyle(ChatFormatting.GREEN));
                    if (livingEntity instanceof IOwned owned) {
                        if (owned.getMasterOwner() != null) {
                            tooltip.accept(Component.translatable("info.goety.focus.owner").append(" ")
                                    .append(owned.getMasterOwner().getCustomName() != null ? owned.getMasterOwner().getCustomName() : owned.getMasterOwner().getDisplayName())
                                    .withStyle(ChatFormatting.GREEN));
                        }
                    }
                }
            }
        }
    }
}
