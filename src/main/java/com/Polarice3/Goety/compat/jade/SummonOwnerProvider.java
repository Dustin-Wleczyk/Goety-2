package com.Polarice3.Goety.compat.jade;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.utils.EntityFinder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.neoforged.neoforge.common.UsernameCache;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.UUID;

public enum SummonOwnerProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        accessor.getServerData().getString("OwnerName")
                .ifPresent(name -> tooltip.add(Component.translatable("jade.owner", name)));
    }

    @Override
    public void appendServerData(CompoundTag data, EntityAccessor accessor) {
        Entity entity = accessor.getEntity();
        UUID ownerUUID = null;
        int ownerID = -1;
        if (entity instanceof OwnableEntity ownable) {
            var reference = ownable.getOwnerReference();
            ownerUUID = reference == null ? null : reference.getUUID();
            if (ownable.getOwner() != null) {
                ownerID = ownable.getOwner().getId();
            }
        }
        if (ownerUUID == null){
            if (entity instanceof IOwned owned){
                ownerUUID = owned.getOwnerId();
                ownerID = owned.getOwnerClientId();
            }
        }
        if (ownerUUID != null) {
            String name = UsernameCache.getLastKnownUsername(ownerUUID);
            if (name != null) {
                data.putString("OwnerName", name);
            } else {
                Entity entity1 = EntityFinder.getEntityByUuiD(accessor.getLevel(), ownerUUID);
                if (entity1 == null){
                    entity1 = accessor.getLevel().getEntity(ownerID);
                }
                if (entity1 != null){
                    data.putString("OwnerName", entity1.getDisplayName().getString());
                }
            }
        }
    }

    @Override
    public Identifier getUid() {
        return Goety.location("summon_owner");
    }
}
