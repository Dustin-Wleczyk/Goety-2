package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.ally.AnimalSummon;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.function.Consumer;

public class ServantSpawnEggItem extends ModSpawnEggItem {
    public ServantSpawnEggItem(Identifier id, EntityType<?> entityType, int backgroundColor, int highlightColor) {
        super(id, entityType, backgroundColor, highlightColor);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        BlockPos clicked = context.getClickedPos();
        if (level.getBlockEntity(clicked) instanceof SpawnerBlockEntity) {
            return super.useOn(context);
        }
        EntityType<?> type = getType(stack);
        if (type == null || !type.canSpawn(level)) {
            return InteractionResult.FAIL;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        Direction face = context.getClickedFace();
        BlockPos spawnPos = level.getBlockState(clicked).getCollisionShape(level, clicked).isEmpty()
                ? clicked : clicked.relative(face);
        Player player = context.getPlayer();
        Entity entity = type.spawn(serverLevel, stack, player, spawnPos, EntitySpawnReason.SPAWN_ITEM_USE,
                true, !clicked.equals(spawnPos) && face == Direction.UP);
        if (entity != null) {
            claimServant(player, serverLevel, entity);
            stack.shrink(1);
            level.gameEvent(player, GameEvent.ENTITY_PLACE, clicked);
        }
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        BlockPos pos = hit.getBlockPos();
        if (!(level.getBlockState(pos).getBlock() instanceof LiquidBlock)) {
            return InteractionResult.PASS;
        }
        EntityType<?> type = getType(stack);
        if (type == null || !type.canSpawn(level)
                || !level.mayInteract(player, pos) || !player.mayUseItemAt(pos, hit.getDirection(), stack)) {
            return InteractionResult.FAIL;
        }
        Entity entity = type.spawn(serverLevel, stack, player, pos, EntitySpawnReason.SPAWN_ITEM_USE, false, false);
        if (entity == null) {
            return InteractionResult.PASS;
        }
        claimServant(player, serverLevel, entity);
        stack.consume(1, player);
        player.awardStat(Stats.ITEM_USED.get(this));
        level.gameEvent(player, GameEvent.ENTITY_PLACE, entity.position());
        return InteractionResult.SUCCESS_SERVER;
    }

    private static void claimServant(@Nullable Player player, ServerLevel level, Entity entity) {
        if (player != null && player.isCrouching() && entity instanceof IOwned servant && !servant.isHostile()) {
            servant.setTrueOwner(player);
            if (servant instanceof Mob mob) {
                EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(mob.blockPosition()),
                        EntitySpawnReason.SPAWN_ITEM_USE, null);
            }
        }
    }

    public static Optional<Mob> spawnOwnedOffspring(Player player, Mob parent, EntityType<? extends Mob> type,
                                                   ServerLevel level, Vec3 position, ItemStack stack) {
        if (!spawnsEntity(stack, type)) {
            return Optional.empty();
        }
        Mob offspring;
        if (parent instanceof AgeableMob ageable) {
            offspring = ageable.getBreedOffspring(level, ageable);
        } else if (parent instanceof AnimalSummon animal) {
            offspring = animal.getBreedOffspring(level, animal);
        } else if (parent instanceof AbstractIllagerServant illager) {
            offspring = illager.getBreedOffspring(level, illager);
        } else {
            offspring = type.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        }
        if (offspring == null) {
            return Optional.empty();
        }
        offspring.setBaby(true);
        if (!offspring.isBaby()) {
            return Optional.empty();
        }
        if (offspring instanceof IOwned child && !child.isHostile()
                && parent instanceof IOwned owned && !owned.isHostile() && owned.getTrueOwner() != null) {
            child.setTrueOwner(owned.getTrueOwner());
        }
        offspring.snapTo(position.x(), position.y(), position.z(), 0.0F, 0.0F);
        level.addFreshEntityWithPassengers(offspring);
        Component customName = stack.get(DataComponents.CUSTOM_NAME);
        if (customName != null) {
            offspring.setCustomName(customName);
        }
        stack.consume(1, player);
        return Optional.of(offspring);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("tooltip.goety.servant.spawn_egg").withStyle(ChatFormatting.GOLD));
    }
}
