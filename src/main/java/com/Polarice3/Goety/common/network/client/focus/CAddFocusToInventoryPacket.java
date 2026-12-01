package com.Polarice3.Goety.common.network.client.focus;

import com.Polarice3.Goety.Goety;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;


public class CAddFocusToInventoryPacket implements CustomPacketPayload {
    public static final Type<CAddFocusToInventoryPacket> TYPE = new Type<>(Goety.location("channel/24"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CAddFocusToInventoryPacket> CODEC =
            StreamCodec.ofMember(CAddFocusToInventoryPacket::encode, CAddFocusToInventoryPacket::decode);

    @Override
    public Type<CAddFocusToInventoryPacket> type() {
        return TYPE;
    }

    public CAddFocusToInventoryPacket(){
    }

    public static void encode(CAddFocusToInventoryPacket packet, RegistryFriendlyByteBuf buffer) {
    }

    public static CAddFocusToInventoryPacket decode(RegistryFriendlyByteBuf buffer) {
        return new CAddFocusToInventoryPacket();
    }

    public static void consume(CAddFocusToInventoryPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            Player player = (ServerPlayer) ctx.player();
            if (player != null) {
                ItemStack stack = WandUtil.findFocus(player);
                if (stack.getCount() <= 0) {
                    return;
                }

                ItemStack wand = WandUtil.findWand(player);

                SoulUsingItemHandler wandHandler = SoulUsingItemHandler.get(wand);

                boolean moved = false;

                for (int i = 0; i < player.getInventory().getNonEquipmentItems().size(); ++i) {
                    ItemStack itemStack = player.getInventory().getItem(i);
                    if (itemStack.isEmpty()) {
                        ItemStack focus = wandHandler.extractItem();
                        if (!focus.isEmpty()) {
                            player.getInventory().setItem(i, focus);
                            moved = true;
                        }
                        break;
                    }
                }
                if (moved && player instanceof ServerPlayer serverPlayer){
                    serverPlayer.connection.send(new ClientboundSoundPacket(ModSounds.FOCUS_PICK, SoundSource.PLAYERS, serverPlayer.position().x, serverPlayer.position().y, serverPlayer.position().z, 1.0F, 1.0F, serverPlayer.level().getRandom().nextLong()));
                }
            }
        });
    }
}
