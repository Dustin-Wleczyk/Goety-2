package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.common.enchantments.EnchantmentSettings;
import com.Polarice3.Goety.common.enchantments.ModEnchantments;
import com.Polarice3.Goety.config.SpellConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceManagerRegistryLoadTask;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Mixin(ResourceManagerRegistryLoadTask.class)
public class EnchantmentRegistryLoadMixin {
    @Redirect(method = "lambda$load$2", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/Resource;knownPackInfo()Ljava/util/Optional;"))
    private Optional<KnownPack> goety$syncConfiguredEntries(Resource resource, FileToIdConverter converter,
                                                            RegistryOps<?> ops, Identifier path, Resource original) {
        Identifier id = converter.fileToId(path);
        // Force the server to transmit the effective record even for clients with the same Goety JAR.
        return EnchantmentSettings.controls(ResourceKey.create(Registries.ENCHANTMENT, id))
                && path.getPath().startsWith("enchantment/") ? Optional.empty() : resource.knownPackInfo();
    }

    @ModifyArg(method = "lambda$load$3", at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/ResourceManagerRegistryLoadTask;registerTags(Ljava/util/Map;)V"), index = 0)
    private <T> Map<TagKey<T>, List<Holder<T>>> goety$configureFocusTrades(Map<TagKey<T>, List<Holder<T>>> tags) {
        if (!tags.containsKey(EnchantmentTags.TRADEABLE) || !SpellConfig.SPEC.isLoaded() || SpellConfig.FocusEnchantsTrades.get()) {
            return tags;
        }
        Set<ResourceKey<?>> focusTrades = Set.of(ModEnchantments.POTENCY, ModEnchantments.RADIUS,
                ModEnchantments.BURNING, ModEnchantments.RANGE, ModEnchantments.ABSORB, ModEnchantments.MAGNET,
                ModEnchantments.DURATION, ModEnchantments.VELOCITY);
        var adjusted = new HashMap<>(tags);
        adjusted.replaceAll((key, holders) -> key.equals(EnchantmentTags.TRADEABLE)
                ? holders.stream().filter(holder -> holder.unwrapKey().filter(focusTrades::contains).isEmpty()).toList()
                : holders);
        return adjusted;
    }
}
