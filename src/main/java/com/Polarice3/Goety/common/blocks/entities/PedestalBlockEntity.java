package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.utils.ItemSaveData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStackResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

@EventBusSubscriber(modid = Goety.MOD_ID)
public class PedestalBlockEntity extends RitualBlockEntity {
    private ItemStack item = ItemStack.EMPTY;
    private boolean removing;
    private final ItemStackResourceHandler itemHandler = new ItemStackResourceHandler() {
        @Override
        protected ItemStack getStack() {
            return PedestalBlockEntity.this.item;
        }

        @Override
        protected void setStack(ItemStack stack) {
            PedestalBlockEntity.this.item = stack;
        }

        @Override
        protected int getCapacity(ItemResource resource) {
            return Math.min(PedestalBlockEntity.this.itemCapacity(), super.getCapacity(resource));
        }

        @Override
        protected boolean isValid(ItemResource resource) {
            return PedestalBlockEntity.this.acceptsInsertion();
        }

        @Override
        protected void onRootCommit(ItemStack previous) {
            PedestalBlockEntity.this.itemChanged();
        }
    };

    public int locked;

    public PedestalBlockEntity(BlockPos blockPos, BlockState blockState) {
        this(ModBlockEntities.PEDESTAL.get(), blockPos, blockState);
    }

    protected PedestalBlockEntity(BlockEntityType<?> blockEntity, BlockPos blockPos, BlockState blockState) {
        super(blockEntity, blockPos, blockState);
    }

    @SubscribeEvent
    public static void registerItemCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.PEDESTAL.get(), (entity, side) -> entity.itemHandler);
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.DARK_ALTAR.get(), (entity, side) -> ((PedestalBlockEntity) entity).itemHandler);
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.VOID_SHRINE.get(), (entity, side) -> ((PedestalBlockEntity) entity).itemHandler);
    }

    protected int itemCapacity() {
        return 1;
    }

    protected boolean acceptsInsertion() {
        return !this.isLocked();
    }

    public ItemStack getItem() {
        return this.item.copy();
    }

    public int insertItem(ItemStack stack, int maximum) {
        if (stack.isEmpty() || maximum <= 0 || !(this.level instanceof ServerLevel)) {
            return 0;
        }
        try (var transaction = Transaction.openRoot()) {
            int inserted = this.itemHandler.insert(0, ItemResource.of(stack), Math.min(stack.getCount(), maximum), transaction);
            transaction.commit();
            return inserted;
        }
    }

    public ItemStack extractItem(int maximum) {
        if (maximum <= 0 || this.item.isEmpty() || !(this.level instanceof ServerLevel)) {
            return ItemStack.EMPTY;
        }
        try (var transaction = Transaction.openRoot()) {
            var resource = this.itemHandler.getResource(0);
            int taken = this.itemHandler.extract(0, resource, maximum, transaction);
            transaction.commit();
            return taken == 0 ? ItemStack.EMPTY : resource.toStack(taken);
        }
    }

    protected void replaceItem(ItemStack replacement) {
        if (this.level instanceof ServerLevel) {
            this.item = replacement.copy();
            this.itemChanged();
        }
    }

    protected void itemChanged() {
        if (!this.removing && this.level instanceof ServerLevel level) {
            BlockState state = this.getBlockState();
            boolean occupied = !this.item.isEmpty();
            if (state.hasProperty(BlockStateProperties.OCCUPIED) && state.getValue(BlockStateProperties.OCCUPIED) != occupied) {
                level.setBlockAndUpdate(this.getBlockPos(), state.setValue(BlockStateProperties.OCCUPIED, occupied));
            }
            this.setChanged();
            this.markNetworkDirty();
        }
    }

    @Override
    public final void preRemoveSideEffects(BlockPos pos, BlockState state) {
        this.removing = true;
        this.beforeInventoryRemoval();
        if (this.level instanceof ServerLevel level && !this.item.isEmpty()) {
            ItemStack drop = this.item;
            this.item = ItemStack.EMPTY;
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), drop);
        }
        super.preRemoveSideEffects(pos, state);
    }

    protected void beforeInventoryRemoval() {
    }

    public void tick() {
        if (this.locked > 0) {
            --this.locked;
        }
    }

    public int getLocked() {
        return this.locked;
    }

    public void setLocked(int locked) {
        this.locked = locked;
    }

    public boolean isLocked() {
        return this.getLocked() > 0;
    }

    @Override
    public void readNetwork(CompoundTag compound) {
        this.locked = compound.getIntOr("Locked", 0);
    }

    @Override
    public CompoundTag writeNetwork(CompoundTag compound) {
        compound.putInt("Locked", this.locked);
        return compound;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.readInventory(input);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        this.writeInventory(output);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        this.writeInventory(output);
        return super.getUpdateTag(registries).merge(output.buildResult());
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        super.handleUpdateTag(input);
        this.readInventory(input);
    }

    @Override
    public void onDataPacket(Connection connection, ValueInput input) {
        super.onDataPacket(connection, input);
        this.readInventory(input);
    }

    private void readInventory(ValueInput input) {
        var inventory = input.childOrEmpty("inventory");
        this.item = ItemSaveData.read(inventory, "Stack");
        if (this.item.isEmpty()) {
            for (CompoundTag stack : inventory.listOrEmpty("Items", CompoundTag.CODEC)) {
                if (stack.getIntOr("Slot", -1) == 0) {
                    this.item = ItemSaveData.readStack(stack, input.lookup());
                    break;
                }
            }
        }
    }

    private void writeInventory(ValueOutput output) {
        if (!this.item.isEmpty()) {
            output.child("inventory").store("Stack", ItemStack.CODEC, this.item);
        }
    }
}
/*
 * MIT License
 *
 * Copyright 2020 klikli-dev
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction, including
 * without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies
 * of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following
 * conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or substantial
 * portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR
 * PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE
 * LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT
 * OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR
 * OTHER DEALINGS IN THE SOFTWARE.
 */