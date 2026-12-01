package com.Polarice3.Goety.common.effects.brew;

import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.IShearable;

import javax.annotation.Nullable;

public class ShearBrewEffect extends BrewEffect {
    public ShearBrewEffect(int soulCost) {
        super("shear", soulCost, MobEffectCategory.BENEFICIAL, 0x6f352b);
    }

    @Override
    public boolean isInstantenous() {
        return true;
    }

    @Override
    public boolean canLinger() {
        return true;
    }

    @Override
    public void applyEntityEffect(LivingEntity target, @Nullable Entity source, @Nullable Entity indirectSource, int amplifier) {
        if (target.level() instanceof ServerLevel level && target instanceof IShearable shearable) {
            Player player = indirectSource instanceof Player owner ? owner : null;
            ItemStack shears = new ItemStack(Items.SHEARS);
            var pos = target.blockPosition();
            if (shearable.isShearable(player, shears, level, pos)) {
                for (ItemStack drop : shearable.onSheared(player, shears, level, pos)) {
                    shearable.spawnShearedDrop(level, pos, drop);
                }
            }
        }
    }
}
