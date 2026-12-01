package com.Polarice3.Goety.data;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.PlushieBlock;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.magic.MagicFocus;
import com.Polarice3.Goety.init.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public class ModItemTagsProvider extends TagsProvider<Item> {

    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, Registries.ITEM, provider, Goety.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider p_255894_) {
        this.tag(ModTags.Items.WANDS).add(ModItems.DARK_WAND.getKey())
                .addTag(ModTags.Items.STAFFS).replace(false);
        this.tag(ModTags.Items.STAFFS).add(ModItems.NECRO_STAFF.getKey(),
                ModItems.NAMELESS_STAFF.getKey(),
                ModItems.OMINOUS_STAFF.getKey(),
                ModItems.FROST_STAFF.getKey(),
                ModItems.WILD_STAFF.getKey(),
                ModItems.WIND_STAFF.getKey(),
                ModItems.STORM_STAFF.getKey(),
                ModItems.GEO_STAFF.getKey(),
                ModItems.ABYSS_STAFF.getKey(),
                ModItems.VOID_STAFF.getKey(),
                ModItems.NETHER_STAFF.getKey()).replace(false);
        this.tag(ModTags.Items.ROBES).add(ModItems.DARK_ROBE.getKey(),
                ModItems.DARK_ROBE_FANCY.getKey(),
                ModItems.GRAND_ROBE.getKey(),
                ModItems.ILLUSION_ROBE.getKey(),
                ModItems.ILLUSION_ROBE_MIRROR.getKey(),
                ModItems.GEO_ROBE.getKey(),
                ModItems.FROST_ROBE.getKey(),
                ModItems.FROST_ROBE_CRYO.getKey(),
                ModItems.WIND_ROBE.getKey(),
                ModItems.STORM_ROBE.getKey(),
                ModItems.WILD_ROBE.getKey(),
                ModItems.ABYSS_ROBE.getKey(),
                ModItems.VOID_ROBE.getKey(),
                ModItems.WITCH_ROBE.getKey(),
                ModItems.WITCH_ROBE_HEDGE.getKey(),
                ModItems.WARLOCK_ROBE.getKey(),
                ModItems.WARLOCK_ROBE_DARK.getKey(),
                ModItems.NETHER_ROBE.getKey(),
                ModItems.NETHER_ROBE_WARPED.getKey(),
                ModItems.UNHOLY_ROBE.getKey()).replace(false);
        this.tag(ModTags.Items.CAPES).add(ModItems.NECRO_CAPE.getKey(),
                ModItems.NAMELESS_CAPE.getKey()).replace(false);
        this.tag(ModTags.Items.CROWNS).add(ModItems.NECRO_CROWN.getKey(),
                ModItems.NAMELESS_CROWN.getKey(),
                ModItems.FROST_CROWN.getKey(),
                ModItems.WIND_CROWN.getKey(),
                ModItems.STORM_CROWN.getKey(),
                ModItems.WILD_CROWN.getKey(),
                ModItems.ABYSS_CROWN.getKey(),
                ModItems.VOID_CROWN.getKey(),
                ModItems.NETHER_CROWN.getKey(),
                ModItems.DARK_HAT.getKey(),
                ModItems.DARK_CROWN.getKey(),
                ModItems.GRAND_TURBAN.getKey(),
                ModItems.UNHOLY_HAT.getKey(),
                ModItems.UNHOLY_HAT_HALO.getKey()).replace(false);
        Collection<Item> focuses = new ArrayList<>();
        Collection<Item> plushie = new ArrayList<>();
        ModItems.ITEMS.getEntries().stream().map(DeferredHolder::get).forEach(item ->
        {
            if (item instanceof MagicFocus){
                focuses.add(item);
            }
            if (item instanceof BlockItem item1 && item1.getBlock() instanceof PlushieBlock) {
                plushie.add(item);
            }
        });
        if (!focuses.isEmpty()){
            for (Item item : focuses){
                this.tag(ModTags.Items.FOCUSES).add(item.builtInRegistryHolder().key()).replace(false);
            }
        }
        if (!plushie.isEmpty()){
            for (Item item : plushie){
                this.tag(ModTags.Items.PLUSHIE).add(item.builtInRegistryHolder().key()).replace(false);
            }
        }
    }
}
