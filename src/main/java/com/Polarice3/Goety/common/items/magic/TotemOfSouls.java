package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.api.items.magic.ISoulContainer;
import com.Polarice3.Goety.api.items.magic.ITotem;
import com.Polarice3.Goety.common.blocks.CursedCageBlock;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.config.ItemConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.function.Consumer;

/**
 * Learned how to make Totem of Souls gain Soul Energy from codes by @Ipsis
 */
public class TotemOfSouls extends Item implements ITotem, ICurioItem {
    public int maxSouls;

    public TotemOfSouls(int maxSouls, Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.RARE));
        this.maxSouls = maxSouls;
    }

    public int getMaxSouls(){
        return this.maxSouls;
    }

    public ItemStack getEmptyTotem(){
        ItemStack emptySouls = new ItemStack(this);
        ITotem.setSoulsAmount(emptySouls, 0);
        ITotem.setMaxSoulAmount(emptySouls, this.getMaxSouls());
        return emptySouls;
    }

    public ItemStack getFilledTotem(){
        ItemStack maxSouls = new ItemStack(this);
        ITotem.setSoulsAmount(maxSouls, this.getMaxSouls());
        ITotem.setMaxSoulAmount(maxSouls, this.getMaxSouls());
        return maxSouls;
    }

    public int getBarColor(ItemStack stack) {
        float f = Math.max(0.0F, (float) (1.0F - amountColor(stack))/2.0F);
        return Mth.hsvToRgb(f, 1.0F, 1.0F);
    }

    public double amountColor(ItemStack stack){
        if (ISoulContainer.hasSoulData(stack)) {
            int Soulcount = ITotem.currentSouls(stack);
            int MaxSouls = ITotem.maximumSouls(stack);
            return 1.0D - (Soulcount / (double) MaxSouls);
        } else {
            return 1.0D;
        }
    }

    @Override
    public void onCraftedBy(ItemStack stack, Player player) {
        ITotem.setSoulsAmount(stack, 0);
        ITotem.setMaxSoulAmount(stack, this.getMaxSouls());
        super.onCraftedBy(stack, player);
    }

    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemInstance item) {
        int souls = ItemConfig.CraftingSouls.get();
        if (ISoulContainer.hasSoulData(item) && ISoulContainer.currentSouls(item) > souls) {
            ItemStack remainder = switch (item) {
                case ItemStack stack -> stack.copyWithCount(1);
                case ItemStackTemplate template -> template.withCount(1).create();
                default -> new ItemStack(item.typeHolder(), 1);
            };
            if (!ISoulContainer.hasSoulData(remainder)) {
                CustomData.update(DataComponents.CUSTOM_DATA, remainder, tag -> tag.merge(item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()));
            }
            ITotem.decreaseSouls(remainder, souls);
            return ItemStackTemplate.fromNonEmptyStack(remainder);
        }
        return this.getSpentRemainder();
    }

    protected @Nullable ItemStackTemplate getSpentRemainder() {
        return new ItemStackTemplate(ModItems.SPENT_TOTEM.get());
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        this.setTagTick(stack);
        super.inventoryTick(stack, level, owner, slot);
    }

    public static boolean isActivated(ItemStack itemStack){
        return ISoulContainer.hasSoulData(itemStack);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return ISoulContainer.hasSoulData(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack){
        if (ISoulContainer.hasSoulData(stack)) {
            int Soulcount = ITotem.currentSouls(stack);
            int MaxSouls = ITotem.maximumSouls(stack);
            return Math.round((Soulcount * 13.0F / MaxSouls));
        } else {
            return 0;
        }
    }

    public InteractionResult useOn(UseOnContext pContext) {
        Level world = pContext.getLevel();
        BlockPos blockpos = pContext.getClickedPos();
        BlockState blockstate = world.getBlockState(blockpos);
        if (blockstate.getBlock() instanceof CursedCageBlock cageBlock && !blockstate.getValue(CursedCageBlock.POWERED)) {
            ItemStack itemstack = pContext.getItemInHand();
            if (!world.isClientSide()) {
                cageBlock.setItem(world, blockpos, blockstate, itemstack);
                world.levelEvent(null, 1010, blockpos, Item.getId(this));
            }

            return InteractionResult.SUCCESS_SERVER;
        } else {
            return InteractionResult.PASS;
        }
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        if (ISoulContainer.hasSoulData(stack)) {
            int Soulcounts = ITotem.currentSouls(stack);
            int MaxSouls = ITotem.maximumSouls(stack);
            tooltip.accept(Component.translatable("info.goety.totem_of_souls.souls", Soulcounts, MaxSouls));
        }
    }

}
