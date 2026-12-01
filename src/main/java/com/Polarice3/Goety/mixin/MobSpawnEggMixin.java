package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.common.items.ServantSpawnEggItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

@Mixin(Mob.class)
abstract class MobSpawnEggMixin {
    @Redirect(method = "checkAndHandleImportantInteractions", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/SpawnEggItem;spawnOffspringFromSpawnEgg(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Mob;Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/item/ItemStack;)Ljava/util/Optional;"))
    private Optional<Mob> goety$spawnServantOffspring(Player player, Mob parent, EntityType<? extends Mob> type,
                                                   ServerLevel level, Vec3 position, ItemStack stack) {
        if (stack.getItem() instanceof ServantSpawnEggItem) {
            return ServantSpawnEggItem.spawnOwnedOffspring(player, parent, type, level, position, stack);
        }
        return SpawnEggItem.spawnOffspringFromSpawnEgg(player, parent, type, level, position, stack);
    }
}
