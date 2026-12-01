package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.magic.ModSpells;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.utils.EntityFinder;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class CommandFocus extends MagicFocus{
    public static final String TAG_ENTITY = "Servant";
    public static final String TAG_ENTITY_CLIENT = "ServantClient";

    public CommandFocus(Properties properties) {
        super(properties, ModSpells.COMMAND);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel worldIn, Entity entityIn, @Nullable EquipmentSlot slot) {
        if (!worldIn.isClientSide()) {
            if (stack.has(DataComponents.CUSTOM_DATA)){
                LivingEntity livingEntity = getServant(readFocusData(stack));
                if (livingEntity == null || livingEntity.isDeadOrDying()){
                    CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_ENTITY));
                    CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_ENTITY_CLIENT));
                }
            }
        }
        super.inventoryTick(stack, worldIn, entityIn, slot);
    }

    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (!player.level().isClientSide()) {
            if (entity instanceof LivingEntity target) {
                if (stack.getItem() instanceof CommandFocus) {
                    if (entity instanceof IServant owned && owned.canBeCommanded()) {
                        if (owned.getTrueOwner() == player) {
                            if (!hasServant(stack)) {
                                CompoundTag compoundTag = new CompoundTag();
                                if (stack.has(DataComponents.CUSTOM_DATA)) {
                                    compoundTag = readFocusData(stack);
                                }
                                setServant(compoundTag, target);
                                writeFocusData(stack, compoundTag);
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
        if (player.isShiftKeyDown() || player.isCrouching()){
            if (itemstack.getItem() instanceof CommandFocus){
                if (hasServant(itemstack) && itemstack.has(DataComponents.CUSTOM_DATA)){
                    CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.remove(TAG_ENTITY));
                    CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.remove(TAG_ENTITY_CLIENT));
                }
            }
            return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean isFoil(ItemStack p_41453_) {
        return hasServant(p_41453_);
    }

    public static boolean hasServant(ItemStack stack) {
        CompoundTag compoundtag = readFocusData(stack);
        return compoundtag != null && readFocusData(stack).contains(TAG_ENTITY);
    }

    public static void setServant(CompoundTag compoundTag, LivingEntity livingEntity){
        if (compoundTag != null) {
            if (livingEntity != null) {
                compoundTag.store(TAG_ENTITY, UUIDUtil.CODEC, livingEntity.getUUID());
                compoundTag.putInt(TAG_ENTITY_CLIENT, livingEntity.getId());
            }
        }
    }

    public static LivingEntity getServant(ItemStack stack) {
        CompoundTag compoundtag = readFocusData(stack);
        if (compoundtag != null) {
            return getServant(compoundtag);
        } else {
            return null;
        }
    }

    public static LivingEntity getServant(CompoundTag compoundTag){
        boolean flag = compoundTag.contains(TAG_ENTITY);
        if (flag){
            return compoundTag.read(TAG_ENTITY, UUIDUtil.CODEC).map(EntityFinder::getLivingEntityByUuiD).orElse(null);
        }
        return null;
    }

    public static LivingEntity getServantClient(Level level, ItemStack stack) {
        CompoundTag compoundtag = readFocusData(stack);
        if (compoundtag != null) {
            return getServantClient(level, compoundtag);
        } else {
            return null;
        }
    }

    public static LivingEntity getServantClient(Level level, CompoundTag compoundTag){
        boolean flag = compoundTag.contains(TAG_ENTITY_CLIENT);
        if (flag){
            return level.getEntity(compoundTag.getIntOr(TAG_ENTITY_CLIENT, -1)) instanceof LivingEntity livingEntity ? livingEntity : null;
        }
        return null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        Level worldIn = context.level();
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        addCommandText(worldIn, stack, tooltip);
    }

    public static void addCommandText(Level level, ItemStack stack, Consumer<Component> tooltip){
        if (stack.has(DataComponents.CUSTOM_DATA)) {
            if (hasServant(stack)) {
                tooltip.accept(Component.translatable("info.goety.focus.noServant"));
            } else {
                LivingEntity livingEntity = getServantClient(level, readFocusData(stack));
                if (livingEntity != null){
                    tooltip.accept(Component.translatable("info.goety.focus.servant").append(" ")
                            .append(livingEntity.getCustomName() != null ? livingEntity.getCustomName() : livingEntity.getDisplayName())
                            .withStyle(ChatFormatting.GREEN));
                }
            }
        }
    }
}
