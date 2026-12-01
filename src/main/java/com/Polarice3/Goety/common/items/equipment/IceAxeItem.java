package com.Polarice3.Goety.common.items.equipment;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.utils.ItemHelper;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

public class IceAxeItem extends Item {
    private static final double MAX_ICE_AXE_DISTANCE = 5.0D;

    public IceAxeItem(ToolMaterial material, Properties properties) {
        super(properties.tool(material, BlockTags.ICE, 6.0F, -3.1F, 0.0F));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos blockpos = context.getClickedPos();
        Direction direction = context.getClickedFace();
        Player player = context.getPlayer();
        BlockState blockstate = level.getBlockState(blockpos);
        if (player != null) {
            ItemStack itemStack = context.getItemInHand();
            if (direction.getAxis().isHorizontal() && (blockstate.isSolidRender() || blockstate.is(BlockTags.ICE))) {
                ItemHelper.hurtAndBreak(itemStack, 1, player);
                double yDelta = 0.52D;
                player.swing(context.getHand(), SwingAnimation.DEFAULT, false);
                player.setDeltaMovement(player.getDeltaMovement().x(), yDelta, player.getDeltaMovement().z());
                player.resetFallDistance();
            } else if (player.onGround() && direction == Direction.UP && (blockstate.isSolidRender() || blockstate.is(BlockTags.ICE))) {
                player.startUsingItem(context.getHand());
            }
        }
        return super.useOn(context);
    }

    public ItemUseAnimation getUseAnimation(ItemStack p_273490_) {
        return ItemUseAnimation.BOW;
    }

    public int getUseDuration(ItemStack p_272765_, LivingEntity user) {
        return 72000;
    }

    public void onUseTick(Level p_273467_, LivingEntity p_273619_, ItemStack p_273316_, int p_273101_) {
        if (p_273101_ >= 0 && p_273619_ instanceof Player player && player.onGround()) {
            HitResult hitresult = this.calculateHitResult(p_273619_);
            if (hitresult instanceof BlockHitResult blockhitresult) {
                if (hitresult.getType() == HitResult.Type.BLOCK) {
                    BlockPos blockPos = blockhitresult.getBlockPos();
                    BlockState blockState = p_273467_.getBlockState(blockPos);
                    if (blockhitresult.getDirection() == Direction.UP && (blockState.isSolidRender() || blockState.is(BlockTags.ICE))) {
                        player.addEffect(new MobEffectInstance(GoetyEffects.TANGLED, 2, 0, false, false));
                    } else {
                        p_273619_.releaseUsingItem();
                    }
                } else {
                    p_273619_.releaseUsingItem();
                }
            } else {
                p_273619_.releaseUsingItem();
            }
        } else {
            p_273619_.releaseUsingItem();
        }
    }

    private HitResult calculateHitResult(LivingEntity p_281264_) {
        return ProjectileUtil.getHitResultOnViewVector(p_281264_, (p_281111_) -> {
            return !p_281111_.isSpectator() && p_281111_.isPickable();
        }, MAX_ICE_AXE_DISTANCE);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        ChatFormatting main = ChatFormatting.DARK_PURPLE;
        ChatFormatting secondary = ChatFormatting.BLUE;
        tooltip.accept(Component.translatable("info.goety.ice_axe").withStyle(main));
        tooltip.accept(Component.translatable("info.goety.ice_axe.push").withStyle(secondary));
    }
}
