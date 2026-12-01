package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.utils.MathHelper;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class RefuseBottleItem extends Item {

   public RefuseBottleItem(Properties properties) {
      super(properties.craftRemainder(Items.GLASS_BOTTLE).usingConvertsTo(Items.GLASS_BOTTLE)
              .food(ModFoods.ALWAYS_EDIBLE, ModFoods.BOTTLED_CURSE).stacksTo(16));
   }

   public ItemStack finishUsingItem(ItemStack p_41348_, Level p_41349_, LivingEntity p_41350_) {
      super.finishUsingItem(p_41348_, p_41349_, p_41350_);

      if (!p_41349_.isClientSide()) {
         p_41350_.addEffect(new MobEffectInstance(MobEffects.NAUSEA, MathHelper.secondsToTicks(15)));
         p_41350_.hurt(p_41349_.damageSources().magic(), 2.0F);
      }

      return p_41348_;
   }
}
