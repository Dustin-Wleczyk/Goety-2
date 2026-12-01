package com.Polarice3.Goety.common.blocks;

import com.Polarice3.Goety.init.ModTags;
import net.minecraft.util.TriState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.common.IShearable;

public class LargeChorusFernBlock extends DoublePlantBlock implements IShearable {

   public LargeChorusFernBlock() {
      super(ModBlocks.properties()
              .mapColor(MapColor.COLOR_YELLOW)
              .replaceable()
              .noCollision()
              .instabreak()
              .sound(SoundType.GRASS)
              .offsetType(BlockBehaviour.OffsetType.XYZ)
              .pushReaction(PushReaction.POPPED));
   }

   protected boolean mayPlaceOn(BlockState state, BlockGetter world, BlockPos pos) {
      return state.is(ModTags.Blocks.END_PLANTABLES) || state.isSolidRender();
   }

   @Override
   public TriState canSustainPlant(BlockState state, BlockGetter world, BlockPos pos, Direction facing, BlockState plant) {
       return (state.is(ModTags.Blocks.END_PLANTABLES) || state.isSolidRender()) ? TriState.TRUE : TriState.FALSE;
   }
}
