package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.items.magic.ITotem;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.blocks.SoulMenderBlock;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.ItemSaveData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Clearable;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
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
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import javax.annotation.Nullable;

@EventBusSubscriber(modid = Goety.MOD_ID)
public class SoulMenderBlockEntity extends ChunkLoadBlockEntity implements Clearable, WorldlyContainer {
    private static final int[] SLOTS = new int[]{0};
    private ItemStack itemStack = ItemStack.EMPTY;
    private final ItemStackResourceHandler itemInput = new ItemStackResourceHandler() {
        @Override
        protected ItemStack getStack() {
            return SoulMenderBlockEntity.this.itemStack;
        }

        @Override
        protected void setStack(ItemStack stack) {
            SoulMenderBlockEntity.this.itemStack = stack;
        }

        @Override
        protected int getCapacity(ItemResource resource) {
            return 1;
        }

        @Override
        protected boolean isValid(ItemResource resource) {
            return SoulMenderBlockEntity.this.isEmpty() && canMend(resource.toStack()) && findCage() != null;
        }

        @Override
        public int extract(int slot, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }

        @Override
        public int extract(ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }

        @Override
        protected void onRootCommit(ItemStack previous) {
            SoulMenderBlockEntity.this.itemPlaced();
        }
    };

    public SoulMenderBlockEntity(BlockPos p_155229_, BlockState p_155230_) {
        super(ModBlockEntities.SOUL_MENDER.get(), p_155229_, p_155230_);
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.SOUL_MENDER.get(),
                (mender, side) -> mender.itemInput);
    }

    public void tick() {
        if (!(this.level instanceof ServerLevel level)) {
            return;
        }
        CursedCageBlockEntity cage = this.findCage();
        boolean lit = cage != null;
        BlockState state = this.getBlockState();
        if (state.getValue(SoulMenderBlock.LIT) != lit) {
            level.setBlock(this.getBlockPos(), state.setValue(SoulMenderBlock.LIT, lit), Block.UPDATE_ALL);
        }
        if (cage == null || this.itemStack.isEmpty()) {
            return;
        }

        int repairCost = MainConfig.SoulMenderCost.get() * (1 + EnchantmentHelper.getEnchantmentsForCrafting(this.itemStack).size());
        if (cage.getSouls() <= repairCost) {
            return;
        }
        this.makeWorkParticles();
        this.work(level, cage, repairCost);
    }

    private void work(ServerLevel level, CursedCageBlockEntity cage, int repairCost) {
        boolean totem = this.itemStack.getItem() instanceof ITotem;
        if (totem ? ITotem.isFull(this.itemStack) : !this.itemStack.isDamaged()) {
            ItemStack finished = this.takeItem();
            this.finishParticles();
            if (!this.tryDepositItem(finished)) {
                Vec3 centre = Vec3.atCenterOf(this.getBlockPos());
                dropItemStack(level, centre.x, centre.y, centre.z, finished);
            }
            return;
        }

        int interval = MathHelper.secondsToTicks(MainConfig.SoulMenderSeconds.get().floatValue()) + 1;
        if (level.getGameTime() % interval == 0) {
            if (totem) {
                ITotem.increaseSouls(this.itemStack, 1);
                cage.decreaseSouls(1);
            } else {
                this.itemStack.setDamageValue(this.itemStack.getDamageValue() - 1);
                cage.decreaseSouls(repairCost);
            }
            this.markUpdated();
        }
        if (level.getRandom().nextInt(24) == 0) {
            level.playSound(null, this.getBlockPos(), SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS,
                    1.0F + level.getRandom().nextFloat(), level.getRandom().nextFloat() * 0.7F + 0.3F);
        }
    }

    public boolean tryDepositItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        if (!(this.level instanceof ServerLevel level)) {
            return false;
        }

        for (Direction direction : Direction.values()) {
            if (direction == Direction.DOWN) {
                continue;
            }

            BlockPos pos = this.getBlockPos().relative(direction);
            if (level.getBlockEntity(pos) == null) {
                continue;
            }
            var handler = level.getCapability(Capabilities.Item.BLOCK, pos, direction.getOpposite());
            if (handler == null) {
                continue;
            }

            int inserted;
            try (var transaction = Transaction.openRoot()) {
                inserted = handler.insert(ItemResource.of(stack), stack.getCount(), transaction);
                if (inserted == 0) {
                    continue;
                }
                transaction.commit();
            }
            stack.shrink(inserted);
            if (stack.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public static void dropItemStack(Level level, double pX, double pY, double pZ, ItemStack stack) {
        while(!stack.isEmpty()) {
            ItemEntity itementity = new ItemEntity(level, pX, pY, pZ, stack.split(1));
            itementity.setDeltaMovement(0.0D, level.getRandom().triangle(0.2D, 0.11485000171139836D), 0.0D);
            level.addFreshEntity(itementity);
        }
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
        if (pIndex == 0 && canMend(pStack) && this.isEmpty()) {
            this.itemStack = pStack.copyWithCount(1);
            this.itemPlaced();
        }
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        if (this.level == null || this.level.getBlockEntity(this.worldPosition) != this) {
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
        if (this.level instanceof ServerLevel serverLevel) {
            long t = serverLevel.getGameTime();
            if (t % 20 == 0) {
                for (int p = 0; p < 6; ++p) {
                    double d0 = (double) blockpos.getX() + serverLevel.getRandom().nextDouble();
                    double d1 = (double) blockpos.getY() + serverLevel.getRandom().nextDouble();
                    double d2 = (double) blockpos.getZ() + serverLevel.getRandom().nextDouble();
                    serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, d0, d1, d2, 1, 0, 0, 0, 0);
                }
            }
        }
    }

    public static boolean canMend(ItemStack stack) {
        return (stack.isDamaged() && stack.has(DataComponents.REPAIRABLE)) || stack.getItem() instanceof ITotem;
    }

    public boolean placeItem(ItemStack stack) {
        if (!(this.level instanceof ServerLevel) || !this.isEmpty() || !canMend(stack)) {
            return false;
        }
        this.itemStack = stack.split(1);
        this.itemPlaced();
        return true;
    }

    private void itemPlaced() {
        if (this.level instanceof ServerLevel level) {
            level.playSound(null, this.getBlockPos(), SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 1.0F, 0.5F);
            this.markUpdated();
        }
    }

    public ItemStack takeItem() {
        ItemStack stack = this.itemStack;
        this.itemStack = ItemStack.EMPTY;
        if (!stack.isEmpty()) {
            this.markUpdated();
        }
        return stack;
    }

    private @Nullable CursedCageBlockEntity findCage() {
        if (this.level != null) {
            BlockPos pos = this.getBlockPos().below();
            if (this.level.getBlockState(pos).is(ModBlocks.CURSED_CAGE_BLOCK.get())
                    && this.level.getBlockEntity(pos) instanceof CursedCageBlockEntity cage && !cage.getItem().isEmpty()) {
                return cage;
            }
        }
        return null;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.itemStack = ItemSaveData.read(input, "Item");
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        this.writeItem(output);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        this.writeItem(output);
        return super.getUpdateTag(registries).merge(output.buildResult());
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        super.handleUpdateTag(input);
        this.itemStack = ItemSaveData.read(input, "Item");
    }

    @Override
    public void onDataPacket(Connection connection, ValueInput input) {
        super.onDataPacket(connection, input);
        this.itemStack = ItemSaveData.read(input, "Item");
    }

    private void writeItem(ValueOutput output) {
        if (!this.itemStack.isEmpty()) {
            output.store("Item", ItemStack.CODEC, this.itemStack);
        }
    }

    private void markUpdated() {
        this.setChanged();
        if (this.level instanceof ServerLevel level) {
            level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level instanceof ServerLevel level) {
            SoulMenderBlock.dropItemStack(level, pos, this.itemStack);
            this.itemStack = ItemStack.EMPTY;
        }
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    public void clearContent() {
        this.takeItem();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public int[] getSlotsForFace(Direction pSide) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int pIndex, ItemStack pItemStack, @Nullable Direction pDirection) {
        return pIndex == 0 && this.level instanceof ServerLevel && this.isEmpty()
                && canMend(pItemStack) && this.findCage() != null;
    }

    @Override
    public boolean canTakeItemThroughFace(int pIndex, ItemStack pStack, Direction pDirection) {
        return false;
    }
}
