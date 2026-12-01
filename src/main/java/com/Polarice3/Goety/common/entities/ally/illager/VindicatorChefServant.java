package com.Polarice3.Goety.common.entities.ally.illager;

import com.Polarice3.Goety.utils.ServantCrafting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import com.Polarice3.Goety.utils.ItemHelper;
import com.Polarice3.Goety.utils.EntitySaveData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.api.entities.IMobCrafter;
import com.Polarice3.Goety.common.entities.ai.IllagerChestGoal;
import com.Polarice3.Goety.common.entities.ai.MobCraftingGoal;
import com.Polarice3.Goety.common.entities.ai.MobFurnaceGoal;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.ModLootTables;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class VindicatorChefServant extends VindicatorServant implements IMobCrafter {
    protected static final EntityDataAccessor<Optional<BlockPos>> FURNACE_POS = SynchedEntityData.defineId(VindicatorChefServant.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    protected static final EntityDataAccessor<Optional<BlockPos>> CRAFT_TABLE_POS = SynchedEntityData.defineId(VindicatorChefServant.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    protected static final EntityDataAccessor<Boolean> COOKING = SynchedEntityData.defineId(VindicatorChefServant.class, EntityDataSerializers.BOOLEAN);

    public VindicatorChefServant(EntityType<? extends Owned> type, Level worldIn) {
        super(type, worldIn);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new CraftingGoal<>(this));
        this.goalSelector.addGoal(2, new CookingGoal<>(this));
    }

    public void throwGoal() {
        this.goalSelector.addGoal(3, new ChefThrowExcessFoodGoal(this));
        this.goalSelector.addGoal(3, new ThrowRottenFleshGoal(this));
        this.goalSelector.addGoal(4, new FeedRottenFleshGoal(this));
        this.goalSelector.addGoal(5, new ThrowLootGoal(this));
    }

    public void chestGoal() {
        super.chestGoal();
        this.goalSelector.addGoal(6, new LootUncookedFoodGoal<>(this));
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FURNACE_POS, Optional.empty());
        builder.define(CRAFT_TABLE_POS, Optional.empty());
        builder.define(COOKING, false);
    }

    public void addAdditionalSaveData(ValueOutput saveOutput) {
        super.addAdditionalSaveData(saveOutput);
        CompoundTag compound = new CompoundTag();
        this.saveCrafterData(compound);
        saveOutput.store(compound);
    }

    public void readAdditionalSaveData(ValueInput saveInput) {
        super.readAdditionalSaveData(saveInput);
        CompoundTag compound = EntitySaveData.read(saveInput);
        this.readCrafterData(compound);
    }

    @Override
    public void die(DamageSource pCause) {
        if (!this.isFurnaceActuallyCooking()) {
            this.setFurnaceLit(false);
        }
        super.die(pCause);
    }

    @Override
    public Optional<ResourceKey<LootTable>> goety$getDefaultLootTable() {
        if (this.isNatural()){
            return Optional.of(ModLootTables.key(ModLootTables.NATURAL_VINDICATOR_CHEF));
        } else {
            return super.goety$getDefaultLootTable();
        }
    }

    public Optional<BlockPos> getFurnacePos() {
        return this.entityData.get(FURNACE_POS);
    }

    public void setFurnacePos(@Nullable BlockPos trainPos) {
        this.entityData.set(FURNACE_POS, Optional.ofNullable(trainPos));
    }

    public Optional<BlockPos> getCraftTablePos() {
        return this.entityData.get(CRAFT_TABLE_POS);
    }

    public void setCraftTablePos(@Nullable BlockPos trainPos) {
        this.entityData.set(CRAFT_TABLE_POS, Optional.ofNullable(trainPos));
    }

    public void setUsingFurnace(boolean cooking) {
        this.entityData.set(COOKING, cooking);
    }

    public boolean isUsingFurnace() {
        return this.entityData.get(COOKING);
    }

    public boolean isFurnace(BlockState blockState) {
        return blockState.getBlock() instanceof FurnaceBlock || blockState.getBlock() instanceof SmokerBlock;
    }

    public void setCrafting(boolean crafting) {
        this.setUsingFurnace(crafting);
    }

    public boolean isCrafting() {
        return this.isUsingFurnace();
    }

    public boolean isCraftTable(BlockState blockState) {
        return blockState.getBlock() instanceof CraftingTableBlock || blockState.is(ModTags.Blocks.CHEF_WORK_TABLES);
    }

    public IllagerServantArmPose getArmPose() {
        if (this.isAggressive() || this.isUsingFurnace()) {
            return IllagerServantArmPose.ATTACKING;
        } else {
            return this.isCelebrating() ? IllagerServantArmPose.CELEBRATING : IllagerServantArmPose.CROSSED;
        }
    }

    public boolean validFood(ItemStack itemStack) {
        FoodProperties foodProperties = itemStack.get(DataComponents.FOOD);
        if (foodProperties == null) {
            return false;
        } else {
            return !ItemHelper.hasFoodEffects(itemStack) || ItemHelper.isMeat(itemStack) || itemStack.is(Items.ROTTEN_FLESH);
        }
    }

    @Override
    public boolean canEat(ItemStack itemStack) {
        FoodProperties foodProperties = itemStack.get(DataComponents.FOOD);
        if (foodProperties == null) {
            return false;
        } else if (ItemHelper.isMeat(itemStack) && foodProperties.nutrition() <= 3) {
            return false;
        }
        return super.canEat(itemStack);
    }

    public static ItemStack canCook(ItemStack stack, ServerLevel level) {
        return ServantCrafting.smelt(stack, level);
    }

    public static boolean validCook(ItemStack stack, ServerLevel level) {
        return validCraft(canCook(stack, level));
    }

    public boolean validLootToStore(ItemStack itemStack) {
        boolean flag = super.validLootToStore(itemStack);
        if (this.level() instanceof ServerLevel serverLevel) {
            return flag && !isCraftingIngredient(itemStack, serverLevel);
        }
        return flag;
    }

    @Nullable
    public static CraftingRecipe findSatisfiableRecipe(ItemStack stack, ServerLevel level, Container inventory) {
        List<CraftingRecipe> recipes = ServantCrafting.recipes(level).toList();
        return recipes.stream()
                .filter(recipe -> {
                    ItemStack result = ServantCrafting.preview(recipe);
                    if (result.isEmpty() || !validCraft(result)) {
                        return false;
                    }

                    if (recipe.placementInfo().ingredients().stream().noneMatch(ing -> ing.test(stack))) {
                        return false;
                    }

                    return ServantCrafting.canCraft(recipe, inventory);
                })
                .findFirst()
                .orElse(null);
    }

    public static ItemStack canCraft(ItemStack stack, ServerLevel level, Container inventory) {
        CraftingRecipe recipe = findSatisfiableRecipe(stack, level, inventory);
        return recipe != null ? ServantCrafting.preview(recipe) : ItemStack.EMPTY;
    }

    public static int craftIngredientCount(ItemStack stack, ServerLevel level, SimpleContainer inventory) {
        CraftingRecipe recipe = findSatisfiableRecipe(stack, level, inventory);
        if (recipe == null) {
            return 0;
        }
        return (int) recipe.placementInfo().ingredients().stream()
                .filter(ingredient -> ingredient.test(stack))
                .count();
    }

    public static boolean isCraftingIngredient(ItemStack stack, ServerLevel level) {
        List<CraftingRecipe> recipes = ServantCrafting.recipes(level).toList();
        if (stack.isEmpty()) {
            return false;
        }
        return recipes.stream().anyMatch(recipe -> {
            ItemStack result = ServantCrafting.preview(recipe);
            return validCraft(result) && recipe.placementInfo().ingredients().stream()
                    .anyMatch(ingredient -> ingredient.test(stack));
        });
    }

    public static boolean validCraft(ItemStack itemStack) {
        return (itemStack.has(DataComponents.FOOD) || itemStack.is(ModTags.Items.CHEF_CAN_COOK)) && !itemStack.is(ModTags.Items.CHEF_CANNOT_COOK);
    }

    @Override
    public InteractionResult mobInteract(Player pPlayer, InteractionHand pHand) {
        if (this.getTrueOwner() != null && pPlayer == this.getTrueOwner()) {
            if (this.countFoodPointsInInventory() != 0) {
                if (pHand == InteractionHand.MAIN_HAND && pPlayer.getMainHandItem().isEmpty() && (pPlayer.isShiftKeyDown() || pPlayer.isCrouching())) {
                    Optional<ItemStack> optional = this.itemsInInv(this::canEat).stream().findFirst();
                    if (optional.isPresent()) {
                        pPlayer.setItemInHand(pHand, optional.get().copyAndClear());
                        this.getInventory().setChanged();
                        if (this.getAmbientSound() != null) {
                            this.playSound(this.getAmbientSound(), 1.0F, 1.25F);
                        }
                        this.level().playSound(pPlayer, pPlayer, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F);
                        return InteractionResult.SUCCESS;
                    }
                }
            }
        }
        return super.mobInteract(pPlayer, pHand);
    }

    public static class CookingGoal<T extends VindicatorChefServant> extends MobFurnaceGoal<T> {

        public CookingGoal(T illager){
            super(illager, 100, 0.75F);
        }

        @Override
        public boolean canStartFurnaceUsing() {
            if (this.mob.level() instanceof ServerLevel serverLevel) {
                return !this.mob.itemsInInv(itemStack -> validCook(itemStack, serverLevel)).isEmpty();
            }
            return false;
        }

        @Override
        public void onSmelt(ServerLevel serverLevel) {
            Optional<ItemStack> optional = this.mob.itemsInInv(itemStack -> validCook(itemStack, serverLevel)).stream().findFirst();
            if (optional.isPresent()){
                ItemStack itemStack = smelt(optional.get().split(1), serverLevel);
                if (this.mob.getInventory().canAddItem(itemStack)) {
                    this.mob.getInventory().addItem(itemStack);
                }
            }
        }

        public static ItemStack smelt(ItemStack stack, ServerLevel level) {
            ItemStack result = ServantCrafting.smelt(stack, level);
            return result.isEmpty() ? stack : result.copyWithCount(stack.getCount() * result.getCount());
        }
    }

    public static class CraftingGoal<T extends VindicatorChefServant> extends MobCraftingGoal<T> {

        public CraftingGoal(T mob) {
            super(mob, 60, 0.75F);
        }

        public boolean canStartCrafting() {
            if (this.mob.level() instanceof ServerLevel serverLevel) {
                return this.findCraftableStack(serverLevel) != null;
            }
            return false;
        }

        @Nullable
        public ItemStack findCraftableStack(ServerLevel level) {
            SimpleContainer inv = this.mob.getInventory();
            return this.mob.itemsInInv(stack -> {
                ItemStack result = canCraft(stack, level, inv);
                if (result.isEmpty()) {
                    return false;
                }
                int needed = craftIngredientCount(stack, level, inv);
                return inv.countItem(stack.getItem()) >= needed;
            }).stream().findFirst().orElse(null);
        }

        @Override
        public void onCraft(ServerLevel serverLevel) {
            ItemStack source = this.findCraftableStack(serverLevel);
            if (source != null) {
                SimpleContainer inv = this.mob.getInventory();
                CraftingRecipe recipe = findSatisfiableRecipe(source, serverLevel, inv);
                if (recipe != null) {
                    if (ServantCrafting.craft(recipe, inv, serverLevel)) {
                        serverLevel.playSound(null, this.mob.blockPosition(), SoundEvents.UI_STONECUTTER_TAKE_RESULT, this.mob.getSoundSource(), 0.5F, 1.0F);
                    }
                }
            }
        }
    }

    public static class ChefThrowExcessFoodGoal extends GiveExcessFoodGoal {

        public ChefThrowExcessFoodGoal(AbstractIllagerServant illager){
            super(illager);
            this.predicate = itemStack ->
                    illager.level() instanceof ServerLevel serverLevel
                            && !validCook(itemStack, serverLevel) && !isCraftingIngredient(itemStack, serverLevel);
        }
    }

    public static class LootUncookedFoodGoal<T extends AbstractIllagerServant> extends IllagerChestGoal<T> {

        public LootUncookedFoodGoal(T illager) {
            super(illager);
            this.chestPredicate = itemStack ->
                    illager.level() instanceof ServerLevel serverLevel
                            && (validCook(itemStack, serverLevel) || isCraftingIngredient(itemStack, serverLevel));
        }

        public boolean hasItemInInv() {
            return true;
        }

        @Override
        public boolean canUse() {
            if (this.illager.getChestPos() == null) {
                return false;
            }
            if (this.illager.getBoundPos() != null){
                if (this.illager.getChestPos() != null){
                    if (!this.illager.isWithinGuard(this.illager.getChestPos())){
                        return false;
                    }
                }
            }
            if (this.illager.getChestLevel() != this.illager.level().dimension()) {
                return false;
            }
            if (!this.isChestRaidable(this.illager.level(), this.illager.getChestPos())){
                return false;
            }
            if (this.illager.itemsInInv(itemStack ->
                    this.illager.level() instanceof ServerLevel serverLevel
                            && (validCook(itemStack, serverLevel) || isCraftingIngredient(itemStack, serverLevel))).size() >= 24) {
                return false;
            }
            return super.canUse();
        }

        @Override
        public void chestInteract(Container container) {
            for (ItemStack itemStack : this.getItems(container)) {
                if (itemStack.isEmpty()) {
                    continue;
                }
                if (!this.illager.getInventory().canAddItem(itemStack)) {
                    break;
                }
                this.illager.getInventory().addItem(itemStack.copyAndClear());
                container.setChanged();
            }
        }
    }
}
