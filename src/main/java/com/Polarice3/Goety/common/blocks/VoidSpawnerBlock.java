package com.Polarice3.Goety.common.blocks;

import com.Polarice3.Goety.common.blocks.entities.ModBlockEntities;
import com.Polarice3.Goety.common.blocks.entities.VoidSpawnerBlockEntity;
import com.Polarice3.Goety.common.blocks.entities.void_spawner.VoidSpawnerState;
import com.Polarice3.Goety.common.blocks.properties.ModStateProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class VoidSpawnerBlock extends BaseEntityBlock {
    public static final EnumProperty<VoidSpawnerState> STATE = ModStateProperties.VOID_SPAWNER_STATE;

    public VoidSpawnerBlock() {
        super(ModBlocks.properties()
                .mapColor(MapColor.COLOR_PURPLE)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .lightLevel(l -> l.getValue(VoidSpawnerBlock.STATE).lightLevel())
                .strength(50.0F)
                .sound(SoundType.METAL)
                .isViewBlocking(ModBlocks::never)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(STATE, VoidSpawnerState.INACTIVE));
    }

    protected InteractionResult useItemOn(ItemStack heldStack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        BlockEntity tileentity = pLevel.getBlockEntity(pPos);
        if (pLevel instanceof ServerLevel) {
            if (tileentity instanceof VoidSpawnerBlockEntity voidSpawnerBlock) {
                ItemStack itemstack = heldStack;
                EntityType<?> entityType = SpawnEggItem.getType(itemstack);
                if (itemstack.getItem() instanceof SpawnEggItem && entityType != null) {
                    voidSpawnerBlock.setEntityId(entityType, pLevel.getRandom());
                    voidSpawnerBlock.setChanged();
                    pLevel.sendBlockUpdated(pPos, pState, pState, 3);
                    pLevel.gameEvent(pPlayer, GameEvent.BLOCK_CHANGE, pPos);
                    itemstack.shrink(1);
                    return InteractionResult.CONSUME;
                }
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STATE);
    }

    @Override
    public RenderShape getRenderShape(BlockState blockState) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new VoidSpawnerBlockEntity(blockPos, blockState);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
        return level instanceof ServerLevel serverLevel
                ? createTickerHelper(type, ModBlockEntities.VOID_SPAWNER.get(), (level1, blockPos, state, block) -> block.getVoidSpawner().tickServer(serverLevel, blockPos))
                : createTickerHelper(type, ModBlockEntities.VOID_SPAWNER.get(), (level1, blockPos, state, block) -> block.getVoidSpawner().tickClient(level1, blockPos));
    }

    public void appendSpawnerTooltip(ItemStack stack, Consumer<Component> tooltip) {
        Optional<Component> entityName = getSpawnEntityDisplayName(stack);
        if (entityName.isPresent()) {
            tooltip.accept(entityName.get());
        } else {
            tooltip.accept(CommonComponents.EMPTY);
            tooltip.accept(Component.translatable("block.minecraft.spawner.desc1").withStyle(ChatFormatting.GRAY));
            tooltip.accept(CommonComponents.space().append(Component.translatable("block.minecraft.spawner.desc2").withStyle(ChatFormatting.BLUE)));
        }
    }

    private Optional<Component> getSpawnEntityDisplayName(ItemStack stack) {
        var data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) {
            return Optional.empty();
        }
        CompoundTag tag = data.copyTagWithoutId();
        return tag.getCompound("spawn_data").or(() -> tag.getCompound("SpawnData"))
                .flatMap(spawn -> spawn.getCompound("entity"))
                .flatMap(entity -> entity.getString("id"))
                .map(Identifier::tryParse)
                .flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional)
                .map(type -> Component.translatable(type.getDescriptionId()).withStyle(ChatFormatting.GRAY));
    }
}
