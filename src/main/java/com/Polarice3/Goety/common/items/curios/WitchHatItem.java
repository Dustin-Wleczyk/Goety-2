package com.Polarice3.Goety.common.items.curios;

import top.theillusivec4.curios.api.SlotContext;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class WitchHatItem extends SingleStackItem{

    public WitchHatItem(Properties properties) {
        super(properties);
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        LivingEntity livingEntity = context.entity();
        if (CuriosFinder.hasWitchSet(livingEntity)){
            if (livingEntity.getRandom().nextFloat() < 7.5E-4F){
                for(int i = 0; i < livingEntity.getRandom().nextInt(35) + 10; ++i) {
                    livingEntity.level().addParticle(ParticleTypes.WITCH, livingEntity.getX() + livingEntity.getRandom().nextGaussian() * (double)0.13F, livingEntity.getBoundingBox().maxY + 0.5D + livingEntity.getRandom().nextGaussian() * (double)0.13F, livingEntity.getZ() + livingEntity.getRandom().nextGaussian() * (double)0.13F, 0.0D, 0.0D, 0.0D);
                }
            }
        }

        super.curioTick(context, stack);
    }

}
