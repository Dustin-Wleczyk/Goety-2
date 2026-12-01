package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.init.ModTags;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.common.Tags;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Borrowed from @baguchan's Nether Invader codes with permission: <a href="https://github.com/baguchi/NetherInvader/blob/master/src/main/java/baguchan/nether_invader/utils/NetherBehaviour.java">...</a>
 */
public interface NetherBehaviour {
    NetherBehaviour DEFAULT = new NetherBehaviour() {

        public boolean attemptSpreadVein(LevelAccessor p_222048_, BlockPos p_222049_, BlockState p_222050_, @Nullable Collection<Direction> p_222051_, boolean p_222052_) {
            if (p_222051_ == null) {
                return NetherBehaviour.super.attemptSpreadVein(p_222048_, p_222049_, p_222050_, p_222051_, p_222052_);
            } else if (!p_222051_.isEmpty()) {
                return NetherBehaviour.super.attemptSpreadVein(p_222048_, p_222049_, p_222050_, p_222051_, p_222052_);
            } else {
                return NetherBehaviour.super.attemptSpreadVein(p_222048_, p_222049_, p_222050_, p_222051_, p_222052_);
            }
        }

        public int attemptUseCharge(NetherSpreaderUtil.ChargeCursor p_222054_, LevelAccessor p_222055_, BlockPos p_222056_, RandomSource p_222057_, NetherSpreaderUtil p_222058_, boolean p_222059_) {
            return p_222054_.getCharge();
        }

        public int updateDecayDelay(int p_222061_) {
            return Math.max(p_222061_ - 1, 0);
        }
    };

    static boolean regrowNether(LevelAccessor accessor, BlockPos blockPos, BlockState originalState) {
        BlockState above = accessor.getBlockState(blockPos.above());
        if ((originalState.is(BlockTags.NYLIUM) || originalState.getBlock() instanceof NetherFungusBlock || above.getBlock() instanceof NetherFungusBlock) && originalState.getBlock() instanceof BonemealableBlock bonemealableBlock) {
            if (accessor instanceof ServerLevel serverLevel) {
                if (serverLevel.getRandom().nextInt(16) == 0) {
                    if (originalState.getBlock() instanceof NetherFungusBlock){
                        bonemealableBlock.performBonemeal(serverLevel, accessor.getRandom(), blockPos, originalState, BonemealSource.MOB);
                    } else if (above.getBlock() instanceof NetherFungusBlock fungus){
                        fungus.performBonemeal(serverLevel, accessor.getRandom(), blockPos.above(), above, BonemealSource.MOB);
                    }
                    return true;
                } else if (serverLevel.getRandom().nextInt(64) == 0){
                    bonemealableBlock.performBonemeal(serverLevel, accessor.getRandom(), blockPos, originalState, BonemealSource.MOB);
                    return true;
                }
            }
        }

        if (originalState.is(Tags.Blocks.ORES_IRON) || originalState.is(Tags.Blocks.ORES_GOLD)) {
            BlockState blockstate = Blocks.NETHER_GOLD_ORE.defaultBlockState();
            accessor.setBlock(blockPos, blockstate, 3);
            return true;
        }

        if (originalState.is(Tags.Blocks.ORES_COAL) || originalState.is(Tags.Blocks.ORES_COPPER)) {
            BlockState blockstate = Blocks.NETHER_QUARTZ_ORE.defaultBlockState();
            accessor.setBlock(blockPos, blockstate, 3);
            return true;
        }

        if (originalState.is(BlockTags.LOGS) && originalState.ignitedByLava(accessor, blockPos, Direction.UP)){
            BlockState blockstate = Blocks.BASALT.defaultBlockState();
            if (originalState.hasProperty(RotatedPillarBlock.AXIS)){
                blockstate = Blocks.BASALT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, originalState.getValue(RotatedPillarBlock.AXIS));
            }
            accessor.setBlock(blockPos, blockstate, 3);
            accessor.levelEvent(2001, blockPos, Block.getId(blockstate));
            changeBiome(accessor, blockPos);
            return true;
        }

        if (accessor instanceof Level level) {
            if (BlockFinder.canBeReplaced(level, blockPos) && !originalState.isAir() && !(originalState.getBlock() instanceof LiquidBlock) && !(originalState.getBlock() instanceof BaseFireBlock)) {
                boolean plant = isPlant(originalState);
                if ((level.getRandom().nextFloat() <= 0.15F && !plant)
                        || (plant && !survivesOnNetherrack(accessor, blockPos, originalState))) {
                    BlockState fire = BaseFireBlock.getState(accessor, blockPos);
                    accessor.setBlock(blockPos, fire, 3);
                    accessor.levelEvent(2001, blockPos, Block.getId(fire));
                }
                changeBiome(accessor, blockPos);
                return true;
            }
        }

