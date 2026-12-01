package com.Polarice3.Goety.common.items.equipment;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.items.ModTiers;
import com.Polarice3.Goety.config.ItemConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class SickleItem extends HarvestingBladeItem {
    private static final TagKey<Item> REPAIRS = TagKey.create(Registries.ITEM, Goety.location("repairs_ominous_scythe"));

    public SickleItem(Properties properties) {
        super(properties, ModTiers.SPECIAL.material(), REPAIRS, getInitialDamage(), ItemConfig.SickleAttackSpeed.get(), false, 1);
    }

    public static float getInitialDamage() {
        return ItemConfig.SickleBaseDamage.get().floatValue() + ModTiers.SPECIAL.material().attackDamageBonus();
    }
}
