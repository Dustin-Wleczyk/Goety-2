package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.ModDamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class VoidBottleItem extends Item {

   public VoidBottleItem(Properties properties) {
      super(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE)
              .food(ModFoods.ALWAYS_EDIBLE, ModFoods.BOTTLED_CURSE));
   }

   public ItemStack finishUsingItem(ItemStack p_41348_, Level p_41349_, LivingEntity p_41350_) {
      super.finishUsingItem(p_41348_, p_41349_, p_41350_);

      if (!p_41349_.isClientSide()) {
         if (p_41350_.hurtOrSimulate(ModDamageSource.getDamageSource(p_41349_, ModDamageSource.VOIDED), p_41350_.getMaxHealth() * 0.03F)){
            p_41350_.addEffect(new MobEffectInstance(GoetyEffects.VOID_TOUCHED, MathHelper.secondsToTicks(5)));
         }
      }

      return p_41348_;
   }
}
