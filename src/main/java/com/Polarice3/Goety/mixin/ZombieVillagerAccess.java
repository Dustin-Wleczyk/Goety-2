package com.Polarice3.Goety.mixin;

import net.minecraft.world.entity.ai.gossip.GossipContainer;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.item.trading.MerchantOffers;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ZombieVillager.class)
public interface ZombieVillagerAccess {
    @Accessor("gossips")
    @Nullable GossipContainer goety$getGossips();

    @Accessor("tradeOffers")
    @Nullable MerchantOffers goety$getTradeOffers();
}
