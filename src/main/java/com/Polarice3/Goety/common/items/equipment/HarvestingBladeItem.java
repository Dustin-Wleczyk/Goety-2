package com.Polarice3.Goety.common.items.equipment;

import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ModUUIDUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

abstract class HarvestingBladeItem extends Item {
    private static final ResourceKey<Enchantment> SIPHON = ResourceKey.create(Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath("vanillatweaks", "siphon"));

    private final int miningRadius;

    protected HarvestingBladeItem(Properties properties, ToolMaterial material, TagKey<Item> repairs,
                                   double damage, double attackSpeed, boolean addsReach, int miningRadius) {
        super(properties.rarity(Rarity.UNCOMMON).durability(material.durability())
                .repairable(repairs).enchantable(material.enchantmentValue())
                .attributes(modifiers(damage, attackSpeed, addsReach))
                .delayedComponent(DataComponents.TOOL, registries -> new Tool(List.of(
                        Tool.Rule.minesAndDrops(HolderSet.direct(Blocks.COBWEB.builtInRegistryHolder()), 15.0F),
                        Tool.Rule.minesAndDrops(registries.lookupOrThrow(Registries.BLOCK)
                                .getOrThrow(BlockTags.MINEABLE_WITH_HOE), 8.0F)), 1.0F, 1, true)));
        this.miningRadius = miningRadius;
    }

    private static ItemAttributeModifiers modifiers(double damage, double attackSpeed, boolean addsReach) {
        var builder = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID,
                        damage - 1.0D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID,
                        attackSpeed - 4.0D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        if (addsReach) {
            builder.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(
                    Identifier.withDefaultNamespace(ModUUIDUtil.uuidString("item.goety.scythe.reach")),
                    1.0D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        }
        return builder.build();
    }

    public boolean getMineBlocks(Level level, BlockState state, BlockPos pos) {
        return state.getDestroySpeed(level, pos) >= 0.0F
                && (state.is(BlockTags.MINEABLE_WITH_HOE) || state.is(Blocks.COBWEB) || BlockFinder.isScytheBreak(state));
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return true;
        }
        boolean mineArea = this.getMineBlocks(serverLevel, state, pos);
        if (state.getDestroySpeed(serverLevel, pos) != 0.0F) {
            stack.hurtAndBreak(mineArea ? 1 : 2, miner, EquipmentSlot.MAINHAND);
        }
        if (mineArea) {
            serverLevel.playSound(null, pos, ModSounds.SCYTHE_HIT.get(), miner.getSoundSource(), 1.0F, 1.0F);
            for (BlockPos adjacent : BlockFinder.multiBlockBreak(miner, pos, this.miningRadius, this.miningRadius, this.miningRadius)) {
                BlockState adjacentState = serverLevel.getBlockState(adjacent);
                if (this.getMineBlocks(serverLevel, adjacentState, adjacent)
                        && BlockFinder.breakBlock(serverLevel, adjacent, stack, miner)
                        && adjacentState.getDestroySpeed(serverLevel, adjacent) != 0.0F) {
                    stack.hurtAndBreak(1, miner, EquipmentSlot.MAINHAND);
                }
            }
        }
        return true;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged) && slotChanged;
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(SIPHON) || enchantment.is(Enchantments.LOOTING)
                || enchantment.is(Enchantments.FORTUNE) || this.supportsEnchantment(stack, enchantment);
    }
}
