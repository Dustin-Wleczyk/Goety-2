package com.Polarice3.Goety.compat.jade;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieRavager;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieVillagerServant;
import com.Polarice3.Goety.common.entities.neutral.AbstractZombieVindicator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

public enum ZConvertServantProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
    INSTANCE;

    private ZConvertServantProvider() {
    }

    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        int time = accessor.getServerData().getIntOr("ConversionTime", 0);
        if (time > 0) {
            tooltip.add(Component.translatable("jade.zombieConversion.time",
                    IThemeHelper.get().seconds(time, accessor.getLevel().tickRateManager().tickrate())));
        }
    }

    public void appendServerData(CompoundTag tag, EntityAccessor accessor) {
        int conversionTime = 0;
        if (accessor.getEntity() instanceof ZombieVillagerServant servant) {
            conversionTime = servant.villagerConversionTime;
        } else if (accessor.getEntity() instanceof AbstractZombieVindicator zombie) {
            conversionTime = zombie.villagerConversionTime;
        } else if (accessor.getEntity() instanceof ZombieRavager ravager) {
            conversionTime = ravager.villagerConversionTime;
        }
        if (conversionTime > 0) {
            tag.putInt("ConversionTime", conversionTime);
        }

    }

    public Identifier getUid() {
        return Goety.location("zombie_villager");
    }
}
