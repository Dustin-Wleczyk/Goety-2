package com.Polarice3.Goety.common.blocks;

import com.Polarice3.Goety.utils.WorldRules;
import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.entities.SarcophagusBlockEntity;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.ItemHelper;
import com.Polarice3.Goety.utils.MathHelper;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.gamerules.GameRules;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;

public class SarcophagusBlock extends AbstractBedBlock implements EntityBlock {
    private static final BedRule DAY_SLEEP = new BedRule(
            BedRule.Rule.ALWAYS, BedRule.Rule.ALWAYS, false, false, Optional.empty());
    private static final BedRule NIGHT_SLEEP = new BedRule(
            BedRule.Rule.NEVER, BedRule.Rule.ALWAYS, false, false,
            Optional.of(Component.translatable("info.goety.sarcophagus.not_day")));
    public static final BooleanProperty CUSHIONED = BooleanProperty.create("cushioned");
    protected static final VoxelShape NORTH_LID_AABB = Block.box(0.0D, 13.0D, 0.0D, 16.0D, 16.0D, 16.0D);
    protected static final VoxelShape NORTH_FOOT_AABB = Shapes.or(
            Block.box(0.0D, 0.0D, 0.0D,
                    16.0D, 4.0D, 16.0D),
            Block.box(1.0D, 4.0D, 1.0D,
                    2.0D, 13.0D, 16.0D),
            Block.box(14.0D, 4.0D, 1.0D,
                    15.0D, 13.0D, 16.0D),
            Block.box(2.0D, 4.0D, 1.0D,
                    14.0D, 13.0D, 2.0D));
    protected static final VoxelShape NORTH_AABB = Shapes.or(NORTH_LID_AABB, NORTH_FOOT_AABB);
    private static final Map<Direction, VoxelShape> FOOT_CLOSED_AABB = Maps.newEnumMap(ImmutableMap.of(Direction.NORTH, NORTH_AABB, Direction.SOUTH, MathHelper.rotateVoxelShape(NORTH_AABB, Direction.SOUTH), Direction.WEST, MathHelper.rotateVoxelShape(NORTH_AABB, Direction.WEST), Direction.EAST, MathHelper.rotateVoxelShape(NORTH_AABB, Direction.EAST)));
    private static final Map<Direction, VoxelShape> FOOT_OPENED_AABB = Maps.newEnumMap(ImmutableMap.of(Direction.NORTH, NORTH_FOOT_AABB, Direction.SOUTH, MathHelper.rotateVoxelShape(NORTH_FOOT_AABB, Direction.SOUTH), Direction.WEST, MathHelper.rotateVoxelShape(NORTH_FOOT_AABB, Direction.WEST), Direction.EAST, MathHelper.rotateVoxelShape(NORTH_FOOT_AABB, Direction.EAST)));
    private final Identifier texture;

    public SarcophagusBlock(Properties properties, Identifier texture) {
        super(properties.noOcclusion().pushReaction(PushReaction.IMMOVEABLE));
        this.texture = texture;
        this.registerDefaultState(this.stateDefinition.any().setValue(PART, BedPart.FOOT).setValue(OCCUPIED, false).setValue(FACING, Direction.NORTH).setValue(CUSHIONED, false));
    }

    public SarcophagusBlock(Properties properties, String material) {
        this(properties, Goety.location("textures/entity/sarcophagus/" + material + ".png"));
    }

    public Identifier getTexture() {
        return texture;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        Direction direction = getConnectedDirection(pState).getOpposite();
        if (pState.getValue(OCCUPIED)) {
            return FOOT_CLOSED_AABB.get(direction);
        } else {
            return FOOT_OPENED_AABB.get(direction);
        }
    }

