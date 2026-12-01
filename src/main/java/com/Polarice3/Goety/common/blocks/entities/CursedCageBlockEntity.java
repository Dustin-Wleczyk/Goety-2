package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.common.blocks.CursedCageBlock;
import com.Polarice3.Goety.api.items.magic.ISoulContainer;
import com.Polarice3.Goety.common.items.SoulTransferItem;
import com.Polarice3.Goety.api.items.magic.ITotem;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.utils.ItemSaveData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

public class CursedCageBlockEntity extends BlockEntity implements Clearable {
    private ItemStack item = ItemStack.EMPTY;
    private int spinning;

    public CursedCageBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ModBlockEntities.CURSED_CAGE.get(), blockPos, blockState);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.item = ItemSaveData.read(input, "item");
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!this.item.isEmpty()) {
            output.store("item", ItemStack.CODEC, this.item);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public ItemStack getItem() {
        return this.item;
    }

    public void setItem(ItemStack stack) {
        this.item = stack;
        this.setChanged();
    }

    public Player getOwner(){
        if (this.item.getItem() == ModItems.SOUL_TRANSFER.get() && this.level != null) {
            return SoulTransferItem.getBoundOwner(this.item).map(owner -> this.level instanceof ServerLevel serverLevel
                    ? serverLevel.getServer().getPlayerList().getPlayer(owner)
                    : this.level.getPlayerByUUID(owner)).orElse(null);
        }
        return null;
    }

    public int getSouls(){
        if (this.level != null) {
            Player player = this.getOwner();
            if (player != null) {
                if (SEHelper.getSEActive(player)) {
                    int souls = SEHelper.getSESouls(player);
                    if (souls > 0) {
                        return souls;
                    }
                }
            }
            if (this.item.getItem() instanceof ITotem) {
                if (ISoulContainer.hasSoulData(this.item)) {
                    return ITotem.currentSouls(this.item);
                }
            }
        }
        return 0;
    }

    public void decreaseSouls(int souls) {
        if (this.item.getItem() instanceof ITotem) {
            if (ISoulContainer.hasSoulData(this.item)) {
                int Soulcount = ITotem.currentSouls(this.item);
                if (!this.item.isEmpty()) {
                    if (Soulcount > 0) {
                        Soulcount -= souls;
                        ITotem.setSoulsAmount(this.item, Soulcount);
                        this.generateParticles();
                    }
                }
            }
        }
        if (this.level != null) {
            Player player = this.getOwner();
            if (player != null) {
                if (SEHelper.getSEActive(player)) {
                    int Soulcount = SEHelper.getSESouls(player);
                    if (Soulcount > 0) {
                        SEHelper.decreaseSoulsNoDiscount(player, souls);
                        ArcaBlockEntity arcaTile = (ArcaBlockEntity) this.level.getBlockEntity(SEHelper.getArcaBlock(player));
                        if (arcaTile != null) {
                            arcaTile.generateParticles();
                            this.generateParticles();
                        }
                    }
                }
            }
        }
        this.markUpdated();

    }

    public int getSpinning(){
        return this.spinning;
    }

    public void generateParticles() {
        if (this.getSouls() <= 0){
            return;
        }
        BlockPos blockpos = this.getBlockPos();

        if (this.level != null) {
            if (!this.level.isClientSide()) {
                ServerLevel serverWorld = (ServerLevel) this.level;
                double d0 = (double) blockpos.getX() + this.level.getRandom().nextDouble();
                double d1 = (double) blockpos.getY() + this.level.getRandom().nextDouble();
                double d2 = (double) blockpos.getZ() + this.level.getRandom().nextDouble();
                for (int p = 0; p < 4; ++p) {
                    serverWorld.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, d0, d1, d2, 1, 0, 0, 0, 0);
                    serverWorld.sendParticles(ParticleTypes.SMOKE, d0, d1, d2, 1, 0.0D, 5.0E-4D, 0.0D, 5.0E-4D);
                }
            }
            this.spinning = 20;
        }
    }

    public void generateManyParticles(){
        BlockPos blockpos = this.getBlockPos();
        if (this.level != null) {
            if (!this.level.isClientSide()) {
                ServerLevel serverWorld = (ServerLevel) this.level;
                for(int k = 0; k < 20; ++k) {
                    double d9 = (double)blockpos.getX() + 0.5D + (this.level.getRandom().nextDouble() - 0.5D) * 2.0D;
                    double d13 = (double)blockpos.getY() + 0.5D + (this.level.getRandom().nextDouble() - 0.5D) * 2.0D;
                    double d19 = (double)blockpos.getZ() + 0.5D + (this.level.getRandom().nextDouble() - 0.5D) * 2.0D;
                    serverWorld.sendParticles(ParticleTypes.SMOKE, d9, d13, d19, 1, 0.0D, 0.0D, 0.0D, 0);
                    serverWorld.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, d9, d13, d19, 1, 0.0D, 0.0D, 0.0D, 0);
                }
            }
        }

    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    public void clearContent() {
        this.setItem(ItemStack.EMPTY);
    }

    public void tick() {
        if (this.spinning > 0){
            --this.spinning;
        }
    }

    public void markUpdated() {
        this.setChanged();
        this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level instanceof ServerLevel serverLevel) {
            CursedCageBlock.dropItem(serverLevel, pos, this, null);
        }
        super.preRemoveSideEffects(pos, state);
    }
}
