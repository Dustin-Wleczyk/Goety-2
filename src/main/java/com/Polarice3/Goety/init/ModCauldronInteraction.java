package com.Polarice3.Goety.init;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.items.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.event.RegisterCauldronInteractionEvent;

public final class ModCauldronInteraction {
    private static final Identifier EMPTY_ID = Identifier.withDefaultNamespace("empty");
    private static final Identifier VOID_ID = Goety.location("void");
    private static final Identifier MUD_ID = Goety.location("end_mud");
    private static final Identifier MINERAL_ID = Goety.location("end_mineral");
    public static final CauldronInteraction.Dispatcher VOID = new CauldronInteraction.Dispatcher();
    public static final CauldronInteraction.Dispatcher MUD = new CauldronInteraction.Dispatcher();
    public static final CauldronInteraction.Dispatcher MINERAL = new CauldronInteraction.Dispatcher();

    private ModCauldronInteraction() {
    }

    public static void registerDispatchers(RegisterCauldronInteractionEvent.Dispatcher event) {
        event.register(VOID_ID, VOID);
        event.register(MUD_ID, MUD);
        event.register(MINERAL_ID, MINERAL);
    }

    public static void registerInteractions(RegisterCauldronInteractionEvent.Interaction event) {
        registerFluid(event, VOID_ID, ModBlocks.VOID_CAULDRON.get().defaultBlockState(), ModItems.VOID_BUCKET.get(),
                ModItems.VOID_BOTTLE.get(), SoundEvents.BUCKET_EMPTY_LAVA);
        registerFluid(event, MUD_ID, ModBlocks.END_MUD_CAULDRON.get().defaultBlockState(), ModItems.END_MUD_BUCKET.get(),
                ModItems.END_MUD_BOTTLE.get(), SoundEvents.BUCKET_EMPTY);
        registerFluid(event, MINERAL_ID, ModBlocks.END_MINERAL_CAULDRON.get().defaultBlockState(), ModItems.END_MINERAL_BUCKET.get(),
                ModItems.END_MINERAL_BOTTLE.get(), SoundEvents.BUCKET_EMPTY);
    }

    private static void registerFluid(RegisterCauldronInteractionEvent.Interaction event, Identifier filledId,
                                      BlockState emptyFill, Item bucket, Item bottle, SoundEvent emptySound) {
        BlockState full = emptyFill.setValue(LayeredCauldronBlock.LEVEL, LayeredCauldronBlock.MAX_FILL_LEVEL);
        event.register(filledId, Items.BUCKET, (state, level, pos, player, hand, stack) ->
                CauldronInteractions.fillBucket(state, level, pos, player, hand, stack, new ItemStack(bucket),
                        candidate -> candidate.getValue(LayeredCauldronBlock.LEVEL) == LayeredCauldronBlock.MAX_FILL_LEVEL,
                        SoundEvents.BUCKET_FILL));
        event.register(filledId, Items.GLASS_BOTTLE, (state, level, pos, player, hand, stack) -> {
            if (!level.isClientSide()) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(bottle)));
                player.awardStat(Stats.USE_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
                LayeredCauldronBlock.lowerFillLevel(state, level, pos);
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
            }
            return InteractionResult.SUCCESS;
        });
        event.register(filledId, bottle, (state, level, pos, player, hand, stack) -> {
            if (state.getValue(LayeredCauldronBlock.LEVEL) == LayeredCauldronBlock.MAX_FILL_LEVEL) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            return emptyBottle(level, pos, player, hand, stack, state.cycle(LayeredCauldronBlock.LEVEL));
        });
        event.register(EMPTY_ID, bottle, (state, level, pos, player, hand, stack) ->
                emptyBottle(level, pos, player, hand, stack, emptyFill));
        event.register(EMPTY_ID, bucket, (state, level, pos, player, hand, stack) ->
                CauldronInteractions.emptyBucket(level, pos, player, hand, stack, full, emptySound));
    }

    private static InteractionResult emptyBottle(Level level, BlockPos pos, Player player, InteractionHand hand,
                                                 ItemStack stack, BlockState newState) {
        if (!level.isClientSide()) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            level.setBlockAndUpdate(pos, newState);
            level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }
        return InteractionResult.SUCCESS;
    }
}
