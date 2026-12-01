package com.Polarice3.Goety.common.items.block;

import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.Block;

public class TallSkullItem extends StandingAndWallBlockItem {

    public TallSkullItem(Block standingBlock, Block wallBlock, Properties properties) {
        super(standingBlock, wallBlock, Direction.DOWN, properties.component(DataComponents.EQUIPPABLE,
                Equippable.builder(EquipmentSlot.HEAD).setDispensable(true).setSwappable(false)
                        .setDamageOnHurt(false).build()));
    }
}
