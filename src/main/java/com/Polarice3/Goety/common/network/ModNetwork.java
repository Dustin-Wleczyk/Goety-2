package com.Polarice3.Goety.common.network;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.capabilities.lichdom.LichUpdatePacket;
import com.Polarice3.Goety.common.capabilities.misc.MiscCapUpdatePacket;
import com.Polarice3.Goety.common.capabilities.soulenergy.SEUpdatePacket;
import com.Polarice3.Goety.common.capabilities.witchbarter.WBUpdatePacket;
import com.Polarice3.Goety.common.network.client.CActivateCurioKeyPacket;
import com.Polarice3.Goety.common.network.client.CAddCatalystKeyPacket;
import com.Polarice3.Goety.common.network.client.CAddWitchFuelKeyPacket;
import com.Polarice3.Goety.common.network.client.CAutoRideablePacket;
import com.Polarice3.Goety.common.network.client.CBagKeyPacket;
import com.Polarice3.Goety.common.network.client.CBeamPacket;
import com.Polarice3.Goety.common.network.client.CBoEStrikePacket;
import com.Polarice3.Goety.common.network.client.CBroomCollisionPacket;
import com.Polarice3.Goety.common.network.client.CDismissServantsPacket;
import com.Polarice3.Goety.common.network.client.CExtractPotionKeyPacket;
import com.Polarice3.Goety.common.network.client.CLichKissPacket;
import com.Polarice3.Goety.common.network.client.CMagnetPacket;
import com.Polarice3.Goety.common.network.client.CMultiJumpPacket;
import com.Polarice3.Goety.common.network.client.CPrisonerMinePacket;
import com.Polarice3.Goety.common.network.client.CRavagerRoarPacket;
import com.Polarice3.Goety.common.network.client.CScytheStrikePacket;
import com.Polarice3.Goety.common.network.client.CSelectTesseractServantPacket;
import com.Polarice3.Goety.common.network.client.CSetDeltaMovement;
import com.Polarice3.Goety.common.network.client.CSetLichMode;
import com.Polarice3.Goety.common.network.client.CSetLichNightVisionMode;
import com.Polarice3.Goety.common.network.client.CStopAttackPacket;
import com.Polarice3.Goety.common.network.client.CTargetPlayerPacket;
import com.Polarice3.Goety.common.network.client.CTramplerPacket;
import com.Polarice3.Goety.common.network.client.CWandKeyPacket;
import com.Polarice3.Goety.common.network.client.CWitchRobePacket;
import com.Polarice3.Goety.common.network.client.brew.CBrewBagKeyPacket;
import com.Polarice3.Goety.common.network.client.brew.CThrowBrewKeyPacket;
import com.Polarice3.Goety.common.network.client.focus.CAddFocusToBagPacket;
import com.Polarice3.Goety.common.network.client.focus.CAddFocusToInventoryPacket;
import com.Polarice3.Goety.common.network.client.focus.CSwapFocusPacket;
import com.Polarice3.Goety.common.network.client.focus.CSwapFocusTwoPacket;
import com.Polarice3.Goety.common.network.server.SAddBrewParticlesPacket;
import com.Polarice3.Goety.common.network.server.SApostleSmitePacket;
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
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = Goety.MOD_ID)
public class ModNetwork {
    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1.0");
        registrar.playToClient(EntityUpdatePacket.TYPE, EntityUpdatePacket.CODEC);
        registrar.playToClient(SEUpdatePacket.TYPE, SEUpdatePacket.CODEC);
        registrar.playToClient(LichUpdatePacket.TYPE, LichUpdatePacket.CODEC);
        registrar.playToClient(MiscCapUpdatePacket.TYPE, MiscCapUpdatePacket.CODEC);
        registrar.playToServer(CWandKeyPacket.TYPE, CWandKeyPacket.CODEC, CWandKeyPacket::consume);
        registrar.playToServer(CBagKeyPacket.TYPE, CBagKeyPacket.CODEC, CBagKeyPacket::consume);
        registrar.playToServer(CStopAttackPacket.TYPE, CStopAttackPacket.CODEC, CStopAttackPacket::consume);
        registrar.playToServer(CWitchRobePacket.TYPE, CWitchRobePacket.CODEC, CWitchRobePacket::consume);
        registrar.playToServer(CAddWitchFuelKeyPacket.TYPE, CAddWitchFuelKeyPacket.CODEC, CAddWitchFuelKeyPacket::consume);
        registrar.playToServer(CAddCatalystKeyPacket.TYPE, CAddCatalystKeyPacket.CODEC, CAddCatalystKeyPacket::consume);
        registrar.playToServer(CExtractPotionKeyPacket.TYPE, CExtractPotionKeyPacket.CODEC, CExtractPotionKeyPacket::consume);
        registrar.playToServer(CRavagerRoarPacket.TYPE, CRavagerRoarPacket.CODEC, CRavagerRoarPacket::consume);
        registrar.playToServer(CAutoRideablePacket.TYPE, CAutoRideablePacket.CODEC, CAutoRideablePacket::consume);
        registrar.playToServer(CScytheStrikePacket.TYPE, CScytheStrikePacket.CODEC, CScytheStrikePacket::consume);
        registrar.playToServer(CBoEStrikePacket.TYPE, CBoEStrikePacket.CODEC, CBoEStrikePacket::consume);
        registrar.playToServer(CLichKissPacket.TYPE, CLichKissPacket.CODEC, CLichKissPacket::consume);
        registrar.playToServer(CMagnetPacket.TYPE, CMagnetPacket.CODEC, CMagnetPacket::consume);
        registrar.playToServer(CSetLichMode.TYPE, CSetLichMode.CODEC, CSetLichMode::consume);
        registrar.playToServer(CSetLichNightVisionMode.TYPE, CSetLichNightVisionMode.CODEC, CSetLichNightVisionMode::consume);
        registrar.playToServer(CBeamPacket.TYPE, CBeamPacket.CODEC, CBeamPacket::consume);
        registrar.playToServer(CTargetPlayerPacket.TYPE, CTargetPlayerPacket.CODEC, CTargetPlayerPacket::consume);
        registrar.playToServer(CSwapFocusPacket.TYPE, CSwapFocusPacket.CODEC, CSwapFocusPacket::consume);
        registrar.playToServer(CSwapFocusTwoPacket.TYPE, CSwapFocusTwoPacket.CODEC, CSwapFocusTwoPacket::consume);
        registrar.playToServer(CAddFocusToBagPacket.TYPE, CAddFocusToBagPacket.CODEC, CAddFocusToBagPacket::consume);
        registrar.playToServer(CAddFocusToInventoryPacket.TYPE, CAddFocusToInventoryPacket.CODEC, CAddFocusToInventoryPacket::consume);
        registrar.playToServer(CBrewBagKeyPacket.TYPE, CBrewBagKeyPacket.CODEC, CBrewBagKeyPacket::consume);
        registrar.playToServer(CThrowBrewKeyPacket.TYPE, CThrowBrewKeyPacket.CODEC, CThrowBrewKeyPacket::consume);
        registrar.playToServer(CSelectTesseractServantPacket.TYPE, CSelectTesseractServantPacket.CODEC, CSelectTesseractServantPacket::consume);
        registrar.playToServer(CMultiJumpPacket.TYPE, CMultiJumpPacket.CODEC, CMultiJumpPacket::consume);
        registrar.playToServer(CSetDeltaMovement.TYPE, CSetDeltaMovement.CODEC, CSetDeltaMovement::consume);
        registrar.playToServer(CTramplerPacket.TYPE, CTramplerPacket.CODEC, CTramplerPacket::consume);
        registrar.playToServer(CPrisonerMinePacket.TYPE, CPrisonerMinePacket.CODEC, CPrisonerMinePacket::consume);
        registrar.playToServer(CActivateCurioKeyPacket.TYPE, CActivateCurioKeyPacket.CODEC, CActivateCurioKeyPacket::consume);
        registrar.playToServer(CDismissServantsPacket.TYPE, CDismissServantsPacket.CODEC, CDismissServantsPacket::consume);
        registrar.playToServer(CBroomCollisionPacket.TYPE, CBroomCollisionPacket.CODEC, CBroomCollisionPacket::consume);
        registrar.playToClient(TotemDeathPacket.TYPE, TotemDeathPacket.CODEC);
        registrar.playToClient(SPlayPlayerSoundPacket.TYPE, SPlayPlayerSoundPacket.CODEC);
        registrar.playToClient(SPlayWorldSoundPacket.TYPE, SPlayWorldSoundPacket.CODEC);
        registrar.playToClient(SPlayEntitySoundPacket.TYPE, SPlayEntitySoundPacket.CODEC);
        registrar.playToClient(SPlayFollowSoundPacket.TYPE, SPlayFollowSoundPacket.CODEC);
        registrar.playToClient(SPlayLoopSoundPacket.TYPE, SPlayLoopSoundPacket.CODEC);
        registrar.playToClient(SPlayEffectLoopSoundPacket.TYPE, SPlayEffectLoopSoundPacket.CODEC);
        registrar.playToClient(SFungusExplosionPacket.TYPE, SFungusExplosionPacket.CODEC);
        registrar.playToClient(SLootingExplosionPacket.TYPE, SLootingExplosionPacket.CODEC);
        registrar.playToClient(SApostleSmitePacket.TYPE, SApostleSmitePacket.CODEC);
        registrar.playToClient(SRCGlowPacket.TYPE, SRCGlowPacket.CODEC);
        registrar.playToClient(STentacleRangePacket.TYPE, STentacleRangePacket.CODEC);
        registrar.playToClient(SSoulExplodePacket.TYPE, SSoulExplodePacket.CODEC);
        registrar.playToClient(SAddBrewParticlesPacket.TYPE, SAddBrewParticlesPacket.CODEC);
        registrar.playToClient(SLightningPacket.TYPE, SLightningPacket.CODEC);
        registrar.playToClient(SThunderBoltPacket.TYPE, SThunderBoltPacket.CODEC);
        registrar.playToClient(SLightningBoltPacket.TYPE, SLightningBoltPacket.CODEC);
        registrar.playToClient(SSetPlayerOwnerPacket.TYPE, SSetPlayerOwnerPacket.CODEC);
        registrar.playToClient(SUpdateBossBar.TYPE, SUpdateBossBar.CODEC);
        registrar.playToClient(SFocusCooldownPacket.TYPE, SFocusCooldownPacket.CODEC);
        registrar.playToClient(SFocusSpecificCooldownPacket.TYPE, SFocusSpecificCooldownPacket.CODEC);
        registrar.playToClient(SRemoveEffectPacket.TYPE, SRemoveEffectPacket.CODEC);
        registrar.playToClient(SPurifyEffectPacket.TYPE, SPurifyEffectPacket.CODEC);
        registrar.playToClient(SPlayerRotationPacket.TYPE, SPlayerRotationPacket.CODEC);
        registrar.playToClient(SRepositionPacket.TYPE, SRepositionPacket.CODEC);
        registrar.playToClient(SInstaLookPacket.TYPE, SInstaLookPacket.CODEC);
        registrar.playToClient(SInstaLookAtPacket.TYPE, SInstaLookAtPacket.CODEC);
        registrar.playToClient(WBUpdatePacket.TYPE, WBUpdatePacket.CODEC);
        registrar.playToClient(SStaffParticlePacket.TYPE, SStaffParticlePacket.CODEC);
        registrar.playToClient(SSoulChangePacket.TYPE, SSoulChangePacket.CODEC);
    }

    public static void sendTo(Player player, CustomPacketPayload payload) {
        if (player instanceof ServerPlayer serverPlayer) {
            sendToClient(serverPlayer, payload);
        }
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }

    public static void sentToTrackingEntity(Entity entity, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersTrackingEntity(entity, payload);
    }

    public static void sentToTrackingEntityAndPlayer(Entity entity, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, payload);
    }

    public static void sendToALL(CustomPacketPayload payload) {
        PacketDistributor.sendToAllPlayers(payload);
    }

    public static void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }
}
