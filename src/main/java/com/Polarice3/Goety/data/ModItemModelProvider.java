package com.Polarice3.Goety.data;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.items.ModSpawnEggItem;
import com.Polarice3.Goety.common.items.ModSpawnEggs;
import com.Polarice3.Goety.common.items.ServantSpawnEggs;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.stream.Stream;

public class ModItemModelProvider extends ModelProvider {
    private static final Identifier SPAWN_EGG_MODEL = Goety.location("item/template_goety_spawn_egg");

    public ModItemModelProvider(PackOutput output) {
        super(output, Goety.MOD_ID);
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return Stream.empty();
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return Stream.concat(ModSpawnEggs.ITEMS.getEntries().stream(), ServantSpawnEggs.ITEMS.getEntries().stream())
                .filter(holder -> holder.value() instanceof ModSpawnEggItem);
    }

    @Override
    protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        getKnownItems().forEach(holder -> {
            ModSpawnEggItem egg = (ModSpawnEggItem) holder.value();
            items.itemModelOutput.accept(egg, ItemModelUtils.tintedModel(SPAWN_EGG_MODEL,
                    ItemModelUtils.constantTint(ARGB.opaque(egg.getColor(0))),
                    ItemModelUtils.constantTint(ARGB.opaque(egg.getColor(1)))));
        });
    }

    @Override
    public String getName() {
        return "Goety spawn egg item models";
    }
}
