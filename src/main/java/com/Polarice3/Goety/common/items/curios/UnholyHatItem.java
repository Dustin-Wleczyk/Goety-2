package com.Polarice3.Goety.common.items.curios;

import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;

public class UnholyHatItem extends MagicCrownItem {

    public UnholyHatItem(Properties properties) {
        super(properties.fireResistant().stacksTo(1), SpellType.NETHER);
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        LivingEntity livingEntity = context.entity();
        Level worldIn = livingEntity.level();
        if (!worldIn.isClientSide()) {
            if (CuriosFinder.hasCurio(livingEntity, this)) {
                if (livingEntity.hasEffect(GoetyEffects.BURN_HEX)){
                    livingEntity.removeEffect(GoetyEffects.BURN_HEX);
                }
            }
        }

        super.curioTick(context, stack);
    }

    @Override
    public boolean makesPiglinsNeutral(SlotContext slotContext, ItemStack stack) {
        return true;
    }
}