    @Override
    public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTicks, BlockPos pos,
            Direction facing, BlockPos facingPos, BlockState facingState, RandomSource shapeRandom) {
        if (facing == getNeighbourDirection(state.getValue(PART), state.getValue(FACING))) {
            return facingState.is(this) && facingState.getValue(PART) != state.getValue(PART)
                    ? state.setValue(OCCUPIED, facingState.getValue(OCCUPIED)).setValue(CUSHIONED, facingState.getValue(CUSHIONED))
                    : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, scheduledTicks, pos, facing, facingPos, facingState, shapeRandom);
    }

    private static Direction getNeighbourDirection(BedPart part, Direction facing) {
        return part == BedPart.FOOT ? facing : facing.getOpposite();
    }

    @Override
    public void spawnAfterBreak(BlockState p_222949_, ServerLevel p_222950_, BlockPos p_222951_, ItemStack p_222952_, boolean p_222953_) {
        if (p_222950_.getGameRules().get(GameRules.BLOCK_DROPS)) {
            if (p_222949_.getValue(CUSHIONED)) {
                SarcophagusBlockEntity blockEntity = null;
                BlockPos blockPos = p_222951_;
                if (p_222949_.getValue(PART) != BedPart.FOOT) {
                    blockPos = p_222951_.relative(p_222949_.getValue(FACING).getOpposite());
                }
                if (p_222950_.getBlockEntity(blockPos) instanceof SarcophagusBlockEntity sarcophagusBlock) {
                    blockEntity = sarcophagusBlock;
                }
                if (blockEntity != null) {
                    ItemStack drop = new ItemStack(ItemHelper.ITEM_BY_DYE.get(blockEntity.getColor()));
                    SarcophagusBlockEntity.dropItemStack(p_222950_, blockPos.getX(), blockPos.getY(), blockPos.getZ(), drop);
                }
            }
        }
        super.spawnAfterBreak(p_222949_, p_222950_, p_222951_, p_222952_, p_222953_);
    }

    @Override
    protected EnvironmentAttribute<BedRule> getBedEnvironmentAttribute() {
        return EnvironmentAttributes.BED_RULE;
    }

    @Override
    public BedRule getBedRule(Level level, BlockPos pos) {
        BedRule dimensionRule = super.getBedRule(level, pos);
        if (!dimensionRule.canSetSpawn(level)) {
            return BedRule.DESTROY_ON_USE;
        }
        return WorldRules.isDay(level) ? DAY_SLEEP : NIGHT_SLEEP;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(PART) == BedPart.FOOT) {
            pos = pos.relative(state.getValue(FACING));
            state = level.getBlockState(pos);
            if (!state.is(this)) {
                return InteractionResult.CONSUME;
            }
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS_SERVER;
        }

        SarcophagusBlockEntity blockEntity = null;
        BlockPos blockPos = pos;
        if (state.getValue(PART) != BedPart.FOOT) {
            blockPos = pos.relative(state.getValue(FACING).getOpposite());
        }
        if (level.getBlockEntity(blockPos) instanceof SarcophagusBlockEntity sarcophagusBlock) {
            blockEntity = sarcophagusBlock;
        }

        DyeColor dye = DyeColor.getColor(itemStack);
        if (itemStack.getItem() instanceof ShearsItem && state.getValue(CUSHIONED)) {
            level.setBlock(pos, state.setValue(CUSHIONED, false), 11);
            level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (WorldRules.get(level, GameRules.BLOCK_DROPS)) {
                if (blockEntity != null) {
                    ItemStack drop = new ItemStack(ItemHelper.ITEM_BY_DYE.get(blockEntity.getColor()));
                    SarcophagusBlockEntity.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), drop);
                    blockEntity.setColor(DyeColor.WHITE);
                }
            }
            return InteractionResult.SUCCESS;
        } else if (itemStack.is(ItemTags.WOOL) && !state.getValue(CUSHIONED)) {
            if (blockEntity != null) {
                blockEntity.setColor(ItemHelper.DYE_BY_WOOL.get(itemStack.getItem()));
            }
            level.setBlock(pos, state.setValue(CUSHIONED, true), 11);
            level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!player.getAbilities().instabuild) {
                itemStack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        } else if (dye != null
                && state.getValue(CUSHIONED)
                && blockEntity != null
                && blockEntity.getColor() != dye) {
            blockEntity.setColor(dye);
            if (!player.getAbilities().instabuild) {
                itemStack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS_SERVER;
        }
        if (state.getValue(PART) == BedPart.FOOT) {
            pos = pos.relative(state.getValue(FACING));
            state = level.getBlockState(pos);
            if (!state.is(this)) {
                return InteractionResult.CONSUME;
            }
        }

        BedRule rule = this.getBedRule(level, pos);
        if (rule.destroyOnUse()) {
            return this.destroyOnUse(state, level, pos, player);
        }
        if (!MainConfig.SarcophagusSleep.get() && player instanceof ServerPlayer serverPlayer) {
            var respawn = LevelData.RespawnData.of(level.dimension(), pos, player.getYRot(), player.getXRot());
            serverPlayer.setRespawnPosition(new ServerPlayer.RespawnConfig(respawn, false), true);
        } else if (!rule.canSleep(level)) {
            player.sendOverlayMessage(Component.translatable("info.goety.sarcophagus.not_day"));
        } else if (state.getValue(OCCUPIED)) {
            player.sendOverlayMessage(Component.translatable("info.goety.sarcophagus.occupied"));
        } else {
            player.startSleepInBed(this, state, rule, pos).ifLeft(problem -> {
                if (problem.message() != null) {
                    player.sendOverlayMessage(problem.message());
                }
            });
        }
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    protected InteractionResult destroyOnUse(BlockState state, Level level, BlockPos pos, Player player) {
        level.removeBlock(pos, false);
        BlockPos other = pos.relative(state.getValue(FACING).getOpposite());
        if (level.getBlockState(other).is(this)) {
            level.removeBlock(other, false);
        }
        Vec3 center = Vec3.atCenterOf(pos);
        level.explode(null, level.damageSources().badRespawnPointExplosion(center), null, center, 5.0F, true,
                Level.ExplosionInteraction.BLOCK);
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    protected void destroyOnLeave(Level level, BlockPos pos) {
        // Sarcophagi can be used repeatedly in dimensions that allow sleep.
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return true;
    }

    public BlockState rotate(BlockState p_58140_, Rotation p_58141_) {
        return p_58140_.setValue(FACING, p_58141_.rotate(p_58140_.getValue(FACING)));
    }

    public BlockState mirror(BlockState p_58137_, Mirror p_58138_) {
        return p_58137_.rotate(p_58138_.getRotation(p_58137_.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CUSHIONED);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == BedPart.FOOT ? new SarcophagusBlockEntity(pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() && state.getValue(PART) == BedPart.FOOT) {
            return (level1, blockPos, blockState, blockEntity) -> {
                if (blockEntity instanceof SarcophagusBlockEntity blockEntity1) {
                    SarcophagusBlockEntity.clientTick(level1, blockPos, blockState, blockEntity1);
                }
            };
        }
        return null;
    }
}
