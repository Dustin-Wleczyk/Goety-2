package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ModEntityType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModSpawnEggs {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Goety.MOD_ID);

    public static void init(IEventBus modEventBus){
        ModSpawnEggs.ITEMS.register(modEventBus);
    }

    public static final DeferredHolder<Item, ModSpawnEggItem> APOSTLE_SPAWN_EGG = ITEMS.register("apostle_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.APOSTLE.get(), 0x080808, 0xf5da2a));

    public static final DeferredHolder<Item, ModSpawnEggItem> WARLOCK_SPAWN_EGG = ITEMS.register("warlock_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.WARLOCK.get(), 0x2c0b00, 0xa01064));

    public static final DeferredHolder<Item, ModSpawnEggItem> OBSIDIAN_MONOLITH_SPAWN_EGG = ITEMS.register("obsidian_monolith_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.OBSIDIAN_MONOLITH.get(), 0x0e031a, 0x3c284a));

    public static final DeferredHolder<Item, ModSpawnEggItem> HERETIC_SPAWN_EGG = ITEMS.register("heretic_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.HERETIC.get(), 0x6e0453, 0xff9700));

    public static final DeferredHolder<Item, ModSpawnEggItem> MAVERICK_SPAWN_EGG = ITEMS.register("maverick_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.MAVERICK.get(), 0x383b2c, 0x352427));

    public static final DeferredHolder<Item, ModSpawnEggItem> REPROBATE_SPAWN_EGG = ITEMS.register("reprobate_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.REPROBATE.get(), 0x924663, 0x280912));

    public static final DeferredHolder<Item, ModSpawnEggItem> CRONE_SPAWN_EGG = ITEMS.register("crone_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.CRONE.get(), 0x732424, 0x916b1a));

    public static final DeferredHolder<Item, ModSpawnEggItem> HERESIARCH_SPAWN_EGG = ITEMS.register("heresiarch_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.HERESIARCH.get(), 0x25252b, 0x1a131a));

    public static final DeferredHolder<Item, ModSpawnEggItem> SORCERER_SPAWN_EGG = ITEMS.register("sorcerer_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.SORCERER.get(), 0x180b20, 0x99112f));

    public static final DeferredHolder<Item, ModSpawnEggItem> ENVIOKER_SPAWN_EGG = ITEMS.register("envioker_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.ENVIOKER.get(), 0x1e1c1a, 0xca272a));

    public static final DeferredHolder<Item, ModSpawnEggItem> TORMENTOR_SPAWN_EGG = ITEMS.register("tormentor_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.TORMENTOR.get(), 0x89a1b8, 0x657787));

    public static final DeferredHolder<Item, ModSpawnEggItem> INQUILLAGER_SPAWN_EGG = ITEMS.register("inquillager_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.INQUILLAGER.get(), 0xbca341, 0x5c121b));

    public static final DeferredHolder<Item, ModSpawnEggItem> CONQUILLAGER_SPAWN_EGG = ITEMS.register("conquillager_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.CONQUILLAGER.get(), 0xd3d3d3, 0x0f0f0f));

    public static final DeferredHolder<Item, ModSpawnEggItem> PIKER_SPAWN_EGG = ITEMS.register("piker_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.PIKER.get(), 0x230a07, 0x8f9097));

    public static final DeferredHolder<Item, ModSpawnEggItem> RIPPER_SPAWN_EGG = ITEMS.register("ripper_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.RIPPER.get(), 0xd6ae7e, 0x2a2926));

    public static final DeferredHolder<Item, ModSpawnEggItem> TRAMPLER_SPAWN_EGG = ITEMS.register("trampler_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.TRAMPLER.get(), 0x363437, 0x7e7057));

    public static final DeferredHolder<Item, ModSpawnEggItem> CRUSHER_SPAWN_EGG = ITEMS.register("crusher_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.CRUSHER.get(), 0x51391c, 0x7c818b));

    public static final DeferredHolder<Item, ModSpawnEggItem> STORM_CASTER_SPAWN_EGG = ITEMS.register("storm_caster_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.STORM_CASTER.get(), 0x5e360f, 0xd3d4c9));

    public static final DeferredHolder<Item, ModSpawnEggItem> CRYOLOGER_SPAWN_EGG = ITEMS.register("cryologer_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.CRYOLOGER.get(), 0x87cdf1, 0x5e8f83));

    public static final DeferredHolder<Item, ModSpawnEggItem> PREACHER_SPAWN_EGG = ITEMS.register("preacher_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.PREACHER.get(), 0xe5d387, 0x8e1e0d));

    public static final DeferredHolder<Item, ModSpawnEggItem> MINISTER_SPAWN_EGG = ITEMS.register("minister_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.MINISTER.get(), 0x331908, 0x53432c));

    public static final DeferredHolder<Item, ModSpawnEggItem> VIZIER_SPAWN_EGG = ITEMS.register("vizier_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.VIZIER.get(), 0x1e1c1a, 0x440a67));

    public static final DeferredHolder<Item, ModSpawnEggItem> IRK_SPAWN_EGG = ITEMS.register("irk_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.IRK.get(), 0x89bdef, 0x4e7294));

    public static final DeferredHolder<Item, ModSpawnEggItem> HOSTILE_REDSTONE_GOLEM_SPAWN_EGG = ITEMS.register("hostile_redstone_golem_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.HOSTILE_REDSTONE_GOLEM.get(), 0x442b30, 0xd12b13));

    public static final DeferredHolder<Item, ModSpawnEggItem> HOSTILE_REDSTONE_MONSTROSITY_SPAWN_EGG = ITEMS.register("hostile_redstone_monstrosity_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.HOSTILE_REDSTONE_MONSTROSITY.get(), 0x1a1012, 0xd12b13));

    public static final DeferredHolder<Item, ModSpawnEggItem> WIGHT_SPAWN_EGG = ITEMS.register("wight_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.WIGHT.get(), 0x19161d, 0x282534));

    public static final DeferredHolder<Item, ModSpawnEggItem> CARRION_MAGGOT_SPAWN_EGG = ITEMS.register("carrion_maggot_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.CARRION_MAGGOT.get(), 0x181a16, 0xe28e42));

    public static final DeferredHolder<Item, ModSpawnEggItem> CARRION_FLY_SPAWN_EGG = ITEMS.register("carrion_fly_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.CARRION_FLY.get(), 0x13140f, 0xff3225));

    public static final DeferredHolder<Item, ModSpawnEggItem> SKULL_LORD_SPAWN_EGG = ITEMS.register("skull_lord_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.SKULL_LORD.get(), 0xd3d3d3, 0x74f1f5));

    public static final DeferredHolder<Item, ModSpawnEggItem> MALGHAST_SPAWN_EGG = ITEMS.register("malghast_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.MALGHAST.get(), 0xe0e0e0, 0xbda6a6));

    public static final DeferredHolder<Item, ModSpawnEggItem> INFERNO_SPAWN_EGG = ITEMS.register("inferno_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.INFERNO.get(), 0x1f0004, 0xfcee4b));

    public static final DeferredHolder<Item, ModSpawnEggItem> HOSTILE_BLACK_WOLF_SPAWN_EGG = ITEMS.register("hostile_black_wolf_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.HOSTILE_BLACK_WOLF.get(), 0x132025, 0x495065));

    public static final DeferredHolder<Item, ModSpawnEggItem> FRAYED_SPAWN_EGG = ITEMS.register("frayed_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.FRAYED.get(), 0x170f0c, 0xf6a600));

    public static final DeferredHolder<Item, ModSpawnEggItem> RATTLED_SPAWN_EGG = ITEMS.register("rattled_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.RATTLED.get(), 0x392f13, 0x494949));

    public static final DeferredHolder<Item, ModSpawnEggItem> ZOMBIE_VINDICATOR_SPAWN_EGG = ITEMS.register("zombie_vindicator_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.ZOMBIE_VINDICATOR.get(), 0x2f2f2b, 7969893));

    public static final DeferredHolder<Item, ModSpawnEggItem> SKELETON_PILLAGER_SPAWN_EGG = ITEMS.register("skeleton_pillager_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.SKELETON_PILLAGER.get(), 5451574, 4802889));

    public static final DeferredHolder<Item, ModSpawnEggItem> REAPER_SPAWN_EGG = ITEMS.register("reaper_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.REAPER.get(), 0x1c1b25, 0x454545));

    public static final DeferredHolder<Item, ModSpawnEggItem> WRAITH_SPAWN_EGG = ITEMS.register("wraith_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.WRAITH.get(), 0x16215c, 0x82d8f8));

    public static final DeferredHolder<Item, ModSpawnEggItem> BORDER_WRAITH_SPAWN_EGG = ITEMS.register("border_wraith_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.BORDER_WRAITH.get(), 0x341523, 0x869696));

    public static final DeferredHolder<Item, ModSpawnEggItem> MUCK_WRAITH_SPAWN_EGG = ITEMS.register("muck_wraith_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.MUCK_WRAITH.get(), 0x1e1220, 0x82d8f8));

    public static final DeferredHolder<Item, ModSpawnEggItem> CRYPT_SLIME_SPAWN_EGG = ITEMS.register("crypt_slime_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.CRYPT_SLIME.get(), 0x22252a, 0x4d6577));

    public static final DeferredHolder<Item, ModSpawnEggItem> WEB_SPIDER_SPAWN_EGG = ITEMS.register("web_spider_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.WEB_SPIDER.get(), 0x2b341c, 11013646));

    public static final DeferredHolder<Item, ModSpawnEggItem> ICY_SPIDER_SPAWN_EGG = ITEMS.register("icy_spider_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.ICY_SPIDER.get(), 0x5b92b0, 0xcccccc));

    public static final DeferredHolder<Item, ModSpawnEggItem> BONE_SPIDER_SPAWN_EGG = ITEMS.register("bone_spider_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.BONE_SPIDER.get(), 0x4f1434, 0xf3f7ef));

    public static final DeferredHolder<Item, ModSpawnEggItem> BROOD_MOTHER_SPAWN_EGG = ITEMS.register("brood_mother_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.BROOD_MOTHER.get(), 0x644a30, 0xff0e0e));

    public static final DeferredHolder<Item, ModSpawnEggItem> NECROMANCER_SPAWN_EGG = ITEMS.register("necromancer_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.NECROMANCER.get(), 0x2c1a2c, 0x00c6ea));

    public static final DeferredHolder<Item, ModSpawnEggItem> CAIRN_NECROMANCER_SPAWN_EGG = ITEMS.register("cairn_necromancer_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.CAIRN_NECROMANCER.get(), 0x446888, 0x00bfbf));

    public static final DeferredHolder<Item, ModSpawnEggItem> MOSSY_NECROMANCER_SPAWN_EGG = ITEMS.register("mossy_necromancer_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.MOSSY_NECROMANCER.get(), 0x484408, 0x3f9a02));

    public static final DeferredHolder<Item, ModSpawnEggItem> WITHER_NECROMANCER_SPAWN_EGG = ITEMS.register("wither_necromancer_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.WITHER_NECROMANCER.get(), 0x4d000f, 0xffa300));

    public static final DeferredHolder<Item, ModSpawnEggItem> HAUNTED_ARMOR_SPAWN_EGG = ITEMS.register("haunted_armor_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.HAUNTED_ARMOR.get(), 0x1e1827, 0x233e4a));

    public static final DeferredHolder<Item, ModSpawnEggItem> WATCHLING_SPAWN_EGG = ITEMS.register("watchling_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.WATCHLING.get(), 1447446, 0xe079fa));

    public static final DeferredHolder<Item, ModSpawnEggItem> BLASTLING_SPAWN_EGG = ITEMS.register("blastling_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.BLASTLING.get(), 1447446, 0xae00d5));

    public static final DeferredHolder<Item, ModSpawnEggItem> SNARELING_SPAWN_EGG = ITEMS.register("snareling_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.SNARELING.get(), 1447446, 0xd4dd4f));

    public static final DeferredHolder<Item, ModSpawnEggItem> ENDERSENT_SPAWN_EGG = ITEMS.register("endersent_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.ENDERSENT.get(), 1447446, 0x88c35a));

    public static final DeferredHolder<Item, ModSpawnEggItem> ENDER_KEEPER_SPAWN_EGG = ITEMS.register("ender_keeper_spawn_egg",
            id -> new ModSpawnEggItem(id, ModEntityType.ENDER_KEEPER.get(), 0x390c46, 0xb4d2b4));
}
