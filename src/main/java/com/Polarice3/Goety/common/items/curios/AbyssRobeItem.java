package com.Polarice3.Goety.common.items.curios;

import top.theillusivec4.curios.api.CurioAttributeModifiers;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.compat.iron.IronAttributes;
import com.Polarice3.Goety.compat.iron.IronLoaded;
import com.Polarice3.Goety.config.MainConfig;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForgeMod;


public class AbyssRobeItem extends SingleStackItem {

    public AbyssRobeItem(Properties properties) {
        super(properties);
    }

    @Override
    public CurioAttributeModifiers getDefaultCurioAttributeModifiers(ItemStack stack) {
        var modifiers = CurioAttributeModifiers.builder();
        modifiers.addModifier(NeoForgeMod.SWIM_SPEED, new AttributeModifier(Identifier.withDefaultNamespace("7f56e408-afa5-4ea3-a0f4-6f27513f207c"), 0.5F, AttributeModifier.Operation.ADD_VALUE));
        if (IronLoaded.IRON_SPELLBOOKS.isLoaded()){
            if (MainConfig.RobesIronResist.get()) {
                IronAttributes.addModifier(modifiers, IronAttributes.LIGHTNING_MAGIC_RESIST, new AttributeModifier(Identifier.withDefaultNamespace("284fb930-08a1-483e-94d9-2258f7be1e2f"), -0.25F, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        return modifiers.build();
    }
}
