package com.Polarice3.Goety.common.items.revive;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.undead.skeleton.*;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.DrownedServant;
import com.Polarice3.Goety.common.entities.neutral.*;
import com.Polarice3.Goety.common.ritual.RitualRequirements;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DamageResistant;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.Level;

public class SoulJar extends ReviveServantItem {
    public static final String TAG_CAIRN = "Cairn";
    public static final String TAG_MOSSY = "Mossy";
    public static final String TAG_DROWNED = "Drowned";
    public static final String TAG_WITHER = "Wither";

    public SoulJar(Properties properties) {
        super(properties.rarity(Rarity.UNCOMMON).stacksTo(1));
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, @Nullable EquipmentSlot slot) {
        upgradeCapturedEntity(stack, level);
        LivingEntity stored = getNecromancer(stack, level);
        if (stored instanceof AbstractCairnNecromancer && !isCairn(stack)) {
            setCairn(stack);
        } else if (stored instanceof AbstractMossyNecromancer && !isMossy(stack)) {
            setMossy(stack);
        } else if (stored instanceof DrownedNecromancer && !isDrowned(stack)) {
            setDrowned(stack);
        } else if (stored instanceof AbstractWitherNecromancer && !isWither(stack)) {
            setWither(stack, level.registryAccess());
        }
        if (isWither(stack) && !stack.has(DataComponents.DAMAGE_RESISTANT)) {
            protectFromFire(stack, level.registryAccess());
        }
        super.inventoryTick(stack, level, holder, slot);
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
            if (isCairn(stack)) {
                entity = new CairnNecromancerServant(ModEntityType.CAIRN_NECROMANCER_SERVANT.get(), level);
            } else if (isMossy(stack)) {
                entity = new MossyNecromancerServant(ModEntityType.MOSSY_NECROMANCER_SERVANT.get(), level);
            } else if (isDrowned(stack)) {
                entity = new DrownedNecromancer(ModEntityType.DROWNED_NECROMANCER_SERVANT.get(), level);
            } else if (isWither(stack)) {
                entity = new WitherNecromancerServant(ModEntityType.WITHER_NECROMANCER_SERVANT.get(), level);
            } else {
                entity = new NecromancerServant(ModEntityType.NECROMANCER_SERVANT.get(), level);
            }
            ((IOwned) entity).setTrueOwner(player);
        }
        if (entity instanceof AbstractNecromancer necromancer) {
            boolean flag;
            if (necromancer instanceof DrownedNecromancer || isDrowned(stack)){
                flag = target instanceof DrownedServant || target instanceof Drowned || target.getType().builtInRegistryHolder().is(ModTags.EntityTypes.DROWNED_CONVERT);
            } else if (necromancer instanceof AbstractWitherNecromancer || isWither(stack)){
                flag = target instanceof WitherSkeletonServant || target instanceof WitherSkeleton || target.getType().builtInRegistryHolder().is(ModTags.EntityTypes.WITHER_CONVERT);
            } else if (necromancer instanceof AbstractMossyNecromancer || isMossy(stack)){
                flag = target instanceof MossySkeletonServant || target.getType().builtInRegistryHolder().is(ModTags.EntityTypes.MOSSY_CONVERT);
            } else if (necromancer instanceof AbstractCairnNecromancer || isCairn(stack)){
                flag = target instanceof StrayServant || target instanceof Stray || target.getType().builtInRegistryHolder().is(ModTags.EntityTypes.CAIRN_CONVERT);
            } else {
                flag = target instanceof SkeletonServant || target instanceof Skeleton || target.getType().builtInRegistryHolder().is(ModTags.EntityTypes.REGULAR_CONVERT);
            }
            if (flag) {
                if (necromancer.getTrueOwner() == player) {
                    if (RitualRequirements.canSummon(level, player, ModEntityType.NECROMANCER_SERVANT.get())) {
                        necromancer.setHealth(necromancer.getMaxHealth());
                        necromancer.setPos(target.getX(), target.getY(), target.getZ());
                        necromancer.lookAt(EntityAnchorArgument.Anchor.EYES, player.position());
                        if (level.addFreshEntity(necromancer)) {
                            necromancer.spawnAnim();
                            for (int i = 0; i < 8; ++i) {
                                ServerParticleUtil.addParticlesAroundSelf(level, ParticleTypes.SCULK_SOUL, necromancer);
                                ServerParticleUtil.addParticlesAroundSelf(level, ParticleTypes.POOF, necromancer);
                            }
                            necromancer.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 0.5F);
                            if (necromancer instanceof DrownedNecromancer){
                                necromancer.playSound(ModSounds.DROWNED_NECROMANCER_AMBIENT.get(), 2.0F, 0.5F);
                            } else {
                                necromancer.playSound(ModSounds.NECROMANCER_LAUGH.get(), 2.0F, 0.5F);
                            }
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

    public static boolean isCairn(ItemStack stack) {
        return stack.getItem() instanceof SoulJar && readReviveData(stack).contains(TAG_CAIRN);
    }

    public static void setCairn(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(TAG_CAIRN, true));
    }

    public static boolean isMossy(ItemStack stack) {
        return stack.getItem() instanceof SoulJar && readReviveData(stack).contains(TAG_MOSSY);
    }

    public static void setMossy(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(TAG_MOSSY, true));
    }

    public static boolean isDrowned(ItemStack stack) {
        return stack.getItem() instanceof SoulJar && readReviveData(stack).contains(TAG_DROWNED);
    }

    public static void setDrowned(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(TAG_DROWNED, true));
    }

    public static boolean isWither(ItemStack stack) {
        return stack.getItem() instanceof SoulJar && readReviveData(stack).contains(TAG_WITHER);
    }

    public static void setWither(ItemStack stack, RegistryAccess registries) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(TAG_WITHER, true));
        protectFromFire(stack, registries);
    }

    private static void protectFromFire(ItemStack stack, RegistryAccess registries) {
        var damageTypes = registries.lookupOrThrow(Registries.DAMAGE_TYPE);
        stack.set(DataComponents.DAMAGE_RESISTANT, new DamageResistant(damageTypes.getOrThrow(DamageTypeTags.IS_FIRE)));
    }

    public static void setNecromancer(AbstractNecromancer necromancer, ItemStack stack) {
        setSummon(necromancer, stack);
    }

    public static AbstractNecromancer getNecromancer(ItemStack stack, Level level) {
        return getSummon(stack, level) instanceof AbstractNecromancer necromancer ? necromancer : null;
    }
}
