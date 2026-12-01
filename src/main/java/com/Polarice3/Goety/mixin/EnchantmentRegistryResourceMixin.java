package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.common.enchantments.EnchantmentSettings;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Decoder;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.resources.RegistryLoadTask$PendingRegistration")
public class EnchantmentRegistryResourceMixin {
    @Inject(method = "loadFromResource", at = @At("RETURN"), cancellable = true)
    private static <T> void goety$applyConfiguredLevels(Decoder<T> decoder, RegistryOps<JsonElement> ops,
                                                       ResourceKey<T> key, Resource resource,
                                                       CallbackInfoReturnable<Either<T, Exception>> cir) {
        if (EnchantmentSettings.controls(key)) {
            cir.setReturnValue(cir.getReturnValue().mapLeft(value -> goety$apply(key, value)));
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T goety$apply(ResourceKey<T> key, T value) {
        if (value instanceof Enchantment enchantment) {
            return (T) EnchantmentSettings.apply(key, enchantment);
        }
        return value;
    }
}
