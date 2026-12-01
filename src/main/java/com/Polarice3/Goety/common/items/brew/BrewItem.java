package com.Polarice3.Goety.common.items.brew;

import net.minecraft.core.component.DataComponents;
import com.Polarice3.Goety.utils.BrewPotionData;
import com.Polarice3.Goety.common.effects.brew.BrewEffectInstance;
import com.Polarice3.Goety.utils.BrewUtils;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class BrewItem extends Item {
    public BrewItem(Properties properties) {
        super(properties.stacksTo(16).component(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.POTION_CONTENTS, true)));
    }

    public ItemStack getDefaultInstance() {
        return PotionContents.createItemStack(this, Potions.WATER);
    }

    public ItemStack finishUsingItem(ItemStack pStack, Level level, LivingEntity livingEntity) {
        Player player = livingEntity instanceof Player ? (Player)livingEntity : null;
        if (player instanceof ServerPlayer) {
            CriteriaTriggers.CONSUME_ITEM.trigger((ServerPlayer)player, pStack);
        }

        if (!level.isClientSide()) {
            for(MobEffectInstance mobeffectinstance : BrewPotionData.effects(pStack)) {
                if (mobeffectinstance.getEffect().value().isInstantaneous()) {
                    BrewPotionData.applyInstant(mobeffectinstance, player, player, livingEntity, 1.0D);
                } else {
                    livingEntity.addEffect(new MobEffectInstance(mobeffectinstance));
                }
            }
            for (BrewEffectInstance brewEffectInstance : BrewUtils.getBrewEffects(pStack)){
                brewEffectInstance.getEffect().drinkBlockEffect(player, player, livingEntity, brewEffectInstance.getAmplifier(), BrewUtils.getAreaOfEffect(pStack));
            }
        }

        if (player != null) {
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!player.getAbilities().instabuild) {
                pStack.shrink(1);
            }
        }

        if (player == null || !player.getAbilities().instabuild) {
            if (pStack.isEmpty()) {
                return new ItemStack(Items.GLASS_BOTTLE);
            }

            if (player != null) {
                player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
            }
        }

        livingEntity.gameEvent(GameEvent.DRINK);
        return pStack;
    }

    public InteractionResult useOn(UseOnContext p_220235_) {
        Level level = p_220235_.getLevel();
        BlockPos blockpos = p_220235_.getClickedPos();
        Player player = p_220235_.getPlayer();
        ItemStack itemstack = p_220235_.getItemInHand();
        BlockState blockstate = level.getBlockState(blockpos);
        if (p_220235_.getClickedFace() != Direction.DOWN && blockstate.is(BlockTags.CONVERTIBLE_TO_MUD) && BrewPotionData.hasWaterBase(itemstack)) {
            level.playSound((Player)null, blockpos, SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 1.0F, 1.0F);
            player.setItemInHand(p_220235_.getHand(), ItemUtils.createFilledResult(itemstack, player, new ItemStack(Items.GLASS_BOTTLE)));
            player.awardStat(Stats.ITEM_USED.get(itemstack.getItem()));
            if (!level.isClientSide()) {
                ServerLevel serverlevel = (ServerLevel)level;

                for(int i = 0; i < 5; ++i) {
                    serverlevel.sendParticles(ParticleTypes.SPLASH, (double)blockpos.getX() + level.getRandom().nextDouble(), (double)(blockpos.getY() + 1), (double)blockpos.getZ() + level.getRandom().nextDouble(), 1, 0.0D, 0.0D, 0.0D, 1.0D);
                }
            }

            level.playSound((Player)null, blockpos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent((Entity)null, GameEvent.FLUID_PLACE, blockpos);
            level.setBlockAndUpdate(blockpos, Blocks.MUD.defaultBlockState());
            return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        } else {
            return InteractionResult.PASS;
        }
    }

    public int getUseDuration(ItemStack p_43001_, LivingEntity user) {
        return 32 - BrewUtils.getQuaff(p_43001_);
    }

    public ItemUseAnimation getUseAnimation(ItemStack p_42997_) {
        return ItemUseAnimation.DRINK;
    }

    public InteractionResult use(Level p_42993_, Player p_42994_, InteractionHand p_42995_) {
        return ItemUtils.startUsingInstantly(p_42993_, p_42994_, p_42995_);
    }

    public void appendHoverText(ItemStack p_42988_, TooltipContext context, TooltipDisplay display, Consumer<Component> p_42990_, TooltipFlag p_42991_) {
        BrewUtils.addBrewTooltip(p_42988_, p_42990_, 1.0F, context.tickRate());
    }

    public boolean isFoil(ItemStack p_42999_) {
        return super.isFoil(p_42999_) || BrewUtils.hasBrewEffect(p_42999_);
    }
}
