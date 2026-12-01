package com.Polarice3.Goety.common.items.curios;

import top.theillusivec4.curios.api.CurioAttributeModifiers;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForgeMod;


public class WayfarersBeltItem extends SingleStackItem {

    public WayfarersBeltItem(Properties properties) {
        super(properties);
    }

    @Override
    public CurioAttributeModifiers getDefaultCurioAttributeModifiers(ItemStack stack) {
        var modifiers = CurioAttributeModifiers.builder();
        modifiers.addModifier(Attributes.MOVEMENT_SPEED, new AttributeModifier(Identifier.withDefaultNamespace("f46dd333-63a3-4c3b-a5d3-065de1e226cd"), 0.15F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        modifiers.addModifier(Attributes.STEP_HEIGHT, new AttributeModifier(Identifier.withDefaultNamespace("532a87ef-73fc-40c3-a950-ee26bbbcd2d7"), 1.0625F, AttributeModifier.Operation.ADD_VALUE));
        modifiers.addModifier(NeoForgeMod.SWIM_SPEED, new AttributeModifier(Identifier.withDefaultNamespace("b2e95923-1ce4-49c1-b110-5ceb2f428df8"), 0.0175F, AttributeModifier.Operation.ADD_VALUE));
        return modifiers.build();
    }
}
