package com.Polarice3.Goety.common.items.armor;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.items.IPersist;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

@EventBusSubscriber(modid = Goety.MOD_ID)
public abstract class GoetyArmorItem extends Item implements IPersist {
    private final ArmorType armorType;
    private final ArmorMaterial armorMaterial;

    protected GoetyArmorItem(ArmorMaterial material, ArmorType type, Properties properties) {
        super(properties.humanoidArmor(material, type));
        this.armorType = type;
        this.armorMaterial = material;
    }

    public EquipmentSlot armorSlot() {
        return this.armorType.getSlot();
    }

    public int getBaseDefense() {
        return this.armorMaterial.defense().getOrDefault(this.armorType, 0);
    }

    public ArmorMaterial getArmorMaterial() {
        return this.armorMaterial;
    }

    @SubscribeEvent
    public static void suppressBrokenArmorModifiers(ItemAttributeModifierEvent event) {
        var stack = event.getItemStack();
        if (stack.getItem() instanceof GoetyArmorItem armor && armor.isBroken(stack)) {
            // A persisted broken piece stays equipped and contributes no armor stats.
            event.removeIf(entry -> true);
        }
    }
}
