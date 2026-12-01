package com.Polarice3.Goety.client;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.network.EntityUpdatePacket;
import com.Polarice3.Goety.common.capabilities.lichdom.LichUpdatePacket;
import com.Polarice3.Goety.common.capabilities.misc.MiscCapUpdatePacket;
import com.Polarice3.Goety.common.network.server.SAddBrewParticlesPacket;
import com.Polarice3.Goety.common.network.server.SApostleSmitePacket;
import com.Polarice3.Goety.common.capabilities.soulenergy.SEUpdatePacket;
import com.Polarice3.Goety.common.network.server.SFocusCooldownPacket;
import com.Polarice3.Goety.common.network.server.SFocusSpecificCooldownPacket;
import com.Polarice3.Goety.common.network.server.SFungusExplosionPacket;
import com.Polarice3.Goety.common.network.server.SInstaLookAtPacket;
import com.Polarice3.Goety.common.network.server.SInstaLookPacket;
import com.Polarice3.Goety.common.network.server.SLightningBoltPacket;
import com.Polarice3.Goety.common.network.server.SLightningPacket;
import com.Polarice3.Goety.common.network.server.SLootingExplosionPacket;
import com.Polarice3.Goety.common.network.server.SPlayEffectLoopSoundPacket;
import com.Polarice3.Goety.common.network.server.SPlayEntitySoundPacket;
import com.Polarice3.Goety.common.network.server.SPlayFollowSoundPacket;
import com.Polarice3.Goety.common.network.server.SPlayLoopSoundPacket;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.common.network.server.SPlayWorldSoundPacket;
import com.Polarice3.Goety.common.network.server.SPlayerRotationPacket;
import com.Polarice3.Goety.common.network.server.SPurifyEffectPacket;
import com.Polarice3.Goety.common.network.server.SRCGlowPacket;
import com.Polarice3.Goety.common.network.server.SRemoveEffectPacket;
import com.Polarice3.Goety.common.network.server.SRepositionPacket;
import com.Polarice3.Goety.common.network.server.SSetPlayerOwnerPacket;
import com.Polarice3.Goety.common.network.server.SSoulChangePacket;
import com.Polarice3.Goety.common.network.server.SSoulExplodePacket;
import com.Polarice3.Goety.common.network.server.SStaffParticlePacket;
import com.Polarice3.Goety.common.network.server.STentacleRangePacket;
import com.Polarice3.Goety.common.network.server.SThunderBoltPacket;
import com.Polarice3.Goety.common.network.server.SUpdateBossBar;
import com.Polarice3.Goety.common.network.server.TotemDeathPacket;
import com.Polarice3.Goety.common.capabilities.witchbarter.WBUpdatePacket;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

@EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public class ClientPayloadHandlers {
    @SubscribeEvent
    public static void registerPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        event.register(EntityUpdatePacket.TYPE, EntityUpdatePacket.ClientHandler::consume);
        event.register(SEUpdatePacket.TYPE, SEUpdatePacket.ClientHandler::consume);
        event.register(LichUpdatePacket.TYPE, LichUpdatePacket.ClientHandler::consume);
        event.register(MiscCapUpdatePacket.TYPE, MiscCapUpdatePacket.ClientHandler::consume);
        event.register(TotemDeathPacket.TYPE, TotemDeathPacket.ClientHandler::consume);
        event.register(SPlayPlayerSoundPacket.TYPE, SPlayPlayerSoundPacket.ClientHandler::consume);
        event.register(SPlayWorldSoundPacket.TYPE, SPlayWorldSoundPacket.ClientHandler::consume);
        event.register(SPlayEntitySoundPacket.TYPE, SPlayEntitySoundPacket.ClientHandler::consume);
        event.register(SPlayFollowSoundPacket.TYPE, SPlayFollowSoundPacket.ClientHandler::consume);
        event.register(SPlayLoopSoundPacket.TYPE, SPlayLoopSoundPacket.ClientHandler::consume);
        event.register(SPlayEffectLoopSoundPacket.TYPE, SPlayEffectLoopSoundPacket.ClientHandler::consume);
        event.register(SFungusExplosionPacket.TYPE, SFungusExplosionPacket.ClientHandler::consume);
        event.register(SLootingExplosionPacket.TYPE, SLootingExplosionPacket.ClientHandler::consume);
        event.register(SApostleSmitePacket.TYPE, SApostleSmitePacket.ClientHandler::consume);
        event.register(SRCGlowPacket.TYPE, SRCGlowPacket.ClientHandler::consume);
        event.register(STentacleRangePacket.TYPE, STentacleRangePacket.ClientHandler::consume);
        event.register(SSoulExplodePacket.TYPE, SSoulExplodePacket.ClientHandler::consume);
        event.register(SAddBrewParticlesPacket.TYPE, SAddBrewParticlesPacket.ClientHandler::consume);
        event.register(SLightningPacket.TYPE, SLightningPacket.ClientHandler::consume);
        event.register(SThunderBoltPacket.TYPE, SThunderBoltPacket.ClientHandler::consume);
        event.register(SLightningBoltPacket.TYPE, SLightningBoltPacket.ClientHandler::consume);
        event.register(SSetPlayerOwnerPacket.TYPE, SSetPlayerOwnerPacket.ClientHandler::consume);
        event.register(SUpdateBossBar.TYPE, SUpdateBossBar.ClientHandler::consume);
        event.register(SFocusCooldownPacket.TYPE, SFocusCooldownPacket.ClientHandler::consume);
        event.register(SFocusSpecificCooldownPacket.TYPE, SFocusSpecificCooldownPacket.ClientHandler::consume);
        event.register(SRemoveEffectPacket.TYPE, SRemoveEffectPacket.ClientHandler::consume);
        event.register(SPurifyEffectPacket.TYPE, SPurifyEffectPacket.ClientHandler::consume);
        event.register(SPlayerRotationPacket.TYPE, SPlayerRotationPacket.ClientHandler::consume);
        event.register(SRepositionPacket.TYPE, SRepositionPacket.ClientHandler::consume);
        event.register(SInstaLookPacket.TYPE, SInstaLookPacket.ClientHandler::consume);
        event.register(SInstaLookAtPacket.TYPE, SInstaLookAtPacket.ClientHandler::consume);
        event.register(WBUpdatePacket.TYPE, WBUpdatePacket.ClientHandler::consume);
        event.register(SStaffParticlePacket.TYPE, SStaffParticlePacket.ClientHandler::consume);
        event.register(SSoulChangePacket.TYPE, SSoulChangePacket.ClientHandler::consume);
    }
}
