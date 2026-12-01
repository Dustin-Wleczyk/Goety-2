package com.Polarice3.Goety.common.blocks;

import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.Goety;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DryVegetationBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class WindsweptDeadBushBlock extends DryVegetationBlock {

    public WindsweptDeadBushBlock() {
        super(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, Goety.location("windswept_dead_bush")))
                .mapColor(MapColor.WOOD)
                .replaceable()
                .noCollision()
                .instabreak()
                .sound(SoundType.GRASS)
                .ignitedByLava()
                .pushReaction(PushReaction.POPPED));
    }

    protected boolean mayPlaceOn(BlockState p_52424_, BlockGetter p_52425_, BlockPos p_52426_) {
        return p_52424_.is(BlockTags.SUPPORTS_DRY_VEGETATION) || p_52424_.is(ModTags.Blocks.RED_MOSS_PLANTABLES);
    }
}
