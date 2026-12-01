package com.Polarice3.Goety.common.items.curios;

import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.compat.iron.IronAttributes;
import com.Polarice3.Goety.compat.iron.IronLoaded;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;


public class VoidRobeItem extends SingleStackItem {

    public VoidRobeItem(Properties properties) {
        super(properties);
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        LivingEntity livingEntity = context.entity();
        Level worldIn = livingEntity.level();
        if (!worldIn.isClientSide()) {
            if (CuriosFinder.hasVoidRobe(livingEntity)){
                if (livingEntity.hasEffect(GoetyEffects.VOID_TOUCHED)){
                    livingEntity.removeEffect(GoetyEffects.VOID_TOUCHED);
                }
                if (ItemConfig.VoidRobeWaterSapped.get() > 0) {
                    if (livingEntity.isInWaterOrRain()) {
                        livingEntity.addEffect(new MobEffectInstance(GoetyEffects.SAPPED, 10, ItemConfig.VoidRobeWaterSapped.get() - 1, false, false));
                    }
                }
            }
        }

        super.curioTick(context, stack);
    }

    @Override
    public CurioAttributeModifiers getDefaultCurioAttributeModifiers(ItemStack stack) {
        var modifiers = CurioAttributeModifiers.builder();
        if (IronLoaded.IRON_SPELLBOOKS.isLoaded()){
            if (MainConfig.RobesIronResist.get()) {
                IronAttributes.addModifier(modifiers, IronAttributes.ENDER_MAGIC_RESIST, new AttributeModifier(Identifier.withDefaultNamespace("1e3b0825-f512-4ed1-b933-312105d92272"), 0.5F, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        return modifiers.build();
    }
}
