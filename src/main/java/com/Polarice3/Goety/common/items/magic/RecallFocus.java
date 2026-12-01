package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.ArcaBlock;
import com.Polarice3.Goety.common.blocks.entities.ArcaBlockEntity;
import com.Polarice3.Goety.common.magic.ModSpells;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayWorldSoundPacket;
import com.Polarice3.Goety.init.ModTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import com.Polarice3.Goety.common.events.ArcaTeleporter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class RecallFocus extends MagicFocus{
    public static final String TAG_POS = "RecallPos";
    public static final String TAG_DIMENSION = "RecallDimension";

    public RecallFocus(Properties properties) {
        super(properties, ModSpells.RECALL);
    }

    public InteractionResult useOn(UseOnContext pContext) {
        Level world = pContext.getLevel();
        ItemStack stack = pContext.getItemInHand();
        Player player = pContext.getPlayer();
        if (player != null) {
            if (!stack.isEmpty() && !hasRecall(stack)) {
                CompoundTag compoundTag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
                if (stack.getItem() instanceof RecallFocus) {
                    BlockPos blockpos = pContext.getClickedPos();
                    BlockEntity tileEntity = world.getBlockEntity(blockpos);
                    if (tileEntity instanceof ArcaBlockEntity arcaTile) {
                        if (pContext.getPlayer() == arcaTile.getPlayer() && arcaTile.getLevel() != null) {
                            this.addRecallTags(arcaTile.getLevel().dimension(), arcaTile.getBlockPos(), compoundTag);
                            writeFocusData(stack, compoundTag);
                            player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                            return (world.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
                        }
                    }
                    BlockState blockstate = world.getBlockState(blockpos);
                    if (blockstate.is(ModTags.Blocks.RECALL_BLOCKS)) {
                        this.addRecallTags(world.dimension(), blockpos, compoundTag);
                        writeFocusData(stack, compoundTag);
                        player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                        return (world.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
                    }
                }
            }
        }
        return InteractionResult.PASS;
    }

    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || player.isCrouching()){
            if (itemstack.getItem() instanceof RecallFocus){
                if (hasRecall(itemstack) && itemstack.has(DataComponents.CUSTOM_DATA)){
                    CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.remove(TAG_DIMENSION));
                    CustomData.update(DataComponents.CUSTOM_DATA, itemstack, tag -> tag.remove(TAG_POS));
                }
            }
            return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        }
        return InteractionResult.PASS;
    }

    public static boolean recall(LivingEntity actor, ItemStack stack) {
        if (!(actor.level() instanceof ServerLevel origin)) {
            return false;
        }
        CompoundTag tag = readFocusData(stack);
        if (tag == null) {
            return false;
        }
        BlockPos target = getRecallBlockPos(tag);
        ServerLevel destination = getDimension(tag).map(origin.getServer()::getLevel).orElse(null);
        if (target == null || destination == null) {
            return false;
        }
        var stand = RespawnAnchorBlock.findStandUpPosition(EntityTypes.PLAYER, destination, target);
        if (stand.isEmpty()) {
            return false;
        }
        Vec3 location = stand.get();
        var event = net.neoforged.neoforge.event.EventHooks.onEnderTeleport(actor, location.x, location.y, location.z);
        if (event.isCanceled()) {
            return false;
        }
        Vec3 requested = new Vec3(event.getTargetX(), event.getTargetY(), event.getTargetZ());
        if (destination == origin) {
            actor.teleportTo(requested.x, requested.y, requested.z);
            ModNetwork.sendToALL(new SPlayWorldSoundPacket(BlockPos.containing(actor.xo, actor.yo, actor.zo),
                    SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F));
            ModNetwork.sendToALL(new SPlayWorldSoundPacket(BlockPos.containing(location), SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F));
            return true;
        }
        return ArcaTeleporter.teleport(actor, destination, requested) != null;
    }

    public static boolean hasRecall(ItemStack p_40737_) {
        CompoundTag compoundtag = readFocusData(p_40737_);
        return compoundtag != null && (compoundtag.contains(TAG_DIMENSION) || compoundtag.contains(TAG_POS));
    }

    @Nullable
    public static BlockPos getRecallBlockPos(ItemStack itemStack) {
        if (itemStack.has(DataComponents.CUSTOM_DATA)) {
            return getRecallBlockPos(readFocusData(itemStack));
        }
        return null;
    }

    @Nullable
    public static BlockPos getRecallBlockPos(CompoundTag tag) {
        if (getDimension(tag).isEmpty()) {
            return null;
        }
        return tag.read(TAG_POS, BlockPos.CODEC).orElseGet(() -> tag.getCompound(TAG_POS)
                .filter(value -> value.contains("X") && value.contains("Y") && value.contains("Z"))
                .map(value -> new BlockPos(value.getIntOr("X", 0), value.getIntOr("Y", 0), value.getIntOr("Z", 0)))
                .orElse(null));
    }

    public static Optional<ResourceKey<Level>> getDimension(CompoundTag tag) {
        return tag.read(TAG_DIMENSION, Level.RESOURCE_KEY_CODEC);
    }

    public void addRecallTags(ResourceKey<Level> dimension, BlockPos position, CompoundTag tag) {
        tag.store(TAG_POS, BlockPos.CODEC, position);
        tag.store(TAG_DIMENSION, Level.RESOURCE_KEY_CODEC, dimension);
    }

    public static boolean isValid(ServerLevel serverLevel, ItemStack stack){
        if (hasRecall(stack) && stack.has(DataComponents.CUSTOM_DATA)) {
            if (getDimension(readFocusData(stack)).isPresent()) {
                ServerLevel serverLevel1 = serverLevel.getServer().getLevel(getDimension(readFocusData(stack)).get());
                if (serverLevel1 != null) {
                    if (getRecallBlockPos(readFocusData(stack)) != null) {
                        BlockPos blockPos = getRecallBlockPos(readFocusData(stack));
                        if (blockPos != null) {
                            BlockState blockState = serverLevel1.getBlockState(blockPos);
                            Block block = blockState.getBlock();
                            return block instanceof ArcaBlock || blockState.is(ModTags.Blocks.RECALL_BLOCKS);
                        }
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        addRecallText(stack, tooltip);
    }

    public static void addRecallText(ItemStack stack, Consumer<Component> tooltip){
        if (stack.has(DataComponents.CUSTOM_DATA)) {
            if (!hasRecall(stack)) {
                tooltip.accept(Component.translatable("info.goety.focus.noPos"));
            } else {
                BlockPos blockPos = getRecallBlockPos(readFocusData(stack));
                if (blockPos != null && getDimension(readFocusData(stack)).isPresent()) {
                    tooltip.accept(Component.translatable("info.goety.focus.Pos").append(" ").append(Component.translatable("info.goety.focus.PosNum", blockPos.getX(), blockPos.getY(), blockPos.getZ())));
                    tooltip.accept(Component.translatable("info.goety.focus.PosDim", getDimension(readFocusData(stack)).get().identifier().toString()));
                }
            }
        }
    }

}
