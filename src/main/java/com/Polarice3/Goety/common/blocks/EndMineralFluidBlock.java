package com.Polarice3.Goety.common.blocks;

import com.Polarice3.Goety.mixin.EntityMovementAccess;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import com.Polarice3.Goety.common.blocks.fluids.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;

public class EndMineralFluidBlock extends LiquidBlock {

    public EndMineralFluidBlock() {
        super(ModFluids.END_MINERAL_FLUID_SOURCE.value(), ModBlocks.properties().mapColor(MapColor.COLOR_LIGHT_GREEN)
                .noCollision()
                .strength(100.0F)
                .noLootTable()
                .replaceable()
                .liquid()
                .pushReaction(PushReaction.POPPED));
    }

    @Override
    public void entityInside(BlockState blockState, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        entity.fallDistance = 0.0F;
        if (entity instanceof LivingEntity && entity.moveDist > ((EntityMovementAccess) entity).goety$getNextStep()) {
            ((EntityMovementAccess) entity).goety$setNextStep(entity.moveDist + 1.0F);
            Vec3 vec3 = entity.getDeltaMovement();
            float f1 = Math.min(1.0F, (float) vec3.length());
            entity.playSound(SoundEvents.GENERIC_SWIM, f1, 1.0F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.4F);
        }
    }
}
