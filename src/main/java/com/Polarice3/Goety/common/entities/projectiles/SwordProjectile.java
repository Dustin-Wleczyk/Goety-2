package com.Polarice3.Goety.common.entities.projectiles;

import com.Polarice3.Goety.utils.LegacySaveData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.utils.ItemHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class SwordProjectile extends AbstractArrow implements ItemSupplier {
    private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK = SynchedEntityData.defineId(SwordProjectile.class, EntityDataSerializers.ITEM_STACK);

    public SwordProjectile(EntityType<? extends AbstractArrow> p_i48546_1_, Level p_i48546_2_) {
        super(p_i48546_1_, p_i48546_2_);
    }

    public SwordProjectile(double p_i48547_2_, double p_i48547_4_, double p_i48547_6_, Level p_i48547_8_) {
        super(ModEntityType.SWORD.get(), p_i48547_2_, p_i48547_4_, p_i48547_6_, p_i48547_8_, ItemStack.EMPTY, null);
    }

    public SwordProjectile(LivingEntity p_i48548_2_, Level p_i48548_3_, ItemStack p_i48790_3_) {
        super(ModEntityType.SWORD.get(), p_i48548_2_.getX(), p_i48548_2_.getY(0.5F), p_i48548_2_.getZ(), p_i48548_3_, ItemStack.EMPTY, null);
        this.setOwner(p_i48548_2_);
        this.setItem(p_i48790_3_);
    }

    public void setItem(ItemStack pStack) {
        this.getEntityData().set(DATA_ITEM_STACK, pStack.copyWithCount(1));
    }

    protected Item getDefaultItem() {
        return Items.IRON_SWORD;
    }

    protected ItemStack getItemRaw() {
        return this.getEntityData().get(DATA_ITEM_STACK);
    }

    public ItemStack getItem() {
        ItemStack itemstack = this.getItemRaw();
        return itemstack.isEmpty() ? new ItemStack(this.getDefaultItem()) : itemstack;
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ITEM_STACK, ItemStack.EMPTY);
    }

    public void addAdditionalSaveData(ValueOutput saveOutput) {
        super.addAdditionalSaveData(saveOutput);
        ItemStack itemstack = this.getItemRaw();
        if (!itemstack.isEmpty()) {
            saveOutput.store("Item", ItemStack.CODEC, itemstack);
        }
    }

    public void readAdditionalSaveData(ValueInput saveInput) {
        super.readAdditionalSaveData(saveInput);
        ItemStack itemstack = LegacySaveData.readItem(saveInput, "Item");
        this.setItem(itemstack);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return ItemStack.EMPTY;
    }

    public void tick() {
        super.tick();
        if (!this.isInGround()) {
            Vec3 vector3d = this.getDeltaMovement();
            double d3 = vector3d.x;
            double d4 = vector3d.y;
            double d0 = vector3d.z;
            double d5 = this.getX() + d3;
            double d1 = this.getY() + d4;
            double d2 = this.getZ() + d0;
            this.level().addParticle(ParticleTypes.ENCHANT, d5 - d3 * 0.25D, d1 - d4 * 0.25D, d2 - d0 * 0.25D, d3, d4, d0);
        }
    }

    protected void onHitEntity(EntityHitResult pResult) {
        Entity target = pResult.getEntity();
        float f = 6.0F;
        Entity owner = this.getOwner();
        ItemStack sword = this.getItem();
        if (sword.is(ItemTags.SWORDS)) {
            var modifiers = sword.get(DataComponents.ATTRIBUTE_MODIFIERS);
            if (modifiers != null) {
                f = (float) modifiers.compute(Attributes.ATTACK_DAMAGE, 0.0D, EquipmentSlot.MAINHAND);
            }
        }
        float f1 = ModEnchantments.level(sword, Enchantments.KNOCKBACK);
        int i = ModEnchantments.level(sword, Enchantments.FIRE_ASPECT);
        DamageSource damagesource = ModDamageSource.sword(this, owner == null ? this : owner);
        if (owner instanceof Player player){
            damagesource = this.damageSources().playerAttack(player);
        } else if (owner instanceof Mob mob){
            damagesource = this.damageSources().mobAttack(mob);
        }
        if (target instanceof LivingEntity) {
            f = MobUtil.enchantedDamage(this.getItem(), target, damagesource, f);
        }
        SoundEvent soundevent = SoundEvents.TRIDENT_HIT;
        if (target.hurtOrSimulate(damagesource, f)) {
            if (target instanceof LivingEntity livingTarget) {
                if (owner instanceof LivingEntity) {
                    MobUtil.applyPostAttackEnchantments(this.level(), livingTarget, damagesource);
                    ItemHelper.setItemEffect(this.getItem(), livingTarget);
                }
                if (f1 > 0) {
                    double d0 = this.getX() - livingTarget.getX();
                    double d1 = this.getZ() - livingTarget.getZ();
                    livingTarget.knockback(f1 * 0.5F, d0, d1, livingTarget.damageSources().generic(), 0.0F);
                }
                if (i > 0) {
                    livingTarget.igniteForSeconds(i * 4);
                }

                this.doPostHurtEffects(livingTarget);
            }
        }

        float f2 = 1.0F;
        this.playSound(soundevent, f2, 1.0F);
    }

    protected boolean canHitEntity(Entity pEntity) {
        if (this.getOwner() != null){
            if (this.getOwner() instanceof Mob mob && mob.getTarget() == pEntity){
                return super.canHitEntity(pEntity);
            } else {
                if (MobUtil.areAllies(this.getOwner(), pEntity)){
                    return false;
                }
                if (this.getOwner() instanceof Enemy && pEntity instanceof Enemy){
                    return false;
                }
                if (pEntity instanceof Projectile projectile && projectile.getOwner() == this.getOwner()){
                    return false;
                }
                if (pEntity instanceof IOwned owned0 && this.getOwner() instanceof IOwned owned1){
                    return !MobUtil.ownerStack(owned0, owned1);
                }
            }
        }
        return super.canHitEntity(pEntity);
    }

    protected boolean tryPickup(Player p_150196_) {
        return p_150196_.getAbilities().instabuild;
    }

    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    public boolean shouldRender(double x, double y, double z) {
        return true;
    }

}
