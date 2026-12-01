package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class GraveMonstrosityHeadBlockEntity extends OwnedSkullBlockEntity {
    public GraveMonstrosityHeadBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModBlockEntities.GRAVE_MONSTROSITY_HEAD.get();
    }

    @Override
    public Identifier getNoteBlockSound() {
        return ModSounds.GRAVE_MONSTROSITY_AMBIENT.get().location();
    }
}
