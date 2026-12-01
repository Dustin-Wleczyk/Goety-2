package com.Polarice3.Goety.common.items.block;

import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.entities.ally.golem.SquallGolem;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.utils.EntityFinder;
import com.Polarice3.Goety.utils.LinkedServantData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.UUID;

public class ResonanceBlockItem extends LinkedServantItem {
    public static final String GOLEM_LIST = "golemList";

    public ResonanceBlockItem(Properties properties) {
        super(ModBlocks.RESONANCE_CRYSTAL.get(), properties, GOLEM_LIST);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (player instanceof ServerPlayer serverPlayer && entity instanceof SquallGolem golem
                && LinkedServantData.read(stack, GOLEM_LIST).size() < 4) {
            setGolems(stack, player, golem);
            ModNetwork.sendTo(serverPlayer, new SPlayPlayerSoundPacket(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F));
        }
        return true;
    }

    public static List<SquallGolem> getGolems(ItemStack stack, Level level) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return List.of();
        }
        return LinkedServantData.read(stack, GOLEM_LIST).stream()
                .map(id -> EntityFinder.getEntityByUuiD(serverLevel, id))
                .filter(SquallGolem.class::isInstance)
                .map(SquallGolem.class::cast)
                .toList();
    }

    public static void setGolems(ItemStack stack, Player player, SquallGolem golem) {
        if (!player.level().isClientSide()) {
            setUUIDs(stack, golem.getUUID());
        }
    }

    public static void removeGolem(ItemStack stack, SquallGolem golem, Level level) {
        if (!level.isClientSide()) {
            LinkedServantData.update(stack, GOLEM_LIST, ids -> ids.remove(golem.getUUID()));
        }
    }

    public static void setUUIDs(ItemStack stack, UUID id) {
        LinkedServantData.update(stack, GOLEM_LIST, ids -> ids.add(id));
    }
}
