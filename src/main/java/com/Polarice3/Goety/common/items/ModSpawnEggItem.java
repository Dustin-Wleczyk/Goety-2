package com.Polarice3.Goety.common.items;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.TypedEntityData;

public class ModSpawnEggItem extends SpawnEggItem {
    private final int backgroundColor;
    private final int highlightColor;

    public ModSpawnEggItem(Identifier id, EntityType<?> entityType, int backgroundColor, int highlightColor) {
        super(new Properties().setId(ResourceKey.create(Registries.ITEM, id))
                .component(DataComponents.ENTITY_DATA, TypedEntityData.of(entityType, new CompoundTag())));
        this.backgroundColor = backgroundColor;
        this.highlightColor = highlightColor;
    }

    public int getColor(int tintIndex) {
        return tintIndex == 0 ? this.backgroundColor : this.highlightColor;
    }
}
