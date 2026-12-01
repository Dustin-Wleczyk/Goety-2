package com.Polarice3.Goety.common.entities.projectiles;

import com.Polarice3.Goety.mixin.AbstractArrowAccessor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

public abstract class GoetyArrow extends Arrow {
    protected GoetyArrow(EntityType<? extends Arrow> type, Level level) {
        super(type, level);
    }

    protected GoetyArrow(EntityType<? extends Arrow> type, Level level, LivingEntity owner, ItemStack ammo, ItemStack weapon) {
        this(type, level);
        this.setPos(owner.getX(), owner.getEyeY() - 0.1F, owner.getZ());
        ItemStack pickupStack = ammo.copyWithCount(1);
        this.setPickupItemStack(pickupStack);
        this.applyComponentsFromItemStack(pickupStack);
        if (pickupStack.remove(DataComponents.INTANGIBLE_PROJECTILE) != null) {
            this.pickup = Pickup.CREATIVE_ONLY;
        }
        this.setOwner(owner);
        if (level instanceof ServerLevel serverLevel && weapon != null && !weapon.isEmpty()) {
            ((AbstractArrowAccessor) this).goety$setFiredFromWeapon(weapon.copy());
            int pierce = EnchantmentHelper.getPiercingCount(serverLevel, weapon, pickupStack);
            if (pierce > 0) {
                this.setGoetyPierceLevel((byte) pierce);
            }
        }
    }

    public void setGoetyPierceLevel(byte level) {
        ((AbstractArrowAccessor) this).goety$setPierceLevel(level);
    }
}
