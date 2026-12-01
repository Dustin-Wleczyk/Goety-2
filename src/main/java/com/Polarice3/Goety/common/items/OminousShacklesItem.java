package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.common.entities.ally.illager.raider.Prisoner;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ServantUtil;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class OminousShacklesItem extends Item {
    public OminousShacklesItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        Level level = player.level();
        if (!level.isClientSide()) {
            if (target instanceof AbstractVillager villager && !villager.isBaby() && !villager.getType().builtInRegistryHolder().is(ModTags.EntityTypes.UNSHACKLEABLE)) {
                Prisoner prisoner = ServantUtil.takePrisoner(villager);
                if (prisoner != null) {
                    prisoner.setTrueOwner(player);
                    for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(16.0D))) {
                        if (mob instanceof Villager villager1) {
                            Brain<?> brain = villager1.getBrain();
                            Player player1 = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER).orElse(null);
                            if (player1 != null && player1 == player) {
                                if (villager1.getPlayerReputation(player) > -200) {
                                    villager1.getGossips().add(player.getUUID(), GossipType.MAJOR_NEGATIVE, 25);
                                }
                            }
                        }
                        if (mob.getType().builtInRegistryHolder().is(ModTags.EntityTypes.VILLAGE_GUARDS)) {
                            if (EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player) && !MobUtil.areAllies(mob, player)) {
                                if (mob instanceof IronGolem ironGolem) {
                                    if (!ironGolem.isPlayerCreated()) {
                                        ironGolem.setTarget(player);
                                    }
                                } else {
                                    mob.setTarget(player);
                                }
                            }
                        }
                    }
                    prisoner.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.OMINOUS_SHACKLES.get()));
                    prisoner.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
                    stack.shrink(1);
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return super.interactLivingEntity(stack, player, target, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        ChatFormatting main = ChatFormatting.DARK_PURPLE;

        if (stack.is(this)) {
            tooltip.accept(Component.translatable("info.goety.ominous_shackles").withStyle(main));
        }
    }
}
