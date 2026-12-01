package com.Polarice3.Goety.common.blocks;

import net.minecraft.world.level.LevelReader;
import com.Polarice3.Goety.common.items.WaystoneItem;
import com.Polarice3.Goety.common.items.magic.TaglockKit;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PaleCrystalBallBlock extends Block {
    public static final VoxelShape SHAPE_BASE = Block.box(6.0D, 0.0D, 6.0D,
            10.0D, 1.0D, 10.0D);
    public static final VoxelShape SHAPE_BASE_2 = Block.box(6.5D, 1.0D, 6.5D,
            9.5D, 2.0D, 9.5D);
    public static final VoxelShape SHAPE_CRYSTAL = Block.box(6.0D, 2.0D, 6.0D,
            10.0D, 6.0D, 10.0D);
    public static final VoxelShape SHAPE = Shapes.or(SHAPE_BASE, SHAPE_BASE_2, SHAPE_CRYSTAL);

    public PaleCrystalBallBlock() {
        super(ModBlocks.properties()
                .mapColor(MapColor.METAL)
                .strength(3.0F, 6.0F)
                .sound(SoundType.GLASS)
                .noOcclusion());
    }

    protected InteractionResult useItemOn(ItemStack heldStack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        if (!pLevel.isClientSide()) {
            if (heldStack.getItem() instanceof TaglockKit && TaglockKit.hasEntity(heldStack)){
                ItemStack itemStack = heldStack;
                Entity entity = TaglockKit.getEntity(heldStack);
                if (entity != null && entity.distanceToSqr(Vec3.atCenterOf(pPos)) <= Mth.square(1024.0F) && TaglockKit.isSameDimension(pPlayer, itemStack) && pLevel.isLoaded(entity.blockPosition()) && (pLevel.getNearestPlayer(entity, 80.0D) != null || entity instanceof Player)) {
                    SEHelper.setCamera(pPlayer, TaglockKit.getEntity(heldStack));
                    ModNetwork.sendTo(pPlayer, new SPlayPlayerSoundPacket(ModSounds.END_WALK.get(), 1.0F, 0.5F));
                    pLevel.playSound(pPlayer, pPlayer.blockPosition(), ModSounds.END_WALK.get(), SoundSource.PLAYERS, 1.0F, 0.5F);
                } else {
                    pPlayer.sendOverlayMessage(Component.translatable("info.goety.taglock.difDimension"));
                }
            } else if (heldStack.getItem() instanceof WaystoneItem && WaystoneItem.hasBlock(heldStack)){
                ItemStack itemStack = heldStack;
                GlobalPos globalPos = WaystoneItem.getPosition(heldStack);
                if (globalPos != null && globalPos.pos().distToCenterSqr(Vec3.atCenterOf(pPos)) <= Mth.square(1024.0F) && WaystoneItem.isSameDimension(pPlayer, itemStack) && pLevel.isLoaded(globalPos.pos())) {
                    SEHelper.setCamera(pPlayer, null, globalPos.pos());
                    ModNetwork.sendTo(pPlayer, new SPlayPlayerSoundPacket(ModSounds.END_WALK.get(), 1.0F, 0.5F));
                    pLevel.playSound(pPlayer, pPlayer.blockPosition(), ModSounds.END_WALK.get(), SoundSource.PLAYERS, 1.0F, 0.5F);
                } else {
                    pPlayer.sendOverlayMessage(Component.translatable("info.goety.waystone.difDimension"));
                }
            }
        }
        return (pLevel.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
    }

    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    public VoxelShape getOcclusionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        return SHAPE;
    }

    public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return SHAPE;
    }

    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return SHAPE;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, Player player) {
        return new ItemStack(ModBlocks.PALE_CRYSTAL_BALL.get());
    }

    public boolean isPathfindable(BlockState p_48799_, PathComputationType p_48802_) {
        return false;
    }
}
