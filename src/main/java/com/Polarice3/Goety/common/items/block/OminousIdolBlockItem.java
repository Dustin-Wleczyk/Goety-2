package com.Polarice3.Goety.common.items.block;

import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.utils.EntityFinder;
import com.Polarice3.Goety.utils.LinkedServantData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class OminousIdolBlockItem extends LinkedServantItem {
    public static final String ILLAGER_LIST = "illagerList";

    public OminousIdolBlockItem(Properties properties) {
        super(ModBlocks.OMINOUS_IDOL.get(), properties, ILLAGER_LIST);
    }

    public static List<RaiderServant> getIllagers(ItemStack stack, Level level) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return List.of();
        }
        return LinkedServantData.read(stack, ILLAGER_LIST).stream()
                .map(id -> EntityFinder.getEntityByUuiD(serverLevel, id))
                .filter(RaiderServant.class::isInstance)
                .map(RaiderServant.class::cast)
                .toList();
    }

    public static void setIllager(ItemStack stack, Player player, RaiderServant servant) {
        if (!player.level().isClientSide()) {
            setUUIDs(stack, servant.getUUID());
        }
    }

    public static void removeIllager(ItemStack stack, RaiderServant servant, Level level) {
        if (!level.isClientSide()) {
            LinkedServantData.update(stack, ILLAGER_LIST, ids -> ids.remove(servant.getUUID()));
        }
    }

    public static void setUUIDs(ItemStack stack, UUID id) {
        LinkedServantData.update(stack, ILLAGER_LIST, ids -> ids.add(id));
    }

    public static void clearUUIDs(ItemStack stack) {
        LinkedServantData.update(stack, ILLAGER_LIST, Collection::clear);
    }
}
