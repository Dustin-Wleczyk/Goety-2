package com.Polarice3.Goety.common.items.curios;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.magic.spells.IronHideSpell;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.component.CustomData;
import top.theillusivec4.curios.api.SlotContext;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.function.Consumer;

public class WardingCharmItem extends SingleStackItem{
    private static final String SOULUSE = "Soul Use";

    public boolean SoulDiscount(LivingEntity entityLiving){
        return CuriosFinder.hasCurio(entityLiving, itemStack -> itemStack.getItem() instanceof MagicRobeItem);
    }

    public boolean SoulCostUp(LivingEntity entityLiving){
        return entityLiving.hasEffect(GoetyEffects.SUMMON_DOWN);
    }

    public int SoulCalculation(LivingEntity entityLiving){
        if (SoulCostUp(entityLiving)){
            int amp = Objects.requireNonNull(entityLiving.getEffect(GoetyEffects.SUMMON_DOWN)).getAmplifier() + 2;
            return new IronHideSpell().defaultSoulCost() * amp;
        } else if (SoulDiscount(entityLiving)){
            return new IronHideSpell().defaultSoulCost() / 2;
        } else {
            return new IronHideSpell().defaultSoulCost();
        }
    }

    public int SoulUse(LivingEntity entityLiving, ItemStack stack){
        if (stack.isEnchanted()){
            return (int) (SoulCalculation(entityLiving) * 2 * SEHelper.soulDiscount(entityLiving));
        } else {
            return (int) (SoulCalculation(entityLiving) * SEHelper.soulDiscount(entityLiving));
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (owner instanceof LivingEntity living) {
            updateWarding(level, living, stack);
        }
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        LivingEntity owner = context.entity();
        if (owner.level() instanceof ServerLevel level) {
            updateWarding(level, owner, stack);
        }
    }

    private void updateWarding(ServerLevel level, LivingEntity owner, ItemStack stack) {
        int cost = SoulUse(owner, stack);
        var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        if (data.copyTag().getIntOr(SOULUSE, -1) != cost) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(SOULUSE, cost));
        }
        if (!(owner instanceof Player player) || player.hasEffect(GoetyEffects.SOUL_ARMOR)
                || !SEHelper.getSoulsAmount(player, cost)) {
            return;
        }
        boolean threatened = player.hurtTime > 0 || !level.getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(64, 16, 64), mob -> mob.getTarget() == player).isEmpty();
        if (threatened) {
            SEHelper.decreaseSouls(player, cost);
            SEHelper.sendSEUpdatePacket(player);
            int potency = ModEnchantments.level(stack, ModEnchantments.POTENCY);
            int duration = 1 + ModEnchantments.level(stack, ModEnchantments.DURATION);
            player.addEffect(new MobEffectInstance(GoetyEffects.SOUL_ARMOR, MathHelper.minutesToTicks(duration), potency, false, false, true));
            level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.IRON_HIDE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }

    public boolean isEnchantable(ItemStack pStack) {
        return pStack.getCount() == 1;
    }

    public int getEnchantmentValue() {
        return 1;
    }

    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(ModEnchantments.POTENCY)
                || enchantment.is(ModEnchantments.DURATION);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        data.copyTag().getInt(SOULUSE).ifPresent(cost -> tooltip.accept(Component.translatable("info.goety.wand.cost", cost)));
    }
}
