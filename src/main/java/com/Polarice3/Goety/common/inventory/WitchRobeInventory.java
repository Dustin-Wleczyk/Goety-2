package com.Polarice3.Goety.common.inventory;

import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.PotionIngredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Code based from @cnlimiter's Portable-Craft mod
 */
public class WitchRobeInventory extends SimpleContainer implements MenuProvider {
    /**
     * item.get(0 - 2) = Outputs
     * item.get(3) = Catalyst
     * item.get(4) = Fuel
     */
    private static final int BREW_DURATION = 400;
    private static final int FUEL_PER_CHARGE = 20;
    private static final int[] SLOTS_FOR_SIDES = new int[]{0, 1, 2, 4};
    private final NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);
    private final Runnable markDirty;
    private int brewTime;
    private boolean[] lastPotionCount;
    private Item ingredient;
    private int fuel;
    private final RecipeManager.CachedCheck<BrewingInput, BrewingRecipe> recipes =
            RecipeManager.createCheck(RecipeType.BREWING);
    protected final ContainerData dataAccess = new ContainerData() {
        public int get(int pIndex) {
            return switch (pIndex) {
                case 0 -> brewTime;
                case 1 -> fuel;
                case 2 -> BREW_DURATION;
                case 3 -> FUEL_PER_CHARGE;
                default -> 0;
            };
        }

        public void set(int pIndex, int pValue) {
            switch (pIndex) {
                case 0 -> brewTime = pValue;
                case 1 -> fuel = pValue;
            }

        }

        public int getCount() {
            return 4;
        }
    };
    private int inventoryNum;
    private int increaseSpeed;
    private double rest;
    private LivingEntity livingEntity;


    WitchRobeInventory(Runnable markDirty) {
        this.markDirty = markDirty;
    }

    WitchRobeInventory(Runnable markDirty, State state) {
        this(markDirty);
        this.inventoryNum = state.inventoryId();
        this.brewTime = state.brewTime();
        this.fuel = state.fuel();
        this.increaseSpeed = state.increaseSpeed();
        this.rest = state.rest();
        for (ItemStackWithSlot item : state.items()) {
            if (item.isValidInContainer(this.items.size())) {
                this.items.set(item.slot(), item.stack());
            }
        }
        if (this.brewTime > 0) {
            this.ingredient = this.items.get(3).getItem();
        }
    }

    record State(List<ItemStackWithSlot> items, int inventoryId, int brewTime, int fuel,
                 int increaseSpeed, double rest) {
        static final Codec<State> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ItemStackWithSlot.CODEC.listOf().optionalFieldOf("Items", List.of()).forGetter(State::items),
                Codec.INT.optionalFieldOf("InventoryNum", 0).forGetter(State::inventoryId),
                Codec.INT.optionalFieldOf("BrewTime", 0).forGetter(State::brewTime),
                Codec.INT.optionalFieldOf("Fuel", 0).forGetter(State::fuel),
                Codec.INT.optionalFieldOf("increaseSpeed", 0).forGetter(State::increaseSpeed),
                Codec.DOUBLE.optionalFieldOf("rest", 0.0D).forGetter(State::rest)
        ).apply(instance, State::new));
    }

    State snapshot() {
        List<ItemStackWithSlot> stacks = new ArrayList<>();
        for (int slot = 0; slot < this.items.size(); slot++) {
            ItemStack stack = this.items.get(slot);
            if (!stack.isEmpty()) {
                stacks.add(new ItemStackWithSlot(slot, stack.copy()));
            }
        }
        return new State(stacks, this.inventoryNum, this.brewTime, this.fuel, this.increaseSpeed, this.rest);
    }

    public int getInventoryNum() {
        return this.inventoryNum;
    }

    public void setInventoryNum(int inventoryNum) {
        this.inventoryNum = inventoryNum;
        this.setChanged();
    }

    public int getIncreaseSpeed() {
        return this.increaseSpeed;
    }

    public void setIncreaseSpeed(int increaseSpeed) {
        this.increaseSpeed = increaseSpeed;
        this.setChanged();
    }

    public double getRest() {
        return this.rest;
    }

    public void setRest(double newrest) {
        this.rest = newrest;
        this.setChanged();
    }

    public LivingEntity getLivingEntity(){
        return this.livingEntity;
    }

    public void setLivingEntity(LivingEntity livingEntity){
        this.livingEntity = livingEntity;
    }

    public void tick() {
        double x = (double) (this.increaseSpeed * 720) / 100.0D;
        int time = (int) Math.floor(1.0D + x + this.rest);
        this.setRest(1.0D + x + this.rest - (double) time);

        if (this.getLivingEntity() != null){
            if (CuriosFinder.hasWitchHat(this.getLivingEntity())) {
                if (this.fuel < FUEL_PER_CHARGE) {
                    Level level = this.getLivingEntity().level();
                    if (level.isDarkOutside() && !level.isRaining() && level.canSeeSky(this.getLivingEntity().blockPosition())) {
                        if (this.getLivingEntity().tickCount % 100 == 0 && level.getRandom().nextFloat() <= 0.25F) {
                            ++this.fuel;
                            this.setChanged();
                        }
                    }
                }
            }
        }

        for (int a = 0; a < time; ++a) {
            ItemStack itemstack = this.items.get(4);
            if (this.fuel <= 0 && itemstack.isStackable() && !itemstack.isEmpty()) {
                this.fuel = FUEL_PER_CHARGE;
                itemstack.shrink(1);
                this.setChanged();
            }

            boolean flag = this.isBrewable();
            boolean flag1 = this.brewTime > 0;
            ItemStack itemstack1 = this.items.get(3);
            if (flag1) {
                --this.brewTime;
                boolean flag2 = this.brewTime == 0;
                if (flag2 && flag) {
                    this.doBrew();
                    this.setChanged();
                } else if (!flag) {
                    this.brewTime = 0;
                    this.setChanged();
                } else if (this.ingredient != itemstack1.getItem()) {
                    this.brewTime = 0;
                    this.setChanged();
                }
            } else if (flag && this.fuel > 0) {
                --this.fuel;
                this.brewTime = BREW_DURATION;
                this.ingredient = itemstack1.getItem();
                this.setChanged();
            }

            boolean[] aboolean = this.getPotionBits();
            if (!Arrays.equals(aboolean, this.lastPotionCount)) {
                this.lastPotionCount = aboolean;
            }
        }
    }

    public int getContainerSize() {
        return this.items.size();
    }

    public boolean isEmpty() {
        for (ItemStack itemstack : this.items) {
            if (!itemstack.isEmpty()) {
                return false;
            }
        }

        return true;
    }


    public boolean[] getPotionBits() {
        boolean[] aboolean = new boolean[3];

        for (int i = 0; i < 3; ++i) {
            if (!this.items.get(i).isEmpty()) {
                aboolean[i] = true;
            }
        }

        return aboolean;
    }

    public boolean isBrewable() {
        ItemStack reagent = this.items.get(3);
        if (reagent.isEmpty() || this.livingEntity == null
                || !(this.livingEntity.level() instanceof ServerLevel level)) {
            return false;
        }
        for (int slot : SLOTS_FOR_SIDES) {
            ItemStack stack = this.items.get(slot);
            if (stack.getCount() == 1 && this.recipes.getRecipeFor(new BrewingInput(stack, reagent), level).isPresent()) {
                return true;
            }
        }
        return false;
    }

    private void doBrew() {
        if (this.livingEntity == null || !(this.livingEntity.level() instanceof ServerLevel level)
                || EventHooks.onPotionAttemptBrew(this.items)) {
            return;
        }
        ItemStack itemstack = this.items.get(3);
        for (int slot : SLOTS_FOR_SIDES) {
            ItemStack stack = this.items.get(slot);
            if (stack.getCount() == 1) {
                BrewingInput input = new BrewingInput(stack, itemstack);
                this.recipes.getRecipeFor(input, level)
                        .ifPresent(recipe -> this.items.set(slot, recipe.value().assemble(input)));
            }
        }
        EventHooks.onPotionBrewed(this.items);
        ItemStackTemplate remainder = itemstack.getItem().getCraftingRemainder(itemstack);
        itemstack.shrink(1);
        if (itemstack.isEmpty() && remainder != null) {
            itemstack = remainder.create();
        }

        this.playSound(SoundEvents.BREWING_STAND_BREW);

        this.items.set(3, itemstack);
    }

    public static boolean isAirOrEmpty(ItemStack itemStack){
        return itemStack.isEmpty() || itemStack.is(Items.AIR);
    }

    public boolean inputEmpty(){
        return isAirOrEmpty(this.items.get(0)) || isAirOrEmpty(this.items.get(1)) || isAirOrEmpty(this.items.get(2));
    }

    public boolean isWaterOrEmpty(){
        boolean[] flag = {false, false, false};
        if (!inputEmpty()) {
            flag[0] = this.items.get(0).getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion().filter(Potions.WATER::equals).isPresent() || isAirOrEmpty(this.items.get(0));
            flag[1] = this.items.get(1).getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion().filter(Potions.WATER::equals).isPresent() || isAirOrEmpty(this.items.get(1));
            flag[2] = this.items.get(2).getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion().filter(Potions.WATER::equals).isPresent() || isAirOrEmpty(this.items.get(2));
        }

        return flag[0] && flag[1] && flag[2];
    }

    public boolean needsFuel(){
        return this.fuel <= 5;
    }

    public void addFuel(ItemStack itemStack){
        if (canPlaceItem(4, itemStack)){
            if (this.items.get(4).getCount() != 64) {
                if (this.items.get(4).isEmpty()) {
                    ItemStack newItem = itemStack.copy();
                    newItem.setCount(1);
                    this.items.set(4, newItem);
                } else {
                    this.items.get(4).grow(1);
                }
                itemStack.shrink(1);
                this.playSound(SoundEvents.FIRECHARGE_USE);
                this.setChanged();
            }
        }
    }

    public void autoAddWaterBottles(ItemStack itemStack){
        if (itemStack.is(Items.GLASS_BOTTLE)){
            if (this.inputEmpty()){
                this.addBottles(itemStack, PotionContents.createItemStack(Items.POTION, Potions.WATER));
                this.playSound(SoundEvents.BOTTLE_FILL);
            }
        }
    }

    public boolean sameItem(ItemStack first, ItemStack second) {
        return !second.isEmpty() && first.is(second.getItem());
    }

    public void addBottlesOrCatalyst(ItemStack itemStack){
        if (canPlaceItem(3, itemStack) && (isAirOrEmpty(this.items.get(3)) || sameItem(itemStack, this.items.get(3)) && this.items.get(3).getCount() < 64)){
            this.items.set(3, itemStack.copy());
            itemStack.shrink(1);
            this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC.value());
            this.setChanged();
        } else if (canPlaceItem(0, itemStack) || canPlaceItem(1, itemStack) || canPlaceItem(2, itemStack)){
            this.addBottles(itemStack, itemStack.copy());
        }
    }

    public void addBottles(ItemStack input, ItemStack newStack){
        for (int i = 0; i < 3; i++){
            if (isAirOrEmpty(this.items.get(i)) && input.getCount() > 0){
                this.items.set(i, newStack);
                input.shrink(1);
                this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC.value());
                this.setChanged();
            }
        }
    }

    public void extractPotions(){
        for (int i = 0; i < 3; i++){
            if (!this.items.get(i).isEmpty()){
                if (this.getLivingEntity() instanceof Player player){
                    if (player.getInventory().add(this.items.get(i))){
                        this.playSound(SoundEvents.ITEM_PICKUP);
                    } else {
                        BlockPos blockPos = this.getLivingEntity().blockPosition();
                        ItemEntity itemEntity = new ItemEntity(this.getLivingEntity().level(), blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.items.get(i));
                        this.getLivingEntity().level().addFreshEntity(itemEntity);
                        this.playSound(SoundEvents.ITEM_FRAME_REMOVE_ITEM);
                    }
                    this.items.get(i).shrink(1);
                }
            }
        }
        this.setChanged();
    }

    public void playSound(SoundEvent soundEvent){
        if (this.getLivingEntity() != null) {
            this.getLivingEntity().playSound(soundEvent);
            if (!this.getLivingEntity().level().isClientSide()) {
                if (this.getLivingEntity() instanceof ServerPlayer serverPlayer) {
                    ModNetwork.sendTo(serverPlayer, new SPlayPlayerSoundPacket(soundEvent, 1.0F, 1.0F));
                }
            }
        }
    }

    @Override
    public void setChanged() {
        this.markDirty.run();
    }

    @Override
    public ItemStack getItem(int pIndex) {
        return pIndex >= 0 && pIndex < this.items.size() ? this.items.get(pIndex) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int pIndex, int pCount) {
        return ContainerHelper.removeItem(this.items, pIndex, pCount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int pIndex) {
        return ContainerHelper.takeItem(this.items, pIndex);
    }

    @Override
    public void setItem(int pIndex, ItemStack pStack) {
        if (pIndex >= 0 && pIndex < this.items.size()) {
            this.items.set(pIndex, pStack);
        }

    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return true;
    }

    @Override
    public boolean canPlaceItem(int pIndex, ItemStack pStack) {
        if (pIndex == 4) {
            return pStack.is(Items.BLAZE_POWDER);
        }
        if (this.livingEntity == null) {
            return false;
        }
        var recipeAccess = this.livingEntity.level().recipeAccess();
        if (pIndex == 3) {
            return recipeAccess.propertySet(RecipePropertySet.BREWING_REAGENTS).test(pStack);
        }
        return PotionIngredient.isPotionInput(pStack, recipeAccess) && this.getItem(pIndex).isEmpty();
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("item.goety.witch_robe.brew");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pId, Inventory pPlayer, Player p_createMenu_3_) {
        return new BrewingStandMenu(pId, pPlayer, this, this.dataAccess);
    }
}
