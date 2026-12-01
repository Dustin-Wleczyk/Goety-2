package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.magic.ModSpells;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.utils.EntityFinder;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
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
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class OrderFocus extends MagicFocus{
    public static String SERVANT_LIST = "servantList";
    public static String SERVANT_CLIENT_LIST = "servantClientList";

    public OrderFocus(Properties properties) {
        super(properties, ModSpells.ORDER);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel worldIn, Entity entityIn, @Nullable EquipmentSlot slot) {
        if (!worldIn.isClientSide()) {
            ListTag listTag = getServantList(stack, worldIn);
            if (listTag != null && stack.has(DataComponents.CUSTOM_DATA)){
                if (listTag.isEmpty()){
                    CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(SERVANT_LIST));
                    CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(SERVANT_CLIENT_LIST));
                }
            }
            List<LivingEntity> list = getServants(stack);
            List<LivingEntity> list2 = OrderFocus.getServantsClient(worldIn, stack);
            if (!list.isEmpty()) {
                for (LivingEntity livingEntity : list) {
                    if (livingEntity != null) {
                        if (livingEntity.isRemoved() || livingEntity.isDeadOrDying()) {
                            removeServant(stack, livingEntity, worldIn);
                            removeServantClient(stack, livingEntity.getId(), worldIn);
                        } else {
                            if (!list2.contains(livingEntity)) {
                                setServantsClient(stack, worldIn, livingEntity);
                            }
                        }
                    }
                }
            } else {
                if (listTag != null && stack.has(DataComponents.CUSTOM_DATA)){
                    CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(SERVANT_LIST));
                    CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(SERVANT_CLIENT_LIST));
                }
            }
        }
        super.inventoryTick(stack, worldIn, entityIn, slot);
    }

    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (!player.level().isClientSide()) {
            if (entity instanceof LivingEntity livingEntity) {
                if (stack.getItem() instanceof OrderFocus) {
                    if (livingEntity instanceof IServant owned && owned.canBeCommanded()) {
                        if (owned.getTrueOwner() == player) {
                            List<LivingEntity> list = getServants(stack);
                            if (list.isEmpty() || list.size() < 8) {
                                if (!list.contains(livingEntity)) {
                                    setServants(stack, player, livingEntity);
                                    ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F));
                                }
                            }
                        }
                    }
                }
            }
        }
        return true;
    }

    public @NotNull InteractionResult use(@NotNull Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || player.isCrouching()){
            if (itemstack.getItem() instanceof OrderFocus){
                if (itemstack.has(DataComponents.CUSTOM_DATA)){
                    CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.remove(SERVANT_LIST));
                    CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.remove(SERVANT_CLIENT_LIST));
                }
            }
            return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean isFoil(ItemStack p_41453_) {
        return p_41453_.has(DataComponents.CUSTOM_DATA) && readFocusData(p_41453_).contains(SERVANT_LIST);
    }

    public static ListTag getServantList(ItemStack stack, Level level){
        if (!level.isClientSide()) {
            CompoundTag compound = new CompoundTag();
            if (stack.has(DataComponents.CUSTOM_DATA)) {
                compound = readFocusData(stack);
            }
            if (compound != null) {
                if (compound.contains(SERVANT_LIST)) {
                    return compound.getListOrEmpty(SERVANT_LIST);
                }
            }
        }
        return null;
    }

    public static void removeServant(ItemStack stack, LivingEntity livingEntity, Level level){
        if (!level.isClientSide()) {
            CompoundTag compound = new CompoundTag();
            if (stack.has(DataComponents.CUSTOM_DATA)) {
                compound = readFocusData(stack);
            }
            List<String> list = new ArrayList<>();
            if (compound != null) {
                if (compound.contains(SERVANT_LIST)) {
                    for (int i = 0; i < compound.getListOrEmpty(SERVANT_LIST).size(); ++i) {
                        list.add(compound.getListOrEmpty(SERVANT_LIST).getStringOr(i, ""));
                    }
                }

                if (list.contains(livingEntity.getStringUUID())) {
                    ListTag nbttaglist = new ListTag();
                    if (compound.contains(SERVANT_LIST)) {
                        nbttaglist = compound.getListOrEmpty(SERVANT_LIST);
                    }

                    nbttaglist.remove(StringTag.valueOf(livingEntity.getStringUUID()));
                    compound.put(SERVANT_LIST, nbttaglist);
                    writeFocusData(stack, compound);
                }
            }
        }
    }

    public static void removeServantClient(ItemStack stack, int id, Level level){
        if (!level.isClientSide()) {
            CompoundTag compound = new CompoundTag();
            if (stack.has(DataComponents.CUSTOM_DATA)) {
                compound = readFocusData(stack);
            }
            List<Integer> list = new ArrayList<>();
            if (compound != null) {
                if (compound.contains(SERVANT_CLIENT_LIST)) {
                    for (int i = 0; i < compound.getListOrEmpty(SERVANT_CLIENT_LIST).size(); ++i) {
                        list.add(compound.getListOrEmpty(SERVANT_CLIENT_LIST).getIntOr(i, -1));
                    }
                }
                if (list.contains(id)) {
                    ListTag nbttaglist = new ListTag();
                    if (compound.contains(SERVANT_CLIENT_LIST)) {
                        nbttaglist = compound.getListOrEmpty(SERVANT_CLIENT_LIST);
                    }

                    nbttaglist.remove(IntTag.valueOf(id));
                    compound.put(SERVANT_CLIENT_LIST, nbttaglist);
                    writeFocusData(stack, compound);
                }
            }
        }
    }

    public static List<LivingEntity> getServants(ItemStack stack){
        CompoundTag compoundtag = readFocusData(stack);
        if (compoundtag != null) {
            return getServants(compoundtag);
        } else {
            return new ArrayList<>();
        }
    }

    public static List<LivingEntity> getServants(@Nullable CompoundTag compoundTag){
        List<LivingEntity> servants = new ArrayList<>();
        if (compoundTag != null && compoundTag.contains(SERVANT_LIST)){
            ListTag list = compoundTag.getListOrEmpty(SERVANT_LIST);
            for(int i = 0; i < list.size(); ++i) {
                String id = list.getStringOr(i, "");
                try {
                    LivingEntity servant = EntityFinder.getLivingEntityByUuiD(UUID.fromString(id));
                    if (servant != null) {
                        servants.add(servant);
                    }
                } catch (IllegalArgumentException ignored) {
                    // Ignore a malformed entry from old save data.
                }
            }
        }
        return servants;
    }

    public static List<Integer> getServantIds(ItemStack stack){
        CompoundTag compoundtag = readFocusData(stack);
        if (compoundtag != null) {
            return getServantIds(compoundtag);
        } else {
            return new ArrayList<>();
        }
    }

    public static List<Integer> getServantIds(@Nullable CompoundTag compoundTag){
        List<Integer> integers = new ArrayList<>();
        if (compoundTag != null && compoundTag.contains(SERVANT_CLIENT_LIST)){
            ListTag list = compoundTag.getListOrEmpty(SERVANT_CLIENT_LIST);
            for(int i = 0; i < list.size(); ++i) {
                integers.add(list.getIntOr(i, -1));
            }
        }
        return integers;
    }

    public static List<LivingEntity> getServantsClient(Level level, ItemStack stack){
        CompoundTag compoundtag = readFocusData(stack);
        if (compoundtag != null) {
            return getServantsClient(level, compoundtag);
        } else {
            return new ArrayList<>();
        }
    }

    public static List<LivingEntity> getServantsClient(Level level, @Nullable CompoundTag compoundTag){
        List<LivingEntity> servants = new ArrayList<>();
        if (compoundTag != null && compoundTag.contains(SERVANT_CLIENT_LIST)){
            ListTag list = compoundTag.getListOrEmpty(SERVANT_CLIENT_LIST);
            for(int i = 0; i < list.size(); ++i) {
                Entity entity = level.getEntity(list.getIntOr(i, -1));
                if (entity instanceof LivingEntity livingEntity){
                    servants.add(livingEntity);
                }
            }
        }
        return servants;
    }

    public static void setServants(ItemStack stack, Player player, LivingEntity livingEntity){
        if (!player.level().isClientSide()) {
            CompoundTag compound = new CompoundTag();
            if (stack.has(DataComponents.CUSTOM_DATA)) {
                compound = readFocusData(stack);
            }
            List<String> list = new ArrayList<>();
            if (compound != null) {
                if (compound.contains(SERVANT_LIST)) {
                    for (int i = 0; i < compound.getListOrEmpty(SERVANT_LIST).size(); ++i) {
                        list.add(compound.getListOrEmpty(SERVANT_LIST).getStringOr(i, ""));
                    }
                }

                if (!list.contains(livingEntity.getStringUUID())) {
                    ListTag nbttaglist = new ListTag();
                    if (compound.contains(SERVANT_LIST)) {
                        nbttaglist = compound.getListOrEmpty(SERVANT_LIST);
                    }

                    nbttaglist.add(StringTag.valueOf(livingEntity.getStringUUID()));
                    compound.put(SERVANT_LIST, nbttaglist);
                    writeFocusData(stack, compound);
                }
            }
        }
    }

    public static void setServantsClient(ItemStack stack, Level level, LivingEntity livingEntity){
        if (!level.isClientSide()) {
            CompoundTag compound = new CompoundTag();
            if (stack.has(DataComponents.CUSTOM_DATA)) {
                compound = readFocusData(stack);
            }
            List<Integer> list = new ArrayList<>();
            if (compound != null) {
                if (compound.contains(SERVANT_CLIENT_LIST)) {
                    for (int i = 0; i < compound.getListOrEmpty(SERVANT_CLIENT_LIST).size(); ++i) {
                        list.add(compound.getListOrEmpty(SERVANT_CLIENT_LIST).getIntOr(i, -1));
                    }
                }

                if (!list.contains(livingEntity.getId())) {
                    ListTag nbttaglist = new ListTag();
                    if (compound.contains(SERVANT_CLIENT_LIST)) {
                        nbttaglist = compound.getListOrEmpty(SERVANT_CLIENT_LIST);
                    }

                    nbttaglist.add(IntTag.valueOf(livingEntity.getId()));
                    compound.put(SERVANT_CLIENT_LIST, nbttaglist);
                    writeFocusData(stack, compound);
                }
            }
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return !oldStack.equals(newStack) && slotChanged;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        Level worldIn = context.level();
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        addCommandText(worldIn, stack, tooltip);
    }

    public static void addCommandText(Level level, ItemStack stack, Consumer<Component> tooltip){
        if (stack.has(DataComponents.CUSTOM_DATA)) {
            if (!readFocusData(stack).contains(SERVANT_LIST)) {
                tooltip.accept(Component.translatable("info.goety.focus.noServant"));
            } else {
                if (level != null) {
                    for (LivingEntity livingEntity : getServantsClient(level, readFocusData(stack))) {
                        if (livingEntity != null) {
                            tooltip.accept(Component.translatable("info.goety.focus.servant").append(" ")
                                    .append(livingEntity.getCustomName() != null ? livingEntity.getCustomName() : livingEntity.getDisplayName())
                                    .withStyle(ChatFormatting.GREEN));
                        }
                    }
                }
            }
        }
    }
}
