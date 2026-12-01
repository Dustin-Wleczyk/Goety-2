package com.Polarice3.Goety.common.items.equipment;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.common.items.ModTiers;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

public class DarkScytheItem extends HarvestingBladeItem {
    private static final TagKey<Item> REPAIRS = TagKey.create(Registries.ITEM, Goety.location("repairs_ominous_scythe"));

    public DarkScytheItem(Properties properties) {
        this(properties, ModTiers.SPECIAL.material(), REPAIRS);
    }

    protected DarkScytheItem(Properties properties, ToolMaterial material, TagKey<Item> repairs) {
        super(properties, material, repairs, damage(material), ItemConfig.ScytheAttackSpeed.get(), true, 2);
    }

    protected static float damage(ToolMaterial material) {
        return ItemConfig.ScytheBaseDamage.get().floatValue() + material.attackDamageBonus();
    }

    public static float getInitialDamage() {
        return damage(ModTiers.SPECIAL.material());
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.hurtEnemy(stack, target, attacker);
        if (attacker instanceof Player player) {
            this.attackMobs(stack, target, player);
        }
    }

    public void attackMobs(ItemStack pStack, LivingEntity pTarget, Player pPlayer){
        if (!(pPlayer.level() instanceof ServerLevel level)) {
            return;
        }
        int enchantment = ModEnchantments.level(pStack, ModEnchantments.SOUL_EATER);
        int soulEater = Mth.clamp(enchantment + 1, 1, 10);
        if (SEHelper.getSoulGiven(pTarget) > 0) {
            SEHelper.increaseSouls(pPlayer, ItemConfig.DarkScytheSouls.get() * soulEater);
        }

        float f = (float)pPlayer.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float f1 = MobUtil.enchantedDamage(pPlayer.getMainHandItem(), pTarget, pPlayer.damageSources().playerAttack(pPlayer), f) - f;
        float f2 = pPlayer.getAttackStrengthScale(0.5F);
        f = f * (0.2F + f2 * f2 * 0.8F);
        f1 = f1 * f2;
        f = f + f1;

        if (f > 0.5F || f1 > 0.5F) {
            float f3 = 1.0F + (float) pPlayer.getAttributeValue(Attributes.SWEEPING_DAMAGE_RATIO) * f;
            int j = ModEnchantments.level(pStack, Enchantments.FIRE_ASPECT);
            double area = 1.0D;
            if (f2 > 0.9F) {
                area = 2.0D;
            }
            for (LivingEntity livingentity : pPlayer.level().getEntitiesOfClass(LivingEntity.class, pTarget.getBoundingBox().inflate(area, 0.25D, area))) {
                if (livingentity != pPlayer && livingentity != pTarget && !pPlayer.isAlliedTo(livingentity) && (!(livingentity instanceof ArmorStand) || !((ArmorStand) livingentity).isMarker()) && pPlayer.distanceToSqr(livingentity) < 16.0D && livingentity != pPlayer.getVehicle()) {
                    livingentity.knockback(0.4F, Mth.sin(pPlayer.getYRot() * Mth.DEG_TO_RAD),
                            -Mth.cos(pPlayer.getYRot() * Mth.DEG_TO_RAD), pPlayer.damageSources().playerAttack(pPlayer), f3);
                    if (livingentity.hurtOrSimulate(livingentity.damageSources().playerAttack(pPlayer), f3)) {
                        if (j > 0) {
                            livingentity.igniteForSeconds(j * 4);
                        }
                        pStack.hurtAndBreak(1, pPlayer, EquipmentSlot.MAINHAND);
                        boolean giveSoul = false;
                        if (livingentity instanceof OwnableEntity owned){
                            if (owned.getOwner() != pPlayer){
                                giveSoul = true;
                            }
                        } else {
                            giveSoul = true;
                        }
                        if (giveSoul) {
                            if (SEHelper.getSoulGiven(livingentity) > 0) {
                                SEHelper.increaseSouls(pPlayer, ItemConfig.DarkScytheSouls.get() * soulEater);
                            }
                        }
                        EnchantmentHelper.doPostAttackEffectsWithItemSource(level, livingentity, pPlayer.damageSources().playerAttack(pPlayer), pStack);
                    }
                }
            }
        }

        pPlayer.level().playSound((Player) null, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), ModSounds.SCYTHE_SWING.get(), pPlayer.getSoundSource(), 1.0F, 1.0F);
        double x = -Mth.sin(pPlayer.getYRot() * Mth.DEG_TO_RAD);
        double z = Mth.cos(pPlayer.getYRot() * Mth.DEG_TO_RAD);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, pPlayer.getX() + x, pPlayer.getY(0.5D), pPlayer.getZ() + z,
                0, x, 0.0D, z, 0.0D);
    }

}
