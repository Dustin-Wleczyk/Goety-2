package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.common.items.equipment.HammerItem;
import com.Polarice3.Goety.common.items.equipment.DarkScytheItem;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.component.Consumable;
import java.util.Optional;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.minecraft.world.SimpleContainer;
import net.minecraft.util.Prediction;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.items.armor.GoetyArmorItem;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.ModTiers;
import com.Polarice3.Goety.common.items.armor.MaleficHelm;
import com.Polarice3.Goety.common.items.equipment.PhilosophersMaceItem;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.init.ModTags;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.neoforged.neoforge.fluids.FluidType;

import javax.annotation.Nullable;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class ItemHelper {
    public static boolean isMaterialTool(ItemStack stack) {
        return stack.has(DataComponents.TOOL) && stack.has(DataComponents.WEAPON)
                && (stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES) || stack.is(ItemTags.PICKAXES)
                        || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES)
                        || stack.getItem() instanceof HammerItem
                        || stack.getItem() instanceof DarkScytheItem);
    }

    public static boolean isMeat(ItemStack stack) {
        return stack.has(DataComponents.FOOD) && stack.is(ItemTags.MEAT);
    }

    public static boolean hasFoodEffects(ItemStack stack) {
        Consumable consumable = stack.get(DataComponents.CONSUMABLE);
        return consumable != null && consumable.onConsumeEffects().stream()
                .anyMatch(ApplyStatusEffectsConsumeEffect.class::isInstance);
    }

    public static void applyFoodEffects(ItemStack stack, LivingEntity mob) {
        Consumable consumable = stack.get(DataComponents.CONSUMABLE);
        if (consumable != null && !mob.level().isClientSide()) {
            consumable.onConsumeEffects().stream()
                    .filter(ApplyStatusEffectsConsumeEffect.class::isInstance)
                    .forEach(effect -> effect.apply(mob.level(), stack, mob));
        }
    }

    public static void feedMob(LivingEntity mob, Player player, ItemStack stack) {
        Consumable consumable = stack.get(DataComponents.CONSUMABLE);
        if (stack.has(DataComponents.FOOD) && consumable != null) {
            consumable.onConsume(mob.level(), mob, stack.copyWithCount(1));
        } else {
            mob.gameEvent(GameEvent.EAT);
        }
        if (!player.hasInfiniteMaterials()) {
            stack.shrink(1);
        }
    }

    public static @Nullable ItemStackTemplate copyIngredient(ItemInstance instance, int count) {
        if (instance instanceof ItemStackTemplate template && count > 0) {
            return template.withCount(count);
        }
        if (instance instanceof ItemStack stack && !stack.isEmpty() && count > 0) {
            return ItemStackTemplate.fromNonEmptyStack(stack, count);
        }
        return null;
    }

    public static ItemStack craftingRemainder(ItemStack ingredient) {
        if (ingredient.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStackTemplate remainder = ingredient.getCraftingRemainder();
        return remainder == null ? ItemStack.EMPTY : remainder.create();
    }


    public static <T extends LivingEntity> void hurtAndRemove(ItemStack stack, int amount, T owner) {
        if (owner.level() instanceof ServerLevel level) {
            stack.hurtAndBreak(amount, level, owner, broken -> {});
        }
    }

    public static <T extends LivingEntity> void hurtAndBreak(ItemStack stack, int amount, T owner) {
        EquipmentSlot slot = stack == owner.getOffhandItem() ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND;
        stack.hurtAndBreak(amount, owner, slot);
    }

    public static void hurtNoEntity(ItemStack stack, int amount, Level level) {
        if (level instanceof ServerLevel serverLevel) {
            stack.hurtAndBreak(amount, serverLevel, (LivingEntity) null, broken -> {});
        }
    }

    public static ItemEntity itemEntityDrop(LivingEntity livingEntity, ItemStack itemStack){
        return new ItemEntity(livingEntity.level(), livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), itemStack);
    }

    public static void addItemEntity(Level level, BlockPos blockPos, ItemStack itemStack){
        double d0 = (double) (level.getRandom().nextFloat() * 0.5F) + 0.25D;
        double d1 = (double) (level.getRandom().nextFloat() * 0.5F) + 0.25D;
        double d2 = (double) (level.getRandom().nextFloat() * 0.5F) + 0.25D;
        ItemEntity itementity = new ItemEntity(level, (double) blockPos.getX() + d0, (double) blockPos.getY() + d1, (double) blockPos.getZ() + d2, itemStack);
        itementity.setDefaultPickUpDelay();
        level.addFreshEntity(itementity);
    }

    public static void addAndConsumeItem(Player player, InteractionHand hand, ItemStack toAdd) {
        addAndConsumeItem(player, hand, toAdd, true);
    }

    public static void addAndConsumeItem(Player player, InteractionHand hand, ItemStack toAdd, boolean addToInventory) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getCount() == 1) {
            if (!player.isCreative()) {
                player.setItemInHand(hand, toAdd);
            } else if (addToInventory){
                if (!player.getInventory().add(toAdd)) {
                    player.drop(toAdd, false, Prediction.SERVER_ONLY);
                }
            }
        } else {
            if (!player.isCreative()) {
                stack.shrink(1);
            }
            if (!player.getInventory().add(toAdd)) {
                player.drop(toAdd, false, Prediction.SERVER_ONLY);
            }
        }
    }

    public static boolean hasItem(Player player, Item item){
        return !findItem(player, item).isEmpty();
    }

    public static ItemStack findItem(Player playerEntity, Item item){
        ItemStack foundStack = ItemStack.EMPTY;
        for (int i = 0; i < playerEntity.getInventory().getContainerSize(); i++) {
            ItemStack itemStack = playerEntity.getInventory().getItem(i);
            if (!itemStack.isEmpty() && itemStack.getItem() == item) {
                foundStack = itemStack;
                break;
            }
        }
        return foundStack;
    }

    public static ItemStack findItem(Player playerEntity, Predicate<ItemStack> item){
        ItemStack foundStack = ItemStack.EMPTY;
        for (int i = 0; i < playerEntity.getInventory().getContainerSize(); i++) {
            ItemStack itemStack = playerEntity.getInventory().getItem(i);
            if (!itemStack.isEmpty() && item.test(itemStack)) {
                foundStack = itemStack;
                break;
            }
        }
        return foundStack;
    }

    public static boolean findHelmet(Player player, Item item){
        return player.getItemBySlot(EquipmentSlot.HEAD).getItem() == item;
    }

    public static boolean armorSet(LivingEntity living, ArmorMaterial material) {
        for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
            if (!(living.getItemBySlot(slot).getItem() instanceof GoetyArmorItem armor) || armor.getArmorMaterial() != material) {
                return false;
            }
        }
        return true;
    }

    public static boolean isFullEquipped(LivingEntity living){
        int i = 0;
        for (EquipmentSlot equipmentSlot : EquipmentSlot.values()){
            if (equipmentSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR){
                if (!living.getItemBySlot(equipmentSlot).isEmpty()){
                    ++i;
                }
            }
        }
        return i >= 4;
    }

    @Nullable
    public static EquipmentSlot armorSlot(ItemStack stack) {
        Equippable equipment = stack.get(DataComponents.EQUIPPABLE);
        if (equipment == null || !equipment.slot().isArmor()) {
            return null;
        }
        if (stack.getItem() instanceof GoetyArmorItem
                || stack.is(ItemTags.HEAD_ARMOR) || stack.is(ItemTags.CHEST_ARMOR)
                || stack.is(ItemTags.LEG_ARMOR) || stack.is(ItemTags.FOOT_ARMOR)) {
            return equipment.slot();
        }
        var attributes = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        return attributes.modifiers().stream().anyMatch(entry -> entry.attribute().equals(Attributes.ARMOR))
                ? equipment.slot() : null;
    }

    public static boolean isArmor(ItemStack stack) {
        return armorSlot(stack) != null;
    }

    public static boolean isFullArmored(LivingEntity living){
        int i = 0;
        for (EquipmentSlot equipmentSlot : EquipmentSlot.values()){
            if (equipmentSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR){
                if (isArmor(living.getItemBySlot(equipmentSlot))){
                    ++i;
                }
            }
        }
        return i >= 4;
    }

    public static boolean noArmor(LivingEntity living){
        int i = 0;
        for (EquipmentSlot equipmentSlot : EquipmentSlot.values()){
            if (equipmentSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR){
                if (living.getItemBySlot(equipmentSlot).isEmpty()){
                    ++i;
                }
            }
        }
        return i >= 4;
    }

    public static void repairTick(ItemStack stack, Entity entityIn, boolean isSelected){
        if (ItemConfig.SoulRepair.get()) {
            if (entityIn instanceof Player player) {
                if (!(player.isSwinging() && isSelected)) {
                    if (stack.isDamaged()) {
                        if (SEHelper.getSoulsContainer(player)){
                            int i = 1;
                            if (ItemConfig.SoulRepairEnchant.get()) {
                                var enchantments = player.level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
                                i += stack.getAllEnchantments(enchantments).size();
                            }
                            if (SEHelper.getSoulsAmount(player, ItemConfig.ItemsRepairAmount.get() * i)){
                                if (player.tickCount % 20 == 0) {
                                    stack.setDamageValue(stack.getDamageValue() - 1);
                                    SEHelper.decreaseSouls(player, ItemConfig.ItemsRepairAmount.get() * i);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public static boolean isValidFluidContainerToDrain(ItemStack stack, Fluid fluid) {
        return stack.getCount() == 1 && moveFluid(stack, fluid, false, false).isPresent();
    }

    public static ItemStack drain(Fluid fluid, ItemStack stack) {
        return moveFluid(stack, fluid, false, true).orElse(stack);
    }

    public static boolean isValidFluidContainerToFill(ItemStack stack, Fluid fluid) {
        return moveFluid(stack, fluid, true, false).isPresent();
    }

    public static ItemStack fill(Fluid fluid, ItemStack stack) {
        return moveFluid(stack, fluid, true, true).orElse(stack);
    }

    public static Optional<ItemStack> exchangeBucket(ItemStack stack, Fluid fluid, boolean fill) {
        return moveFluid(stack, fluid, fill, true);
    }

    private static Optional<ItemStack> moveFluid(ItemStack stack, Fluid fluid, boolean fill, boolean execute) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        // A single-item slot allows a fluid capability to replace, for example, an empty bucket with a water bucket.
        SimpleContainer container = new SimpleContainer(stack.copyWithCount(1));
        ItemAccess access = ItemAccess.forHandlerIndexStrict(VanillaContainerWrapper.ofUncached(container), 0);
        var handler = access.getCapability(Capabilities.Fluid.ITEM);
        if (handler == null) {
            return Optional.empty();
        }
        FluidResource resource = FluidResource.of(fluid);
        try (var transaction = Transaction.openRoot()) {
            int moved = fill
                    ? handler.insert(resource, FluidType.BUCKET_VOLUME, transaction)
                    : handler.extract(resource, FluidType.BUCKET_VOLUME, transaction);
            if (moved != FluidType.BUCKET_VOLUME) {
                return Optional.empty();
            }
            if (execute) {
                transaction.commit();
            }
            return Optional.of(container.getItem(0).copy());
        }
    }

    public static void setItemEffect(ItemStack stack, LivingEntity victim){
        if (ModTiers.isDark(stack)) {
            victim.addEffect(new MobEffectInstance(GoetyEffects.WANE, 60));
        }
        if (stack.is(ModItems.FELL_BLADE.get()) && victim.getRandom().nextBoolean()) {
            victim.addEffect(new MobEffectInstance(GoetyEffects.BUSTED, MathHelper.secondsToTicks(5)));
        }
        if (stack.is(ModItems.FROZEN_BLADE.get())) {
            victim.addEffect(new MobEffectInstance(GoetyEffects.FREEZING, MathHelper.secondsToTicks(2)));
        }
        if (stack.getItem() instanceof PhilosophersMaceItem) {
            int i2 = ModEnchantments.level(stack, Enchantments.LOOTING);
            victim.addEffect(new MobEffectInstance(GoetyEffects.GOLD_TOUCHED, 300, i2));
        }
    }

    //Stolen from @Vazkii: https://github.com/VazkiiMods/Botania/blob/1.20.x/Xplat/src/main/java/vazkii/botania/client/gui/TooltipHandler.java
    public static Component getShiftInfoTooltip() {
        Component shift = Component.literal("SHIFT").withStyle(ChatFormatting.AQUA);
        return Component.translatable("info.goety.item_info", shift).withStyle(ChatFormatting.GRAY);
    }

    public static void addOnShift(List<Component> tooltip, Runnable lambda) {
        addOnShift(tooltip::add, lambda);
    }

    public static void addOnShift(java.util.function.Consumer<Component> tooltip, Runnable lambda) {
        if (Minecraft.getInstance().hasShiftDown()) {
            lambda.run();
        } else {
            tooltip.accept(getShiftInfoTooltip());
        }
    }

    public static boolean sameBanner(ItemStack first, ItemStack second) {
        if (!(first.getItem() instanceof BannerItem) || !(second.getItem() instanceof BannerItem)) {
            return false;
        }

        BannerPatternLayers firstPatterns = first.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        BannerPatternLayers secondPatterns = second.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        return !firstPatterns.layers().isEmpty() && firstPatterns.equals(secondPatterns);
    }

    public static int repairPlayerItems(Player player, int experience) {
        if (!(player.level() instanceof ServerLevel level)) {
            return experience;
        }

        while (experience > 0) {
            var equipped = EnchantmentHelper.getRandomItemWith(
                    EnchantmentEffectComponents.REPAIR_WITH_XP, player, ItemStack::isDamaged);
            if (equipped.isEmpty()) {
                break;
            }

            ItemStack item = equipped.get().itemStack();
            int capacity = EnchantmentHelper.modifyDurabilityToRepairFromXp(
                    level, item, (int) (experience * item.getXpRepairRatio()));
            int repaired = Math.min(capacity, item.getDamageValue());
            if (repaired <= 0) {
                break;
            }
            item.setDamageValue(item.getDamageValue() - repaired);
            experience -= repaired * experience / capacity;
        }
        return experience;
    }

    public static InteractionResult getVoidBottle(Player player, Level world, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (stack.isEmpty() || !stack.is(Items.GLASS_BOTTLE) || world.dimension().identifier().toString().contains("aether")) {
            return InteractionResult.PASS;
        }

        BlockHitResult result = Item.getPlayerPOVHitResult(world, player, ClipContext.Fluid.ANY);

        if (result.getLocation().y <= world.getMinY()) {
            if (!world.isClientSide()) {
                ItemStack enderAir = new ItemStack(ModItems.VOID_BOTTLE.get());
                player.getInventory().placeItemBackInInventory(enderAir, Prediction.SERVER_ONLY);
                stack.shrink(1);
                world.playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.5F, 1.0F);
                world.gameEvent(player, GameEvent.FLUID_PICKUP, player.position());
            }

            return (world.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        }

        return InteractionResult.PASS;
    }

    public static boolean hasMaleficHelm(LivingEntity wearer) {
        ItemStack itemStack = wearer.getItemBySlot(EquipmentSlot.HEAD);
        if (itemStack.getItem() instanceof MaleficHelm helm) {
            return !helm.isBroken(itemStack);
        }
        return false;
    }

    public static boolean isWreckable(ItemStack itemStack) {
        return (itemStack.isDamageableItem() || itemStack.is(ModTags.Items.WRECKABLE)) && !itemStack.is(ModTags.Items.UNWRECKABLE);
    }

    public static final Map<ItemLike, DyeColor> DYE_BY_WOOL = Util.make(() -> {
        Map<ItemLike, DyeColor> colors = new HashMap<>();
        ColorCollection.zipApply(Items.WOOL, ColorCollection.VALUES, colors::put);
        return colors;
    });

    public static final Map<DyeColor, ItemLike> ITEM_BY_DYE = Util.make(() -> {
        Map<DyeColor, ItemLike> items = new EnumMap<>(DyeColor.class);
        ColorCollection.zipApply(ColorCollection.VALUES, Blocks.WOOL, items::put);
        return items;
    });
}
