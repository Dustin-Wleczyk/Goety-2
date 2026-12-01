package com.Polarice3.Goety.common.entities.projectiles;

import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.utils.TrailEffect;
import com.Polarice3.Goety.mixin.AbstractArrowAccessor;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class HeavyArrow extends GoetyArrow {
    public TrailEffect trail = new TrailEffect(0.1F, 3.0F);
    public boolean hitEnemy = false;

    public HeavyArrow(EntityType<? extends Arrow> p_36858_, Level p_36859_) {
        super(p_36858_, p_36859_);
    }

    public HeavyArrow(Level p_36861_, double p_36862_, double p_36863_, double p_36864_) {
        this(ModEntityType.HEAVY_ARROW.get(), p_36861_);
        this.setPos(p_36862_, p_36863_, p_36864_);
    }

    public HeavyArrow(Level level, LivingEntity owner) {
        super(ModEntityType.HEAVY_ARROW.get(), level, owner, new ItemStack(Items.ARROW), null);
    }

    @Override
    public EntityType<?> getType() {
        return ModEntityType.HEAVY_ARROW.get();
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(this.tickCount < 10 && !this.hitEnemy && !this.isInGround());
        if (this.level().isClientSide()) {
            if (this.tickCount > 2 && this.hasTrail()) {
                Vec3 oldPos = new Vec3(this.xOld, this.yOld + getBbHeight() / 2, this.zOld);
                this.trail.update(oldPos);
            }
        }
    }

    public boolean hasTrail() {
        return !this.isInGround() && !this.hitEnemy;
    }

    @Override
    public void handleEntityEvent(byte p_36869_) {
        if (p_36869_ == 4) {
            this.hitEnemy = true;
        } else {
            super.handleEntityEvent(p_36869_);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult p_36757_) {
        Entity entity = p_36757_.getEntity();
        double baseDamage = MobUtil.arrowBaseDamage(this);
        this.hitEnemy = true;
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, (byte) 4);
        }
        AbstractArrowAccessor arrow = (AbstractArrowAccessor) this;
        IntOpenHashSet pierced = arrow.goety$getPiercingIgnoreEntityIds();
        List<Entity> killed = arrow.goety$getPiercedAndKilledEntities();
        if (this.getPierceLevel() > 0) {
            if (pierced == null) {
                pierced = new IntOpenHashSet(5);
                arrow.goety$setPiercingIgnoreEntityIds(pierced);
            }
            if (killed == null) {
                killed = new ArrayList<>(5);
                arrow.goety$setPiercedAndKilledEntities(killed);
            }
            if (pierced.size() >= this.getPierceLevel() + 1) {
                this.discard();
                return;
            }
            pierced.add(entity.getId());
        }

        if (this.isCritArrow()) {
            long j = this.random.nextInt(Mth.floor(baseDamage) / 2 + 2);
            baseDamage = (int)Math.min(j + (long)baseDamage, 2147483647L);
        }

        Entity entity1 = this.getOwner();
        DamageSource damagesource;
        if (entity1 == null) {
            damagesource = this.damageSources().arrow(this, this);
        } else {
            damagesource = this.damageSources().arrow(this, entity1);
            if (entity1 instanceof LivingEntity) {
                ((LivingEntity)entity1).setLastHurtMob(entity);
            }
        }

        boolean flag = entity.getType() == EntityTypes.ENDERMAN;
        int k = entity.getRemainingFireTicks();
        if (this.isOnFire() && !flag) {
            entity.igniteForSeconds(5);
        }

        if (entity.hurtOrSimulate(damagesource, (float)baseDamage)) {
            if (flag) {
                return;
            }

            if (entity instanceof LivingEntity livingentity) {
                if (!this.level().isClientSide() && this.getPierceLevel() <= 0) {
                    livingentity.setArrowCount(livingentity.getArrowCount() + 1);
                }

                this.doKnockback(livingentity, damagesource);

                if (!this.level().isClientSide() && entity1 instanceof LivingEntity) {
                    MobUtil.applyPostAttackEnchantments(this.level(), livingentity, damagesource);
                }

                this.doPostHurtEffects(livingentity);
                if (livingentity != entity1 && livingentity instanceof Player && entity1 instanceof ServerPlayer && !this.isSilent()) {
                    ((ServerPlayer)entity1).connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.PLAY_ARROW_HIT_SOUND, 0.0F));
                }

                if (!entity.isAlive() && killed != null) {
                    killed.add(livingentity);
                }

                ItemStack weapon = this.getWeaponItem();
                if (entity1 instanceof ServerPlayer player && weapon != null && weapon.getItem() instanceof CrossbowItem) {
                    if (killed != null) {
                        CriteriaTriggers.KILLED_BY_ARROW.trigger(player, killed, weapon);
                    } else if (!entity.isAlive()) {
                        CriteriaTriggers.KILLED_BY_ARROW.trigger(player, List.of(entity), weapon);
                    }
                }
            }

            this.playSound(this.getHitGroundSoundEvent(), 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
            if (this.getPierceLevel() <= 0) {
                this.discard();
            }
        } else {
            entity.setRemainingFireTicks(k);
            this.setDeltaMovement(this.getDeltaMovement().scale(-0.1D));
            this.setYRot(this.getYRot() + 180.0F);
            this.yRotO += 180.0F;
            if (!this.level().isClientSide() && this.getDeltaMovement().lengthSqr() < 1.0E-7D) {
                if (this.pickup == AbstractArrow.Pickup.ALLOWED) {
                    MobUtil.dropItem(this, this.getPickupItem(), 0.1F);
                }

                this.discard();
            }
        }

    }
}
