package com.Polarice3.Goety.common.network.client.brew;

import com.Polarice3.Goety.Goety;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.common.entities.projectiles.ThrownBrew;
import com.Polarice3.Goety.common.items.brew.ThrowableBrewItem;
import com.Polarice3.Goety.common.items.handler.BrewBagItemHandler;
import com.Polarice3.Goety.utils.BrewUtils;
import com.Polarice3.Goety.utils.CuriosFinder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;


public class CThrowBrewKeyPacket implements CustomPacketPayload {
    public static final Type<CThrowBrewKeyPacket> TYPE = new Type<>(Goety.location("channel/26"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CThrowBrewKeyPacket> CODEC =
            StreamCodec.ofMember(CThrowBrewKeyPacket::encode, CThrowBrewKeyPacket::decode);

    @Override
    public Type<CThrowBrewKeyPacket> type() {
        return TYPE;
    }

    public int chosenBrew;

    public CThrowBrewKeyPacket(int chosenBrew){
        this.chosenBrew = chosenBrew;
    }

    public static void encode(CThrowBrewKeyPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeInt(packet.chosenBrew);
    }

    public static CThrowBrewKeyPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CThrowBrewKeyPacket(buffer.readInt());
    }

    public static void consume(CThrowBrewKeyPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> swapFocus(packet.chosenBrew, (ServerPlayer) ctx.player()));
    }

    public static void swapFocus(int swapSlot, Player player) {
        ItemStack stack = CuriosFinder.findBrewBag(player);
        if (stack.getCount() <= 0) {
            return;
        }

        BrewBagItemHandler bagHandler = BrewBagItemHandler.get(stack);

        if (swapSlot < 1 || swapSlot >= bagHandler.getSlots()) {
            return;
        }
        ItemStack brew = bagHandler.getStackInSlot(swapSlot);
        if (brew.getItem() instanceof ThrowableBrewItem && player.level() instanceof net.minecraft.server.level.ServerLevel level) {
            ItemStack thrown = player.getAbilities().instabuild ? brew.copyWithCount(1) : bagHandler.extractItem(swapSlot, 1);
            if (thrown.isEmpty()) {
                return;
            }
            ThrownBrew thrownBrew = new ThrownBrew(level, player);
            thrownBrew.setItem(thrown);
            float velocity = 0.5F + BrewUtils.getVelocity(thrown);
            thrownBrew.shootFromRotation(player, player.getXRot(), player.getYRot(), -20.0F, velocity, 1.0F);
            if (!level.addFreshEntity(thrownBrew) && !player.getAbilities().instabuild) {
                bagHandler.setStackInSlot(swapSlot, brew);
                return;
            }
            player.awardStat(Stats.ITEM_USED.get(thrown.getItem()));
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.SPLASH_POTION_THROW), SoundSource.PLAYERS, serverPlayer.position().x, serverPlayer.position().y, serverPlayer.position().z, 1.0F, 1.0F, serverPlayer.level().getRandom().nextLong()));
            }
        }
    }
}
