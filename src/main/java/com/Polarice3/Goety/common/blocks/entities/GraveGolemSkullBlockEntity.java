package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class GraveGolemSkullBlockEntity extends OwnedSkullBlockEntity {
    public GraveGolemSkullBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModBlockEntities.GRAVE_GOLEM_SKULL.get();
    }

    @Override
    public Identifier getNoteBlockSound() {
        return ModSounds.GRAVE_GOLEM_AMBIENT.get().location();
    }
}
