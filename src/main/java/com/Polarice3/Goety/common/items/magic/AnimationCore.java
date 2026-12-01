package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.api.magic.GolemType;
import com.Polarice3.Goety.common.magic.construct.SpawnFromBlock;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class AnimationCore extends Item {
    public AnimationCore(Properties properties) {
        super(properties);
    }

    @NotNull
    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        ItemStack stack = ctx.getItemInHand();
        BlockState blockState = ctx.getLevel().getBlockState(ctx.getClickedPos());
        if (GolemType.hasMold(blockState)
                && GolemType.spawnServant(ctx.getPlayer(), stack, ctx.getLevel(), ctx.getClickedPos())) {
            return (ctx.getLevel().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        }
        return SpawnFromBlock.spawnServant(ctx.getPlayer(), stack, ctx.getLevel(), ctx.getClickedPos()) ?
                (ctx.getLevel().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME)
                : InteractionResult.FAIL;
    }
}
