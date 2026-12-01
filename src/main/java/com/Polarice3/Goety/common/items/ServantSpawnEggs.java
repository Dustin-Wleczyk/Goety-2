package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ModEntityType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ServantSpawnEggs {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Goety.MOD_ID);

    public static void init(IEventBus modEventBus){
        ServantSpawnEggs.ITEMS.register(modEventBus);
    }

    public static final DeferredHolder<Item, ServantSpawnEggItem> ZOMBIE_SERVANT_SPAWN_EGG = ITEMS.register("zombie_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.ZOMBIE_SERVANT.get(), 0x192927, 0x737885));

    public static final DeferredHolder<Item, ServantSpawnEggItem> ZOMBIE_VILLAGER_SERVANT_SPAWN_EGG = ITEMS.register("zombie_villager_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.ZOMBIE_VILLAGER_SERVANT.get(), 0x3b3131, 0x6f8a52));

    public static final DeferredHolder<Item, ServantSpawnEggItem> HUSK_SERVANT_SPAWN_EGG = ITEMS.register("husk_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.HUSK_SERVANT.get(), 0x322921, 0x64492a));

    public static final DeferredHolder<Item, ServantSpawnEggItem> DROWNED_SERVANT_SPAWN_EGG = ITEMS.register("drowned_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.DROWNED_SERVANT.get(), 0x182d37, 0x2f8209));

    public static final DeferredHolder<Item, ServantSpawnEggItem> FROZEN_ZOMBIE_SERVANT_SPAWN_EGG = ITEMS.register("frozen_zombie_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.FROZEN_ZOMBIE_SERVANT.get(), 0x2b4550, 0x6aa8c5));

    public static final DeferredHolder<Item, ServantSpawnEggItem> JUNGLE_ZOMBIE_SERVANT_SPAWN_EGG = ITEMS.register("jungle_zombie_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.JUNGLE_ZOMBIE_SERVANT.get(), 0x383028, 0x2d3c21));

    public static final DeferredHolder<Item, ServantSpawnEggItem> FRAYED_SERVANT_SPAWN_EGG = ITEMS.register("frayed_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.FRAYED_SERVANT.get(), 0x25241f, 0x664400));

    public static final DeferredHolder<Item, ServantSpawnEggItem> ZOMBIE_VINDICATOR_SERVANT_SPAWN_EGG = ITEMS.register("zombie_vindicator_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.ZOMBIE_VINDICATOR_SERVANT.get(), 0x8aa2a2, 0x4c6240));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BLACKGUARD_SERVANT_SPAWN_EGG = ITEMS.register("blackguard_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BLACKGUARD_SERVANT.get(), 0x400000, 0xD9F2F2));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BLACKGUARD_VARIANT_SERVANT_SPAWN_EGG = ITEMS.register("blackguard_variant_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BLACKGUARD_VARIANT_SERVANT.get(), 0x303d45, 0xD9F2F2));

    public static final DeferredHolder<Item, ServantSpawnEggItem> SKELETON_SERVANT_SPAWN_EGG = ITEMS.register("skeleton_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.SKELETON_SERVANT.get(), 0x1f1f1f, 0x6e6473));

    public static final DeferredHolder<Item, ServantSpawnEggItem> STRAY_SERVANT_SPAWN_EGG = ITEMS.register("stray_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.STRAY_SERVANT.get(), 0x495959, 0xb3d4e3));

    public static final DeferredHolder<Item, ServantSpawnEggItem> WITHER_SKELETON_SERVANT_SPAWN_EGG = ITEMS.register("wither_skeleton_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.WITHER_SKELETON_SERVANT.get(), 0x222222, 0x6d7f7f));

    public static final DeferredHolder<Item, ServantSpawnEggItem> MOSSY_SKELETON_SERVANT_SPAWN_EGG = ITEMS.register("mossy_skeleton_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.MOSSY_SKELETON_SERVANT.get(), 0xbdbea5, 0x4a5d21));

    public static final DeferredHolder<Item, ServantSpawnEggItem> SUNKEN_SKELETON_SERVANT_SPAWN_EGG = ITEMS.register("sunken_skeleton_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.SUNKEN_SKELETON_SERVANT.get(), 0xd6d0c9, 0xa154bc));

    public static final DeferredHolder<Item, ServantSpawnEggItem> RATTLED_SERVANT_SPAWN_EGG = ITEMS.register("rattled_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.RATTLED_SERVANT.get(), 0x4c2c00, 0x6b6b6b));

    public static final DeferredHolder<Item, ServantSpawnEggItem> SKELETON_PILLAGER_SERVANT_SPAWN_EGG = ITEMS.register("skeleton_pillager_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.SKELETON_PILLAGER_SERVANT.get(), 0x363636, 0x606060));

    public static final DeferredHolder<Item, ServantSpawnEggItem> NECROMANCER_SERVANT_SPAWN_EGG = ITEMS.register("necromancer_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.NECROMANCER_SERVANT.get(), 0x99896c, 0x0097c2));

    public static final DeferredHolder<Item, ServantSpawnEggItem> CAIRN_NECROMANCER_SERVANT_SPAWN_EGG = ITEMS.register("cairn_necromancer_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.CAIRN_NECROMANCER_SERVANT.get(), 0x0b2830, 0xd2e5ff));

    public static final DeferredHolder<Item, ServantSpawnEggItem> MOSSY_NECROMANCER_SERVANT_SPAWN_EGG = ITEMS.register("mossy_necromancer_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.MOSSY_NECROMANCER_SERVANT.get(), 0x707819, 0x271d06));

    public static final DeferredHolder<Item, ServantSpawnEggItem> DROWNED_NECROMANCER_SERVANT_SPAWN_EGG = ITEMS.register("drowned_necromancer_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.DROWNED_NECROMANCER_SERVANT.get(), 0x0c1e2a, 0xf9be26));

    public static final DeferredHolder<Item, ServantSpawnEggItem> WITHER_NECROMANCER_SERVANT_SPAWN_EGG = ITEMS.register("wither_necromancer_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.WITHER_NECROMANCER_SERVANT.get(), 0xbc0c0c, 0xffff6e));

    public static final DeferredHolder<Item, ServantSpawnEggItem> VANGUARD_SERVANT_SPAWN_EGG = ITEMS.register("vanguard_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.VANGUARD_SERVANT.get(), 0xd6d0c9, 0xe8b42f));

    public static final DeferredHolder<Item, ServantSpawnEggItem> ROGUEGUARD_SERVANT_SPAWN_EGG = ITEMS.register("rogueguard_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.ROGUEGUARD_SERVANT.get(), 0x203945, 0x606060));

    public static final DeferredHolder<Item, ServantSpawnEggItem> REAPER_SERVANT_SPAWN_EGG = ITEMS.register("reaper_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.REAPER_SERVANT.get(), 0x1f1f2e, 0xd8e1e6));

    public static final DeferredHolder<Item, ServantSpawnEggItem> WRAITH_SERVANT_SPAWN_EGG = ITEMS.register("wraith_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.WRAITH_SERVANT.get(), 0x0e0d36, 0x2586d9));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BORDER_WRAITH_SERVANT_SPAWN_EGG = ITEMS.register("border_wraith_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BORDER_WRAITH_SERVANT.get(), 0x18090f, 0x869696));

    public static final DeferredHolder<Item, ServantSpawnEggItem> MUCK_WRAITH_SERVANT_SPAWN_EGG = ITEMS.register("muck_wraith_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.MUCK_WRAITH_SERVANT.get(), 0x311c32, 0x869696));

    public static final DeferredHolder<Item, ServantSpawnEggItem> PHANTOM_SERVANT_SPAWN_EGG = ITEMS.register("phantom_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.PHANTOM_SERVANT.get(), 0x881214, 0x7ef0fb));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BOUND_EVOKER_SPAWN_EGG = ITEMS.register("bound_evoker_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BOUND_EVOKER.get(), 0x5a6363, 0x363636));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BOUND_GEOMANCER_SPAWN_EGG = ITEMS.register("bound_geomancer_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BOUND_GEOMANCER.get(), 0x45394c, 0x363636));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BOUND_ICEOLOGER_SPAWN_EGG = ITEMS.register("bound_iceologer_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BOUND_ICEOLOGER.get(), 0x466470, 0x363636));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BOUND_CRYOLOGER_SPAWN_EGG = ITEMS.register("bound_cryologer_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BOUND_CRYOLOGER.get(), 0x8da7b5, 0x363636));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BOUND_WIND_CALLER_SPAWN_EGG = ITEMS.register("bound_wind_caller_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BOUND_WIND_CALLER.get(), 0x2d413f, 0x363636));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BOUND_STORM_CASTER_SPAWN_EGG = ITEMS.register("bound_storm_caster_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BOUND_STORM_CASTER.get(), 0x736849, 0x363636));

    public static final DeferredHolder<Item, ServantSpawnEggItem> HAUNTED_SKULL_SPAWN_EGG = ITEMS.register("haunted_skull_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.HAUNTED_SKULL.get(), 0x8fe2e3, 0x505050));

    public static final DeferredHolder<Item, ServantSpawnEggItem> SPRITE_SPAWN_EGG = ITEMS.register("sprite_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.SPRITE.get(), 0x725f00, 0xbfd5ff));

    public static final DeferredHolder<Item, ServantSpawnEggItem> MINI_GHAST_SPAWN_EGG = ITEMS.register("mini_ghast_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.MINI_GHAST.get(), 0xe4e2e2, 0xddb5b7));

    public static final DeferredHolder<Item, ServantSpawnEggItem> GHAST_SERVANT_SPAWN_EGG = ITEMS.register("ghast_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.GHAST_SERVANT.get(), 0xd6d6d6, 0xa74d54));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BLAZE_SERVANT_SPAWN_EGG = ITEMS.register("blaze_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BLAZE_SERVANT.get(), 0xff9c0c, 0xfffb82));

    public static final DeferredHolder<Item, ServantSpawnEggItem> WILDFIRE_SERVANT_SPAWN_EGG = ITEMS.register("wildfire_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.WILDFIRE.get(), 0xfc9600, 0xff0000));

    public static final DeferredHolder<Item, ServantSpawnEggItem> SLIME_SERVANT_SPAWN_EGG = ITEMS.register("slime_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.SLIME_SERVANT.get(), 0x51a03e, 0x162810));

    public static final DeferredHolder<Item, ServantSpawnEggItem> MAGMA_CUBE_SERVANT_SPAWN_EGG = ITEMS.register("magma_cube_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.MAGMA_CUBE_SERVANT.get(), 0x241112, 0xffde3a));

    public static final DeferredHolder<Item, ServantSpawnEggItem> CRYPT_SLIME_SERVANT_SPAWN_EGG = ITEMS.register("crypt_slime_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.CRYPT_SLIME_SERVANT.get(), 0x091c25, 0x4b585f));

    public static final DeferredHolder<Item, ServantSpawnEggItem> TROPICAL_SLIME_SERVANT_SPAWN_EGG = ITEMS.register("tropical_slime_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.TROPICAL_SLIME_SERVANT.get(), 0x0e696e, 0x4bc536));

    public static final DeferredHolder<Item, ServantSpawnEggItem> WARTLING_SPAWN_EGG = ITEMS.register("wartling_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.WARTLING.get(), 0x16100b, 0xb32e2e));

    public static final DeferredHolder<Item, ServantSpawnEggItem> SPIDER_SERVANT_SPAWN_EGG = ITEMS.register("spider_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.SPIDER_SERVANT.get(), 0x0a0a0a, 0xb32e2e));

    public static final DeferredHolder<Item, ServantSpawnEggItem> CAVE_SPIDER_SERVANT_SPAWN_EGG = ITEMS.register("cave_spider_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.CAVE_SPIDER_SERVANT.get(), 0x052d32, 11013646));

    public static final DeferredHolder<Item, ServantSpawnEggItem> WEB_SPIDER_SERVANT_SPAWN_EGG = ITEMS.register("web_spider_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.WEB_SPIDER_SERVANT.get(), 0x2b4226, 11013646));

    public static final DeferredHolder<Item, ServantSpawnEggItem> ICY_SPIDER_SERVANT_SPAWN_EGG = ITEMS.register("icy_spider_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.ICY_SPIDER_SERVANT.get(), 0x5ccff8, 0xcccccc));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BONE_SPIDER_SERVANT_SPAWN_EGG = ITEMS.register("bone_spider_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BONE_SPIDER_SERVANT.get(), 0x311a3b, 0xedf7f5));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BROOD_MOTHER_SERVANT_SPAWN_EGG = ITEMS.register("brood_mother_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BROOD_MOTHER_SERVANT.get(), 0x261e23, 0xff0e0e));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BLACK_WOLF_SPAWN_EGG = ITEMS.register("black_wolf_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BLACK_WOLF.get(), 0x1c161e, 0x495065));

    public static final DeferredHolder<Item, ServantSpawnEggItem> SKELETON_WOLF_SPAWN_EGG = ITEMS.register("skeleton_wolf_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.SKELETON_WOLF.get(), 0xe3e3e3, 0x494949));

    public static final DeferredHolder<Item, ServantSpawnEggItem> WINTER_WOLF_SPAWN_EGG = ITEMS.register("winter_wolf_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.WINTER_WOLF.get(), 0xa8aeb2, 0xe7e7e7));

    public static final DeferredHolder<Item, ServantSpawnEggItem> STORMHOUND_SPAWN_EGG = ITEMS.register("stormhound_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.STORMHOUND.get(), 0x1a110e, 0x5e4123));

    public static final DeferredHolder<Item, ServantSpawnEggItem> HELLHOUND_SPAWN_EGG = ITEMS.register("hellhound_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.HELLHOUND.get(), 0x8d2600, 0x140000));

    public static final DeferredHolder<Item, ServantSpawnEggItem> TWILIGHT_GOAT_SPAWN_EGG = ITEMS.register("twilight_goat_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.TWILIGHT_GOAT.get(), 0x1d1d26, 0xdbd5c2));

    public static final DeferredHolder<Item, ServantSpawnEggItem> SNAPPER_SPAWN_EGG = ITEMS.register("snapper_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.SNAPPER.get(), 0x141817, 0x481e00));

    public static final DeferredHolder<Item, ServantSpawnEggItem> GNASHER_SPAWN_EGG = ITEMS.register("gnasher_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.GNASHER.get(), 0x3c4454, 0x10121e));

    public static final DeferredHolder<Item, ServantSpawnEggItem> GUARDIAN_SERVANT_SPAWN_EGG = ITEMS.register("guardian_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.GUARDIAN_SERVANT.get(), 0x5aafa4, 0xff822f));

    public static final DeferredHolder<Item, ServantSpawnEggItem> ELDER_GUARDIAN_SERVANT_SPAWN_EGG = ITEMS.register("elder_guardian_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.ELDER_GUARDIAN_SERVANT.get(), 0xc9c5b4, 0x1e2c4c));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BEAR_SERVANT_SPAWN_EGG = ITEMS.register("bear_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BEAR_SERVANT.get(), 0x3a281d, 0xfa2e14));

    public static final DeferredHolder<Item, ServantSpawnEggItem> POLAR_BEAR_SERVANT_SPAWN_EGG = ITEMS.register("polar_bear_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.POLAR_BEAR_SERVANT.get(), 0xf6f6f6, 0xfa2e14));

    public static final DeferredHolder<Item, ServantSpawnEggItem> HOGLIN_SERVANT_SPAWN_EGG = ITEMS.register("hoglin_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.HOGLIN_SERVANT.get(), 0x532e24, 0xbc6529));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BLACK_BEAST_SPAWN_EGG = ITEMS.register("black_beast_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BLACK_BEAST.get(), 0x2f2532, 0xb60f0f));

    public static final DeferredHolder<Item, ServantSpawnEggItem> WHISPERER_SPAWN_EGG = ITEMS.register("whisperer_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.WHISPERER.get(), 0xa0c051, 0xe20703));

    public static final DeferredHolder<Item, ServantSpawnEggItem> WAVEWHISPERER_SPAWN_EGG = ITEMS.register("wavewhisperer_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.WAVEWHISPERER.get(), 0x1e4730, 0x69ebff));

    public static final DeferredHolder<Item, ServantSpawnEggItem> LEAPLEAF_SPAWN_EGG = ITEMS.register("leapleaf_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.LEAPLEAF.get(), 0x382b13, 0x818a1a));

    public static final DeferredHolder<Item, ServantSpawnEggItem> STONE_MINISTROSITY_SPAWN_EGG = ITEMS.register("stone_ministrosity_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.STONE_MINISTROSITY.get(), 0xd7b438, 0xdad9d9));

    public static final DeferredHolder<Item, ServantSpawnEggItem> REDSTONE_MINISTROSITY_SPAWN_EGG = ITEMS.register("redstone_ministrosity_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.REDSTONE_MINISTROSITY.get(), 0x6c1005, 0xdad9d9));

    public static final DeferredHolder<Item, ServantSpawnEggItem> FLAME_CONSTRUCT_SPAWN_EGG = ITEMS.register("flame_construct_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.FLAME_CONSTRUCT.get(), 0x878d99, 0x8c310d));

    public static final DeferredHolder<Item, ServantSpawnEggItem> ICE_GOLEM_SPAWN_EGG = ITEMS.register("ice_golem_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.ICE_GOLEM.get(), 0x22806a, 0x94daff));

    public static final DeferredHolder<Item, ServantSpawnEggItem> SQUALL_GOLEM_SPAWN_EGG = ITEMS.register("squall_golem_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.SQUALL_GOLEM.get(), 0xf99408, 0x70fae6));

    public static final DeferredHolder<Item, ServantSpawnEggItem> REDSTONE_GOLEM_SPAWN_EGG = ITEMS.register("redstone_golem_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.REDSTONE_GOLEM.get(), 0xaeaaa6, 0xe3260c));

    public static final DeferredHolder<Item, ServantSpawnEggItem> GRAVE_GOLEM_SPAWN_EGG = ITEMS.register("grave_golem_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.GRAVE_GOLEM.get(), 0x121114, 0x16665a));

    public static final DeferredHolder<Item, ServantSpawnEggItem> HAUNT_SPAWN_EGG = ITEMS.register("haunt_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.HAUNT.get(), 0x272b2e, 0x9efdfe));

    public static final DeferredHolder<Item, ServantSpawnEggItem> REDSTONE_MONSTROSITY_SPAWN_EGG = ITEMS.register("redstone_monstrosity_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.REDSTONE_MONSTROSITY.get(), 0x6c7478, 0xf34a32));

    public static final DeferredHolder<Item, ServantSpawnEggItem> REDSTONE_CUBE_SPAWN_EGG = ITEMS.register("redstone_cube_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.REDSTONE_CUBE.get(), 0xcc200a, 0xffd800));

    public static final DeferredHolder<Item, ServantSpawnEggItem> GRAVE_MONSTROSITY_SPAWN_EGG = ITEMS.register("grave_monstrosity_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.GRAVE_MONSTROSITY.get(), 0x2c362e, 0x7cf2f5));

    public static final DeferredHolder<Item, ServantSpawnEggItem> GRAVE_CUBE_SPAWN_EGG = ITEMS.register("grave_cube_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.GRAVE_CUBE.get(), 0x0f6d7b, 0xe9e7d5));

    public static final DeferredHolder<Item, ServantSpawnEggItem> ZPIGLIN_SERVANT_SPAWN_EGG = ITEMS.register("zpiglin_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.ZPIGLIN_SERVANT.get(), 0x594036, 0xf5da2a));

    public static final DeferredHolder<Item, ServantSpawnEggItem> ZPIGLIN_BRUTE_SERVANT_SPAWN_EGG = ITEMS.register("zpiglin_brute_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.ZPIGLIN_BRUTE_SERVANT.get(), 0x1c1c1c, 0xf5da2a));

    public static final DeferredHolder<Item, ServantSpawnEggItem> WATCHLING_SERVANT_SPAWN_EGG = ITEMS.register("watchling_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.WATCHLING_SERVANT.get(), 0x1c001e, 0xff9af5));

    public static final DeferredHolder<Item, ServantSpawnEggItem> BLASTLING_SERVANT_SPAWN_EGG = ITEMS.register("blastling_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.BLASTLING_SERVANT.get(), 0x1c001e, 0xb103d7));

    public static final DeferredHolder<Item, ServantSpawnEggItem> SNARELING_SERVANT_SPAWN_EGG = ITEMS.register("snareling_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.SNARELING_SERVANT.get(), 0x1c001e, 0xfcfcc7));

    public static final DeferredHolder<Item, ServantSpawnEggItem> VEX_SERVANT_SPAWN_EGG = ITEMS.register("vex_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.VEX_SERVANT.get(), 8032420, 0xffa700));

    public static final DeferredHolder<Item, ServantSpawnEggItem> IRK_SERVANT_SPAWN_EGG = ITEMS.register("irk_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.IRK_SERVANT.get(), 0x89bdef, 0xffa700));

    public static final DeferredHolder<Item, ServantSpawnEggItem> NEOLLAGER_SPAWN_EGG = ITEMS.register("neollager_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.NEOLLAGER.get(), 0x281e11, 0x464234));

    public static final DeferredHolder<Item, ServantSpawnEggItem> PILLAGER_SERVANT_SPAWN_EGG = ITEMS.register("pillager_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.PILLAGER_SERVANT.get(), 0x341c22, 0xadbebe));

    public static final DeferredHolder<Item, ServantSpawnEggItem> IMPERIAL_GUARD_SERVANT_SPAWN_EGG = ITEMS.register("imperial_guard_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.IMPERIAL_GUARD_SERVANT.get(), 0x311505, 0xffc444));

    public static final DeferredHolder<Item, ServantSpawnEggItem> PIKER_SERVANT_SPAWN_EGG = ITEMS.register("piker_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.PIKER_SERVANT.get(), 0x341610, 0xc7cece));

    public static final DeferredHolder<Item, ServantSpawnEggItem> SIGNALER_SERVANT_SPAWN_EGG = ITEMS.register("signaler_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.SIGNALER_SERVANT.get(), 0x32663c, 0x525858));

    public static final DeferredHolder<Item, ServantSpawnEggItem> VINDICATOR_SERVANT_SPAWN_EGG = ITEMS.register("vindicator_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.VINDICATOR_SERVANT.get(), 0x959b9b, 0x32494e));

    public static final DeferredHolder<Item, ServantSpawnEggItem> VINDICATOR_CHEF_SERVANT_SPAWN_EGG = ITEMS.register("vindicator_chef_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.VINDICATOR_CHEF_SERVANT.get(), 0xe0dfdb, 0x896727));

    public static final DeferredHolder<Item, ServantSpawnEggItem> MOUNTAINEER_SERVANT_SPAWN_EGG = ITEMS.register("mountaineer_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.MOUNTAINEER_SERVANT.get(), 0x342510, 0x91b166));

    public static final DeferredHolder<Item, ServantSpawnEggItem> CRUSHER_SERVANT_SPAWN_EGG = ITEMS.register("crusher_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.CRUSHER_SERVANT.get(), 0x362a23, 0xcfb16c));

    public static final DeferredHolder<Item, ServantSpawnEggItem> ROYAL_GUARD_SERVANT_SPAWN_EGG = ITEMS.register("royal_guard_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.ROYAL_GUARD_SERVANT.get(), 0x0e1d28, 0xffc444));

    public static final DeferredHolder<Item, ServantSpawnEggItem> EVOKER_SERVANT_SPAWN_EGG = ITEMS.register("evoker_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.EVOKER_SERVANT.get(), 0x959b9b, 0x0f1119));

    public static final DeferredHolder<Item, ServantSpawnEggItem> ENCHANTER_SERVANT_SPAWN_EGG = ITEMS.register("enchanter_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.ENCHANTER_SERVANT.get(), 0x35c1a9, 0x600f2b));

    public static final DeferredHolder<Item, ServantSpawnEggItem> GEOMANCER_SERVANT_SPAWN_EGG = ITEMS.register("geomancer_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.GEOMANCER_SERVANT.get(), 0x342817, 0xcdb7d8));

    public static final DeferredHolder<Item, ServantSpawnEggItem> ICEOLOGER_SERVANT_SPAWN_EGG = ITEMS.register("iceologer_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.ICEOLOGER_SERVANT.get(), 0x022c5b, 0xb6c1ca));

    public static final DeferredHolder<Item, ServantSpawnEggItem> CRYOLOGER_SERVANT_SPAWN_EGG = ITEMS.register("cryologer_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.CRYOLOGER_SERVANT.get(), 0xf8fbfb, 0x00384d));

    public static final DeferredHolder<Item, ServantSpawnEggItem> WIND_CALLER_SERVANT_SPAWN_EGG = ITEMS.register("wind_caller_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.WIND_CALLER_SERVANT.get(), 0x4e7377, 0x78977f));

    public static final DeferredHolder<Item, ServantSpawnEggItem> STORM_CASTER_SERVANT_SPAWN_EGG = ITEMS.register("storm_caster_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.STORM_CASTER_SERVANT.get(), 0x994c29, 0x00548c));

    public static final DeferredHolder<Item, ServantSpawnEggItem> RIPPER_SERVANT_SPAWN_EGG = ITEMS.register("ripper_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.RIPPER_SERVANT.get(), 0x4e291d, 0xf8eeac));

    public static final DeferredHolder<Item, ServantSpawnEggItem> WITCH_SERVANT_SPAWN_EGG = ITEMS.register("witch_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.WITCH_SERVANT.get(), 0x1d0b2f, 0x4f5f3a));

    public static final DeferredHolder<Item, ServantSpawnEggItem> WARLOCK_SERVANT_SPAWN_EGG = ITEMS.register("warlock_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.WARLOCK_SERVANT.get(), 0xa42822, 0x331609));

    public static final DeferredHolder<Item, ServantSpawnEggItem> HERETIC_SERVANT_SPAWN_EGG = ITEMS.register("heretic_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.HERETIC_SERVANT.get(), 0x100811, 0x7e1e00));

    public static final DeferredHolder<Item, ServantSpawnEggItem> MAVERICK_SERVANT_SPAWN_EGG = ITEMS.register("maverick_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.MAVERICK_SERVANT.get(), 0x92a7cd, 0x1a2524));

    public static final DeferredHolder<Item, ServantSpawnEggItem> REPROBATE_SERVANT_SPAWN_EGG = ITEMS.register("reprobate_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.REPROBATE_SERVANT.get(), 0x924663, 0x150d0c));

    public static final DeferredHolder<Item, ServantSpawnEggItem> PRISONER_SPAWN_EGG = ITEMS.register("prisoner_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.PRISONER.get(), 0x71544d, 0x2d4a49));

    public static final DeferredHolder<Item, ServantSpawnEggItem> RAVAGED_SPAWN_EGG = ITEMS.register("ravaged_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.RAVAGED.get(), 0x102322, 0x757470));

    public static final DeferredHolder<Item, ServantSpawnEggItem> TRAMPLER_SERVANT_SPAWN_EGG = ITEMS.register("trampler_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.TRAMPLER_SERVANT.get(), 0x8a795d, 0x696151));

    public static final DeferredHolder<Item, ServantSpawnEggItem> RAVAGER_SERVANT_SPAWN_EGG = ITEMS.register("ravager_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.MOD_RAVAGER.get(), 0x757470, 0x32322c));

    public static final DeferredHolder<Item, ServantSpawnEggItem> ZOMBIE_RAVAGER_SERVANT_SPAWN_EGG = ITEMS.register("zombie_ravager_servant_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.ZOMBIE_RAVAGER.get(), 0x979486, 0x1f260b));

    public static final DeferredHolder<Item, ServantSpawnEggItem> QUICK_GROWING_VINE_SPAWN_EGG = ITEMS.register("quick_growing_vine_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.QUICK_GROWING_VINE.get(), 0x6b8f34, 0x8efb83));

    public static final DeferredHolder<Item, ServantSpawnEggItem> QUICK_GROWING_KELP_SPAWN_EGG = ITEMS.register("quick_growing_kelp_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.QUICK_GROWING_KELP.get(), 0x1c7c6b, 0x89b824));

    public static final DeferredHolder<Item, ServantSpawnEggItem> POISON_QUILL_VINE_SPAWN_EGG = ITEMS.register("poison_quill_vine_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.POISON_QUILL_VINE.get(), 0xaaba8d, 0x754bc9));

    public static final DeferredHolder<Item, ServantSpawnEggItem> POISON_ANEMONE_SPAWN_EGG = ITEMS.register("poison_anemone_spawn_egg",
            id -> new ServantSpawnEggItem(id, ModEntityType.POISON_ANEMONE.get(), 0x136d79, 0x97279f));
}
