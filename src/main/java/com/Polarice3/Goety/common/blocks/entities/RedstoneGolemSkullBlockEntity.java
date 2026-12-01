package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class RedstoneGolemSkullBlockEntity extends OwnedSkullBlockEntity {
    public RedstoneGolemSkullBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModBlockEntities.REDSTONE_GOLEM_SKULL.get();
    }

    @Override
    public Identifier getNoteBlockSound() {
        return ModSounds.REDSTONE_GOLEM_AMBIENT.get().location();
    }
}
