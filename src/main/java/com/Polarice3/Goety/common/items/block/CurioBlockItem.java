package com.Polarice3.Goety.common.items.block;

import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.Block;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public class CurioBlockItem extends BlockItemBase implements ICurioItem {
    public CurioBlockItem(Block block, Properties properties) {
        super(block, properties.component(DataComponents.EQUIPPABLE,
                Equippable.builder(EquipmentSlot.HEAD).setDispensable(true).setSwappable(false)
                        .setDamageOnHurt(false).build()));
    }
}
