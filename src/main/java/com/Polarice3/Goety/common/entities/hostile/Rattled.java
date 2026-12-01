package com.Polarice3.Goety.common.entities.hostile;

import com.Polarice3.Goety.api.entities.MagicDamageModifier;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.config.AttributesConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.Polarice3.Goety.utils.ServerParticleUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public class Rattled extends AbstractSkeleton  implements MagicDamageModifier {
    public Rattled(EntityType<? extends AbstractSkeleton> p_32133_, Level p_32134_) {
        super(p_32133_, p_32134_);
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, AttributesConfig.RattledServantHealth.get())
                .add(Attributes.ARMOR, AttributesConfig.RattledServantArmor.get())
                .add(Attributes.MOVEMENT_SPEED, 0.25F)
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.RattledServantDamage.get());
    }

    public void setConfigurableAttributes(){
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH), AttributesConfig.RattledServantHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), AttributesConfig.RattledServantArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE), AttributesConfig.RattledServantDamage.get());
    }

    public void readAdditionalSaveData(ValueInput saveInput) {
        super.readAdditionalSaveData(saveInput);
        this.setConfigurableAttributes();
    }

    public double getBaseRangeDamage(){
        return AttributesConfig.RattledServantRangeDamage.get();
    }

    protected SoundEvent getAmbientSound() {
        return ModSounds.RATTLED_AMBIENT.get();
    }

    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return ModSounds.RATTLED_HURT.get();
    }

    protected SoundEvent getDeathSound() {
        return ModSounds.RATTLED_DEATH.get();
    }

    protected SoundEvent getStepSound() {
        return ModSounds.RATTLED_STEP.get();
    }

    protected AbstractArrow getArrow(ItemStack pArrowStack, float pDistanceFactor, ItemStack weapon) {
        AbstractArrow abstractarrowentity = super.getArrow(pArrowStack, pDistanceFactor, weapon);
        abstractarrowentity.setBaseDamage(MobUtil.arrowBaseDamage(abstractarrowentity) + this.getBaseRangeDamage());
        if (abstractarrowentity instanceof Arrow) {
            ((Arrow)abstractarrowentity).addEffect(new MobEffectInstance(GoetyEffects.SPASMS, MathHelper.secondsToTicks(3), 0));
        }

        return abstractarrowentity;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel serverLevel){
            if (this.tickCount % 5 == 0 && this.level().getRandom().nextBoolean()) {
                ServerParticleUtil.addParticlesAroundMiddleSelf(serverLevel, ModParticleTypes.BIG_ELECTRIC.get(), this);
            }
        }
    }

    public float adjustMagicDamage(DamageSource source, float damage, boolean applyEffects) {
        if (ModDamageSource.shockAttacks(source) || source.is(DamageTypeTags.IS_LIGHTNING)) {
            damage *= 0.5F;
        }

        return damage;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance pPotioneffect) {
        return super.canBeAffected(pPotioneffect)
                && pPotioneffect.getEffect() != GoetyEffects.SPASMS;
    }

    public static boolean checkRattledSpawnRules(EntityType<Rattled> p_219113_, ServerLevelAccessor p_219114_, EntitySpawnReason p_219115_, BlockPos p_219116_, RandomSource p_219117_) {
        if (MobUtil.stormSpawn(p_219114_, p_219116_)) {
            return checkMonsterSpawnRules(p_219113_, p_219114_, p_219115_, p_219116_, p_219117_);
        }

        return false;
    }
}
