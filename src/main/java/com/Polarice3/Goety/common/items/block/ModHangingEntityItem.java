package com.Polarice3.Goety.common.items.block;

import com.Polarice3.Goety.common.entities.ModEntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.Optional;
import java.util.function.Supplier;
import java.util.function.Consumer;

/**
 * Had to make a copy of the vanilla class to use Supplier since Items are loaded before EntityTypes.
 */
public class ModHangingEntityItem extends Item {
   private static final Component TOOLTIP_RANDOM_VARIANT = Component.translatable("painting.random").withStyle(ChatFormatting.GRAY);
   private final Supplier<EntityType<? extends HangingEntity>> type;

   public ModHangingEntityItem(Supplier<EntityType<? extends HangingEntity>> p_41324_, Properties p_41325_) {
      super(p_41325_);
      this.type = p_41324_;
   }

   public InteractionResult useOn(UseOnContext p_41331_) {
      BlockPos blockpos = p_41331_.getClickedPos();
      Direction direction = p_41331_.getClickedFace();
      BlockPos blockpos1 = blockpos.relative(direction);
      Player player = p_41331_.getPlayer();
      ItemStack itemstack = p_41331_.getItemInHand();
      if (player != null && !this.mayPlace(player, direction, itemstack, blockpos1)) {
         return InteractionResult.FAIL;
      } else {
         Level level = p_41331_.getLevel();
         HangingEntity hangingentity;
         if (this.type.get() == EntityTypes.PAINTING) {
            Optional<Painting> optional = Painting.create(level, blockpos1, direction);
            if (optional.isEmpty()) {
               return InteractionResult.CONSUME;
            }

            hangingentity = optional.get();
         } else if (this.type.get() == EntityTypes.ITEM_FRAME) {
            hangingentity = new ItemFrame(level, blockpos1, direction);
         } else {
            if (this.type.get() != EntityTypes.GLOW_ITEM_FRAME) {
               return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
            }

            hangingentity = new GlowItemFrame(level, blockpos1, direction);
         }

         EntityType.<HangingEntity>createDefaultStackConfig(level, itemstack, player).apply(hangingentity);

         if (hangingentity.survives()) {
            if (!level.isClientSide()) {
               hangingentity.playPlacementSound();
               level.gameEvent(player, GameEvent.ENTITY_PLACE, hangingentity.position());
               level.addFreshEntity(hangingentity);
            }

            itemstack.shrink(1);
            return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
         } else {
            return InteractionResult.CONSUME;
         }
      }
   }

   protected boolean mayPlace(Player p_41326_, Direction p_41327_, ItemStack p_41328_, BlockPos p_41329_) {
      return !p_41327_.getAxis().isVertical() && p_41326_.mayUseItemAt(p_41329_, p_41327_, p_41328_);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, context, display, tooltip, flag);
      if ((this.type.get() == EntityTypes.PAINTING || this.type.get() == ModEntityType.MOD_PAINTING.get())
            && display.shows(DataComponents.PAINTING_VARIANT)) {
         Holder<PaintingVariant> variant = stack.get(DataComponents.PAINTING_VARIANT);
         if (variant != null) {
            variant.value().title().ifPresent(title -> tooltip.accept(title.copy().withStyle(ChatFormatting.YELLOW)));
            variant.value().author().ifPresent(author -> tooltip.accept(author.copy().withStyle(ChatFormatting.GRAY)));
            tooltip.accept(Component.translatable("painting.dimensions", variant.value().width(), variant.value().height()));
         } else if (flag.isCreative()) {
            tooltip.accept(TOOLTIP_RANDOM_VARIANT);
         }
      }
   }
}
