package com.Polarice3.Goety.common.items.curios;

import top.theillusivec4.curios.api.SlotContext;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class WarlockRobeItem extends WarlockGarmentItem{

    public WarlockRobeItem(Properties properties) {
        super(properties);
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        LivingEntity livingEntity = context.entity();
        if (CuriosFinder.hasCurio(livingEntity, this)) {
            if (livingEntity.getRandom().nextFloat() < 7.5E-4F){
                for(int i = 0; i < livingEntity.getRandom().nextInt(35) + 10; ++i) {
                    livingEntity.level().addParticle(ModParticleTypes.WARLOCK.get(), livingEntity.getX() + livingEntity.getRandom().nextGaussian() * (double)0.13F, livingEntity.getBoundingBox().maxY + 0.5D + livingEntity.getRandom().nextGaussian() * (double)0.13F, livingEntity.getZ() + livingEntity.getRandom().nextGaussian() * (double)0.13F, 0.0D, 0.0D, 0.0D);
                }
            }
        }

        super.curioTick(context, stack);
    }
}
