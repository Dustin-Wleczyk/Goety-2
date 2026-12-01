package com.Polarice3.Goety.api.entities.ally.illager;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.Polarice3.Goety.utils.LegacySaveData;
import com.Polarice3.Goety.api.items.magic.IMobCharm;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

public interface ICharmUser {

    default void charmTick() {
        if (this instanceof Mob mob) {
            if (!this.getCharm().isEmpty()) {
                if (this.getCharm().getItem() instanceof IMobCharm charm) {
                    if (mob.level() instanceof ServerLevel serverLevel) {
                        charm.charmTick(this.getCharm());
                        if (charm.mobShouldUse(serverLevel, mob, this.getCharm())) {
                            charm.mobUse(serverLevel, mob, this.getCharm());
                        }
                    }
                }
            }
        }
    }

    default ItemStack getCharm() {
        return ItemStack.EMPTY;
    }

    default void setCharm(ItemStack itemStack) {

    }

    default void saveCharmData(ValueOutput output) {
        ItemStack charm = this.getCharm();
        if (!charm.isEmpty()) {
            output.store("CharmItem", ItemStack.CODEC, charm);
        }
    }

    default void readCharmData(ValueInput input) {
        this.setCharm(LegacySaveData.readItem(input, "CharmItem"));
    }
}
