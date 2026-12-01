package com.Polarice3.Goety.data;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.world.structures.ModStructures;
import com.Polarice3.Goety.init.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.concurrent.CompletableFuture;

public class ModStructureTagsProvider extends TagsProvider<Structure> {

    public ModStructureTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, Registries.STRUCTURE, provider, Goety.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider p_255894_) {
        this.tag(ModTags.Structures.WITHER_NECROMANCER_SPAWNS)
                .add(BuiltinStructures.FORTRESS)
                .addOptional(ResourceKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath("betterfortresses", "better_fortresses")))
                .addOptionalTag(TagKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath("morevillagers", "on_fortress_explorer_maps")));
        this.tag(ModTags.Structures.VIZIER_SPAWNS)
                .addTag(StructureTags.ON_WOODLAND_MANSION_MAPS)
                .addOptionalTag(TagKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath("repurposed_structures", "collections/mansions")));
        this.tag(ModTags.Structures.CRONE_SPAWNS).add(ModStructures.BLIGHTED_SHACK_KEY);
        this.tag(ModTags.Structures.SKULL_LORD_SPAWNS).add(ModStructures.CRYPT_KEY);
        this.tag(ModTags.Structures.CRYPT).add(ModStructures.CRYPT_KEY);
        this.tag(ModTags.Structures.NECROMANCER_POWER).addTag(ModTags.Structures.CRYPT).add(ModStructures.GRAVEYARD_KEY);
        this.tag(ModTags.Structures.CAN_SUMMON_BRUTES).add(BuiltinStructures.BASTION_REMNANT);
        this.tag(ModTags.Structures.CAN_SUMMON_WITHER_SKELETONS)
                .add(BuiltinStructures.FORTRESS)
                .addOptional(ResourceKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath("betterfortresses", "better_fortresses")))
                .addOptionalTag(TagKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath("morevillagers", "on_fortress_explorer_maps")));
        this.tag(ModTags.Structures.CAN_SUMMON_BORDER_WRAITHS).addTag(ModTags.Structures.CRYPT);
    }
}
