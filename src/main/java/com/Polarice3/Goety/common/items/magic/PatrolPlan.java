package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.api.items.IShowOutlines;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

//Based on @Minecraft-LightLand's codes:https://github.com/Minecraft-LightLand/ModularGolems/blob/1.20/src/main/java/dev/xkmc/modulargolems/content/item/card/PathRecordCard.java
public class PatrolPlan extends Item implements IShowOutlines {
    private static final Codec<List<GlobalPos>> LIST_CODEC = GlobalPos.CODEC.listOf();
    private static final String PATROL_PATH = "PatrolPath";

    public PatrolPlan(Properties properties) {
        super(properties.rarity(Rarity.UNCOMMON));
    }

    public static List<GlobalPos> getList(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()
                .read(PATROL_PATH, LIST_CODEC).<List<GlobalPos>>map(ArrayList::new).orElseGet(ArrayList::new);
    }

    public static void setList(ItemStack stack, List<GlobalPos> list) {
        if (!list.isEmpty()) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.store(PATROL_PATH, LIST_CODEC, list));
        } else if (stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(PATROL_PATH)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(PATROL_PATH));
        }
    }

    public static void addPos(ItemStack stack, GlobalPos pos) {
        List<GlobalPos> list = getList(stack);
        list.add(pos);
        setList(stack, list);
    }

    public static boolean togglePos(ItemStack stack, GlobalPos pos) {
        List<GlobalPos> list = getList(stack);
        if (list.remove(pos)) {
            setList(stack, list);
            return false;
        }
        list.add(pos);
        setList(stack, list);
        return true;
    }

    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || player.isCrouching()){
            setList(itemstack, List.of());
            player.sendOverlayMessage(Component.translatable("info.goety.patrol.clear"));
            if (!level.isClientSide()) {
                ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.BOOK_PAGE_TURN, 1.0F, 0.5F));
            }
            return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        ItemStack stack = ctx.getItemInHand();
        Level level = ctx.getLevel();
        if (!level.isClientSide()) {
            Player player = ctx.getPlayer();
            BlockPos blockPos = ctx.getClickedPos();
            BlockState blockState = level.getBlockState(blockPos);
            if (!blockState.getShape(level, blockPos).isEmpty()) {
                blockPos = blockPos.relative(ctx.getClickedFace());
            }
            List<GlobalPos> list = getList(stack);
            GlobalPos entry = GlobalPos.of(level.dimension(), blockPos);
            if (!list.isEmpty()) {
                GlobalPos last = list.get(list.size() - 1);
                if (!entry.dimension().equals(last.dimension())) {
                    if (player != null) {
                        player.sendOverlayMessage(Component.translatable("info.goety.patrol.dimension"));
                    }
                    return InteractionResult.FAIL;
                }
                if (!list.contains(entry) && entry.pos().distSqr(last.pos()) > 256) {
                    if (player != null) {
                        player.sendOverlayMessage(Component.translatable("info.goety.patrol.distance"));
                    }
                    return InteractionResult.FAIL;
                }
            }
            if (togglePos(stack, entry)) {
                if (player != null) {
                    player.sendOverlayMessage(Component.translatable("info.goety.patrol.add"));
                    if (!level.isClientSide()) {
                        ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F));
                    }
                }
            } else {
                if (player != null) {
                    player.sendOverlayMessage(Component.translatable("info.goety.patrol.remove"));
                    if (!level.isClientSide()) {
                        ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.BOOK_PAGE_TURN, 1.0F, 0.5F));
                    }
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!player.level().isClientSide()) {
            if (target instanceof IServant servant) {
                if (servant.canPatrol()) {
                    if (servant.getTrueOwner() == player) {
                        if (player.isShiftKeyDown()) {
                            servant.clearPatrol();
                            player.sendOverlayMessage(Component.translatable("info.goety.patrol.clear", target.getDisplayName()));
                            return InteractionResult.SUCCESS;
                        }

                        List<GlobalPos> route = getList(stack);
                        if (route.isEmpty()) {
                            player.sendOverlayMessage(Component.translatable("info.goety.patrol.empty"));
                            return InteractionResult.FAIL;
                        }
                        if (!route.get(0).dimension().equals(target.level().dimension())) {
                            player.sendOverlayMessage(Component.translatable("info.goety.patrol.dimension"));
                            return InteractionResult.FAIL;
                        }

                        servant.setPatrolRoute(route);
                        servant.setPatrolIndex(0);
                        servant.setBoundPos(route.get(0).pos());
                        servant.setWandering(false);
                        servant.setStaying(false);
                        target.playSound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED, 1.0F, 1.0F);
                        player.sendOverlayMessage(Component.translatable("info.goety.patrol.assign", target.getDisplayName()));
                        return InteractionResult.SUCCESS;
                    }
                }
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> list, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, list, flag);
        list.accept(Component.translatable("info.goety.patrol.number", getList(stack).size()).withStyle(ChatFormatting.BLUE));
        list.accept(Component.translatable("info.goety.patrol").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