        if (originalState.is(Blocks.WATER)){
            BlockState blockstate = Blocks.MAGMA_BLOCK.defaultBlockState();
            accessor.setBlock(blockPos, blockstate, 3);
            accessor.levelEvent(2001, blockPos, Block.getId(blockstate));
            changeBiome(accessor, blockPos);
            return true;
        } else if (originalState.is(Blocks.DRIPSTONE_BLOCK)){
            BlockState blockstate = Blocks.BASALT.defaultBlockState();
            accessor.setBlock(blockPos, blockstate, 3);
            accessor.levelEvent(2001, blockPos, Block.getId(blockstate));
            changeBiome(accessor, blockPos);
            return true;
        } else if (originalState.getBlock() instanceof SnowyBlock) {
            BlockState blockstate = Blocks.CRIMSON_NYLIUM.defaultBlockState();
            Holder<Biome> holder = accessor.getBiome(blockPos);
            if (!holder.is(BiomeTags.IS_FOREST) && !holder.is(Tags.Biomes.IS_SWAMP) && !holder.is(Biomes.CRIMSON_FOREST)) {
                blockstate = Blocks.NETHERRACK.defaultBlockState();
            }
            accessor.setBlock(blockPos, blockstate, 3);
            accessor.levelEvent(2001, blockPos, Block.getId(blockstate));
            if (isPlant(above) && !above.canSurvive(accessor, blockPos.above())){
                BlockState fire = BaseFireBlock.getState(accessor, blockPos.above());
                accessor.setBlock(blockPos.above(), fire, 3);
                accessor.levelEvent(2001, blockPos.above(), Block.getId(fire));
            }
            changeBiome(accessor, blockPos);
            return true;
        } else if (originalState.is(Tags.Blocks.STONES)) {
            BlockState blockstate = Blocks.BLACKSTONE.defaultBlockState();
            accessor.setBlock(blockPos, blockstate, 3);
            accessor.levelEvent(2001, blockPos, Block.getId(blockstate));
            changeBiome(accessor, blockPos);
            return true;
        } else if (originalState.is(Blocks.MUD) || originalState.is(Tags.Blocks.SANDS)) {
            BlockState blockstate = Blocks.SOUL_SAND.defaultBlockState();
            accessor.setBlock(blockPos, blockstate, 3);
            accessor.levelEvent(2001, blockPos, Block.getId(blockstate));
            if (isPlant(above) && !above.canSurvive(accessor, blockPos.above())){
                BlockState fire = BaseFireBlock.getState(accessor, blockPos.above());
                accessor.setBlock(blockPos.above(), fire, 3);
                accessor.levelEvent(2001, blockPos.above(), Block.getId(fire));
            }
            changeBiome(accessor, blockPos);
            return true;
        } else if (originalState.is(Tags.Blocks.SANDSTONE_BLOCKS)) {
            BlockState blockstate = Blocks.SOUL_SOIL.defaultBlockState();
            accessor.setBlock(blockPos, blockstate, 3);
            accessor.levelEvent(2001, blockPos, Block.getId(blockstate));
            if (isPlant(above) && !above.canSurvive(accessor, blockPos.above())){
                BlockState fire = BaseFireBlock.getState(accessor, blockPos.above());
                accessor.setBlock(blockPos.above(), fire, 3);
                accessor.levelEvent(2001, blockPos.above(), Block.getId(fire));
            }
            changeBiome(accessor, blockPos);
            return true;
        } else if (originalState.is(ModTags.Blocks.NETHER_SPREAD_REPLACEABLE)) {
            BlockState blockstate = Blocks.NETHERRACK.defaultBlockState();
            accessor.setBlock(blockPos, blockstate, 3);
            accessor.levelEvent(2001, blockPos, Block.getId(blockstate));
            if (isPlant(above) && !above.canSurvive(accessor, blockPos.above())){
                BlockState fire = BaseFireBlock.getState(accessor, blockPos.above());
                accessor.setBlock(blockPos.above(), fire, 3);
                accessor.levelEvent(2001, blockPos.above(), Block.getId(fire));
            }
            changeBiome(accessor, blockPos);
            return true;
        }
        return false;
    }

    static boolean isPlant(BlockState state) {
        Block block = state.getBlock();
        return block instanceof BushBlock || block instanceof VegetationBlock || block instanceof GrowingPlantBlock
                || block instanceof CactusBlock || block instanceof SugarCaneBlock || block instanceof BambooStalkBlock
                || state.is(BlockTags.FLOWERS);
    }

    private static boolean survivesOnNetherrack(LevelAccessor level, BlockPos pos, BlockState plant) {
        BlockPos soilPos = pos.below();
        BlockState soil = Blocks.NETHERRACK.defaultBlockState();
        var allowed = soil.canSustainPlant(level, soilPos, Direction.UP, plant);
        if (!allowed.isDefault()) {
            return allowed.isTrue();
        }
        if (level.getBlockState(soilPos).is(Blocks.NETHERRACK)) {
            return plant.canSurvive(level, pos);
        }
        return plant.getBlock() instanceof NetherFungusBlock
                && (soil.is(BlockTags.SUPPORTS_CRIMSON_FUNGUS) || soil.is(BlockTags.SUPPORTS_WARPED_FUNGUS))
                || (plant.getBlock() instanceof MushroomBlock && level.getRawBrightness(pos, 0) < 13);
    }

    static void changeBiome(LevelAccessor levelAccessor, BlockPos pos) {
        if (!MobsConfig.ObsidianMonolithBiome.get() || !(levelAccessor instanceof ServerLevel level)) {
            return;
        }
        BoundingBox bounds = new BoundingBox(pos.getX() - 1, pos.getY(), pos.getZ() - 1,
                pos.getX() + 1, pos.getY() + 20, pos.getZ() + 1);
        List<ChunkAccess> changed = new ArrayList<>();
        for (int z = SectionPos.blockToSectionCoord(bounds.minZ()); z <= SectionPos.blockToSectionCoord(bounds.maxZ()); ++z) {
            for (int x = SectionPos.blockToSectionCoord(bounds.minX()); x <= SectionPos.blockToSectionCoord(bounds.maxX()); ++x) {
                ChunkAccess chunk = level.getChunk(x, z, ChunkStatus.FULL, false);
                if (chunk != null) {
                    chunk.fillBiomesFromNoise(makeResolver(level, chunk, bounds));
                    changed.add(chunk);
                }
            }
        }
        level.getChunkSource().chunkMap.resendBiomesForChunks(changed);
    }

    private static BiomeResolver makeResolver(ServerLevel level, ChunkAccess chunk, BoundingBox bounds) {
        var biomes = level.registryAccess().lookupOrThrow(Registries.BIOME);
        return (x, y, z) -> {
            Holder<Biome> current = chunk.getNoiseBiome(x, y, z);
            if (!bounds.isInside(QuartPos.toBlock(x), QuartPos.toBlock(y), QuartPos.toBlock(z)) || current.is(BiomeTags.IS_NETHER)) {
                return current;
            }
            if (current.is(BiomeTags.IS_FOREST) || current.is(Tags.Biomes.IS_SWAMP)) {
                return biomes.getOrThrow(Biomes.CRIMSON_FOREST);
            }
            if (current.is(Tags.Biomes.IS_SANDY)) {
                return biomes.getOrThrow(Biomes.SOUL_SAND_VALLEY);
            }
            if (current.is(Tags.Biomes.IS_MOUNTAIN)) {
                return biomes.getOrThrow(Biomes.BASALT_DELTAS);
            }
            return biomes.getOrThrow(Biomes.NETHER_WASTES);
        };
    }

    default byte getNetherSpreadDelay() {
        return 1;
    }

    default void onDischarged(LevelAccessor p_222026_, BlockState p_222027_, BlockPos p_222028_, RandomSource p_222029_) {
    }

    default boolean depositCharge(LevelAccessor p_222031_, BlockPos p_222032_, RandomSource p_222033_) {
        return false;
    }

    default boolean attemptSpreadVein(LevelAccessor p_222034_, BlockPos p_222035_, BlockState p_222036_, @Nullable Collection<Direction> p_222037_, boolean p_222038_) {
        return regrowNether(p_222034_, p_222035_, p_222036_);
    }

    default boolean canChangeBlockStateOnSpread() {
        return true;
    }

    default int updateDecayDelay(int p_222045_) {
        return 1;
    }

    int attemptUseCharge(NetherSpreaderUtil.ChargeCursor p_222039_, LevelAccessor p_222040_, BlockPos p_222041_, RandomSource p_222042_, NetherSpreaderUtil p_222043_, boolean p_222044_);
}
