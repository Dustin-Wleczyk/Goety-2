package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.blocks.entities.ISoulCandle;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.blocks.NecroBrazierBlock;
import com.Polarice3.Goety.common.crafting.BrazierRecipe;
import com.Polarice3.Goety.common.crafting.ModRecipeSerializer;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayWorldSoundPacket;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.ConstantPaths;
import com.Polarice3.Goety.utils.ItemSaveData;
import com.google.common.collect.Lists;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Prediction;
import net.minecraft.util.ProblemReporter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import javax.annotation.Nullable;
import java.util.List;

@EventBusSubscriber(modid = Goety.MOD_ID)
public class NecroBrazierBlockEntity extends ChunkLoadBlockEntity implements Clearable {
    private final List<BlockEntity> candlestickBlockEntityList = Lists.newArrayList();
    public BrazierRecipe recipe;
    public Identifier recipeId;
    public final SimpleContainer inventory = new SimpleContainer(5){
        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return NecroBrazierBlockEntity.this.canAccept(slot, stack);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            if (NecroBrazierBlockEntity.this.level != null && !NecroBrazierBlockEntity.this.level.isClientSide()) {
                NecroBrazierBlockEntity.this.markUpdated();
            }
        }
    };
    private final DelegatingResourceHandler<ItemResource> itemInput = new DelegatingResourceHandler<>(VanillaContainerWrapper.of(this.inventory)) {
        @Override
        public int extract(int slot, ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }

        @Override
        public int extract(ItemResource resource, int amount, TransactionContext transaction) {
            return 0;
        }
    };
    public boolean playSound = false;
    public int currentTime;

    public NecroBrazierBlockEntity(BlockPos p_155229_, BlockState p_155230_) {
        super(ModBlockEntities.NECRO_BRAZIER.get(), p_155229_, p_155230_);
    }

    public Container getContainer(){
        return this.inventory;
    }

    public void setItems(NonNullList<ItemStack> items){
        for (int i = 0; i < items.size(); i++) {
            this.getContainer().setItem(i, items.get(i));
        }
    }

    public NonNullList<ItemStack> getItems(){
        NonNullList<ItemStack> itemStacks = NonNullList.withSize(this.getContainer().getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < this.getContainer().getContainerSize(); i++) {
            itemStacks.set(i, this.getContainer().getItem(i));
        }
        return itemStacks;
    }

    public boolean isEmpty(){
        int i = 0;
        for (ItemStack itemStack : this.getItems()){
            if (!itemStack.isEmpty()){
                ++i;
            }
        }
        return i <= 0;
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.NECRO_BRAZIER.get(),
                (brazier, side) -> brazier.itemInput);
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
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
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
        var items = ItemSaveData.readItems(input, this.inventory.getContainerSize());
        for (int slot = 0; slot < items.size(); ++slot) {
            this.inventory.setItem(slot, items.get(slot), true);
        }
        this.currentTime = input.getIntOr("currentTime", 0);
        this.recipeId = input.read("recipe", Identifier.CODEC).orElse(null);
        this.recipe = null;
    }

    private void writeInventory(ValueOutput output) {
        ContainerHelper.saveAllItems(output, this.getItems(), true);
        output.putInt("currentTime", this.currentTime);
        if (this.recipeId != null) {
            output.store("recipe", Identifier.CODEC, this.recipeId);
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
            Containers.dropContents(level, pos, this.getItems());
            this.inventory.clearContent();
        }
        super.preRemoveSideEffects(pos, state);
    }

    public boolean canAccept(int slot, ItemStack stack) {
        if (this.currentTime > 0 || stack.isEmpty() || !this.inventory.getItem(slot).isEmpty()) {
            return false;
        }
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            if (ItemStack.isSameItem(this.inventory.getItem(i), stack)) {
                return false;
            }
        }
        return true;
    }

    public boolean addItem(@Nullable Player player, ItemStack stack) {
        if (this.currentTime > 0){
            return false;
        }

        boolean did = false;

        for (int i = 0; i < this.getContainer().getContainerSize(); i++) {
            if (this.getContainer().getItem(i).isEmpty()) {
                did = true;
                ItemStack stackToAdd = stack.copyWithCount(1);
                this.getContainer().setItem(i, stackToAdd);

                if (player == null || !player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                break;
            }
        }
        if (did) {
            if (player != null && this.level != null){
                this.level.playSound(null, this.getBlockPos(), SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            this.markUpdated();
        }
        return did;
    }

    public void removeItem(Player player) {
        for (int i = this.getContainer().getContainerSize() - 1; i >= 0; i--) {
            ItemStack stackAt = this.getContainer().getItem(i);
            if (!stackAt.isEmpty()) {
                ItemStack copy = stackAt.copy();
                player.getInventory().placeItemBackInInventory(copy, Prediction.SERVER_ONLY);
                this.getContainer().setItem(i, ItemStack.EMPTY);
                break;
            }
        }
    }

    public void removeAllItems(){
        for (int i = 0; i < this.getContainer().getContainerSize(); i++) {
            ItemStack stackAt = this.getContainer().getItem(i);
            if (!stackAt.isEmpty()) {
                this.getContainer().setItem(i, ItemStack.EMPTY);
            }
        }
    }

    private CraftingInput craftInput() {
        List<ItemStack> items = this.getItems();
        return CraftingInput.of(items.size(), 1, items);
    }

    public void updateRecipe(Level world) {
        BrazierRecipe current = this.getRecipe();
        if (current == null || !current.matches(this.craftInput(), world)) {
            this.stopBrazier(false);
        }
    }

    public boolean activate(Level world) {
        if (this.getRecipe() == null && world instanceof ServerLevel serverLevel) {
            var match = serverLevel.getServer().getRecipeManager()
                    .getRecipeFor(ModRecipeSerializer.BRAZIER_TYPE.get(), this.craftInput(), serverLevel);
            match.ifPresent(entry -> {
                this.recipe = entry.value();
                this.recipeId = entry.id().identifier();
            });
        }
        return this.recipe != null;
    }

    public BrazierRecipe getRecipe() {
        if (this.recipe == null && this.recipeId != null && this.level instanceof ServerLevel serverLevel) {
            this.recipe = serverLevel.getServer().getRecipeManager()
                    .byKey(ResourceKey.create(Registries.RECIPE, this.recipeId))
                    .map(RecipeHolder::value).filter(BrazierRecipe.class::isInstance).map(BrazierRecipe.class::cast)
                    .orElse(null);
        }
        return this.recipe;
    }

    public void tick() {
        if (this.level != null) {
            boolean flag = this.level.getBiome(this.getBlockPos()).is(Biomes.DEEP_DARK);
            if (flag) {
                this.findCandlesticks();
                if (!this.level.isClientSide()) {
                    if (this.level.getRandom().nextFloat() < 0.3F) {
                        if (this.level.getRandom().nextFloat() < 0.17F) {
                            ModNetwork.sendToALL(new SPlayWorldSoundPacket(this.worldPosition, SoundEvents.FURNACE_FIRE_CRACKLE, 0.5F + this.level.getRandom().nextFloat(), this.level.getRandom().nextFloat() * 0.7F + 0.3F));
                        }
                    }
                }
                if (!this.candlestickBlockEntityList.isEmpty()){
                    BrazierRecipe recipe = this.getRecipe();
                    double d0 = (double)this.worldPosition.getX() + this.level.getRandom().nextDouble();
                    double d1 = (double)this.worldPosition.getY() + 0.5D + this.level.getRandom().nextDouble();
                    double d2 = (double)this.worldPosition.getZ() + this.level.getRandom().nextDouble();
                    if (!this.level.isClientSide()) {
                        ServerLevel serverWorld = (ServerLevel) this.level;
                        this.makeParticles();
                        if (this.activate(this.level)) {
                            if (recipe != null) {
                                for (int p = 0; p < 2; ++p) {
                                    serverWorld.sendParticles(ModParticleTypes.SMALL_NECRO_FIRE.get(), d0, this.worldPosition.getY() + 0.5F, d2, 1, 0, 0, 0, 0);
                                    serverWorld.sendParticles(ParticleTypes.SMOKE, d0, d1, d2, 0, 0.0D, 5.0E-4D, 0.0D, 0.5F);
                                    serverWorld.sendParticles(ModParticleTypes.NECRO_EFFECT.get(), d0, d1, d2, 1, 0.0F, 0.0F, 0.0F, 0.0F);
                                }
                                for (BlockEntity blockEntity : this.candlestickBlockEntityList){
                                    if (blockEntity instanceof ISoulCandle soulCandle) {
                                        if (soulCandle.getSouls() > 0) {
                                            soulCandle.drainSouls(this.getBlockPos());
                                            this.currentTime += soulCandle.soulDrainAmount();
                                        }
                                    }
                                }
                                if (!this.playSound) {
                                    ModNetwork.sendToALL(new SPlayWorldSoundPacket(this.worldPosition, SoundEvents.BLAZE_AMBIENT, 1.0F, this.level.getRandom().nextFloat() * 0.1F + 0.9F));
                                    this.playSound = true;
                                }
                                if (this.level.getGameTime() % 20 == 0) {
                                    ModNetwork.sendToALL(new SPlayWorldSoundPacket(this.worldPosition, SoundEvents.FIRE_AMBIENT, 1.0F + this.level.getRandom().nextFloat(), this.level.getRandom().nextFloat() * 0.7F + 0.3F));
                                    ModNetwork.sendToALL(new SPlayWorldSoundPacket(this.worldPosition, SoundEvents.SCULK_CATALYST_BLOOM, 1.0F, this.level.getRandom().nextFloat() * 0.1F + 0.9F));
                                    serverWorld.sendParticles(ParticleTypes.SCULK_SOUL, (double) this.worldPosition.getX() + 0.5D, (double) this.worldPosition.getY() + 1.15D, (double) this.worldPosition.getZ() + 0.5D, 2, 0.2D, 0.0D, 0.2D, 0.0D);
                                }

                                if (this.currentTime >= recipe.getSoulCost()) {
                                    this.stopBrazier(true);
                                } else {
                                    this.updateRecipe(this.level);
                                }
                            }
                        }
                    }
                } else {
                    if (!this.level.isClientSide()) {
                        this.stopBrazier(false);
                    }
                }
            } else {
                if (!this.level.isClientSide()) {
                    this.stopBrazier(false);
                }
            }
            this.level.setBlock(this.getBlockPos(), this.getBlockState().setValue(NecroBrazierBlock.LIT, flag), 3);
        }
    }

    public void stopBrazier(boolean finished) {
        if (this.level != null) {
            if (!this.level.isClientSide()) {
                BrazierRecipe recipe = this.getRecipe();
                if (recipe != null) {
                    this.level.playSound(null, this.getBlockPos(), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, 1.0F);
                    if (finished) {
                        CraftingInput input = this.craftInput();
                        ItemStack itemstack1 = recipe.matches(input, this.level) ? recipe.assemble(input) : ItemStack.EMPTY;
                        BlockPos blockpos = this.getBlockPos();
                        dropItemStack(this.level, blockpos.getX(), blockpos.getY() + 1, blockpos.getZ(), itemstack1);
                        this.level.playSound(null, this.getBlockPos(), ModSounds.CAST_SPELL.get(), SoundSource.BLOCKS, 2.0F, 0.5F);
                    } else {
                        if (!this.isEmpty()) {
                            Containers.dropContents(this.level, this.getBlockPos(), this.getItems());
                            this.level.playSound(null, this.getBlockPos(), ModSounds.SPELL_FAIL.get(), SoundSource.BLOCKS, 2.0F, 0.5F);
                        }
                    }
                } else {
                    if (!this.isEmpty()) {
                        Containers.dropContents(this.level, this.getBlockPos(), this.getItems());
                        this.level.playSound(null, this.getBlockPos(), ModSounds.SPELL_FAIL.get(), SoundSource.BLOCKS, 2.0F, 0.5F);
                    }
                }
                this.removeAllItems();
                this.clearContent();
                this.recipe = null;
                this.recipeId = null;
                this.currentTime = 0;
                this.playSound = false;
                this.markUpdated();
            }
        }
    }

    public static void dropItemStack(Level pLevel, double pX, double pY, double pZ, ItemStack pStack) {
        double d0 = (double) EntityTypes.ITEM.getWidth();
        double d1 = 1.0D - d0;
        double d2 = d0 / 2.0D;
        double d3 = Math.floor(pX) + pLevel.getRandom().nextDouble() * d1 + d2;
        double d4 = Math.floor(pY) + pLevel.getRandom().nextDouble() * d1;
        double d5 = Math.floor(pZ) + pLevel.getRandom().nextDouble() * d1 + d2;

        while(!pStack.isEmpty()) {
            ItemEntity itementity = new ItemEntity(pLevel, d3, d4, d5, pStack.split(pLevel.getRandom().nextInt(21) + 10));
            itementity.addTag(ConstantPaths.resultItem());
            itementity.setDeltaMovement(pLevel.getRandom().triangle(0.0D, 0.11485000171139836D), pLevel.getRandom().triangle(0.2D, 0.11485000171139836D), pLevel.getRandom().triangle(0.0D, 0.11485000171139836D));
            pLevel.addFreshEntity(itementity);
        }

    }

    @Override
    public void clearContent() {
        this.inventory.clearContent();
    }

    private void makeParticles() {
        BlockPos blockpos = this.getBlockPos();
        ServerLevel serverLevel = (ServerLevel) this.level;

        if (serverLevel != null) {
            long t = serverLevel.getGameTime();
            double d0 = (double)blockpos.getX() + serverLevel.getRandom().nextDouble();
            double d1 = (double)blockpos.getY() + serverLevel.getRandom().nextDouble();
            double d2 = (double)blockpos.getZ() + serverLevel.getRandom().nextDouble();
            if (t % 20L == 0L) {
                if (this.getBlockState().getValue(NecroBrazierBlock.WATERLOGGED)) {
                    if (serverLevel.getFluidState(blockpos.above()).isEmpty() && serverLevel.getBlockState(blockpos.above()).isAir()) {
                        ParticleOptions particleOptions = ModParticleTypes.NECRO_FIRE.get();
                        serverLevel.sendParticles(particleOptions, blockpos.getX() + 0.5F, blockpos.getY() + 1.0F, blockpos.getZ() + 0.5F, 1, 0, 0, 0, 0);
                        serverLevel.sendParticles(ModParticleTypes.NECRO_FIRE_DROP.get(), blockpos.getX() + 0.5F, blockpos.getY() + 1.0F, blockpos.getZ() + 0.5F, 1, 0, 0, 0, 0);
                    } else {
                        for (int p = 0; p < 4; ++p) {
                            serverLevel.sendParticles(ParticleTypes.BUBBLE, d0, d1, d2, 1, 0, 0, 0, 0);
                            serverLevel.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, d0, d1, d2, 0, 0.0D, 0.04D, 0.0D, 0.5F);
                        }
                    }
                } else {
                    if (serverLevel.getFluidState(blockpos.above()).isEmpty() && serverLevel.getBlockState(blockpos.above()).isAir()) {
                        for (int p = 0; p < 4; ++p) {
                            serverLevel.sendParticles(ParticleTypes.SMOKE, d0, d1, d2, 0, 0.0D, 5.0E-4D, 0.0D, 0.5F);
                        }
                        ParticleOptions particleOptions = ModParticleTypes.NECRO_FIRE.get();
                        serverLevel.sendParticles(particleOptions, blockpos.getX() + 0.5F, blockpos.getY() + 1.0F, blockpos.getZ() + 0.5F, 1, 0, 0, 0, 0);
                        serverLevel.sendParticles(ModParticleTypes.NECRO_FIRE_DROP.get(), blockpos.getX() + 0.5F, blockpos.getY() + 1.0F, blockpos.getZ() + 0.5F, 1, 0, 0, 0, 0);
                    }
                }
            }
        }
    }

    private void findCandlesticks(){
        if (this.level != null){
            this.candlestickBlockEntityList.clear();
            for (int i = -8; i <= 8; ++i) {
                for (int j = -8; j <= 8; ++j) {
                    for (int k = -8; k <= 8; ++k) {
                        BlockPos blockpos1 = this.getBlockPos().offset(i, j, k);
                        if (this.level.getBlockEntity(blockpos1) instanceof ISoulCandle soulCandle) {
                            if (soulCandle.getSouls() > 0) {
                                this.candlestickBlockEntityList.add(this.level.getBlockEntity(blockpos1));
                            }
                        }
                    }
                }
            }
        }
    }
}
