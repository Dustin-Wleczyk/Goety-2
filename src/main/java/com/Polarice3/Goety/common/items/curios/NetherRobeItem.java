package com.Polarice3.Goety.common.items.curios;

import top.theillusivec4.curios.api.CurioAttributeModifiers;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.compat.iron.IronAttributes;
import com.Polarice3.Goety.compat.iron.IronLoaded;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;


public class NetherRobeItem extends SingleStackItem{

    public NetherRobeItem(Properties properties) {
        super(properties.fireResistant().stacksTo(1));
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        LivingEntity livingEntity = context.entity();
        if (CuriosFinder.hasCurio(livingEntity, this)) {
            if (livingEntity.isOnFire()){
                livingEntity.setRemainingFireTicks(livingEntity.getRemainingFireTicks() - 2);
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
                IronAttributes.addModifier(modifiers, IronAttributes.FIRE_MAGIC_RESIST, new AttributeModifier(Identifier.withDefaultNamespace("c4bc990e-a8b4-4e6e-8055-e8ba88d90e55"), 0.5F, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        return modifiers.build();
    }
}
