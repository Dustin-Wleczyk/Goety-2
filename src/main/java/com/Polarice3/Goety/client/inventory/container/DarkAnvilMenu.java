package com.Polarice3.Goety.client.inventory.container;

import net.minecraft.core.component.DataComponents;
import com.Polarice3.Goety.utils.WorldRules;
import com.Polarice3.Goety.common.blocks.DarkAnvilBlock;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.mixin.AnvilMenuAccess;
import net.minecraft.core.Holder;
import net.neoforged.neoforge.common.CommonHooks;
import net.minecraft.util.StringUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraft.world.item.enchantment.ItemEnchantments;

public class DarkAnvilMenu extends AnvilMenu {
    public DarkAnvilMenu(int p_39008_, Inventory p_39009_, ContainerLevelAccess p_39010_) {
        super(p_39008_, p_39009_, p_39010_);
    }

    public DarkAnvilMenu(int i, Inventory inventory, FriendlyByteBuf friendlyByteBuf) {
        this(i, inventory, ContainerLevelAccess.NULL);
    }

    public MenuType<?> getType() {
        return ModContainerType.DARK_ANVIL.get();
    }

    protected boolean isValidBlock(BlockState p_39019_) {
        return p_39019_.is(ModTags.Blocks.DARK_ANVILS);
    }

    protected boolean mayPickup(Player p_39023_, boolean p_39024_) {
        return (p_39023_.getAbilities().instabuild || p_39023_.experienceLevel >= this.getCost()) && this.getCost() > 0;
    }

    protected void onTake(Player p_150474_, ItemStack p_150475_) {
        ItemStack leftInput = this.inputSlots.getItem(0).copy();
        ItemStack rightInput = this.inputSlots.getItem(1).copy();
        if (CommonHooks.fireAnvilCraftPre(this, p_150474_, p_150475_, leftInput, rightInput).isCanceled()) {
            return;
        }
        if (!p_150474_.getAbilities().instabuild) {
            if (MainConfig.DarkAnvilTakePoints.get()){
                p_150474_.giveExperiencePoints(-this.getCost());
            } else {
                p_150474_.giveExperienceLevels(-this.getCost());
            }
        }

        this.inputSlots.setItem(0, ItemStack.EMPTY);
        if (this.repairItemCountCost > 0) {
            ItemStack itemstack = this.inputSlots.getItem(1);
            if (!itemstack.isEmpty() && itemstack.getCount() > this.repairItemCountCost) {
                itemstack.shrink(this.repairItemCountCost);
                this.inputSlots.setItem(1, itemstack);
            } else {
                this.inputSlots.setItem(1, ItemStack.EMPTY);
            }
        } else {
            this.inputSlots.setItem(1, ItemStack.EMPTY);
        }

        this.setCost(0);
        this.access.execute((p_150479_, p_150480_) -> {
            BlockState blockstate = p_150479_.getBlockState(p_150480_);
            if (!p_150474_.getAbilities().instabuild && blockstate.is(ModTags.Blocks.DARK_ANVILS) && p_150474_.getRandom().nextFloat() < 0.05F) {
                BlockState blockstate1 = DarkAnvilBlock.damage(blockstate);
                if (blockstate1 == null) {
                    p_150479_.removeBlock(p_150480_, false);
                    for (int i = 0; i < 12; ++i) {
                        if (WorldRules.get(player.level(), GameRules.BLOCK_DROPS) && !player.level().restoringBlockSnapshots) {
                            ItemStack itemStack = new ItemStack(ModItems.DARK_ALLOY_INGOT.get());
                            double d0 = (double) (player.level().getRandom().nextFloat() * 0.5F) + 0.25D;
                            double d1 = (double) (player.level().getRandom().nextFloat() * 0.5F) + 0.25D;
                            double d2 = (double) (player.level().getRandom().nextFloat() * 0.5F) + 0.25D;
                            ItemEntity itementity = new ItemEntity(player.level(), (double) p_150480_.getX() + d0, (double) p_150480_.getY() + d1, (double) p_150480_.getZ() + d2, itemStack);
                            itementity.setDefaultPickUpDelay();
                            player.level().addFreshEntity(itementity);
                        }
                    }
                    p_150479_.levelEvent(1029, p_150480_, 0);
                } else {
                    p_150479_.setBlock(p_150480_, blockstate1, 2);
                    p_150479_.levelEvent(1030, p_150480_, 0);
                }
            } else {
                p_150479_.levelEvent(1030, p_150480_, 0);
            }

        });
        CommonHooks.fireAnvilCraftPost(this, p_150474_, p_150475_, leftInput, rightInput);
    }

    @Override
    protected void createResultInternal() {
        String itemName = ((AnvilMenuAccess) this).goety$getItemName();
        ItemStack itemstack = this.inputSlots.getItem(0);
        this.setCost(1);
        int i = 0;
        long j = 0;
        int k = 0;
        this.repairItemCountCost = 0;
        if (itemstack.isEmpty()) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            this.setCost(0);
        } else {
            ItemStack itemstack1 = itemstack.copy();
            ItemStack itemstack2 = this.inputSlots.getItem(1);
            ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(itemstack1));
            j += (long) itemstack.getOrDefault(DataComponents.REPAIR_COST, 0) + itemstack2.getOrDefault(DataComponents.REPAIR_COST, 0);
            boolean flag = false;

