package com.Polarice3.Goety.common.items.curios;

import top.theillusivec4.curios.api.CurioAttributeModifiers;
import net.minecraft.resources.Identifier;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.utils.ModUUIDUtil;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;


public class MagicHatItem extends SingleStackItem {

    public MagicHatItem(Properties properties) {
        super(properties);
    }

    @Override
    public CurioAttributeModifiers getDefaultCurioAttributeModifiers(ItemStack stack) {
        var modifiers = CurioAttributeModifiers.builder();
        if (this == ModItems.DARK_CROWN.get()){
            modifiers.addModifier(Attributes.ARMOR, new AttributeModifier(Identifier.withDefaultNamespace(ModUUIDUtil.uuidString("item.goety.dark_crown.armor")), 2.0F, AttributeModifier.Operation.ADD_VALUE));
        }
        return modifiers.build();
    }

}
