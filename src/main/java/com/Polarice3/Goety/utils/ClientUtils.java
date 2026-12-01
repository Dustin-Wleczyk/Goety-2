package com.Polarice3.Goety.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ClientUtils {
    public static PlayerInfo getPlayerInfo(UUID playerId) {
        if (playerId != null) {
            ClientPacketListener listener = Minecraft.getInstance().getConnection();
            if (listener != null) {
                return listener.getPlayerInfo(playerId);
            }
        }
        return null;
    }

    public static Identifier getSkinTextureLocation(UUID uuid, @Nullable PlayerInfo playerInfo) {
        return (playerInfo == null ? DefaultPlayerSkin.get(uuid) : playerInfo.getSkin()).body().texturePath();
    }

    public static String getModelName(UUID uuid, @Nullable PlayerInfo playerInfo) {
        return (playerInfo == null ? DefaultPlayerSkin.get(uuid) : playerInfo.getSkin()).model().getSerializedName();
    }

    @Nullable
    public static Identifier getCloakTextureLocation(@Nullable PlayerInfo playerInfo) {
        return playerInfo == null || playerInfo.getSkin().cape() == null ? null : playerInfo.getSkin().cape().texturePath();
    }

    public static boolean isModelPartShown(byte customization, PlayerModelPart part) {
        return (customization & part.getMask()) == part.getMask();
    }
}
