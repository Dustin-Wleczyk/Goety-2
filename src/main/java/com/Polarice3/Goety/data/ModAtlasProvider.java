package com.Polarice3.Goety.data;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.render.block.ModChestRenderer;
import net.minecraft.client.renderer.texture.atlas.sources.SingleFile;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.data.PackOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.AtlasIds;
import java.util.concurrent.CompletableFuture;
import net.neoforged.neoforge.client.data.SpriteSourceProvider;

import java.util.Optional;

/**
 * Based on @TeamTwilight's AtlasGenerator
 */
public class ModAtlasProvider extends SpriteSourceProvider {
    public ModAtlasProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Goety.MOD_ID);
    }

    @Override
    protected void gather() {
        ModChestRenderer.MATERIALS.values().stream().flatMap(e -> e.values().stream()).map(SpriteId::texture)
                .forEach(resourceLocation -> this.atlas(AtlasIds.CHESTS).addSource(new SingleFile(resourceLocation, Optional.empty())));
    }
}
