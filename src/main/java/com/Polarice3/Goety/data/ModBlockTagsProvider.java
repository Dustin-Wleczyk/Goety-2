package com.Polarice3.Goety.data;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.blocks.PlushieBlock;
import com.Polarice3.Goety.init.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends TagsProvider<Block> {

    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, Registries.BLOCK, provider, Goety.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider p_255894_) {
        Collection<Block> plushie = new ArrayList<>();
        Collection<Block> ominous = new ArrayList<>();
        ModBlocks.BLOCKS.getEntries().stream().map(DeferredHolder::get).forEach(block ->
        {
            if (block instanceof PlushieBlock){
                plushie.add(block);
            }
            if (block.getDescriptionId().contains("ominous_stone")) {
                ominous.add(block);
            }
        });
        if (!plushie.isEmpty()){
            for (Block block : plushie){
                this.tag(ModTags.Blocks.PLUSHIE).add(block.builtInRegistryHolder().key()).replace(false);
            }
        }
        if (!ominous.isEmpty()) {
            ominous.add(ModBlocks.OMINOUS_PYRE.get());
            ominous.add(ModBlocks.OMINOUS_IDOL.get());
            ominous.add(ModBlocks.OMINOUS_DECREE.get());
            ominous.add(ModBlocks.WALL_SHRINE.get());
            ominous.add(ModBlocks.MANDALA.get());
            ominous.add(ModBlocks.OMINOUS_STATUE.get());
            ominous.add(ModBlocks.OMINOUS_BRAZIER_STATUE.get());
            ominous.add(ModBlocks.OMINOUS_SARCOPHAGUS.get());
            for (Block block : ominous){
                this.tag(ModTags.Blocks.OMINOUS_BLOCKS).add(block.builtInRegistryHolder().key()).replace(false);
            }
        }
    }
}