            if (!itemstack2.isEmpty()) {
                flag = !itemstack2.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
                if (itemstack1.isDamageableItem() && itemstack.isValidRepairItem(itemstack2)) {
                    int l2 = Math.min(itemstack1.getDamageValue(), itemstack1.getMaxDamage() / 4);
                    if (l2 <= 0) {
                        this.resultSlots.setItem(0, ItemStack.EMPTY);
                        this.setCost(0);
                        return;
                    }

                    int i3;
                    for(i3 = 0; l2 > 0 && i3 < itemstack2.getCount(); ++i3) {
                        int j3 = itemstack1.getDamageValue() - l2;
                        itemstack1.setDamageValue(j3);
                        ++i;
                        l2 = Math.min(itemstack1.getDamageValue(), itemstack1.getMaxDamage() / 4);
                    }

                    this.repairItemCountCost = i3;
                } else {
                    if (!flag && (!itemstack1.is(itemstack2.getItem()) || !itemstack1.isDamageableItem())) {
                        this.resultSlots.setItem(0, ItemStack.EMPTY);
                        this.setCost(0);
                        return;
                    }

                    if (itemstack1.isDamageableItem() && !flag) {
                        int l = itemstack.getMaxDamage() - itemstack.getDamageValue();
                        int i1 = itemstack2.getMaxDamage() - itemstack2.getDamageValue();
                        int j1 = i1 + itemstack1.getMaxDamage() * 12 / 100;
                        int k1 = l + j1;
                        int l1 = itemstack1.getMaxDamage() - k1;
                        if (l1 < 0) {
                            l1 = 0;
                        }

                        if (l1 < itemstack1.getDamageValue()) {
                            itemstack1.setDamageValue(l1);
                            i += 2;
                        }
                    }

                    ItemEnchantments added = EnchantmentHelper.getEnchantmentsForCrafting(itemstack2);
                    boolean flag2 = false;
                    boolean flag3 = false;

                    for (var entry : added.entrySet()) {
                        Holder<Enchantment> key = entry.getKey();
                        Enchantment enchantment = key.value();
                        int current = enchantments.getLevel(key);
                        int incoming = entry.getIntValue();
                        int resultLevel = incoming == current ? incoming + 1 : Math.max(incoming, current);
                        boolean compatible = itemstack.supportsEnchantment(key) || this.player.hasInfiniteMaterials()
                                || itemstack.is(Items.ENCHANTED_BOOK);
                        for (Holder<Enchantment> existing : enchantments.keySet()) {
                            if (!key.equals(existing) && !Enchantment.areCompatible(key, existing)) {
                                compatible = false;
                                ++i;
                            }
                        }

                        if (!compatible) {
                            flag3 = true;
                            continue;
                        }

                        flag2 = true;
                        if (!MainConfig.DarkAnvilIgnoreMaxLevels.get()) {
                            resultLevel = Math.min(resultLevel, enchantment.getMaxLevel());
                        }
                        resultLevel = Math.max(resultLevel, Math.max(current, incoming));
                        enchantments.set(key, resultLevel);
                        int fee = enchantment.getAnvilCost();
                        if (flag) {
                            fee = Math.max(1, fee / 2);
                        }
                        i += fee * resultLevel;
                        if (itemstack.getCount() > 1) {
                            i = MainConfig.DarkAnvilRepairCost.get();
                        }
                    }

                    if (flag3 && !flag2) {
                        this.resultSlots.setItem(0, ItemStack.EMPTY);
                        this.setCost(0);
                        return;
                    }
                }
            }

            if (itemName != null && !StringUtil.isBlank(itemName)) {
                if (!itemName.equals(itemstack.getHoverName().getString())) {
                    k = 1;
                    i += k;
                    itemstack1.set(DataComponents.CUSTOM_NAME, Component.literal(itemName));
                }
            } else if (itemstack.has(DataComponents.CUSTOM_NAME)) {
                k = 1;
                i += k;
                itemstack1.remove(DataComponents.CUSTOM_NAME);
            }

            this.setCost((int) Math.min(Integer.MAX_VALUE, j + i));
            if (i <= 0) {
                itemstack1 = ItemStack.EMPTY;
            }

            if (this.getCost() > MainConfig.DarkAnvilRepairCost.get()){
                this.setCost(MainConfig.DarkAnvilRepairCost.get());
            }

            if (k == i && k > 0) {
                this.setCost(1);
            }

            if (MainConfig.DarkAnvilCap.get() && this.getCost() >= MainConfig.DarkAnvilRepairCost.get() && !this.player.getAbilities().instabuild) {
                itemstack1 = ItemStack.EMPTY;
            }

            if (!itemstack1.isEmpty()) {
                int k2 = itemstack1.getOrDefault(DataComponents.REPAIR_COST, 0);
                if (!itemstack2.isEmpty() && k2 < itemstack2.getOrDefault(DataComponents.REPAIR_COST, 0)) {
                    k2 = itemstack2.getOrDefault(DataComponents.REPAIR_COST, 0);
                }

                if (k != i || k == 0) {
                    k2 = calculateIncreasedRepairCost(k2);
                }

                itemstack1.set(DataComponents.REPAIR_COST, k2);
                EnchantmentHelper.setEnchantments(itemstack1, enchantments.toImmutable());
            }

            this.resultSlots.setItem(0, itemstack1);
            this.broadcastChanges();
        }
    }

    public static int calculateIncreasedRepairCost(int repairCost) {
        return repairCost == Integer.MAX_VALUE ? repairCost : repairCost + 1;
    }

    public void setMaximumCost(int value) {
        this.setCost(value);
    }
}
