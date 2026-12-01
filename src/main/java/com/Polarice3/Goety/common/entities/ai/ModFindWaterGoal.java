package com.Polarice3.Goety.common.entities.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

/** Keeps the original nearby-water search for the amphibious servants. */
public class ModFindWaterGoal extends Goal {
    private final PathfinderMob mob;

    public ModFindWaterGoal(PathfinderMob mob) {
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        return mob.onGround() && !mob.level().getFluidState(mob.blockPosition()).is(FluidTags.WATER);
    }

    @Override
    public void start() {
        BlockPos origin = mob.blockPosition();
        for (BlockPos position : BlockPos.betweenClosed(origin.offset(-2, -2, -2), origin.offset(2, 0, 2))) {
            if (mob.level().getFluidState(position).is(FluidTags.WATER)) {
                mob.getMoveControl().setWantedPosition(position.getX(), position.getY(), position.getZ(), 1.0);
                return;
            }
        }
    }
}
