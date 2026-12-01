package com.Polarice3.Goety.common.blocks.fluids;

import com.Polarice3.Goety.Goety;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;

public class EndMineralFluidType extends FluidType {
    public static final Identifier FLUID_STILL = Goety.location("block/end_mineral_still");
    public static final Identifier FLUID_FLOWING = Goety.location("block/end_mineral_flow");
    public static final Identifier OVERLAY = Goety.location("textures/gui/under_end_mineral.png");

    public EndMineralFluidType() {
        super(Properties.create()
                .descriptionId("block.goety.end_mineral_fluid")
                .canSwim(true)
                .canDrown(true)
                .canConvertToSource(true)
                .supportsBoating(true)
                .canExtinguish(true)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
                .pathType(PathType.OPEN)
                .adjacentPathType(PathType.OPEN)
                .fallDistanceModifier(0.0F)
                .density(15)
                .viscosity(5));
    }
}
