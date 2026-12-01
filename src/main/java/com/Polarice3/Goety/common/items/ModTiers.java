package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.config.ItemConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;

public enum ModTiers {
    SPECIAL(ItemConfig.SpecialToolsMiningLevel.get(), ItemConfig.SpecialToolsDurability.get(),
            ItemConfig.SpecialToolsBreakSpeed.get().floatValue(), ItemConfig.SpecialToolsDamage.get().floatValue(),
            ItemConfig.SpecialToolsEnchantability.get(), "repairs_special_tools"),
    DARK(ItemConfig.DarkToolsMiningLevel.get(), ItemConfig.DarkToolsDurability.get(),
            ItemConfig.DarkToolsBreakSpeed.get().floatValue(), ItemConfig.DarkToolsDamage.get().floatValue(),
            ItemConfig.DarkToolsEnchantability.get(), "repairs_dark_tools"),
    VOID(4, 2031, 0.0F, 0.0F, 15, "repairs_void_tools"),
    DEATH(4, ItemConfig.DeathScytheDurability.get(), 12.0F, ItemConfig.DeathScytheDamage.get().floatValue(),
            ItemConfig.DeathScytheEnchantability.get(), "repairs_death_tools");

    private static final TagKey<Item> DARK_TOOLS = TagKey.create(Registries.ITEM, Goety.location("dark_tools"));

    private final ToolMaterial material;

    ModTiers(int level, int durability, float speed, float damage, int enchantability, String repairTag) {
        TagKey<Block> incorrectBlocks = switch (level) {
            case 0 -> BlockTags.INCORRECT_FOR_WOODEN_TOOL;
            case 1 -> BlockTags.INCORRECT_FOR_STONE_TOOL;
            case 2 -> BlockTags.INCORRECT_FOR_IRON_TOOL;
            case 3 -> BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
            default -> BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
        };
        this.material = new ToolMaterial(incorrectBlocks, durability, speed, damage, enchantability,
                TagKey.create(Registries.ITEM, Goety.location(repairTag)));
    }

    public ToolMaterial material() {
        return this.material;
    }

    public static boolean isDark(ItemStack stack) {
        return stack.is(DARK_TOOLS);
    }
}
