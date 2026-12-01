package com.Polarice3.Goety.common.blocks.fluids;

import com.Polarice3.Goety.Goety;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;

public class EndMudFluidType extends FluidType {
    public static final Identifier FLUID_STILL = Goety.location("block/end_mud_still");
    public static final Identifier FLUID_FLOWING = Goety.location("block/end_mud_flow");
    public static final Identifier OVERLAY = Goety.location("textures/gui/under_end_mud.png");

    public EndMudFluidType() {
        super(FluidType.Properties.create()
                .descriptionId("block.goety.end_mud_fluid")
                .canSwim(true)
                .canDrown(true)
                .canConvertToSource(true)
                .supportsBoating(true)
                .canExtinguish(true)
                .motionScale(0.005F)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
                .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH)
                .pathType(PathType.OPEN)
                .adjacentPathType(PathType.OPEN)
                .fallDistanceModifier(0.0F)
                .viscosity(1400));
    }
}
