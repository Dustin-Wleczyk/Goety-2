package com.Polarice3.Goety.common.items.curios;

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
import top.theillusivec4.curios.api.SlotContext;


public class UnholyRobeItem extends SingleStackItem{

    public UnholyRobeItem(Properties properties) {
        super(properties.fireResistant().stacksTo(1));
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        LivingEntity livingEntity = context.entity();
        Level worldIn = livingEntity.level();
        if (CuriosFinder.hasCurio(livingEntity, this)) {
            if (livingEntity.isOnFire()){
                livingEntity.clearFire();
            }
            if (!worldIn.isClientSide()) {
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

    @Override
    public CurioAttributeModifiers getDefaultCurioAttributeModifiers(ItemStack stack) {
        var modifiers = CurioAttributeModifiers.builder();
        if (IronLoaded.IRON_SPELLBOOKS.isLoaded()){
            if (MainConfig.RobesIronResist.get()) {
                IronAttributes.addModifier(modifiers, IronAttributes.FIRE_MAGIC_RESIST, new AttributeModifier(Identifier.withDefaultNamespace("bd88096f-189e-4b29-adc2-e65255f73a9f"), 1.0F, AttributeModifier.Operation.ADD_VALUE));
                IronAttributes.addModifier(modifiers, IronAttributes.NATURE_MAGIC_RESIST, new AttributeModifier(Identifier.withDefaultNamespace("3987801f-f418-475d-b662-4544eb267e88"), 0.5F, AttributeModifier.Operation.ADD_VALUE));
                IronAttributes.addModifier(modifiers, IronAttributes.BLOOD_MAGIC_RESIST, new AttributeModifier(Identifier.withDefaultNamespace("f81a0876-dcb9-4eee-b382-e5bc6170a54f"), 0.75F, AttributeModifier.Operation.ADD_VALUE));
                IronAttributes.addModifier(modifiers, IronAttributes.HOLY_MAGIC_RESIST, new AttributeModifier(Identifier.withDefaultNamespace("d29ed6a0-f38d-4c77-89b2-850743ec96b8"), -0.25F, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        return modifiers.build();
    }
}
