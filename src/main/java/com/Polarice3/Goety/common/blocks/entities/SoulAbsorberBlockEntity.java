package com.Polarice3.Goety.common.blocks.entities;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.utils.ItemSaveData;
import com.Polarice3.Goety.api.items.magic.ITotem;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.blocks.SoulAbsorberBlock;
import com.Polarice3.Goety.common.crafting.ModRecipeSerializer;
import com.Polarice3.Goety.common.crafting.SoulAbsorberRecipes;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Clearable;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.Optional;

public class SoulAbsorberBlockEntity extends ModBlockEntity implements Clearable, WorldlyContainer {
    private static final int[] SLOTS = new int[]{0};
    private ItemStack itemStack = ItemStack.EMPTY;
    private int cookingProgress;
    private int cookingTime;

    public SoulAbsorberBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.SOUL_ABSORBER.get(), blockPos, blockState);
    }

    public void tick() {
        boolean flag = this.getArcaOwner() != null;
        if (this.level == null){
            return;
        }
        if (!this.level.isClientSide()) {
            if (flag) {
                if (!this.itemStack.isEmpty()) {
                    this.makeWorkParticles();
                }
                this.work();
            } else {
                if (this.itemStack != ItemStack.EMPTY){
                    if (this.cookingProgress > 0) {
                        this.cookingProgress = Mth.clamp(this.cookingProgress - 2, 0, this.cookingTime);
                    }
                }
            }
        }
        this.level.setBlock(this.getBlockPos(), this.getBlockState().setValue(SoulAbsorberBlock.LIT, this.getArcaOwner() != null), 3);
    }

    private void work() {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!this.itemStack.isEmpty()) {
            if (this.itemStack.getItem() instanceof ITotem){
                if (ITotem.currentSouls(this.itemStack) != 0){
                    this.cookingProgress++;
                    if (this.getArcaOwner() != null){
                        SEHelper.increaseSouls(this.getArcaOwner(), 1);
                        ITotem.decreaseSouls(this.itemStack, 1);
                    }
                } else {
                    this.itemStack.shrink(1);
                    this.level.playSound(null, this.getBlockPos(), SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.0F, 1.0F);
                    this.finishParticles();
                    this.markUpdated();
                    this.cookingProgress = 0;
                }
            } else {
                SingleRecipeInput input = new SingleRecipeInput(this.itemStack);
                int soulIncrease = serverLevel.getServer().getRecipeManager()
                        .getRecipeFor(ModRecipeSerializer.SOUL_ABSORBER.get(), input, this.level)
                        .map(RecipeHolder::value).map(SoulAbsorberRecipes::getSoulIncrease).orElse(25);
                if (soulIncrease > 0){
                    this.cookingProgress++;
                }
                if (this.cookingProgress >= this.cookingTime) {
                    if (this.getArcaOwner() != null){
                        SEHelper.increaseSouls(this.getArcaOwner(), soulIncrease);
                    }
                    this.itemStack.shrink(1);
                    this.level.playSound(null, this.getBlockPos(), SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.0F, 1.0F);
                    this.finishParticles();
                    this.markUpdated();
                    this.cookingProgress = 0;
                }
            }
        }

    }

    public boolean placeItem(ItemStack pStack, int pCookTime) {
        if (this.level == null){
            return false;
        }
        if (this.itemStack.isEmpty()) {
            this.cookingTime = pCookTime;
            this.cookingProgress = 0;
            this.itemStack = pStack.split(1);
            this.level.playSound(null, this.getBlockPos(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.BLOCKS, 1.0F, 0.5F);
            this.markUpdated();
            return true;
        }

        return false;
    }

    public boolean isEmpty() {
        return this.itemStack.isEmpty();
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public ItemStack getItem(int pIndex) {
        return this.itemStack;
    }

    @Override
    public ItemStack removeItem(int pIndex, int pCount) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int pIndex) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItem(int pIndex, ItemStack pStack) {
        Optional<SoulAbsorberRecipes> optional = this.getRecipes(pStack);
        optional.ifPresent(soulAbsorberRecipes -> this.placeItem(pStack, soulAbsorberRecipes.getCookingTime()));
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        if (this.level.getBlockEntity(this.worldPosition) != this) {
            return false;
        } else {
            return pPlayer.distanceToSqr((double)this.worldPosition.getX() + 0.5D, (double)this.worldPosition.getY() + 0.5D, (double)this.worldPosition.getZ() + 0.5D) <= 64.0D;
        }
    }

    private void finishParticles() {
        BlockPos blockpos = this.getBlockPos();

        if (this.level != null) {
            if (!this.level.isClientSide()) {
                ServerLevel serverWorld = (ServerLevel) this.level;
                serverWorld.sendParticles(ParticleTypes.LARGE_SMOKE, blockpos.getX() + 0.5D, blockpos.getY() + 0.5D, blockpos.getZ() + 0.5D, 1, 0, 0, 0, 0);
                for (int p = 0; p < 6; ++p) {
                    double d0 = (double) blockpos.getX() + serverWorld.getRandom().nextDouble();
                    double d1 = (double) blockpos.getY() + serverWorld.getRandom().nextDouble();
                    double d2 = (double) blockpos.getZ() + serverWorld.getRandom().nextDouble();
                    serverWorld.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, d0, d1, d2, 1, 0, 0, 0, 0);
                    serverWorld.sendParticles(ParticleTypes.SMOKE, d0, d1, d2, 1, 0, 0, 0, 0);
                }
            }
        }
    }

    private void makeWorkParticles() {
        BlockPos blockpos = this.getBlockPos();
        ServerLevel serverLevel = (ServerLevel) this.level;

        if (serverLevel != null) {
            long t = serverLevel.getGameTime();
            if (t % 20 == 0) {
                for (int p = 0; p < 6; ++p) {
                    double d0 = (double)blockpos.getX() + serverLevel.getRandom().nextDouble();
                    double d1 = (double)blockpos.getY() + serverLevel.getRandom().nextDouble();
                    double d2 = (double)blockpos.getZ() + serverLevel.getRandom().nextDouble();
                    serverLevel.sendParticles(ParticleTypes.ENCHANT, d0, d1, d2, 1, 0, 0, 0, 0);
                    serverLevel.sendParticles(ParticleTypes.PORTAL, d0, d1, d2, 1, 0.0D, 0, 0.0D, 0);
                }
            }
        }
    }

    @Override
    protected void readNetworkFields(ValueInput input) {
        this.itemStack = ItemSaveData.read(input, "Item");
        this.cookingProgress = input.getIntOr("CookingTime", 0);
        this.cookingTime = input.getIntOr("CookingTotalTime", 0);
    }

    @Override
    protected void writeNetworkFields(ValueOutput output) {
        output.store("Item", ItemStack.OPTIONAL_CODEC, this.itemStack);
        output.putInt("CookingTime", this.cookingProgress);
        output.putInt("CookingTotalTime", this.cookingTime);
    }

    private boolean checkArca() {
        if (this.level == null){
            return false;
        }
        return this.level.getBlockState(new BlockPos(this.getBlockPos().getX(), this.getBlockPos().getY() - 1, this.getBlockPos().getZ())).is(ModBlocks.ARCA_BLOCK.get());
    }

    private Player getArcaOwner(){
        if (this.checkArca()){
            BlockPos blockPos = new BlockPos(this.getBlockPos().getX(), this.getBlockPos().getY() - 1, this.getBlockPos().getZ());
            ArcaBlockEntity arcaTileEntity = (ArcaBlockEntity) this.level.getBlockEntity(blockPos);
            if (arcaTileEntity != null && arcaTileEntity.getPlayer() != null){
                return arcaTileEntity.getPlayer();
            }
        }
        return null;
    }

    public Optional<SoulAbsorberRecipes> getRecipes(ItemStack pStack) {
        if (!(this.level instanceof ServerLevel serverLevel)) {
            return Optional.empty();
        }
        return serverLevel.getServer().getRecipeManager().getRecipeFor(ModRecipeSerializer.SOUL_ABSORBER.get(), new SingleRecipeInput(pStack), this.level).map(RecipeHolder::value);
    }

    @Override
    public void clearContent() {
        this.itemStack.shrink(1);
    }

    @Override
    public int[] getSlotsForFace(Direction pSide) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int pIndex, ItemStack pItemStack, @Nullable Direction pDirection) {
        if (this.level == null){
            return false;
        }
        Optional<SoulAbsorberRecipes> optional = this.getRecipes(pItemStack);
        if (!optional.isPresent()) return false;
        if (this.getArcaOwner() == null) return false;
        return !this.level.isClientSide() && this.placeItem(pItemStack, optional.get().getCookingTime());
    }

    @Override
    public boolean canTakeItemThroughFace(int pIndex, ItemStack pStack, Direction pDirection) {
        return false;
    }
}
