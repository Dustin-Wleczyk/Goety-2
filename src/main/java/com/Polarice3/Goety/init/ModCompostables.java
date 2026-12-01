package com.Polarice3.Goety.init;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.items.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

@EventBusSubscriber(modid = Goety.MOD_ID)
public final class ModCompostables {
    private ModCompostables() {
    }

    @SubscribeEvent
    public static void register(ModifyDefaultComponentsEvent event) {
        register(event, ContextIntProviders.COMPOSTABLE_LOW,
                ModBlocks.END_GROWTH_VINES.get().asItem(),
                ModBlocks.HAUNTED_SAPLING.get().asItem(),
                ModBlocks.WINDSWEPT_SAPLING.get().asItem(),
                ModBlocks.PINE_SAPLING.get().asItem(),
                ModBlocks.WINDSWEPT_LEAVES.get().asItem(),
                ModBlocks.PINE_LEAVES.get().asItem(),
                ModBlocks.CHORUS_VINE.get().asItem(),
                ModBlocks.CHORUS_BLOSSOM_VINES_PRUNED.get().asItem(),
                ModBlocks.SIENNA_GRASS.get().asItem(),
                ModBlocks.SIENNA_FERN.get().asItem(),
                ModBlocks.FIRETHORN_BERRIES.get(),
                ModBlocks.HENBANE_SEEDS.get(),
                ModBlocks.NIGHTSHADE_SEEDS.get());
        register(event, ContextIntProviders.COMPOSTABLE_LOW_MEDIUM,
                ModBlocks.TALL_SIENNA_GRASS.get().asItem(),
                ModBlocks.LARGE_SIENNA_FERN.get().asItem(),
                ModBlocks.SIENNA_VINE.get().asItem());
        register(event, ContextIntProviders.COMPOSTABLE_MEDIUM,
                ModItems.HENBANE_FLOWER.get(),
                ModItems.NIGHTSHADE_BLOSSOM.get(),
                ModItems.SNAP_FUNGUS.get(),
                ModBlocks.ROTTEN_SAPLING.get().asItem(),
                ModBlocks.MARSH_SAPLING.get().asItem(),
                ModBlocks.CHORUS_SAPLING.get().asItem(),
                ModBlocks.CHORUS_SPROUT.get().asItem(),
                ModBlocks.END_GRASS_SPROUT.get().asItem(),
                ModBlocks.CHORUS_FERN_SPROUT.get().asItem(),
                ModBlocks.ROTTEN_LEAVES.get().asItem(),
                ModBlocks.MARSH_LEAVES.get().asItem(),
                ModBlocks.CHORUS_LEAVES.get().asItem(),
                ModBlocks.CHORUS_BLOSSOM_LEAVES.get().asItem(),
                ModBlocks.CHORUS_BLOSSOM_VINES.get().asItem(),
                ModItems.RED_MOSS_GROWTH.get());
        register(event, ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH,
                ModBlocks.CHORUS_STALK.get().asItem(),
                ModBlocks.END_GRASS.get().asItem(),
                ModBlocks.CHORUS_TALL_GRASS.get().asItem(),
                ModBlocks.CHORUS_FERN.get().asItem());
        register(event, ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE,
                ModBlocks.LARGE_CHORUS_STALK.get().asItem(),
                ModBlocks.TALL_END_GRASS.get().asItem(),
                ModBlocks.LARGE_CHORUS_FERN.get().asItem(),
                ModItems.CHORUS_GROWTH.get(),
                ModItems.BLAST_FUNGUS.get(),
                ModItems.BERSERK_FUNGUS.get(),
                ModItems.QUICK_GROWING_SEED.get(),
                ModItems.POISON_QUILL_SEED.get());
    }

    private static void register(ModifyDefaultComponentsEvent event, ResourceKey<ContextIntProvider> layers, ItemLike... items) {
        var compostable = new Compostable(layers);
        for (ItemLike item : items) {
            event.modify(item, (components, registries, targetItem) -> components.set(DataComponents.COMPOSTABLE, compostable));
        }
    }
}
