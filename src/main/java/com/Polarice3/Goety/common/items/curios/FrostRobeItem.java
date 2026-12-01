package com.Polarice3.Goety.common.items.curios;

import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.compat.iron.IronAttributes;
import com.Polarice3.Goety.compat.iron.IronLoaded;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;


public class FrostRobeItem extends SingleStackItem{

    public FrostRobeItem(Properties properties) {
        super(properties);
    }

    public boolean canWalkOnPowderedSnow(ItemStack stack, LivingEntity wearer) {
        return stack.getItem() instanceof FrostRobeItem;
    }

    @Override
    public boolean canWalkOnPowderedSnow(SlotContext context, ItemStack stack) {
        return this.canWalkOnPowderedSnow(stack, context.entity());
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        LivingEntity livingEntity = context.entity();
        Level worldIn = livingEntity.level();
        if (CuriosFinder.hasCurio(livingEntity, this)){
            livingEntity.setTicksFrozen(0);
            livingEntity.setIsInPowderSnow(false);
            if (!worldIn.isClientSide()) {
                if (livingEntity.hasEffect(GoetyEffects.FREEZING)){
                    livingEntity.removeEffect(GoetyEffects.FREEZING);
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
                IronAttributes.addModifier(modifiers, IronAttributes.ICE_MAGIC_RESIST, new AttributeModifier(Identifier.withDefaultNamespace("1806707b-496c-4522-b45d-9601e37bd2b9"), 0.5F, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        return modifiers.build();
    }
}
