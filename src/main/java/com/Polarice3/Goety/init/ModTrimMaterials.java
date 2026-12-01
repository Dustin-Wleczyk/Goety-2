package com.Polarice3.Goety.init;

import com.Polarice3.Goety.Goety;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.trim.TrimMaterial;

public final class ModTrimMaterials {
    public static final ResourceKey<TrimMaterial> CURSED = key("cursed");
    public static final ResourceKey<TrimMaterial> DARK = key("dark");
    public static final ResourceKey<TrimMaterial> ECTO = key("ecto");
    public static final ResourceKey<TrimMaterial> JADE = key("jade");

    private ModTrimMaterials() {
    }

    public static void bootstrap(BootstrapContext<TrimMaterial> context) {
        register(context, CURSED, 0x1C303A);
        register(context, DARK, 0x1F1F1F);
        register(context, ECTO, 0x00C2D6);
        register(context, JADE, 0x00FA68);
    }

    private static ResourceKey<TrimMaterial> key(String name) {
        return ResourceKey.create(Registries.TRIM_MATERIAL, Goety.location(name));
    }

    private static void register(BootstrapContext<TrimMaterial> context, ResourceKey<TrimMaterial> key, int color) {
        var id = key.identifier();
        var description = Component.translatable(id.toLanguageKey("trim_material")).withStyle(Style.EMPTY.withColor(color));
        context.register(key, new TrimMaterial(id.withPrefix("trim/"), description));
    }
}
