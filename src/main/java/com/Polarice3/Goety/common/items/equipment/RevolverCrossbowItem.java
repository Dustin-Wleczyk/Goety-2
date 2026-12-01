package com.Polarice3.Goety.common.items.equipment;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RevolverCrossbowItem extends CrossbowItem {
    private static final String CHARGED_SHOTS = "ChargedShots";
    private static final int EXTRA_VOLLEYS = 3;
    private static final int PROJECTILES_PER_VOLLEY = 3;

    public RevolverCrossbowItem(Properties properties) {
        super(properties.stacksTo(1).durability(465));
    }

    @Override
    public void onUseTick(Level level, LivingEntity shooter, ItemStack weapon, int remainingTicks) {
        boolean wasCharged = isCharged(weapon);
        super.onUseTick(level, shooter, weapon, remainingTicks);
        if (level instanceof ServerLevel && !wasCharged && isCharged(weapon)) {
            setChargedShots(weapon, EXTRA_VOLLEYS);
        }
    }

    @Override
    public void performShooting(Level level, LivingEntity shooter, InteractionHand hand, ItemStack weapon,
                                float power, float uncertainty, @Nullable LivingEntity target) {
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ChargedProjectiles magazine = weapon.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        if (magazine.isEmpty()) {
            return;
        }
        List<ItemStack> charged = magazine.itemCopies().limit(PROJECTILES_PER_VOLLEY).toList();
        if (charged.size() < PROJECTILES_PER_VOLLEY) {
            ItemStack first = charged.getFirst();
            weapon.set(DataComponents.CHARGED_PROJECTILES,
                    ChargedProjectiles.ofNonEmpty(List.of(first.copy(), first.copy(), first.copy())));
        } else if (magazine.itemCopies().count() > PROJECTILES_PER_VOLLEY) {
            weapon.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.ofNonEmpty(charged));
        }

        super.performShooting(level, shooter, hand, weapon, power, uncertainty, target);
        if (weapon.isEmpty()) {
            return;
        }
        if (isCharged(weapon)) {
            // A cancelled arrow-loose event leaves the native charged component in place.
            weapon.set(DataComponents.CHARGED_PROJECTILES, magazine);
            return;
        }
        int remaining = getChargeShots(weapon);
        if (remaining > 0) {
            weapon.set(DataComponents.CHARGED_PROJECTILES, magazine);
            setChargedShots(weapon, remaining - 1);
        }
    }

    public static int getChargeShots(ItemStack weapon) {
        return Math.clamp(weapon.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getIntOr(CHARGED_SHOTS, 0), 0, EXTRA_VOLLEYS);
    }

    public static void setChargedShots(ItemStack weapon, int shots) {
        CustomData.update(DataComponents.CUSTOM_DATA, weapon, tag -> tag.putInt(CHARGED_SHOTS, Math.clamp(shots, 0, EXTRA_VOLLEYS)));
    }
}
