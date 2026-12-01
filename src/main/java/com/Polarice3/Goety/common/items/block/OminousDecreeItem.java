package com.Polarice3.Goety.common.items.block;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.api.items.IPosHolder;
import com.Polarice3.Goety.api.items.IShowOutlines;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.blocks.entities.OminousDecreeBlockEntity;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class OminousDecreeItem extends BlockItemBase implements IShowOutlines, IPosHolder {
    public static String TAG_MODE = "Mode";
    public static String TAG_RANGE = "Range";
    public static String TAG_ENTITY_TYPE = "EntityType";

    public OminousDecreeItem(Properties properties) {
        super(ModBlocks.OMINOUS_DECREE.get(), properties);
    }

    public static String getMode(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getStringOr(TAG_MODE, "All");
    }

    public static void setMode(ItemStack stack, String mode) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(TAG_MODE, mode));
    }

    public static void cycleMode(Player player, ItemStack itemStack, Level level, BlockPos blockPos) {
        if (getMode(itemStack).equals(OminousDecreeBlockEntity.DecreeMode.ALL.getName())) {
            setMode(itemStack, OminousDecreeBlockEntity.DecreeMode.BABY_ONLY.getName());
        } else if (getMode(itemStack).equals(OminousDecreeBlockEntity.DecreeMode.BABY_ONLY.getName())) {
            setMode(itemStack, OminousDecreeBlockEntity.DecreeMode.ADULT_ONLY.getName());
        } else {
            setMode(itemStack, OminousDecreeBlockEntity.DecreeMode.ALL.getName());
        }
        level.playSound(player, blockPos, ModSounds.CAST_SPELL.get(), SoundSource.BLOCKS, 0.25F, 2.0F);
    }

    public static double getRange(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getDoubleOr(TAG_RANGE, 4.0);
    }

    public static void setRange(ItemStack stack, double range) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putDouble(TAG_RANGE, range));
    }

    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (!entity.level().isClientSide()) {
            if (entity instanceof IServant servant && servant.getTrueOwner() == player) {
                addEntityTypeTags(stack, entity.getType());
                ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F));
            }
        }
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        InteractionHand hand = context.getHand();
        BlockPos blockpos = context.getClickedPos();
        if (player != null && player.isShiftKeyDown()) {
            ItemStack held = player.getItemInHand(hand);
            if (!held.isEmpty() && held.getItem() instanceof IPosHolder) {
                player.swing(hand, SwingAnimation.DEFAULT, false);
                this.addBlockEntityTags(held, player, player.level().dimension(), blockpos, null);
                player.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                player.level().playLocalSound(blockpos.getX(), blockpos.getY(), blockpos.getZ(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 1.0F, 0.45F, false);
                return (player.level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
            }
        }
        return super.useOn(context);
    }

    public static void addEntityTypeTags(ItemStack stack, @Nullable EntityType<?> type) {
        if (type != null) {
            CompoundTag entity = new CompoundTag();
            Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            entity.putString("id", id == null ? "minecraft:pig" : id.toString());
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put(TAG_ENTITY_TYPE, entity));
        }
    }

    @Nullable
    public static EntityType<?> getEntityType(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompound(TAG_ENTITY_TYPE)
                .flatMap(entity -> entity.read("id", EntityType.CODEC)).orElse(null);
    }

    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || player.isCrouching()){
            if (itemstack.getItem() instanceof IPosHolder){
                if (IPosHolder.hasBlock(itemstack)){
                    itemstack.remove(DataComponents.CUSTOM_DATA);
                }
            }
        } else {
            cycleMode(player, itemstack, level, player.blockPosition());
        }
        return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        if (stack.has(DataComponents.CUSTOM_DATA)) {
            GlobalPos globalPos = IPosHolder.getPosition(stack);
            if (globalPos != null) {
                tooltip.accept(Component.translatable("info.goety.focus.Pos2").append(" ").append(Component.translatable("info.goety.focus.PosNum", globalPos.pos().getX(), globalPos.pos().getY(), globalPos.pos().getZ())));
                tooltip.accept(Component.translatable("info.goety.focus.PosDim", globalPos.dimension().identifier().toString()));
            }
            EntityType<?> entityType = getEntityType(stack);
            if (entityType != null) {
                tooltip.accept(Component.translatable("tooltip.goety.decree.type").withStyle(ChatFormatting.LIGHT_PURPLE).append(entityType.getDescription()));
            }
            tooltip.accept(Component.translatable("tooltip.goety.blockRange", getRange(stack)).withStyle(ChatFormatting.DARK_GREEN));
            tooltip.accept(Component.translatable("tooltip.goety.decree.mode").withStyle(ChatFormatting.AQUA).append(Component.translatable("tooltip.goety.decree." + getMode(stack).toLowerCase(Locale.ROOT))));
        }
    }
}
