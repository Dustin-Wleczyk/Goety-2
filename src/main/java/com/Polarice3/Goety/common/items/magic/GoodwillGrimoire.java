package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;

public class GoodwillGrimoire extends Item {
    public GoodwillGrimoire(Properties properties) {
        super(properties
                .stacksTo(1)
                .rarity(Rarity.RARE));
    }

    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (!entity.level().isClientSide()) {
            if (entity instanceof LivingEntity pTarget) {
                if (MobUtil.isShifting(player)) {
                    if (SEHelper.addAllyEntityType(player, pTarget.getType())) {
                        if (SEHelper.getGrudgeEntityTypes(player).contains(pTarget.getType())){
                            SEHelper.removeGrudgeEntityType(player, pTarget.getType());
                            player.sendOverlayMessage(Component.translatable("info.goety.grudge.removeType", pTarget.getType().getDescription()));
                        }
                        pTarget.playSound(SoundEvents.PLAYER_LEVELUP, 1.0F, 0.25F);
                        player.sendOverlayMessage(Component.translatable("info.goety.grimoire.addType", pTarget.getType().getDescription()));
                    }
                } else {
                    if (SEHelper.addAllyEntity(player, pTarget)) {
                        if (SEHelper.getGrudgeEntities(player).contains(pTarget)){
                            SEHelper.removeGrudgeEntity(player, pTarget);
                            player.sendOverlayMessage(Component.translatable("info.goety.grudge.remove", pTarget.getType().getDescription()));
                        }
                        pTarget.playSound(SoundEvents.PLAYER_LEVELUP);
                        player.sendOverlayMessage(Component.translatable("info.goety.grimoire.add", pTarget.getDisplayName()));
                    }
                }
            }
        }
        return true;
    }

    @Nonnull
    @Override
    public InteractionResult interactLivingEntity(@NotNull ItemStack stack, Player player, LivingEntity target, InteractionHand hand){
        if (!player.level().isClientSide()) {
            if (MobUtil.isShifting(player)) {
                if (SEHelper.removeAllyEntityType(player, target.getType())) {
                    target.playSound(SoundEvents.FIRE_EXTINGUISH, 1.0F, 0.25F);
                    player.sendOverlayMessage(Component.translatable("info.goety.grimoire.removeType", target.getType().getDescription()));
                    return InteractionResult.SUCCESS;
                }
            } else {
                if (SEHelper.removeAllyEntity(player, target)) {
                    target.playSound(SoundEvents.FIRE_EXTINGUISH);
                    player.sendOverlayMessage(Component.translatable("info.goety.grimoire.remove", target.getDisplayName()));
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return super.interactLivingEntity(stack, player, target, hand);
    }

    @Override
    public @NotNull InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            if (MobUtil.isShifting(player)) {
                if (SEHelper.getAllyEntityTypes(player).isEmpty()){
                    player.sendSystemMessage(Component.translatable("info.goety.goodwill.emptyTypes"));
                } else {
                    player.sendSystemMessage(Component.translatable("info.goety.goodwill.type"));
                    for (EntityType<?> entityType : SEHelper.getAllyEntityTypes(player)) {
                        player.sendSystemMessage(Component.translatable(entityType.getDescriptionId()));
                    }
                }
            } else {
                if (SEHelper.getAllyEntities(player).isEmpty()){
                    player.sendSystemMessage(Component.translatable("info.goety.goodwill.empty"));
                } else {
                    player.sendSystemMessage(Component.translatable("info.goety.grimoire.goodwill"));
                    for (Entity entity : SEHelper.getAllyEntities(player)) {
                        player.sendSystemMessage(entity.getDisplayName());
                    }
                }
            }
        }
        return InteractionResult.CONSUME;
    }
}
