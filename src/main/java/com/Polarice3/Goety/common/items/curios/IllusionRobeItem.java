package com.Polarice3.Goety.common.items.curios;

import top.theillusivec4.curios.api.SlotContext;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class IllusionRobeItem extends SingleStackItem {

    public IllusionRobeItem(Properties properties) {
        super(properties);
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        LivingEntity livingEntity = context.entity();
        Level worldIn = livingEntity.level();
        if (!worldIn.isClientSide()) {
            if (CuriosFinder.hasCurio(livingEntity, this)) {
                if (livingEntity.hasEffect(MobEffects.BLINDNESS)){
                    livingEntity.removeEffect(MobEffects.BLINDNESS);
                }
            }
        }

        super.curioTick(context, stack);
    }
}
