package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.blocks.BrewCauldronBlock;
import com.Polarice3.Goety.common.blocks.HauntedJugBlock;
import com.Polarice3.Goety.compat.botania.BotaniaIntegration;
import com.Polarice3.Goety.compat.botania.BotaniaLoaded;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.BrewUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.InfiniteResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.VoidingResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = Goety.MOD_ID)
public class HauntedJugBlockEntity extends ChunkLoadBlockEntity {
    private static final ResourceHandler<FluidResource> SINK = new VoidingResourceHandler<>(FluidResource.EMPTY);
    private final FluidResource water = FluidResource.of(Fluids.WATER);
    private final ResourceHandler<FluidResource> waterSupply = new InfiniteResourceHandler<>(this.water) {
        @Override
        public boolean isValid(int index, FluidResource resource) {
            return SINK.isValid(index, resource);
        }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
            return SINK.insert(index, resource, amount, transaction);
        }
    };
    private int search;

    public HauntedJugBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HAUNTED_JUG.get(), pos, state);
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.HAUNTED_JUG.get(), (jug, side) -> jug.waterSupply);
    }

    public void tick() {
        if (!(this.level instanceof ServerLevel level) || !this.getBlockState().getValue(HauntedJugBlock.ENABLED)) {
            return;
        }

        BlockPos above = this.getBlockPos().above();
        if (!BlockFinder.isPassableBlock(level, above)) {
            if (level.getBlockEntity(above) != null) {
                fill(level.getCapability(Capabilities.Fluid.BLOCK, above, Direction.DOWN), FluidType.BUCKET_VOLUME);
            }
            return;
        }

        int radius = 5;
        this.search = (this.search + 1) % (radius * radius * (radius - 2));
        int x = this.search / radius % radius;
        int y = this.search / (radius * radius);
        int z = this.search % radius;
        BlockPos target = this.getBlockPos().offset(x - 2, y - 1, z - 2);
        BlockState state = level.getBlockState(target);
        var blockEntity = level.getBlockEntity(target);
        var creatures = level.getEntitiesOfClass(LivingEntity.class, new AABB(target),
                creature -> creature.isAlive() && (creature.isOnFire() || creature instanceof Axolotl));
        if (!creatures.isEmpty()) {
            LivingEntity creature = creatures.get(level.getRandom().nextInt(creatures.size()));
            this.streamWater(target);
            creature.extinguishFire();
            if (creature.isSensitiveToWater()) {
                creature.hurtServer(level, creature.damageSources().drown(), 1.0F);
            }
            if (creature instanceof Axolotl axolotl) {
                axolotl.rehydrate();
            }
            return;
        }

        ResourceHandler<FluidResource> handler = null;
        if (blockEntity != null && !(blockEntity instanceof HauntedJugBlockEntity)
                && !state.getBlock().getDescriptionId().contains("pipe")) {
            handler = level.getCapability(Capabilities.Fluid.BLOCK, target, Direction.UP);
        }
        if (handler != null) {
            if (fill(handler, FluidType.BUCKET_VOLUME / 4)) {
                this.streamWater(target);
            }
            return;
        }

        if (state.getBlock() instanceof BrewCauldronBlock && blockEntity instanceof BrewCauldronBlockEntity cauldron
                && state.getValue(BrewCauldronBlock.LEVEL) < 3 && BrewUtils.isEmpty(cauldron.getBrew())
                && cauldron.mode != BrewCauldronBlockEntity.Mode.CRAFTED) {
            level.setBlock(target, state.cycle(BrewCauldronBlock.LEVEL), 2);
        } else if (state.is(Blocks.WATER_CAULDRON) && state.getValue(LayeredCauldronBlock.LEVEL) < 3) {
            level.setBlock(target, state.cycle(LayeredCauldronBlock.LEVEL), 2);
        } else if (state.is(Blocks.CAULDRON)) {
            level.setBlock(target, Blocks.WATER_CAULDRON.defaultBlockState(), 2);
        } else if (!BotaniaLoaded.BOTANIA.isLoaded() || !BotaniaIntegration.fillApothecary(target, level)) {
            return;
        }

        level.updateNeighborsAt(target, state.getBlock());
        this.streamWater(target);
    }

    private boolean fill(@Nullable ResourceHandler<FluidResource> destination, int amount) {
        if (destination == null) {
            return false;
        }
        try (var transaction = Transaction.openRoot()) {
            if (destination.insert(this.water, amount, transaction) == 0) {
                return false;
            }
            transaction.commit();
            return true;
        }
    }

    public void streamWater(BlockPos target) {
        if (this.level instanceof ServerLevel level) {
            level.playSound(null, this.getBlockPos(), SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 0.33F, 1.0F);
            Vec3 start = Vec3.atBottomCenterOf(this.getBlockPos().above());
            Vec3 end = Vec3.atBottomCenterOf(target);
            level.sendParticles(ModParticleTypes.WATER_STREAM.get(), start.x, start.y, start.z, 0, end.x, end.y, end.z, 1.0F);
            level.playSound(null, target, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.33F, 1.0F);
        }
    }
}
