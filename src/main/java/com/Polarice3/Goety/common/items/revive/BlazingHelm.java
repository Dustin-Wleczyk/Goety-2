package com.Polarice3.Goety.common.items.revive;

import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.neutral.BlazeServant;
import com.Polarice3.Goety.common.entities.neutral.Wildfire;
import com.Polarice3.Goety.common.ritual.RitualRequirements;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public class BlazingHelm extends ReviveServantItem{

    public BlazingHelm(Properties properties) {
        super(properties.rarity(Rarity.UNCOMMON).fireResistant().stacksTo(1));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(player.level() instanceof ServerLevel level)) {
            return InteractionResult.PASS;
        }

        Entity entity = getSummon(stack, level);
        if (entity == null) {
            if (readReviveData(stack).contains("entity")) {
                return InteractionResult.PASS;
            }
            var servant = new Wildfire(ModEntityType.WILDFIRE.get(), level);
            servant.setTrueOwner(player);
            entity = servant;
        }
        if (entity instanceof Wildfire wildfire) {
            boolean flag = target instanceof BlazeServant || target instanceof Blaze;
            if (flag) {
                if (wildfire.getTrueOwner() == player) {
                    if (RitualRequirements.canSummon(level, player, ModEntityType.WILDFIRE.get())) {
                        wildfire.setHealth(wildfire.getMaxHealth());
                        wildfire.setPos(target.getX(), target.getY(), target.getZ());
                        wildfire.lookAt(EntityAnchorArgument.Anchor.EYES, player.position());
                        if (level.addFreshEntity(wildfire)) {
                            wildfire.spawnAnim();
                            for (int i = 0; i < 8; ++i) {
                                ServerParticleUtil.addParticlesAroundSelf(level, ModParticleTypes.BIG_FIRE.get(), wildfire);
                                ServerParticleUtil.addParticlesAroundSelf(level, ParticleTypes.SMOKE, wildfire);
                            }
                            wildfire.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 0.5F);
                            wildfire.playSound(ModSounds.WILDFIRE_AMBIENT.get(), 2.0F, 0.5F);
                            target.discard();
                            player.swing(hand, SwingAnimation.DEFAULT, false);
                            SEHelper.addCooldown(player, this, MathHelper.secondsToTicks(5));
                            stack.shrink(1);
                            return InteractionResult.SUCCESS_SERVER;
                        }
                    }
                }
            }
        }

        return super.interactLivingEntity(stack, player, target, hand);
    }
}
