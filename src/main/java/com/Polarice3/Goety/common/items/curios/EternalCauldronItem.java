package com.Polarice3.Goety.common.items.curios;

import com.Polarice3.Goety.utils.BrewPotionData;
import com.Polarice3.Goety.api.items.curios.IActivatable;
import com.Polarice3.Goety.client.inventory.container.EternalCauldronContainer;
import com.Polarice3.Goety.common.effects.brew.BrewEffect;
import com.Polarice3.Goety.common.effects.brew.BrewEffectInstance;
import com.Polarice3.Goety.common.effects.brew.BrewEffects;
import com.Polarice3.Goety.common.items.handler.EternalCauldronItemHandler;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.BrewUtils;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;

import javax.annotation.Nonnull;

public class EternalCauldronItem extends SingleStackItem implements IActivatable {
    public EternalCauldronItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void activate(Level level, Player player, ItemStack itemStack) {
        if (itemStack.is(this)) {
            if (!level.isClientSide()) {
                if (player.isShiftKeyDown()) {
                    SimpleMenuProvider provider = new SimpleMenuProvider(
                            (id, inventory, playerIn) -> new EternalCauldronContainer(id, inventory, EternalCauldronItemHandler.get(itemStack), itemStack), getName(itemStack));
                    ((ServerPlayer) player).openMenu(provider, (buffer) -> {});
                } else {
                    if (!getBottle(itemStack).isEmpty() && !SEHelper.isOnCooldown(player, itemStack)) {
                        ItemStack bottle = getBottle(itemStack);
                        int duration = MathHelper.secondsToTicks(45);
                        int add = 1;
                        for(MobEffectInstance mobeffectinstance : BrewPotionData.effects(bottle)) {
                            BrewEffect brewEffect = BrewEffects.INSTANCE.getBrewEffect(mobeffectinstance.getDescriptionId());
                            int amp = 1;
                            amp += mobeffectinstance.getAmplifier();
                            if (brewEffect != null) {
                                add += (brewEffect.getCapacityExtra() * amp);
                            } else if (amp > 1) {
                                add += amp - 1;
                            }
                            if (mobeffectinstance.getEffect().value().isInstantaneous()) {
                                BrewPotionData.applyInstant(mobeffectinstance, player, player, player, 1.0D);
                            } else {
                                player.addEffect(new MobEffectInstance(mobeffectinstance));
                            }
                        }
                        for (BrewEffectInstance brewEffectInstance : BrewUtils.getBrewEffects(bottle)){
                            brewEffectInstance.getEffect().drinkBlockEffect(player, player, player, brewEffectInstance.getAmplifier(), BrewUtils.getAreaOfEffect(bottle));
                        }
                        ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(ModSounds.POTION_DRINK.get(), 1.0F, 1.0F));
                        SEHelper.addCooldown(player, this, duration * add);
                    }
                }
            }
        }
    }

    @Nonnull
    public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
        ItemStack itemstack = playerIn.getItemInHand(handIn);
        if (!worldIn.isClientSide()) {
            SimpleMenuProvider provider = new SimpleMenuProvider(
                    (id, inventory, player) -> new EternalCauldronContainer(id, inventory, EternalCauldronItemHandler.get(itemstack), itemstack), getName(itemstack));
            ((ServerPlayer) playerIn).openMenu(provider, (buffer) -> {});
        }
        return InteractionResult.SUCCESS;
    }

    public static ItemStack getBottle(ItemStack itemstack) {
        EternalCauldronItemHandler handler = EternalCauldronItemHandler.get(itemstack);
        return handler.getSlot();
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return !oldStack.equals(newStack) && slotChanged;
    }
}
