package com.Polarice3.Goety.common.items.handler;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemAccessItemHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public abstract class GoetyItemInventory extends ItemAccessItemHandler {
    private final int slotLimit;

    protected GoetyItemInventory(ItemAccess access, int size, int slotLimit) {
        super(access, DataComponents.CONTAINER, size);
        this.slotLimit = slotLimit;
    }

    protected static ItemAccess forMenuStack(ItemStack stack) {
        return ItemAccess.forStack(stack.isEmpty() ? new ItemStack(Items.PAPER) : stack);
    }

    @Override
    protected int getCapacity(int index, ItemResource resource) {
        return Math.min(this.slotLimit, super.getCapacity(index, resource));
    }

    public final int getSlots() {
        return this.size();
    }

    public final ItemStack getStackInSlot(int slot) {
        return this.getResource(slot).toStack(this.getAmountAsInt(slot));
    }

    public final ItemStack getSlot() {
        return this.getStackInSlot(0);
    }

    public final boolean setStackInSlot(int slot, ItemStack stack) {
        return this.setStackInSlot(slot, stack, null);
    }

    public final boolean setStackInSlot(int slot, ItemStack stack, @Nullable TransactionContext transaction) {
        Objects.checkIndex(slot, this.size());
        ItemResource carrier = this.itemAccess.getResource();
        ItemResource contents = ItemResource.of(stack);
        int count = stack.getCount();
        if (!carrier.is(this.validItem) || this.itemAccess.getAmount() != 1
                || (!contents.isEmpty() && (!this.isValid(slot, contents) || count > this.getCapacity(slot, contents)))) {
            return false;
        }
        if (ItemStack.matches(stack, this.getStackInSlot(slot))) {
            return true;
        }
        ItemResource updated = this.update(carrier, slot, contents, count);
        return updated != null && !updated.isEmpty() && this.itemAccess.exchange(updated, 1, transaction) == 1;
    }

    public final void setSlotContents(int slot, ItemResource resource, int amount) {
        this.setStackInSlot(slot, resource.toStack(amount));
    }

    public final ItemStack extractItem() {
        return this.extractItem(0, 1);
    }

    public final ItemStack extractItem(int slot, int amount) {
        ItemResource resource = this.getResource(slot);
        if (resource.isEmpty()) {
            return ItemStack.EMPTY;
        }
        try (var transaction = Transaction.openRoot()) {
            int taken = this.extract(slot, resource, amount, transaction);
            if (taken == 0) {
                return ItemStack.EMPTY;
            }
            transaction.commit();
            return resource.toStack(taken);
        }
    }

    public final ItemStack insertItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        try (var transaction = Transaction.openRoot()) {
            int inserted = this.insert(0, ItemResource.of(stack), stack.getCount(), transaction);
            if (inserted == 0) {
                return stack;
            }
            transaction.commit();
            return stack.copyWithCount(stack.getCount() - inserted);
        }
    }
}
