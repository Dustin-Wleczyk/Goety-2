package com.Polarice3.Goety.common.items.curios;

import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.compat.iron.IronAttributes;
import com.Polarice3.Goety.compat.iron.IronLoaded;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;


public class WildRobeItem extends SingleStackItem {

    public WildRobeItem(Properties properties) {
        super(properties);
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        LivingEntity livingEntity = context.entity();
        Level worldIn = livingEntity.level();
        if (!worldIn.isClientSide()) {
            if (CuriosFinder.hasWildRobe(livingEntity)){
                if (livingEntity.hasEffect(MobEffects.POISON)){
                    livingEntity.removeEffect(MobEffects.POISON);
                }
                if (livingEntity.hasEffect(GoetyEffects.ACID_VENOM)){
                    livingEntity.removeEffect(GoetyEffects.ACID_VENOM);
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
                IronAttributes.addModifier(modifiers, IronAttributes.NATURE_MAGIC_RESIST, new AttributeModifier(Identifier.withDefaultNamespace("73cd408f-b6b5-470c-ba69-560cb85f41ad"), 0.5F, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        return modifiers.build();
    }
}
