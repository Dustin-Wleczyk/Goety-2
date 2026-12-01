package com.Polarice3.Goety.common.items.curios;

import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.utils.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import top.theillusivec4.curios.api.SlotContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class SeaAmuletItem extends SingleStackItem{

    public SeaAmuletItem(Properties properties) {
        super(properties);
    }
    private static final String CONDUIT_CHARGES = "Conduit Charges";

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (entity instanceof Player) {
            ensureCharges(stack);
        }
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        if (!(context.entity() instanceof ServerPlayer player)) {
            return;
        }
        int charges = ensureCharges(stack);
        if (!player.isUnderWater()) {
            return;
        }
        ServerLevel level = player.level();
        BlockEntity blockEntity = BlockFinder.findBlockEntity(BlockEntityTypes.CONDUIT, level, player.blockPosition(), 8);
        boolean nearActiveConduit = blockEntity instanceof ConduitBlockEntity conduit && conduit.isActive();
        if (nearActiveConduit && charges < ItemConfig.SeaAmuletMax.get()) {
            ServerParticleUtil.gatheringParticles(ParticleTypes.NAUTILUS, player, level);
            setConduitCharges(stack, charges + ItemConfig.SeaAmuletChargeConsume.get());
        }
        int duration = MathHelper.secondsToTicks(5);
        MobEffectInstance existing = player.getEffect(MobEffects.CONDUIT_POWER);
        boolean shouldApply = existing == null ? !nearActiveConduit : existing.getDuration() < duration;
        if (shouldApply && getConduitChargesAmount(stack) > 0 && MobUtil.validNonLich(player)) {
            setConduitCharges(stack, getConduitChargesAmount(stack) - ItemConfig.SeaAmuletChargeConsume.get());
            ModNetwork.sendToClient(player, new SPlayPlayerSoundPacket(SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, 1.0F, 1.0F));
            player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, duration * 2, 0, false, false));
        }
    }

    private int ensureCharges(ItemStack stack) {
        int stored = getConduitChargesAmount(stack);
        int valid = Mth.clamp(stored, 0, ItemConfig.SeaAmuletMax.get());
        if (stored != valid || !isBarVisible(stack)) {
            setConduitCharges(stack, valid);
        }
        return valid;
    }

    @Override
    public void onCraftedBy(ItemStack stack, Player player) {
        setConduitCharges(stack, 0);
    }

    public void setConduitCharges(ItemStack stack, int charges) {
        int valid = Mth.clamp(charges, 0, ItemConfig.SeaAmuletMax.get());
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(CONDUIT_CHARGES, valid));
    }

    public int getConduitChargesAmount(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntOr(CONDUIT_CHARGES, 0);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float fraction = getConduitChargesAmount(stack) / (float) Math.max(1, ItemConfig.SeaAmuletMax.get());
        return Mth.hsvToRgb(Math.max(0.0F, fraction / 2.0F), 1.0F, 1.0F);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(CONDUIT_CHARGES);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(getConduitChargesAmount(stack) * 13.0F / Math.max(1, ItemConfig.SeaAmuletMax.get()));
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("info.goety.sea_amulet.amount", getConduitChargesAmount(stack)));
    }
}
