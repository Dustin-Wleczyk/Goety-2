package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.boss.Vizier;
import com.Polarice3.Goety.init.ModTags;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class DarkScrollItem extends Item {
    public DarkScrollItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public ItemStack finishUsingItem(ItemStack stack, Level worldIn, LivingEntity entityLiving) {
        if (worldIn instanceof ServerLevel serverWorld){
            boolean flag = serverWorld.structureManager().getStructureWithPieceAt(entityLiving.blockPosition(), ModTags.Structures.VIZIER_SPAWNS).isValid();
            if (flag){
                worldIn.playSound(null, entityLiving.getX(), entityLiving.getY(), entityLiving.getZ(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.NEUTRAL, 1.0F, 1.0F);
                Vizier vizier = ModEntityType.VIZIER.get().create(worldIn, EntitySpawnReason.MOB_SUMMONED);
                if (vizier != null) {
                    vizier.setPos(entityLiving.getX(), entityLiving.getEyeY(), entityLiving.getZ());
                    vizier.finalizeSpawn((ServerLevelAccessor) worldIn, ((ServerLevelAccessor) worldIn).getCurrentDifficultyAt(entityLiving.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
                    vizier.makeInvulnerable();
                    worldIn.addFreshEntity(vizier);
                    if (!(entityLiving instanceof Player && ((Player) entityLiving).isCreative())) {
                        stack.shrink(1);
                    }
                }
            } else {
                if (entityLiving instanceof Player player) {
                    player.sendOverlayMessage(Component.translatable("info.goety.items.dark_scroll.failure"));
                }
                worldIn.playSound(null, entityLiving.getX(), entityLiving.getY(), entityLiving.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1.0F, 1.0F);
            }
        }
        return stack;
    }

    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 25;
    }

    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
        ItemStack itemstack = playerIn.getItemInHand(handIn);
        playerIn.startUsingItem(handIn);
        return InteractionResult.CONSUME;
    }

    public void onUseTick(Level worldIn, LivingEntity livingEntityIn, ItemStack stack, int count) {
        if (!worldIn.isClientSide()){
            ServerLevel serverWorld = (ServerLevel) worldIn;
            serverWorld.sendParticles(ParticleTypes.ANGRY_VILLAGER, livingEntityIn.getX(), livingEntityIn.getY(), livingEntityIn.getZ(), 1, 0.0F, 0.0F, 0.0F, 0);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        tooltip.accept(Component.translatable("info.goety.items.dark_scroll.desc").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
