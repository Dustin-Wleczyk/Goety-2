package com.Polarice3.Goety.common.blocks.entities;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.blocks.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntities {
    public static DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Goety.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ArcaBlockEntity>> ARCA = BLOCK_ENTITY.register("arca",
            () -> new BlockEntityType<>(ArcaBlockEntity::new, ModBlocks.ARCA_BLOCK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CursedInfuserBlockEntity>> CURSED_INFUSER = BLOCK_ENTITY.register("cursed_infuser",
            () -> new BlockEntityType<>(CursedInfuserBlockEntity::new, ModBlocks.CURSED_INFUSER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GrimInfuserBlockEntity>> GRIM_INFUSER = BLOCK_ENTITY.register("grim_infuser",
            () -> new BlockEntityType<>(GrimInfuserBlockEntity::new, ModBlocks.GRIM_INFUSER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CursedCageBlockEntity>> CURSED_CAGE = BLOCK_ENTITY.register("cursed_cage",
            () -> new BlockEntityType<>(CursedCageBlockEntity::new, ModBlocks.CURSED_CAGE_BLOCK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DarkAltarBlockEntity>> DARK_ALTAR = BLOCK_ENTITY.register("dark_altar",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(Supplier::get)
                        .filter(block -> block instanceof DarkAltarBlock)
                        .toArray(Block[]::new);
                return new BlockEntityType<>(DarkAltarBlockEntity::new, blocks);
            }
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PedestalBlockEntity>> PEDESTAL = BLOCK_ENTITY.register("pedestal",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(Supplier::get)
                        .filter(block -> block instanceof PedestalBlock)
                        .toArray(Block[]::new);
                return new BlockEntityType<>(PedestalBlockEntity::new, blocks);
            }
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlinthBlockEntity>> PLINTH = BLOCK_ENTITY.register("plinth",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(Supplier::get)
                        .filter(block -> block instanceof PlinthBlock)
                        .toArray(Block[]::new);
                return new BlockEntityType<>(PlinthBlockEntity::new, blocks);
            }
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoulAbsorberBlockEntity>> SOUL_ABSORBER = BLOCK_ENTITY.register("soul_absorber",
            () -> new BlockEntityType<>(SoulAbsorberBlockEntity::new, ModBlocks.SOUL_ABSORBER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoulMenderBlockEntity>> SOUL_MENDER = BLOCK_ENTITY.register("soul_mender",
            () -> new BlockEntityType<>(SoulMenderBlockEntity::new, ModBlocks.SOUL_MENDER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IceBouquetTrapBlockEntity>> ICE_BOUQUET_TRAP = BLOCK_ENTITY.register("ice_bouquet_trap",
            () -> new BlockEntityType<>(IceBouquetTrapBlockEntity::new, ModBlocks.ICE_BOUQUET_TRAP.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WindBlowerBlockEntity>> WIND_BLOWER = BLOCK_ENTITY.register("wind_blower",
            () -> new BlockEntityType<>(WindBlowerBlockEntity::new, ModBlocks.WIND_BLOWER.get(), ModBlocks.MARBLE_WIND_BLOWER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ResonanceCrystalBlockEntity>> RESONANCE_CRYSTAL = BLOCK_ENTITY.register("resonance_crystal",
            () -> new BlockEntityType<>(ResonanceCrystalBlockEntity::new, ModBlocks.RESONANCE_CRYSTAL.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SculkDevourerBlockEntity>> SCULK_DEVOURER = BLOCK_ENTITY.register("sculk_devourer",
            () -> new BlockEntityType<>(SculkDevourerBlockEntity::new, ModBlocks.SCULK_DEVOURER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SculkConverterBlockEntity>> SCULK_CONVERTER = BLOCK_ENTITY.register("sculk_converter",
            () -> new BlockEntityType<>(SculkConverterBlockEntity::new, ModBlocks.SCULK_CONVERTER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SculkGrowerBlockEntity>> SCULK_GROWER = BLOCK_ENTITY.register("sculk_grower",
            () -> new BlockEntityType<>(SculkGrowerBlockEntity::new, ModBlocks.SCULK_GROWER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ForbiddenGrassBlockEntity>> FORBIDDEN_GRASS = BLOCK_ENTITY.register("forbidden_grass",
            () -> new BlockEntityType<>(ForbiddenGrassBlockEntity::new, ModBlocks.FORBIDDEN_GRASS.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HookBellBlockEntity>> HOOK_BELL = BLOCK_ENTITY.register("hook_bell",
            () -> new BlockEntityType<>(HookBellBlockEntity::new, ModBlocks.HOOK_BELL.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShriekObeliskBlockEntity>> SHRIEKING_OBELISK = BLOCK_ENTITY.register("shriek_obelisk",
            () -> new BlockEntityType<>(ShriekObeliskBlockEntity::new, ModBlocks.SHRIEKING_OBELISK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NecroBrazierBlockEntity>> NECRO_BRAZIER = BLOCK_ENTITY.register("necro_brazier",
            () -> new BlockEntityType<>(NecroBrazierBlockEntity::new, ModBlocks.NECRO_BRAZIER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AnimatorBlockEntity>> ANIMATOR = BLOCK_ENTITY.register("animator",
            () -> new BlockEntityType<>(AnimatorBlockEntity::new, ModBlocks.ANIMATOR.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SealerBlockEntity>> SEALER = BLOCK_ENTITY.register("sealer",
            () -> new BlockEntityType<>(SealerBlockEntity::new, ModBlocks.SEALER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlackCrystalBlockEntity>> BLACK_CRYSTAL = BLOCK_ENTITY.register("black_crystal",
            () -> new BlockEntityType<>(BlackCrystalBlockEntity::new, ModBlocks.BLACK_CRYSTAL.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoulCandlestickBlockEntity>> SOUL_CANDLESTICK = BLOCK_ENTITY.register("soul_candlestick",
            () -> new BlockEntityType<>(SoulCandlestickBlockEntity::new, ModBlocks.SOUL_CANDLESTICK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NecroticCandlestickBlockEntity>> NECROTIC_CANDLESTICK = BLOCK_ENTITY.register("necrotic_candlestick",
            () -> new BlockEntityType<>(NecroticCandlestickBlockEntity::new, ModBlocks.NECROTIC_GOLD_CANDLESTICK.get(), ModBlocks.WALL_NECROTIC_GOLD_CANDLESTICK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BrewCauldronBlockEntity>> BREWING_CAULDRON = BLOCK_ENTITY.register("witch_cauldron",
            () -> new BlockEntityType<>(BrewCauldronBlockEntity::new, ModBlocks.BREWING_CAULDRON.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HauntedMirrorBlockEntity>> HAUNTED_MIRROR = BLOCK_ENTITY.register("haunted_mirror",
            () -> new BlockEntityType<>(HauntedMirrorBlockEntity::new, ModBlocks.HAUNTED_MIRROR.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HauntedJugBlockEntity>> HAUNTED_JUG = BLOCK_ENTITY.register("haunted_jug",
            () -> new BlockEntityType<>(HauntedJugBlockEntity::new, ModBlocks.HAUNTED_JUG.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpiderNestBlockEntity>> SPIDER_NEST = BLOCK_ENTITY.register("spider_nest",
            () -> new BlockEntityType<>(SpiderNestBlockEntity::new, ModBlocks.SPIDER_NEST.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GravestoneBlockEntity>> SHADE_GRAVESTONE = BLOCK_ENTITY.register("shade_gravestone",
            () -> new BlockEntityType<>(GravestoneBlockEntity::new, ModBlocks.SHADE_GRAVESTONE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OssuaryBlockEntity>> SHADE_OSSUARY = BLOCK_ENTITY.register("shade_ossuary",
            () -> new BlockEntityType<>(OssuaryBlockEntity::new, ModBlocks.SHADE_OSSUARY.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlazingCageBlockEntity>> BLAZING_CAGE = BLOCK_ENTITY.register("blazing_cage",
            () -> new BlockEntityType<>(BlazingCageBlockEntity::new, ModBlocks.BLAZING_CAGE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OminousPyreBlockEntity>> OMINOUS_PYRE = BLOCK_ENTITY.register("ominous_pyre",
            () -> new BlockEntityType<>(OminousPyreBlockEntity::new, ModBlocks.OMINOUS_PYRE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OminousIdolBlockEntity>> OMINOUS_IDOL = BLOCK_ENTITY.register("ominous_idol",
            () -> new BlockEntityType<>(OminousIdolBlockEntity::new, ModBlocks.OMINOUS_IDOL.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OminousDecreeBlockEntity>> OMINOUS_DECREE = BLOCK_ENTITY.register("ominous_decree",
            () -> new BlockEntityType<>(OminousDecreeBlockEntity::new, ModBlocks.OMINOUS_DECREE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PithosBlockEntity>> PITHOS = BLOCK_ENTITY.register("pithos",
            () -> new BlockEntityType<>(PithosBlockEntity::new, ModBlocks.PITHOS.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpiderMotherDenBlockEntity>> SPIDER_MOTHER_DEN = BLOCK_ENTITY.register("spider_mother_den",
            () -> new BlockEntityType<>(SpiderMotherDenBlockEntity::new, ModBlocks.SPIDER_MOTHER_DEN.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidSpawnerBlockEntity>> VOID_SPAWNER = BLOCK_ENTITY.register("void_spawner",
            () -> new BlockEntityType<>(VoidSpawnerBlockEntity::new, true, ModBlocks.VOID_SPAWNER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidVaultBlockEntity>> VOID_VAULT = BLOCK_ENTITY.register("void_vault",
            () -> new BlockEntityType<>(VoidVaultBlockEntity::new, ModBlocks.VOID_VAULT.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidFrameBlockEntity>> VOID_FRAME = BLOCK_ENTITY.register("void_frame",
            () -> new BlockEntityType<>(VoidFrameBlockEntity::new, ModBlocks.VOID_FRAME.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidShrineBlockEntity>> VOID_SHRINE = BLOCK_ENTITY.register("void_shrine",
            () -> new BlockEntityType<>(VoidShrineBlockEntity::new, ModBlocks.VOID_SHRINE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<UrnBlockEntity>> URN = BLOCK_ENTITY.register("crypt_urn",
            () -> new BlockEntityType<>(UrnBlockEntity::new, ModBlocks.CRYPT_URN.get(), ModBlocks.STASH_URN.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpiderSacBlockEntity>> SPIDER_SAC = BLOCK_ENTITY.register("spider_sac",
            () -> new BlockEntityType<>(SpiderSacBlockEntity::new, ModBlocks.SPIDER_SAC.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HoleBlockEntity>> HOLE = BLOCK_ENTITY.register("hole",
            () -> new BlockEntityType<>(HoleBlockEntity::new, ModBlocks.HOLE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PartLiquidBlockEntity>> PART_LIQUID = BLOCK_ENTITY.register("part_liquid",
            () -> new BlockEntityType<>(PartLiquidBlockEntity::new, ModBlocks.PART_LIQUID.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NightBeaconBlockEntity>> NIGHT_BEACON = BLOCK_ENTITY.register("night_beacon",
            () -> new BlockEntityType<>(NightBeaconBlockEntity::new, ModBlocks.NIGHT_BEACON.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidBarrelBlockEntity>> VOID_BARREL = BLOCK_ENTITY.register("void_barrel",
            () -> new BlockEntityType<>(VoidBarrelBlockEntity::new, ModBlocks.VOID_BARREL.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EndLanternBlockEntity>> END_LANTERN = BLOCK_ENTITY.register("end_lantern",
            () -> new BlockEntityType<>(EndLanternBlockEntity::new, ModBlocks.END_WALL_LANTERN.get(), ModBlocks.END_STANDING_LANTERN.get(), ModBlocks.END_FLOATING_LANTERN.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MagicLightBlockEntity>> MAGIC_LIGHT = BLOCK_ENTITY.register("magic_light",
            () -> new BlockEntityType<>(MagicLightBlockEntity::new, ModBlocks.SOUL_LIGHT_BLOCK.get(), ModBlocks.GLOW_LIGHT_BLOCK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MandalaBlockEntity>> MANDALA = BLOCK_ENTITY.register("mandala",
            () -> new BlockEntityType<>(MandalaBlockEntity::new, ModBlocks.MANDALA.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OminousStatueBlockEntity>> OMINOUS_STATUE = BLOCK_ENTITY.register("ominous_statue",
            () -> new BlockEntityType<>(OminousStatueBlockEntity::new, ModBlocks.OMINOUS_STATUE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OminousBrazierStatueBlockEntity>> OMINOUS_BRAZIER_STATUE = BLOCK_ENTITY.register("ominous_brazier_statue",
            () -> new BlockEntityType<>(OminousBrazierStatueBlockEntity::new, ModBlocks.OMINOUS_BRAZIER_STATUE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ThroneBlockEntity>> THRONE = BLOCK_ENTITY.register("throne",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(Supplier::get)
                        .filter(block -> block instanceof ThroneBlock)
                        .toArray(Block[]::new);
                return new BlockEntityType<>(ThroneBlockEntity::new, blocks);
            }
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SculpturedStatueBlockEntity>> SCULPTURED_STATUE = BLOCK_ENTITY.register("sculptured_statue",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(Supplier::get)
                        .filter(block -> block instanceof SculpturedStatueBlock)
                        .toArray(Block[]::new);
                return new BlockEntityType<>(SculpturedStatueBlockEntity::new, blocks);
            }
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TallSkullBlockEntity>> TALL_SKULL = BLOCK_ENTITY.register("tall_skull",
            () -> new BlockEntityType<>(TallSkullBlockEntity::new, ModBlocks.TALL_SKULL_BLOCK.get(), ModBlocks.WALL_TALL_SKULL_BLOCK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RedstoneGolemSkullBlockEntity>> REDSTONE_GOLEM_SKULL = BLOCK_ENTITY.register("redstone_golem_skull",
            () -> new BlockEntityType<>(RedstoneGolemSkullBlockEntity::new, ModBlocks.REDSTONE_GOLEM_SKULL_BLOCK.get(), ModBlocks.WALL_REDSTONE_GOLEM_SKULL_BLOCK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GraveGolemSkullBlockEntity>> GRAVE_GOLEM_SKULL = BLOCK_ENTITY.register("grave_golem_skull",
            () -> new BlockEntityType<>(GraveGolemSkullBlockEntity::new, ModBlocks.GRAVE_GOLEM_SKULL_BLOCK.get(), ModBlocks.WALL_GRAVE_GOLEM_SKULL_BLOCK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RedstoneMonstrosityHeadBlockEntity>> REDSTONE_MONSTROSITY_HEAD = BLOCK_ENTITY.register("redstone_monstrosity_head",
            () -> new BlockEntityType<>(RedstoneMonstrosityHeadBlockEntity::new, ModBlocks.REDSTONE_MONSTROSITY_HEAD_BLOCK.get(), ModBlocks.WALL_REDSTONE_MONSTROSITY_HEAD_BLOCK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GraveMonstrosityHeadBlockEntity>> GRAVE_MONSTROSITY_HEAD = BLOCK_ENTITY.register("grave_monstrosity_head",
            () -> new BlockEntityType<>(GraveMonstrosityHeadBlockEntity::new, ModBlocks.GRAVE_MONSTROSITY_HEAD_BLOCK.get(), ModBlocks.WALL_GRAVE_MONSTROSITY_HEAD_BLOCK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ModChestBlockEntity>> MOD_CHEST = BLOCK_ENTITY.register("chest",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(Supplier::get)
                        .filter(block -> block instanceof ModChestBlock
                                && !(block instanceof ModTrappedChestBlock)
                                && !(block instanceof CryptChestBlock)
                                && !(block instanceof LoftyChestBlock))
                        .toArray(Block[]::new);
                return new BlockEntityType<>(ModChestBlockEntity::new, blocks);
            }
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ModTrappedChestBlockEntity>> MOD_TRAPPED_CHEST = BLOCK_ENTITY.register("trapped_chest",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(Supplier::get)
                        .filter(block -> block instanceof ModTrappedChestBlock)
                        .toArray(Block[]::new);
                return new BlockEntityType<>(ModTrappedChestBlockEntity::new, blocks);
            }
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CryptChestBlockEntity>> CRYPT_CHEST = BLOCK_ENTITY.register("crypt_chest",
            () -> new BlockEntityType<>(CryptChestBlockEntity::new,
                    ModBlocks.CRYPT_CHEST.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LoftyChestBlockEntity>> LOFTY_CHEST = BLOCK_ENTITY.register("lofty_chest",
            () -> new BlockEntityType<>(LoftyChestBlockEntity::new,
                    ModBlocks.LOFTY_CHEST.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ModSignBlockEntity>> SIGN_BLOCK_ENTITIES = BLOCK_ENTITY.register("sign",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(Supplier::get)
                        .filter(block -> block instanceof ModStandSignBlock || block instanceof ModWallSignBlock)
                        .toArray(Block[]::new);
                return new BlockEntityType<>(ModSignBlockEntity::new, blocks);
            }
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ModHangingSignBlockEntity>> HANGING_SIGN_BLOCK_ENTITIES = BLOCK_ENTITY.register("hanging_sign",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(Supplier::get)
                        .filter(block -> block instanceof ModHangingSignBlock || block instanceof ModWallHangingSignBlock)
                        .toArray(Block[]::new);
                return new BlockEntityType<>(ModHangingSignBlockEntity::new, blocks);
            }
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SarcophagusBlockEntity>> SARCOPHAGUS = BLOCK_ENTITY.register("sarcophagus",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(Supplier::get)
                        .filter(block -> block instanceof SarcophagusBlock)
                        .toArray(Block[]::new);
                return new BlockEntityType<>(SarcophagusBlockEntity::new, blocks);
            }
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlushieBlockEntity>> PLUSHIE = BLOCK_ENTITY.register("plushie",
            () -> {
                Block[] blocks = ModBlocks.BLOCKS.getEntries().stream()
                        .map(Supplier::get)
                        .filter(block -> block instanceof PlushieBlock)
                        .toArray(Block[]::new);
                return new BlockEntityType<>(PlushieBlockEntity::new, blocks);
            }
    );

}
