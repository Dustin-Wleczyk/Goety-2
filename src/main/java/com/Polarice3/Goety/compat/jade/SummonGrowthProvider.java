package com.Polarice3.Goety.compat.jade;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ally.AnimalSummon;
import com.Polarice3.Goety.common.entities.ally.illager.Neollager;
import com.Polarice3.Goety.common.entities.ally.illager.raider.AnimalRaiderServant;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

public enum SummonGrowthProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        int time = accessor.getServerData().getIntOr("GrowingTime", 0);
        if (time > 0) {
            tooltip.add(Component.translatable("jade.mobgrowth.time", IThemeHelper.get().seconds(time, accessor.getLevel().tickRateManager().tickrate())));
        }
    }

    @Override
    public void appendServerData(CompoundTag tag, EntityAccessor accessor) {
        int time = -1;
        Entity entity = accessor.getEntity();
        if (entity instanceof AnimalSummon ageable) {
            time = -ageable.getAge();
        } else if (entity instanceof AnimalRaiderServant ageable) {
            time = -ageable.getAge();
        } else if (entity instanceof Neollager neollager) {
            time = -neollager.getAge();
        }
        if (time > 0) {
            tag.putInt("GrowingTime", time);
        }
    }

    @Override
    public Identifier getUid() {
        return Goety.location("summon_growth");
    }
}
