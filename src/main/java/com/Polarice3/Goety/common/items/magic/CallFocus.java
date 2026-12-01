package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.common.events.ArcaTeleporter;
import com.Polarice3.Goety.common.magic.ModSpells;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.common.network.server.SPlayWorldSoundPacket;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.EntityFinder;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class CallFocus extends MagicFocus{
    public static final String TAG_ENTITY = "Summoned";

    public CallFocus(Properties properties) {
        super(properties, ModSpells.CALL);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel worldIn, Entity entityIn, @Nullable EquipmentSlot slot) {
        if (!worldIn.isClientSide()) {
            if (stack.has(DataComponents.CUSTOM_DATA)){
                LivingEntity livingEntity = getSummon(readFocusData(stack));
                if (livingEntity == null || livingEntity.isDeadOrDying()){
                    CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_ENTITY));
                }
            }
        }
        super.inventoryTick(stack, worldIn, entityIn, slot);
    }

    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (!player.level().isClientSide()) {
            if (entity instanceof LivingEntity target) {
                if (stack.getItem() instanceof CallFocus) {
                    if (entity instanceof IOwned owned) {
                        if (owned.getTrueOwner() == player) {
                            if (!hasSummon(stack)) {
                                CompoundTag compoundTag = new CompoundTag();
                                if (stack.has(DataComponents.CUSTOM_DATA)) {
                                    compoundTag = readFocusData(stack);
                                }
                                setSummon(compoundTag, target);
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
            if (itemstack.getItem() instanceof CallFocus){
                if (hasSummon(itemstack) && itemstack.has(DataComponents.CUSTOM_DATA)){
                    CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.remove(TAG_ENTITY));
                }
            }
            return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        }
        return InteractionResult.PASS;
    }

    public static void call(ServerPlayer player, ItemStack stack){
        if (hasSummon(stack) && stack.has(DataComponents.CUSTOM_DATA)) {
            CompoundTag compoundTag = readFocusData(stack);
            LivingEntity livingEntity = getSummon(compoundTag);
            if (player.level() instanceof ServerLevel serverLevel) {
                if (livingEntity != null) {
                    LivingEntity original = null;
                    if (livingEntity.isPassenger() && livingEntity.getVehicle() instanceof LivingEntity vehicle) {
                        original = livingEntity;
                        livingEntity = vehicle;
                    }
                    if (!livingEntity.isDeadOrDying()) {
                        BlockPos blockPos = BlockFinder.SummonRadius(player.blockPosition(), livingEntity, serverLevel);
                        if (livingEntity.level().dimension() == player.level().dimension()) {
                            net.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderEntity event = net.neoforged.neoforge.event.EventHooks.onEnderTeleport(livingEntity, blockPos.getX(), blockPos.getY(), blockPos.getZ());
                            if (event.isCanceled()) {
                                return;
                            }
                            livingEntity.teleportTo(event.getTargetX(), event.getTargetY(), event.getTargetZ());
                            MobUtil.moveDownToGround(livingEntity);
                            ModNetwork.sendToALL(new SPlayWorldSoundPacket(player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F));
                            ModNetwork.sendToALL(new SPlayWorldSoundPacket(blockPos, SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F));
                            if (original instanceof IServant servant){
                                servant.setFollowing();
                            }
                            if (livingEntity instanceof IServant servant){
                                servant.setFollowing();
                            }
                        } else if (player.level() instanceof ServerLevel serverWorld) {
                            if (serverWorld != null) {
                                blockPos = BlockFinder.SummonRadius(player.blockPosition(), livingEntity, serverWorld);
                                net.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderEntity event = net.neoforged.neoforge.event.EventHooks.onEnderTeleport(livingEntity, blockPos.getX(), blockPos.getY(), blockPos.getZ());
                                if (event.isCanceled()) {
                                    return;
                                }
                                Entity moved = ArcaTeleporter.teleport(livingEntity, serverWorld,
                                        new Vec3(event.getTargetX(), event.getTargetY(), event.getTargetZ()));
                                if (!(moved instanceof LivingEntity relocated)) {
                                    return;
                                }
                                livingEntity = relocated;
                                MobUtil.moveDownToGround(livingEntity);
                                ModNetwork.sendToALL(new SPlayWorldSoundPacket(player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F));
                                if (original instanceof IServant servant){
                                    servant.setFollowing();
                                }
                                if (livingEntity instanceof IServant servant){
                                    servant.setFollowing();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static boolean hasSummon(ItemStack stack) {
        CompoundTag compoundtag = readFocusData(stack);
        return compoundtag != null && readFocusData(stack).contains(TAG_ENTITY);
    }

    public static void setSummon(CompoundTag compoundTag, LivingEntity livingEntity){
        if (compoundTag != null) {
            if (livingEntity != null) {
                compoundTag.store(TAG_ENTITY, UUIDUtil.CODEC, livingEntity.getUUID());
            }
        }
    }

    public static LivingEntity getSummon(ItemStack stack){
        if (stack.has(DataComponents.CUSTOM_DATA)){
            return getSummon(readFocusData(stack));
        }
        return null;
    }

    public static LivingEntity getSummon(CompoundTag compoundTag){
        boolean flag = compoundTag.contains(TAG_ENTITY);
        if (flag){
            return compoundTag.read(TAG_ENTITY, UUIDUtil.CODEC).map(EntityFinder::getLivingEntityByUuiD).orElse(null);
        }
        return null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        addCallText(stack, tooltip);
    }

    public static void addCallText(ItemStack stack, Consumer<Component> tooltip){
        if (stack.has(DataComponents.CUSTOM_DATA)) {
            if (!hasSummon(stack)) {
                tooltip.accept(Component.translatable("info.goety.focus.noSummon"));
            } else {
                LivingEntity livingEntity = getSummon(readFocusData(stack));
                if (livingEntity != null){
                    tooltip.accept(Component.translatable("info.goety.focus.summon").append(" ")
                            .append(livingEntity.getCustomName() != null ? livingEntity.getCustomName() : livingEntity.getDisplayName())
                            .withStyle(ChatFormatting.GREEN));
                }
            }
        }
    }
}
