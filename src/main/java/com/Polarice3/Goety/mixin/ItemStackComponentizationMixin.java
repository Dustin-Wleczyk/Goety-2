package com.Polarice3.Goety.mixin;

import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.ItemStackComponentizationFix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;
import java.util.stream.Stream;

@Mixin(ItemStackComponentizationFix.class)
public abstract class ItemStackComponentizationMixin {
    private static final Set<String> GOETY_SINGLE_SLOT_ITEMS = Set.of(
            "goety:dark_wand", "goety:ominous_staff", "goety:necro_staff", "goety:geo_staff",
            "goety:wind_staff", "goety:storm_staff", "goety:frost_staff", "goety:wild_staff",
            "goety:abyss_staff", "goety:void_staff", "goety:nether_staff", "goety:nameless_staff",
            "goety:eternal_cauldron");

    @Invoker("lambda$makeRule$0")
    private static Dynamic<?> goety$componentize(Dynamic<?> stack) {
        throw new AssertionError();
    }

    @Inject(method = "lambda$makeRule$0", at = @At("RETURN"), cancellable = true)
    private static void goety$copyLegacyInventory(Dynamic<?> input, CallbackInfoReturnable<Dynamic<?>> callback) {
        String item = input.get("id").asString("");
        int slots = switch (item) {
            case "goety:focus_bag", "goety:brew_bag" -> 11;
            case "goety:focus_pack" -> 21;
            default -> GOETY_SINGLE_SLOT_ITEMS.contains(item) ? 1 : 0;
        };
        Dynamic<?> inventory = input.get("ForgeCaps").get("Parent").result().orElse(null);
        if (slots == 0 || inventory == null || inventory.get("Size").asInt(-1) != slots) {
            return;
        }

        Dynamic<?> upgraded = callback.getReturnValue();
        Dynamic<?> components = upgraded.get("components").result().orElse(null);
        if (components == null) {
            components = upgraded.emptyMap();
        }
        if (components.get("minecraft:container").result().isPresent()) {
            return;
        }

        var contents = inventory.get("Items").asStream().flatMap(entry -> {
            int slot = entry.get("Slot").asInt(-1);
            if (slot < 0 || slot >= slots || entry.get("Count").asInt(0) <= 0) {
                return Stream.empty();
            }
            Dynamic<?> nested = goety$componentize(entry.remove("Slot"));
            return Stream.of(entry.emptyMap().set("slot", entry.createInt(slot)).set("item", nested));
        }).toList();
        if (!contents.isEmpty()) {
            components = components.set("minecraft:container", upgraded.createList(contents.stream()));
            callback.setReturnValue(upgraded.set("components", components));
        }
    }
}
