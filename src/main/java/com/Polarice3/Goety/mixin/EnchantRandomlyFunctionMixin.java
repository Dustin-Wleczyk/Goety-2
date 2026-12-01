package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;

@Mixin(EnchantRandomlyFunction.class)
public class EnchantRandomlyFunctionMixin {
    @ModifyArg(method = "run", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Util;getRandomSafe(Ljava/util/List;Lnet/minecraft/util/RandomSource;)Ljava/util/Optional;"), index = 0)
    private List<Holder<Enchantment>> goety$filterEnchants(List<Holder<Enchantment>> enchantments) {
        return enchantments.stream().filter(enchantment -> !enchantment.is(ModEnchantments.NO_RANDOM_BOOKS)).toList();
    }
}
