package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.common.blocks.CursedInfuserBlock;
import com.Polarice3.Goety.common.crafting.CursedInfuserRecipes;
import com.Polarice3.Goety.common.crafting.ModRecipeSerializer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import com.Polarice3.Goety.utils.ItemSaveData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Optional;

public class CursedInfuserBlockEntity extends ChunkLoadBlockEntity implements Clearable, WorldlyContainer {
    private static final int[] SLOTS = new int[]{0};
    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
    private final int[] cookingProgress = new int[1];
    private final int[] cookingTime = new int[1];

    public CursedInfuserBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.CURSED_INFUSER.get(), blockPos, blockState);
    }

    public void tick() {
        if (this.level instanceof ServerLevel serverLevel) {
            boolean flag = checkSpawner();
            if (!this.level.isClientSide()) {
                if (flag) {
                    this.makeParticles();
                    for (ItemStack item : this.items) {
                        if (!item.isEmpty()) {
                            this.makeWorkParticles();
                        }
                    }
                    this.work(serverLevel);
                } else {
                    for (int i = 0; i < this.items.size(); ++i) {
                        if (this.cookingProgress[i] > 0) {
                            this.cookingProgress[i] = Mth.clamp(this.cookingProgress[i] - 2, 0, this.cookingTime[i]);
                            this.setChanged();
                        }
                    }
                }
            }
            this.level.setBlock(this.getBlockPos(), this.getBlockState().setValue(CursedInfuserBlock.LIT, this.checkSpawner()), 3);
        }
    }

    private void work(ServerLevel serverLevel) {
        if (this.level != null) {
            for(int i = 0; i < this.items.size(); ++i) {
                ItemStack itemstack = this.items.get(i);
                if (!itemstack.isEmpty()) {
                    SingleRecipeInput input = new SingleRecipeInput(itemstack);
                    if (this.level != null) {
                        ItemStack itemstack1 = serverLevel.getServer().getRecipeManager()
                                .getRecipeFor(ModRecipeSerializer.CURSED_INFUSER.get(), input, this.level)
                                .map(holder -> holder.value().assemble(input)).orElse(itemstack);
                        if (itemstack != itemstack1) {
                            this.cookingProgress[i]++;
                            this.setChanged();
                        }
                        if (this.cookingProgress[i] % 20 == 0) {
                            this.level.playSound(null, this.getBlockPos(), SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 1.0F);
                        }
                        if (this.cookingProgress[i] >= this.cookingTime[i]) {
                            this.items.set(i, ItemStack.EMPTY);
                            BlockPos blockpos = this.getBlockPos();
                            Vec3 vec3 = Vec3.atCenterOf(blockpos);
                            dropItemStack(this.level, vec3.x, vec3.y, vec3.z, itemstack1);
                            this.level.playSound(null, this.getBlockPos(), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, 1.0F);
                            this.markUpdated();
                            this.cookingProgress[i] = 0;
                        }
                    }
                }
            }
        }

    }

    public static void dropItemStack(Level level, double pX, double pY, double pZ, ItemStack stack) {
        double d0 = EntityTypes.ITEM.getWidth();
        double d1 = 1.0D - d0;
        double d2 = d0 / 2.0D;
        double d3 = Math.floor(pX) + level.getRandom().nextDouble() * d1 + d2;
        double d4 = Math.floor(pY) + level.getRandom().nextDouble() * d1;
        double d5 = Math.floor(pZ) + level.getRandom().nextDouble() * d1 + d2;

        while(!stack.isEmpty()) {
            ItemEntity itementity = new ItemEntity(level, pX, pY, pZ, stack.split(1));
            itementity.setDeltaMovement(0.0D, level.getRandom().triangle(0.2D, 0.11485000171139836D), 0.0D);
            level.addFreshEntity(itementity);
        }

    }

    public boolean placeItem(ItemStack pStack, int pCookTime) {
        if (this.level != null) {
            for (int i = 0; i < this.items.size(); ++i) {
                ItemStack itemstack = this.items.get(i);
                if (itemstack.isEmpty()) {
                    this.cookingTime[i] = pCookTime;
                    this.cookingProgress[i] = 0;
                    this.items.set(i, pStack.split(1));
                    this.level.playSound(null, this.getBlockPos(), SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
                    this.markUpdated();
                    return true;
                }
            }
        }

        return false;
    }

    public boolean isEmpty() {
        for(ItemStack itemstack : this.items) {
            if (!itemstack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public ItemStack getItem(int pIndex) {
        return this.items.get(pIndex);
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
        Optional<CursedInfuserRecipes> optional = this.getRecipes(pStack);
        optional.ifPresent(furnaceRecipe -> {
            if (!furnaceRecipe.isGrim()) {
                this.placeItem(pStack, furnaceRecipe.getCookingTime());
            }
        });
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        if (this.level == null){
            return false;
        } else if (this.level.getBlockEntity(this.worldPosition) != this) {
            return false;
        } else {
            return pPlayer.distanceToSqr((double)this.worldPosition.getX() + 0.5D, (double)this.worldPosition.getY() + 0.5D, (double)this.worldPosition.getZ() + 0.5D) <= 64.0D;
        }
    }

    private void makeParticles() {
        BlockPos blockpos = this.getBlockPos();
        ServerLevel serverLevel = (ServerLevel) this.level;

        if (serverLevel != null) {
            long t = serverLevel.getGameTime();
            double d0 = (double)blockpos.getX() + serverLevel.getRandom().nextDouble();
            double d1 = (double)blockpos.getY() + serverLevel.getRandom().nextDouble();
            double d2 = (double)blockpos.getZ() + serverLevel.getRandom().nextDouble();
            if (this.getBlockState().getValue(CursedInfuserBlock.WATERLOGGED)){
                if (t % 20L == 0L) {
                    for (int p = 0; p < 4; ++p) {
                        serverLevel.sendParticles(ParticleTypes.BUBBLE, d0, d1, d2, 1, 0, 0, 0, 0);
                        serverLevel.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, d0, d1, d2, 0, 0.0D, 0.04D, 0.0D, 0.5F);
                    }
                }
            } else {
                if (t % 20L == 0L) {
                    for (int p = 0; p < 4; ++p) {
                        serverLevel.sendParticles(ParticleTypes.FLAME, d0, d1, d2, 1, 0, 0, 0, 0);
                        serverLevel.sendParticles(ParticleTypes.SMOKE, d0, d1, d2, 0, 0.0D, 5.0E-4D, 0.0D, 0.5F);
                    }
                }
            }
        }
    }

    private void makeWorkParticles() {
        BlockPos blockpos = this.getBlockPos();
        ServerLevel serverLevel = (ServerLevel) this.level;

        if (serverLevel != null) {
            double d0 = (double)blockpos.getX() + serverLevel.getRandom().nextDouble();
            double d1 = (double)blockpos.getY() + serverLevel.getRandom().nextDouble();
            double d2 = (double)blockpos.getZ() + serverLevel.getRandom().nextDouble();
            if (this.getBlockState().getValue(CursedInfuserBlock.WATERLOGGED)){
                for (int p = 0; p < 4; ++p) {
                    serverLevel.sendParticles(ParticleTypes.BUBBLE, d0, d1, d2, 1, 0, 0, 0, 0);
                    serverLevel.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, d0, d1, d2, 0, 0.0D, 0.04D, 0.0D, 0.5F);
                }
            } else {
                for (int p = 0; p < 6; ++p) {
                    serverLevel.sendParticles(ParticleTypes.FLAME, d0, d1, d2, 1, 0, 0, 0, 0);
                    serverLevel.sendParticles(ParticleTypes.SMOKE, d0, d1, d2, 0, 0.0D, 5.0E-4D, 0.0D, 0.5F);
                }
            }
        }
    }

    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        var restoredItems = ItemSaveData.readItems(input, this.items.size());
        for (int slot = 0; slot < this.items.size(); slot++) {
            this.items.set(slot, restoredItems.get(slot));
        }
        java.util.Arrays.fill(this.cookingProgress, 0);
        java.util.Arrays.fill(this.cookingTime, 0);
        input.getIntArray("CookingTimes").ifPresent(values ->
                System.arraycopy(values, 0, this.cookingProgress, 0, Math.min(this.cookingProgress.length, values.length)));
        input.getIntArray("CookingTotalTimes").ifPresent(values ->
                System.arraycopy(values, 0, this.cookingTime, 0, Math.min(this.cookingTime.length, values.length)));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putIntArray("CookingTimes", this.cookingProgress);
        output.putIntArray("CookingTotalTimes", this.cookingTime);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public void markUpdated() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }

    private boolean checkSpawner() {
        return this.level != null && this.level.getBlockState(new BlockPos(this.getBlockPos().getX(), this.getBlockPos().getY() - 1, this.getBlockPos().getZ())).is(Blocks.SPAWNER);
    }

    public Optional<CursedInfuserRecipes> getRecipes(ItemStack pStack) {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return Optional.empty();
        }
        return this.items.stream().noneMatch(ItemStack::isEmpty) ? Optional.empty() : serverLevel.getServer().getRecipeManager().getRecipeFor(ModRecipeSerializer.CURSED_INFUSER.get(), new SingleRecipeInput(pStack), this.level).map(RecipeHolder::value);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    public int[] getSlotsForFace(Direction pSide) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int pIndex, ItemStack pItemStack, @Nullable Direction pDirection) {
        Optional<CursedInfuserRecipes> optional = this.getRecipes(pItemStack);
        if (optional.isEmpty()) return false;
        if (optional.get().isGrim()) return false;
        if (!this.checkSpawner()) return false;
        return this.level != null && !this.level.isClientSide() && this.placeItem(pItemStack, optional.get().getCookingTime());
    }

    @Override
    public boolean canTakeItemThroughFace(int pIndex, ItemStack pStack, Direction pDirection) {
        return false;
    }
}
