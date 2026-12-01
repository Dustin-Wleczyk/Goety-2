package com.Polarice3.Goety.common.blocks;

import net.minecraft.world.entity.InsideBlockEffectApplier;
import com.Polarice3.Goety.common.blocks.fluids.ModFluids;
import com.Polarice3.Goety.utils.BlockFinder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class VoidFluidBlock extends LiquidBlock {

    public VoidFluidBlock() {
        super(ModFluids.VOID_FLUID_SOURCE.value(), ModBlocks.properties().mapColor(MapColor.COLOR_PURPLE)
                .noCollision()
                .strength(100.0F)
                .emissiveRendering(state -> true)
                .lightLevel((state) -> 1)
                .noLootTable()
                .replaceable()
                .liquid()
                .pushReaction(PushReaction.POPPED));
    }

    public void entityInside(BlockState pState, Level pLevel, BlockPos pPos, Entity pEntity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (pEntity instanceof LivingEntity livingEntity) {
            BlockFinder.voidedEffect(pLevel, livingEntity);
        }
    }
}
