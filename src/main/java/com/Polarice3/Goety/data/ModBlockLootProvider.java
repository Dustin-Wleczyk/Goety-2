package com.Polarice3.Goety.data;

import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import java.util.Map;
import java.util.LinkedHashMap;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import com.Polarice3.Goety.common.blocks.*;
import com.Polarice3.Goety.common.items.ModItems;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.*;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.ints.UniformGenerator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;

/**
 * Based on @klikli-dev's Block Loot Generator
 */
public class ModBlockLootProvider extends BlockLootSubProvider {
    private final LootItemCondition.Builder pickaxe;
    private final LootItemCondition.Builder shovel;
    private final Map<ResourceKey<LootTable>, LootTable.Builder> tables = new LinkedHashMap<>();

    private static final float[] NORMAL_LEAVES_SAPLING_CHANCES = new float[]{0.05F, 0.0625F, 0.083333336F, 0.1F};
    private static final float[] NORMAL_LEAVES_STICK_CHANCES = new float[]{0.02F, 0.022222223F, 0.025F, 0.033333335F, 0.1F};

    public ModBlockLootProvider(LootTableSubProvider.Context output) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), output);
        var items = output.lookup(Registries.ITEM);
        this.pickaxe = MatchTool.toolMatches(ItemPredicate.Builder.item().of(items, ItemTags.PICKAXES));
        this.shovel = MatchTool.toolMatches(ItemPredicate.Builder.item().of(items, ItemTags.SHOVELS));
    }

    @Override
    public void run() {
        this.generate();
        this.tables.forEach(this.output::accept);
    }

    @Override
    protected void add(Block block, LootTable.Builder table) {
        block.getLootTable().ifPresent(key -> this.tables.put(key, table));
    }

    private static Holder<ContextIntProvider> constant(int value) {
        return Holder.direct(new ConstantValue(value));
    }

    private static Holder<ContextIntProvider> uniform(int minimum, int maximum) {
        return Holder.direct(new UniformGenerator(constant(minimum), constant(maximum)));
    }

    private LootItemCondition.Builder withoutShearsOrSilkTouch() {
        return InvertedLootItemCondition.invert(this.hasShears())
                .and(InvertedLootItemCondition.invert(this.hasSilkTouch()));
    }

    @Override
    protected void generate() {
        Collection<Block> blocks = new ArrayList<>();
        ModBlocks.BLOCKS.getEntries().stream().map(DeferredHolder::get).forEach(block ->
        {
            ModBlocks.BlockLootSetting setting = ModBlocks.BLOCK_LOOT.get(BuiltInRegistries.BLOCK.getKey(block));
            if (setting.lootTableType == ModBlocks.LootTableType.DROP){
                blocks.add(block);
            }
        });
        for (Block block : blocks){
            if (block instanceof DoorBlock){
                this.add(block, createDoorTable(block));
            } else if (block instanceof SlabBlock){
                this.add(block, createSlabItemTable(block));
            } else if (block.defaultBlockState().hasProperty(BlockStateProperties.BED_PART)){
                this.add(block, this.createSinglePropConditionTable(block, BlockStateProperties.BED_PART, BedPart.HEAD));
            } else if (block.defaultBlockState().hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
                this.add(block, bl -> createSinglePropConditionTable(bl, BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
            } else {
                this.dropSelf(block);
            }
        }
        LootItemCondition.Builder lootbuilder = MatchBlock.blockMatches(this.output.lookup(Registries.BLOCK), ModBlocks.SNAP_WARTS.get(), StatePropertiesPredicate.Builder.properties().hasProperty(SnapWartsBlock.AGE, 2));
        LootItemCondition.Builder lootbuilder1 = MatchBlock.blockMatches(this.output.lookup(Registries.BLOCK), ModBlocks.SNAP_WARTS.get(), StatePropertiesPredicate.Builder.properties().hasProperty(SnapWartsBlock.AGE, 1));
        this.add(ModBlocks.SNAP_WARTS.get(), createSnapWartDrops(ModBlocks.SNAP_WARTS.get(), ModItems.SNAP_FUNGUS.get(), ModBlocks.SNAP_WARTS_ITEM.get(), lootbuilder, lootbuilder1));
        LootItemCondition.Builder lootitemcondition$builder1 = MatchBlock.blockMatches(this.output.lookup(Registries.BLOCK), ModBlocks.HENBANE.get(), StatePropertiesPredicate.Builder.properties().hasProperty(HenbaneBlock.AGE, 3));
        this.add(ModBlocks.HENBANE.get(), this.createCropDrops(ModBlocks.HENBANE.get(), ModItems.HENBANE_FLOWER.get(), ModBlocks.HENBANE_SEEDS.get(), lootitemcondition$builder1));
        LootItemCondition.Builder lootitemcondition$builder2 = MatchBlock.blockMatches(this.output.lookup(Registries.BLOCK), ModBlocks.DEADLY_NIGHTSHADE.get(), StatePropertiesPredicate.Builder.properties().hasProperty(NightshadeBlock.AGE, 3));
        this.add(ModBlocks.DEADLY_NIGHTSHADE.get(), this.createCropDrops(ModBlocks.DEADLY_NIGHTSHADE.get(), ModItems.NIGHTSHADE_BLOSSOM.get(), ModBlocks.NIGHTSHADE_SEEDS.get(), lootitemcondition$builder2));
        this.add(ModBlocks.FIRETHORN.get(), (p_249159_) -> {
            return this.applyExplosionDecay(p_249159_, LootTable.lootTable().withPool(LootPool.lootPool().when(MatchBlock.blockMatches(this.output.lookup(Registries.BLOCK), ModBlocks.FIRETHORN.get(), StatePropertiesPredicate.Builder.properties().hasProperty(BlockStateProperties.AGE_3, 3))).add(LootItem.lootTableItem(ModBlocks.FIRETHORN_BERRIES.get())).apply(SetItemCountFunction.setCount(uniform(2, 3))).apply(ApplyBonusCount.addUniformBonusCount(this.output.lookup(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE)))).withPool(LootPool.lootPool().when(MatchBlock.blockMatches(this.output.lookup(Registries.BLOCK), ModBlocks.FIRETHORN.get(), StatePropertiesPredicate.Builder.properties().hasProperty(BlockStateProperties.AGE_3, 2))).add(LootItem.lootTableItem(ModBlocks.FIRETHORN_BERRIES.get())).apply(SetItemCountFunction.setCount(uniform(1, 2))).apply(ApplyBonusCount.addUniformBonusCount(this.output.lookup(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE)))));
        });
        this.add(ModBlocks.COBBLED_DIRT.get(), (block) -> {
           return LootTable.lootTable().withPool(LootPool.lootPool().add(AlternativesEntry.alternatives(
                    LootItem.lootTableItem(ModBlocks.COBBLED_DIRT.get()).when(this.hasSilkTouch()),
                    LootItem.lootTableItem(Items.COBBLESTONE).when(this.pickaxe),
                    LootItem.lootTableItem(Items.DIRT).when(this.shovel),
                    applyExplosionCondition(ModBlocks.COBBLED_DIRT.get(), LootItem.lootTableItem(ModBlocks.COBBLED_DIRT.get())))));
        });
        this.add(ModBlocks.SNOWY_DIRT.get(), (p_124183_) -> createSingleItemTableWithSilkTouch(p_124183_, Blocks.DIRT));
        this.add(ModBlocks.COBBLED_DARK_DIRT.get(), (block) -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().add(AlternativesEntry.alternatives(
                    LootItem.lootTableItem(ModBlocks.COBBLED_DARK_DIRT.get()).when(this.hasSilkTouch()),
                    LootItem.lootTableItem(Items.COBBLESTONE).when(this.pickaxe),
                    LootItem.lootTableItem(ModBlocks.DARK_DIRT.get()).when(this.shovel),
                    applyExplosionCondition(ModBlocks.COBBLED_DARK_DIRT.get(), LootItem.lootTableItem(ModBlocks.COBBLED_DARK_DIRT.get())))));
        });
        this.add(ModBlocks.SNOWY_DARK_DIRT.get(), (p_124183_) -> createSingleItemTableWithSilkTouch(p_124183_, ModBlocks.DARK_DIRT.get()));
        this.add(ModBlocks.FORBIDDEN_GRASS.get(), (p_124183_) -> createSingleItemTableWithSilkTouch(p_124183_, Blocks.DIRT));
        this.add(ModBlocks.END_GROWTH_BLOCK.get(), (p_124183_) -> createSingleItemTableWithSilkTouch(p_124183_, ModBlocks.END_ROCK.get()));
        this.add(ModBlocks.CHORUS_GRASS_BLOCK.get(), (p_124183_) -> createSingleItemTableWithSilkTouch(p_124183_, ModBlocks.COBBLED_END_STONE_BLOCK.get()));
        this.add(ModBlocks.CHORUS_GRASS_DIRT.get(), (p_124183_) -> createSingleItemTableWithSilkTouch(p_124183_, ModBlocks.END_DIRT.get()));
        this.add(ModBlocks.RED_MOSS_SILTSTONE.get(), (p_124183_) -> createSingleItemTableWithSilkTouch(p_124183_, ModBlocks.COBBLED_SILTSTONE_BLOCK.get()));
        this.add(ModBlocks.RED_MOSS_HIGHROCK.get(), (p_124183_) -> createSingleItemTableWithSilkTouch(p_124183_, ModBlocks.HIGHROCK_BLOCK.get()));
        this.add(ModBlocks.RED_MOSS_DIRT.get(), (p_124183_) -> createSingleItemTableWithSilkTouch(p_124183_, Blocks.DIRT));
        this.add(ModBlocks.SPIDER_NEST.get(), (p_124183_) -> createSingleItemTableWithSilkTouch(p_124183_, Items.STRING, uniform(4, 8)));
        this.add(ModBlocks.SMOOTH_SILTSTONE_BLOCK.get(), (p_124183_) -> createSingleItemTableWithSilkTouch(p_124183_, ModBlocks.COBBLED_SILTSTONE_BLOCK.get()));
        this.add(ModBlocks.OMINOUS_STONE_BLOCK.get(), (p_124183_) -> createSingleItemTableWithSilkTouch(p_124183_, ModBlocks.COBBLED_OMINOUS_STONE_BLOCK.get()));
        this.add(ModBlocks.END_STONE_SLATE_BLOCK.get(), (p_124183_) -> createSingleItemTableWithSilkTouch(p_124183_, ModBlocks.COBBLED_END_STONE_BLOCK.get()));
        this.dropOther(ModBlocks.CHORUS_PLANKS_PATH.get(), ModBlocks.CHORUS_PLANKS.get());
        this.dropOther(ModBlocks.COBBLED_OMINOUS_STONE_PATH_BLOCK.get(), ModBlocks.COBBLED_OMINOUS_STONE_BLOCK.get());
        this.dropWhenSilkTouch(ModBlocks.SCULK_RELAY.get());
        this.dropPottedContents(ModBlocks.POTTED_HENBANE.get());
        this.dropPottedContents(ModBlocks.POTTED_DEADLY_NIGHTSHADE.get());
        this.dropPottedContents(ModBlocks.POTTED_SIENNA_GRASS.get());
        this.dropPottedContents(ModBlocks.POTTED_SIENNA_FERN.get());
        this.dropPottedContents(ModBlocks.POTTED_WINDSWEPT_DEAD_BUSH.get());
        this.dropPottedContents(ModBlocks.POTTED_CHORUS_STALK.get());
        this.dropPottedContents(ModBlocks.POTTED_CHORUS_FERN.get());
        this.dropPottedContents(ModBlocks.POTTED_HAUNTED_SAPLING.get());
        this.dropPottedContents(ModBlocks.POTTED_ROTTEN_SAPLING.get());
        this.dropPottedContents(ModBlocks.POTTED_MARSH_SAPLING.get());
        this.dropPottedContents(ModBlocks.POTTED_WINDSWEPT_SAPLING.get());
        this.dropPottedContents(ModBlocks.POTTED_PINE_SAPLING.get());
        this.dropPottedContents(ModBlocks.POTTED_CHORUS_SAPLING.get());
        this.add(ModBlocks.JADE_ORE.get(), (p_124076_) -> {
            return createOreDrop(p_124076_, ModItems.JADE.get());
        });
        this.add(ModBlocks.ROTTEN_LEAVES.get(), (p_124094_) -> {
            return createRottenLeavesDrops(p_124094_, ModBlocks.ROTTEN_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES);
        });
        this.add(ModBlocks.ROTTEN_BOOKSHELF.get(), (p_124233_) -> {
            return createSingleItemTableWithSilkTouch(p_124233_, Items.BOOK, constant(3));
        });
        this.add(ModBlocks.MARSH_LEAVES.get(), (p_124094_) -> {
            return createLeavesDrops(p_124094_, ModBlocks.MARSH_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES);
        });
        this.add(ModBlocks.MARSH_BOOKSHELF.get(), (p_124233_) -> {
            return createSingleItemTableWithSilkTouch(p_124233_, Items.BOOK, constant(3));
        });
        this.add(ModBlocks.WINDSWEPT_LEAVES.get(), (p_124094_) -> {
            return createLeavesDrops(p_124094_, ModBlocks.WINDSWEPT_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES);
        });
        this.add(ModBlocks.WINDSWEPT_BOOKSHELF.get(), (p_124233_) -> {
            return createSingleItemTableWithSilkTouch(p_124233_, Items.BOOK, constant(3));
        });
        this.add(ModBlocks.PINE_LEAVES.get(), (p_124094_) -> {
            return createLeavesDrops(p_124094_, ModBlocks.PINE_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES);
        });
        this.add(ModBlocks.PINE_BOOKSHELF.get(), (p_124233_) -> {
            return createSingleItemTableWithSilkTouch(p_124233_, Items.BOOK, constant(3));
        });
        this.add(ModBlocks.CHORUS_LEAVES.get(), (p_124094_) -> {
            return createChorusLeavesDrops(p_124094_, ModBlocks.CHORUS_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES);
        });
        this.add(ModBlocks.CHORUS_BLOSSOM_LEAVES.get(), (p_124094_) -> {
            return createLeavesDrops(p_124094_, ModBlocks.CHORUS_BLOSSOM_VINES.get(), NORMAL_LEAVES_STICK_CHANCES);
        });
        this.add(ModBlocks.CHORUS_BOOKSHELF.get(), (p_124233_) -> {
            return createSingleItemTableWithSilkTouch(p_124233_, Items.BOOK, constant(3));
        });
        this.add(ModBlocks.CORRUPT_CHORUS_BOOKSHELF.get(), (p_124233_) -> {
            return createSingleItemTableWithSilkTouch(p_124233_, Items.BOOK, constant(3));
        });
        this.add(ModBlocks.CRYPT_BOOKSHELF.get(), (p_124233_) -> {
            return createSingleItemTableWithSilkTouch(p_124233_, Items.BOOK, constant(3));
        });
        this.add(ModBlocks.SKULL_PILE.get(), (p_124233_) -> {
            return createSingleItemTableWithSilkTouch(p_124233_, Items.BONE, uniform(3, 6));
        });
        this.add(ModBlocks.CRYPT_URN.get(), createSilkTouchOnlyTable(ModBlocks.CRYPT_URN.get()));
        this.add(ModBlocks.CRYPT_CHEST.get(), (p_124233_) -> {
            return createSingleItemTableWithSilkTouch(p_124233_, ModBlocks.CRYPT_STONE_BLOCK.get(), uniform(2, 4));
        });
        this.add(ModBlocks.LOFTY_CHEST.get(), (p_124233_) -> {
            return createSingleItemTableWithSilkTouch(p_124233_, Items.OBSIDIAN, uniform(2, 4));
        });
        this.add(ModBlocks.SPIDER_SAC.get(), (p_124233_) -> {
            return createSingleItemTableWithSilkTouch(p_124233_, Items.STRING, uniform(2, 4));
        });
        this.add(ModBlocks.STASH_URN.get(), createSilkTouchOnlyTable(ModBlocks.STASH_URN.get()));
        this.add(ModBlocks.SIENNA_GRASS.get(), this::createGrassDrops);
        this.add(ModBlocks.TALL_SIENNA_GRASS.get(), (p_124233_) -> {
            return createDoublePlantWithSeedDrops(p_124233_, ModBlocks.SIENNA_GRASS.get());
        });
        this.add(ModBlocks.SIENNA_FERN.get(), this::createGrassDrops);
        this.add(ModBlocks.LARGE_SIENNA_FERN.get(), (p_124233_) -> {
            return createDoublePlantWithSeedDrops(p_124233_, ModBlocks.SIENNA_FERN.get());
        });
        this.add(ModBlocks.WINDSWEPT_DEAD_BUSH.get(), (p_249226_) -> {
            return createShearsDispatchTable(p_249226_, this.applyExplosionDecay(p_249226_, LootItem.lootTableItem(Items.STICK).apply(SetItemCountFunction.setCount(uniform(0, 2)))));
        });
        this.add(ModBlocks.SIENNA_VINE.get(), (p_124233_) -> {
            return createShearsOnlyDrop(ModBlocks.SIENNA_VINE.get());
        });
        this.add(ModBlocks.CHORUS_VINE.get(), (p_124233_) -> {
            return createShearsOnlyDrop(ModBlocks.CHORUS_VINE.get());
        });
        this.add(ModBlocks.END_GRASS_SPROUT.get(), (p_124233_) -> {
            return createShearsOnlyDrop(ModBlocks.END_GRASS_SPROUT.get());
        });
        this.add(ModBlocks.END_GRASS.get(), (p_124233_) -> {
            return createShearsOnlyDrop(ModBlocks.END_GRASS.get());
        });
        this.add(ModBlocks.TALL_END_GRASS.get(), (p_124233_) -> {
            return createShearsOnlyDrop(ModBlocks.TALL_END_GRASS.get());
        });
        this.add(ModBlocks.CHORUS_TALL_GRASS.get(), (p_124233_) -> {
            return createShearsOnlyDrop(ModBlocks.CHORUS_TALL_GRASS.get());
        });
        this.add(ModBlocks.CHORUS_FERN_SPROUT.get(), (p_124233_) -> {
            return createShearsOnlyDrop(ModBlocks.CHORUS_FERN_SPROUT.get());
        });
        this.add(ModBlocks.CHORUS_FERN.get(), (p_124233_) -> {
            return createShearsOnlyDrop(ModBlocks.CHORUS_FERN.get());
        });
        this.add(ModBlocks.LARGE_CHORUS_FERN.get(), (p_124233_) -> {
            return createDoublePlantShearsDrop(ModBlocks.LARGE_CHORUS_FERN.get());
        });
        this.addNetherVinesDropTable(ModBlocks.END_GROWTH_VINES.get(), ModBlocks.END_GROWTH_VINES_PLANT.get());
        this.addNetherVinesDropTable(ModBlocks.END_LIMESTONE_GROWTH.get(), ModBlocks.END_LIMESTONE_GROWTH_BASE.get());
        this.add(ModBlocks.VOID_BARREL.get(), this::createVoidBarrelConditionTable);
        this.dropOther(ModBlocks.VOID_CAULDRON.get(), Blocks.CAULDRON.asItem());
        this.dropOther(ModBlocks.END_MUD_CAULDRON.get(), Blocks.CAULDRON.asItem());
        this.dropOther(ModBlocks.END_MINERAL_CAULDRON.get(), Blocks.CAULDRON.asItem());
        this.add(ModBlocks.DETRITUS_DUST.get(), (p_251108_) -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().when(LootItemEntityPropertyCondition.entityPresent(LootContext.EntityTarget.THIS)).add(AlternativesEntry.alternatives(AlternativesEntry.alternatives(LayerBlock.LAYERS.getPossibleValues(), (p_252097_) -> {
                return LootItem.lootTableItem(ModBlocks.DETRITUS_DUST.get()).when(MatchBlock.blockMatches(this.output.lookup(Registries.BLOCK), p_251108_, StatePropertiesPredicate.Builder.properties().hasProperty(LayerBlock.LAYERS, p_252097_))).apply(SetItemCountFunction.setCount(constant(p_252097_)));
            }).when(InvertedLootItemCondition.invert(this.hasSilkTouch())), AlternativesEntry.alternatives(LayerBlock.LAYERS.getPossibleValues(), (p_251216_) -> {
                return p_251216_ == 8 ? LootItem.lootTableItem(ModBlocks.DETRITUS.get()) : LootItem.lootTableItem(ModBlocks.DETRITUS_DUST.get()).apply(SetItemCountFunction.setCount(constant(p_251216_))).when(MatchBlock.blockMatches(this.output.lookup(Registries.BLOCK), p_251108_, StatePropertiesPredicate.Builder.properties().hasProperty(LayerBlock.LAYERS, p_251216_)));
            }))));
        });
        this.add(ModBlocks.END_SOIL_DEBRIS.get(), (p_251108_) -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().when(LootItemEntityPropertyCondition.entityPresent(LootContext.EntityTarget.THIS)).add(AlternativesEntry.alternatives(AlternativesEntry.alternatives(LayerBlock.LAYERS.getPossibleValues(), (p_252097_) -> {
                return LootItem.lootTableItem(ModBlocks.END_SOIL_DEBRIS.get()).when(MatchBlock.blockMatches(this.output.lookup(Registries.BLOCK), p_251108_, StatePropertiesPredicate.Builder.properties().hasProperty(LayerBlock.LAYERS, p_252097_))).apply(SetItemCountFunction.setCount(constant(p_252097_)));
            }).when(InvertedLootItemCondition.invert(this.hasSilkTouch())), AlternativesEntry.alternatives(LayerBlock.LAYERS.getPossibleValues(), (p_251216_) -> {
                return p_251216_ == 8 ? LootItem.lootTableItem(ModBlocks.END_SOIL.get()) : LootItem.lootTableItem(ModBlocks.END_SOIL_DEBRIS.get()).apply(SetItemCountFunction.setCount(constant(p_251216_))).when(MatchBlock.blockMatches(this.output.lookup(Registries.BLOCK), p_251108_, StatePropertiesPredicate.Builder.properties().hasProperty(LayerBlock.LAYERS, p_251216_)));
            }))));
        });
    }

    protected LootTable.Builder createRottenLeavesDrops(Block p_124264_, Block p_124265_, float... p_124266_) {
        return createLeavesDrops(p_124264_, p_124265_, p_124266_).withPool(LootPool.lootPool().setRolls(constant(1)).when(withoutShearsOrSilkTouch()).add(applyExplosionCondition(p_124264_, LootItem.lootTableItem(Items.ROTTEN_FLESH)).when(BonusLevelTableCondition.bonusLevelFlatChance(this.output.lookup(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE), 0.005F, 0.0055555557F, 0.00625F, 0.008333334F, 0.025F))));
    }

    protected LootTable.Builder createChorusLeavesDrops(Block p_250088_, Block p_250731_, float... p_248949_) {
        return createSilkTouchOrShearsDispatchTable(p_250088_, this.applyExplosionCondition(p_250088_, LootItem.lootTableItem(p_250731_)).when(BonusLevelTableCondition.bonusLevelFlatChance(this.output.lookup(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE), p_248949_))).withPool(LootPool.lootPool().setRolls(constant(1)).when(withoutShearsOrSilkTouch()).add(this.applyExplosionDecay(p_250088_, LootItem.lootTableItem(ModBlocks.CHORUS_VINE.get().asItem()).apply(SetItemCountFunction.setCount(uniform(1, 2)))).when(BonusLevelTableCondition.bonusLevelFlatChance(this.output.lookup(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE), NORMAL_LEAVES_STICK_CHANCES))));
    }

    protected LootTable.Builder createSnapWartDrops(Block block, Item drop, Item drop1, LootItemCondition.Builder builder, LootItemCondition.Builder builder1) {
        return applyExplosionDecay(block, LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(drop).when(builder)).add(LootItem.lootTableItem(drop1).when(builder1))));
    }

    protected LootTable.Builder createOreDrop(Block p_124140_, Item p_124141_) {
        return createSilkTouchDispatchTable(p_124140_, applyExplosionDecay(p_124140_, LootItem.lootTableItem(p_124141_).apply(ApplyBonusCount.addOreBonusCount(this.output.lookup(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE)))));
    }

    protected <T extends Comparable<T> & StringRepresentable> LootTable.Builder createVoidBarrelConditionTable(Block p_252154_) {
        return LootTable.lootTable().withPool(this.applyExplosionCondition(p_252154_, LootPool.lootPool().setRolls(constant(1)).add(LootItem.lootTableItem(p_252154_).when(MatchBlock.blockMatches(this.output.lookup(Registries.BLOCK), p_252154_, StatePropertiesPredicate.Builder.properties().hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER).hasProperty(BlockStateProperties.LIT, false))))));
    }
}
