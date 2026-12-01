package com.Polarice3.Goety.common.items.magic;

import net.minecraft.world.entity.EntitySpawnReason;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.projectiles.HellChant;
import com.Polarice3.Goety.common.entities.util.EffectBlastTrap;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.BlockFinder;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.ItemHelper;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class InfernalTome extends Item {
    public static String CHANT_TIMES = "Chant Times";

    public InfernalTome(Properties properties) {
        super(properties
                .durability(64)
                .enchantable(5)
                .repairable(Items.PAPER)
                .fireResistant()
                .rarity(Rarity.UNCOMMON));
    }

    @Override
    public void onCraftedBy(ItemStack stack, Player player) {
        setChantTimes(stack, 0);
        super.onCraftedBy(stack, player);
    }

    public static int getChantTimes(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntOr(CHANT_TIMES, 0);
    }

    public static void setChantTimes(ItemStack stack, int time) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(CHANT_TIMES, time));
    }

    public static void increaseChantTimes(ItemStack stack) {
        setChantTimes(stack, getChantTimes(stack) + 1);
    }

    public static boolean isChanting(ItemStack stack) {
        return getChantTimes(stack) > 0;
    }

    @Override
    public void onUseTick(Level worldIn, LivingEntity livingEntityIn, ItemStack stack, int count) {
        super.onUseTick(worldIn, livingEntityIn, stack, count);
        if (stack.getItem() instanceof InfernalTome) {
            int CastTime = stack.getUseDuration(livingEntityIn) - count;
            if (ItemHelper.hasMaleficHelm(livingEntityIn)) {
                if (!worldIn.isClientSide()) {
                    if (CastTime == 10) {
                        Entity target = null;
                        Vec3 vec30;
                        HitResult hitResult = BlockFinder.rayTrace(worldIn, livingEntityIn, 32, 3);
                        if (hitResult instanceof EntityHitResult result) {
                            target = result.getEntity();
                            vec30 = target.position();
                        } else {
                            vec30 = hitResult.getLocation();
                        }
                        int amount = MobUtil.healthIsHalved(livingEntityIn) ? 4 : 3;
                        worldIn.playSound(null, vec30.x, vec30.y, vec30.z, ModSounds.TOWER_WRAITH_ACID.get(), livingEntityIn.getSoundSource(), 2.0F, 0.5F);
                        for (int i = 0; i < amount; ++i) {
                            Vec3 vec3;
                            if (target != null) {
                                vec3 = MobUtil.getFrontPos(target, 4.0D);
                                if (i == 1) {
                                    vec3 = MobUtil.getRightPos(target, 4.0D);
                                } else if (i == 2) {
                                    vec3 = MobUtil.getLeftPos(target, 4.0D);
                                } else if (i == 3) {
                                    vec3 = MobUtil.getBackPos(target, 4.0D);
                                }
                            } else {
                                vec3 = MobUtil.getFrontPos(vec30, livingEntityIn, 4.0D);
                                if (i == 1) {
                                    vec3 = MobUtil.getRightPos(vec30, livingEntityIn, 4.0D);
                                } else if (i == 2) {
                                    vec3 = MobUtil.getLeftPos(vec30, livingEntityIn, 4.0D);
                                } else if (i == 3) {
                                    vec3 = MobUtil.getBackPos(vec30, livingEntityIn, 4.0D);
                                }
                            }
                            EffectBlastTrap effectBlastTrap = new EffectBlastTrap(worldIn, vec3);
                            effectBlastTrap.setOwner(livingEntityIn);
                            effectBlastTrap.setAreaOfEffect(1.5F);
                            effectBlastTrap.playSound = false;
                            if (i == 0) {
                                effectBlastTrap.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 1800));
                            } else if (i == 1) {
                                effectBlastTrap.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 1800));
                            } else if (i == 2) {
                                effectBlastTrap.addEffect(new MobEffectInstance(GoetyEffects.ACID_VENOM, 900));
                            } else {
                                effectBlastTrap.addEffect(new MobEffectInstance(GoetyEffects.SAPPED, 1800, 1));
                            }
                            MobUtil.moveDownToGround(effectBlastTrap);
                            worldIn.addFreshEntity(effectBlastTrap);
                        }
                    }
                }
            } else {
                if (CastTime == 1) {
                    worldIn.playSound(null, livingEntityIn.getX(), livingEntityIn.getY(), livingEntityIn.getZ(), ModSounds.HERETIC_CHANT.get(), SoundSource.PLAYERS, 2.0F, 0.5F);
                }
                if (!worldIn.isClientSide()) {
                    boolean nether = CuriosFinder.hasNetherRobe(livingEntityIn);
                    if (!nether){
                        livingEntityIn.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 60, 0, false, false));
                    }
                    if (count % 10 == 0) {
                        HellChant hellChant = ModEntityType.HELL_CHANT.get().create(worldIn, EntitySpawnReason.MOB_SUMMONED);
                        if (hellChant != null) {
                            hellChant.setExtraDamage(ModEnchantments.level(stack, ModEnchantments.POTENCY));
                            hellChant.setBurning(ModEnchantments.level(stack, ModEnchantments.BURNING));
                            hellChant.chant(livingEntityIn);
                            worldIn.addFreshEntity(hellChant);
                            ItemHelper.hurtAndBreak(stack, 1, livingEntityIn);
                        }
                    }
                }
            }
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (user instanceof Player player) {
            player.awardStat(Stats.ITEM_USED.get(this));
            endChant(player, stack);
        }
        return stack;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int useTimeRemaining) {
        if (user instanceof Player player) {
            endChant(player, stack);
        }
        return false;
    }

    private void endChant(Player player, ItemStack stack) {
        if (stack.is(this)) {
            player.getCooldowns().addCooldown(stack, 100);
            if (getChantTimes(stack) != 0) {
                setChantTimes(stack, 0);
            }
        }
    }

    @Override
    public int getUseDuration(ItemStack p_41454_, LivingEntity user) {
        return 60;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack p_41452_) {
        return ItemUseAnimation.BOW;
    }

    public InteractionResult use(Level p_40672_, Player p_40673_, InteractionHand p_40674_) {
        ItemStack itemstack = p_40673_.getItemInHand(p_40674_);
        p_40673_.startUsingItem(p_40674_);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(ModEnchantments.POTENCY)
                || enchantment.is(ModEnchantments.BURNING)
                || super.supportsEnchantment(stack, enchantment);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged) && slotChanged;
    }

}
