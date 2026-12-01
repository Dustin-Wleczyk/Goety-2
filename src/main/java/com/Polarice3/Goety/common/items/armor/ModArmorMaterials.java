package com.Polarice3.Goety.common.items.armor;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.config.ItemConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.common.Tags;

import java.util.Map;

public final class ModArmorMaterials {
    private static final TagKey<Item> CURSED_METAL = repairTag("cursed_metal");
    private static final TagKey<Item> DARK_ALLOY = repairTag("dark_alloy");

    public static final ArmorMaterial CURSED_KNIGHT = material("cursed_knight",
            ItemConfig.CursedKnightDurability.get(), ItemConfig.CursedKnightFeet.get(), ItemConfig.CursedKnightLegs.get(),
            ItemConfig.CursedKnightChest.get(), ItemConfig.CursedKnightHead.get(), ItemConfig.CursedKnightEnchantability.get(),
            SoundEvents.ARMOR_EQUIP_IRON, ItemConfig.CursedKnightToughness.get(), ItemConfig.CursedKnightKnockResist.get(), CURSED_METAL);
    public static final ArmorMaterial CURSED_PALADIN = material("cursed_paladin",
            ItemConfig.CursedPaladinDurability.get(), ItemConfig.CursedPaladinFeet.get(), ItemConfig.CursedPaladinLegs.get(),
            ItemConfig.CursedPaladinChest.get(), ItemConfig.CursedPaladinHead.get(), ItemConfig.CursedPaladinEnchantability.get(),
            SoundEvents.ARMOR_EQUIP_IRON, ItemConfig.CursedPaladinToughness.get(), ItemConfig.CursedPaladinKnockResist.get(), CURSED_METAL);
    public static final ArmorMaterial BLACK_IRON = material("black_iron",
            ItemConfig.BlackIronDurability.get(), ItemConfig.BlackIronFeet.get(), ItemConfig.BlackIronLegs.get(),
            ItemConfig.BlackIronChest.get(), ItemConfig.BlackIronHead.get(), ItemConfig.BlackIronEnchantability.get(),
            SoundEvents.ARMOR_EQUIP_IRON, ItemConfig.BlackIronToughness.get(), ItemConfig.BlackIronKnockResist.get(), CURSED_METAL);
    public static final ArmorMaterial DARK = material("dark",
            ItemConfig.DarkArmorDurability.get(), ItemConfig.DarkArmorFeet.get(), ItemConfig.DarkArmorLegs.get(),
            ItemConfig.DarkArmorChest.get(), ItemConfig.DarkArmorHead.get(), ItemConfig.DarkArmorEnchantability.get(),
            SoundEvents.ARMOR_EQUIP_NETHERITE, ItemConfig.DarkArmorToughness.get(), ItemConfig.DarkArmorKnockResist.get(), DARK_ALLOY);
    public static final ArmorMaterial MALEFIC = material("malefic",
            ItemConfig.MaleficDurability.get(), 0, 0, 0, ItemConfig.MaleficHead.get(), ItemConfig.MaleficEnchantability.get(),
            SoundEvents.ARMOR_EQUIP_LEATHER, ItemConfig.MaleficToughness.get(), ItemConfig.MaleficKnockResist.get(), Tags.Items.BONES);

    private ModArmorMaterials() {
    }

    private static ArmorMaterial material(String name, int durability, int feet, int legs, int chest, int head,
                                          int enchantability, Holder<SoundEvent> equipSound, double toughness,
                                          double knockbackResistance, TagKey<Item> repairItems) {
        return new ArmorMaterial(durability, Map.of(ArmorType.BOOTS, feet, ArmorType.LEGGINGS, legs,
                ArmorType.CHESTPLATE, chest, ArmorType.HELMET, head), enchantability, equipSound,
                (float) toughness, (float) knockbackResistance, repairItems,
                ResourceKey.create(EquipmentAssets.ROOT_ID, Goety.location(name)));
    }

    private static TagKey<Item> repairTag(String name) {
        return TagKey.create(Registries.ITEM, Goety.location("repairs/" + name));
    }
}
