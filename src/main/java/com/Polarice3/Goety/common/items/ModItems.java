package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.Goety;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import com.Polarice3.Goety.api.items.magic.ITotem;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.blocks.fluids.ModFluids;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.vehicle.ModBoat;
import com.Polarice3.Goety.common.items.armor.*;
import com.Polarice3.Goety.common.items.block.HauntedArmorStandItem;
import com.Polarice3.Goety.common.items.block.HauntedPaintingItem;
import com.Polarice3.Goety.common.items.brew.BrewBag;
import com.Polarice3.Goety.common.items.brew.BrewItem;
import com.Polarice3.Goety.common.items.brew.LingeringBrewItem;
import com.Polarice3.Goety.common.items.brew.SplashBrewItem;
import com.Polarice3.Goety.common.items.curios.*;
import com.Polarice3.Goety.common.items.equipment.*;
import com.Polarice3.Goety.common.items.magic.*;
import com.Polarice3.Goety.common.items.research.ExtraScroll;
import com.Polarice3.Goety.common.items.research.ForbiddenScroll;
import com.Polarice3.Goety.common.items.research.ResearchScroll;
import com.Polarice3.Goety.common.items.research.Scroll;
import com.Polarice3.Goety.common.items.revive.BlazingHelm;
import com.Polarice3.Goety.common.items.revive.HowlingSoul;
import com.Polarice3.Goety.common.items.revive.SoulJar;
import com.Polarice3.Goety.common.magic.ModSpells;
import com.Polarice3.Goety.common.research.ResearchList;
import com.Polarice3.Goety.config.ItemConfig;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.init.ModTrimMaterials;
import com.Polarice3.Goety.init.ModPotPatterns;
import net.minecraft.core.component.DataComponents;
import com.Polarice3.Goety.utils.MathHelper;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Goety.MOD_ID);

    public static void init(IEventBus modEventBus){
        ModItems.ITEMS.register(modEventBus);
    }

    public static final DeferredHolder<Item, FullSpentTotem> TOTEM_OF_ROOTS = ITEMS.register("totem_of_roots", () -> new FullSpentTotem(Math.max(ITotem.MAX_SOULS / 100, 5), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Goety.MOD_ID, "totem_of_roots")))));
    public static final DeferredHolder<Item, TotemOfSouls> TOTEM_OF_SOULS = ITEMS.register("totem_of_souls", () -> new TotemOfSouls(ITotem.MAX_SOULS, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Goety.MOD_ID, "totem_of_souls")))));

    //Basic
    public static final DeferredHolder<Item, Item> SPENT_TOTEM = ITEMS.register("spent_totem", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> CURSED_METAL_INGOT = ITEMS.register("cursed_ingot", id -> new ItemBase(properties(id).trimMaterial(ModTrimMaterials.CURSED)));
    public static final DeferredHolder<Item, Item> PALE_STEEL_INGOT = ITEMS.register("pale_steel_ingot", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> DARK_ALLOY_INGOT = ITEMS.register("dark_ingot", id -> new ItemBase(properties(id).trimMaterial(ModTrimMaterials.DARK)));
    public static final DeferredHolder<Item, Item> ECTOPLASM = ITEMS.register("ectoplasm", id -> new ItemBase(properties(id).trimMaterial(ModTrimMaterials.ECTO)));
    public static final DeferredHolder<Item, Item> SHADOW_ESSENCE = ITEMS.register("shadow_essence", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> DARK_FABRIC = ITEMS.register("dark_fabric", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> MAGIC_FABRIC = ITEMS.register("magic_fabric", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> OCCULT_FABRIC = ITEMS.register("occult_fabric", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> SPIRIT_FABRIC = ITEMS.register("spirit_fabric", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> GALE_FABRIC = ITEMS.register("gale_fabric", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> CHILL_FABRIC = ITEMS.register("chill_fabric", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> UNHOLY_FABRIC = ITEMS.register("unholy_fabric", id -> new Item(properties(id).fireResistant()));
    public static final DeferredHolder<Item, Item> SAVAGE_TOOTH = ITEMS.register("savage_tooth", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> JADE = ITEMS.register("jade", id -> new ItemBase(properties(id).trimMaterial(ModTrimMaterials.JADE)));
    public static final DeferredHolder<Item, Item> SPIDER_EGG = ITEMS.register("spider_egg", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> WARPED_WARTFUL_EGG = ITEMS.register("warped_wartful_egg", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> VENOMOUS_FANG = ITEMS.register("venomous_fang", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> GRAVE_DUST = ITEMS.register("grave_dust", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> RAGING_MATTER = ITEMS.register("raging_matter", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> ICE_CUBE = ITEMS.register("ice_cube", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> VOID_KEY = ITEMS.register("void_key", id -> new VoidKeyItem(properties(id)));
    public static final DeferredHolder<Item, Item> VOID_ECHO = ITEMS.register("void_echo", id -> new Item(properties(id).fireResistant()));
    public static final DeferredHolder<Item, Item> SOUL_RUBY = ITEMS.register("soul_ruby", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> EMPTY_FOCUS = ITEMS.register("empty_focus", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> ANIMATION_CORE = ITEMS.register("animation_core", id -> new AnimationCore(properties(id)));
    public static final DeferredHolder<Item, Item> HUNGER_CORE = ITEMS.register("hunger_core", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> WIND_CORE = ITEMS.register("wind_core", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> MYSTIC_CORE = ITEMS.register("mystic_core", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> VOID_SHARD = ITEMS.register("void_shard", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> OMINOUS_SHARD = ITEMS.register("ominous_shard", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> OMINOUS_ORB = ITEMS.register("ominous_orb", id -> new RepeatCraftItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, Item> HEART_OF_THE_NIGHT = ITEMS.register("heart_of_the_night", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> CAULDRON_LADLE = ITEMS.register("cauldron_ladle", id -> new SingleStackItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, Item> OMINOUS_SADDLE = ITEMS.register("ominous_saddle", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> IRON_TRAMPLER_ARMOR = ITEMS.register("iron_trampler_armor", id -> new TramplerArmorItem(5, "iron", properties(id)));
    public static final DeferredHolder<Item, Item> GOLD_TRAMPLER_ARMOR = ITEMS.register("gold_trampler_armor", id -> new TramplerArmorItem(7, "gold", properties(id)));
    public static final DeferredHolder<Item, Item> DIAMOND_TRAMPLER_ARMOR = ITEMS.register("diamond_trampler_armor", id -> new TramplerArmorItem(11, "diamond", properties(id)));
    public static final DeferredHolder<Item, Item> NETHERITE_TRAMPLER_ARMOR = ITEMS.register("netherite_trampler_armor", id -> new TramplerArmorItem(15, "netherite", properties(id).stacksTo(1).fireResistant()));
    public static final DeferredHolder<Item, Item> IRON_RAVAGER_ARMOR = ITEMS.register("iron_ravager_armor", id -> new RavagerArmorItem(7, "iron", properties(id)));
    public static final DeferredHolder<Item, Item> GOLD_RAVAGER_ARMOR = ITEMS.register("gold_ravager_armor", id -> new RavagerArmorItem(11, "gold", properties(id)));
    public static final DeferredHolder<Item, Item> DIAMOND_RAVAGER_ARMOR = ITEMS.register("diamond_ravager_armor", id -> new RavagerArmorItem(15, "diamond", properties(id)));
    public static final DeferredHolder<Item, Item> NETHERITE_RAVAGER_ARMOR = ITEMS.register("netherite_ravager_armor", id -> new RavagerArmorItem(20, "netherite", properties(id).stacksTo(1).fireResistant()));
    public static final DeferredHolder<Item, Item> WITHERED_MANUSCRIPT = ITEMS.register("withered_manuscript", id -> new Item(properties(id).fireResistant()));
    public static final DeferredHolder<Item, Item> SHROUDED_BLUEPRINT = ITEMS.register("shrouded_blueprint", id -> new Item(properties(id).fireResistant()));
    public static final DeferredHolder<Item, Item> FORBIDDEN_PIECE = ITEMS.register("forbidden_piece", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> FORBIDDEN_FRAGMENT = ITEMS.register("forbidden_fragment", id -> new ItemBase(properties(id)));

    public static final DeferredHolder<Item, Item> FEET_OF_FROG = ITEMS.register("feet_of_frog", id -> new Item(properties(id).food(Foods.COD)));
    public static final DeferredHolder<Item, Item> COOKED_FEET_OF_FROG = ITEMS.register("cooked_feet_of_frog", id -> new Item(properties(id).food(Foods.COOKED_COD)));

    public static final DeferredHolder<Item, Item> VOID_BOTTLE = ITEMS.register("void_bottle", id -> new VoidBottleItem(properties(id)));
    public static final DeferredHolder<Item, Item> VOID_BUCKET = ITEMS.register("void_bucket", id -> new BucketItem(ModFluids.VOID_FLUID_SOURCE.get(), properties(id).craftRemainder(Items.BUCKET).stacksTo(1)));

    public static final DeferredHolder<Item, Item> END_MUD_BOTTLE = ITEMS.register("end_mud_bottle", id -> new Item(properties(id).craftRemainder(Items.GLASS_BOTTLE)));
    public static final DeferredHolder<Item, Item> END_MUD_BUCKET = ITEMS.register("end_mud_bucket", id -> new BucketItem(ModFluids.END_MUD_FLUID_SOURCE.get(), properties(id).craftRemainder(Items.BUCKET).stacksTo(1)));

    public static final DeferredHolder<Item, Item> END_MINERAL_BOTTLE = ITEMS.register("end_mineral_bottle", id -> new Item(properties(id).craftRemainder(Items.GLASS_BOTTLE)));
    public static final DeferredHolder<Item, Item> END_MINERAL_BUCKET = ITEMS.register("end_mineral_bucket", id -> new BucketItem(ModFluids.END_MINERAL_FLUID_SOURCE.get(), properties(id).craftRemainder(Items.BUCKET).stacksTo(1)));

    public static final DeferredHolder<Item, Item> PHILOSOPHERS_STONE = ITEMS.register("philosophers_stone", id -> new PhilosophersStone(properties(id)));
    public static final DeferredHolder<Item, Item> DARK_SCROLL = ITEMS.register("dark_scroll", id -> new DarkScrollItem(properties(id)));
    public static final DeferredHolder<Item, Item> BLAZING_HORN = ITEMS.register("blazing_horn", id -> new BlazingHornItem(properties(id)));
    public static final DeferredHolder<Item, Item> MAGIC_EMERALD = ITEMS.register("magic_emerald", id -> new Item(properties(id).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
    public static final DeferredHolder<Item, Item> SOUL_EMERALD = ITEMS.register("soul_emerald", id -> new Item(properties(id).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
    public static final DeferredHolder<Item, Item> UNHOLY_BLOOD = ITEMS.register("unholy_blood", id -> new UnholyBloodItem(properties(id)));
    public static final DeferredHolder<Item, Item> SOUL_TRANSFER = ITEMS.register("soul_transfer", id -> new SoulTransferItem(properties(id)));
    public static final DeferredHolder<Item, Item> FLAME_CAPTURE = ITEMS.register("flame_capture", key -> new FlameCaptureItem(properties(key)));
    public static final DeferredHolder<Item, Item> SNAP_FUNGUS = ITEMS.register("snap_fungus", id -> new SnapFungusItem(properties(id)));
    public static final DeferredHolder<Item, Item> BLAST_FUNGUS = ITEMS.register("blast_fungus", id -> new BlastFungusItem(properties(id)));
    public static final DeferredHolder<Item, Item> BERSERK_FUNGUS = ITEMS.register("berserk_fungus", id -> new BerserkFungusItem(properties(id)));
    public static final DeferredHolder<Item, Item> WARTFUL_EGG = ITEMS.register("wartful_egg", id -> new WartlingEggItem(properties(id)));
    public static final DeferredHolder<Item, Item> RED_MOSS_GROWTH = ITEMS.register("red_moss_growth", id -> new RedMossGrowthItem(properties(id)));
    public static final DeferredHolder<Item, Item> CHORUS_GROWTH = ITEMS.register("chorus_growth", id -> new ChorusGrowthItem(properties(id)));
    public static final DeferredHolder<Item, Item> HENBANE_FLOWER = ITEMS.register("henbane_flower", id -> new Item(properties(id).food(ModFoods.POISONOUS_HERB, ModFoods.henbane())));
    public static final DeferredHolder<Item, Item> NIGHTSHADE_BLOSSOM = ITEMS.register("nightshade_blossom", id -> new Item(properties(id).food(ModFoods.POISONOUS_HERB, ModFoods.nightshade())));
    public static final DeferredHolder<Item, Item> QUICK_GROWING_SEED = ITEMS.register("quick_growing_seed", id -> new QuickGrowSeedItem(properties(id), false));
    public static final DeferredHolder<Item, Item> POISON_QUILL_SEED = ITEMS.register("poison_quill_seed", id -> new QuickGrowSeedItem(properties(id), true));
    public static final DeferredHolder<Item, Item> REFUSE_BOTTLE = ITEMS.register("refuse_bottle", id -> new RefuseBottleItem(properties(id)));
    public static final DeferredHolder<Item, Item> RESILIENCE_LOTION = ITEMS.register("resilience_lotion", id -> new UnguentItem(properties(id).craftRemainder(Items.GLASS_BOTTLE).stacksTo(16), new MobEffectInstance(MobEffects.RESISTANCE, MathHelper.minutesToTicks(3))));
    public static final DeferredHolder<Item, Item> AGING_CREAM = ITEMS.register("aging_cream", id -> new UnguentItem(properties(id).craftRemainder(Items.GLASS_BOTTLE).stacksTo(16), new MobEffectInstance(GoetyEffects.WANE, MathHelper.minutesToTicks(3)), new MobEffectInstance(GoetyEffects.SAPPED, MathHelper.minutesToTicks(3))));
    public static final DeferredHolder<Item, Item> FLYING_OINTMENT = ITEMS.register("flying_ointment", id -> new FlyingOintmentItem(properties(id).craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)));
    public static final DeferredHolder<Item, Item> ILL_BOMB = ITEMS.register("ill_bomb", id -> new IllBombItem(properties(id)));
    public static final DeferredHolder<Item, Item> OMINOUS_SHACKLES = ITEMS.register("ominous_shackles", id -> new OminousShacklesItem(properties(id)));
    public static final DeferredHolder<Item, Item> REPAIR_PUTTY = ITEMS.register("repair_putty", id -> new RepairPuttyItem(properties(id)));
    public static final DeferredHolder<Item, Item> CRYPTIC_EYE = ITEMS.register("cryptic_eye", id -> new CrypticEyeItem(properties(id)));
    public static final DeferredHolder<Item, Item> VOIDED_EYE = ITEMS.register("void_eye", id -> new VoidEyeItem(properties(id)));
    public static final DeferredHolder<Item, Item> COMMAND_HORN = ITEMS.register("command_horn", id -> new CommandHorn(properties(id)));
    public static final DeferredHolder<Item, Item> RAIDING_HORN = ITEMS.register("raiding_horn", id -> new RaidingHorn(properties(id)));
    public static final DeferredHolder<Item, Item> ESOTERIC_TESSERACT = ITEMS.register("esoteric_tesseract", id -> new EsotericTesseract(properties(id)));
    public static final DeferredHolder<Item, Item> EMPTY_SOUL_JAR = ITEMS.register("empty_soul_jar", id -> new ItemBase(properties(id)));
    public static final DeferredHolder<Item, Item> SOUL_JAR = ITEMS.register("soul_jar", id -> new SoulJar(properties(id)));
    public static final DeferredHolder<Item, Item> HOWLING_SOUL = ITEMS.register("howling_soul", id -> new HowlingSoul(properties(id)));
    public static final DeferredHolder<Item, Item> BLAZING_HELM = ITEMS.register("blazing_helm", id -> new BlazingHelm(properties(id)));
    public static final DeferredHolder<Item, Item> TAGLOCK_KIT = ITEMS.register("taglock_kit", id -> new TaglockKit(properties(id)));
    public static final DeferredHolder<Item, Item> WAYSTONE = ITEMS.register("waystone", id -> new WaystoneItem(properties(id)));
    public static final DeferredHolder<Item, Item> TRANSFER_SCROLL = ITEMS.register("transfer_scroll", id -> new TransferScroll(properties(id)));
    public static final DeferredHolder<Item, Item> ARCA_COMPASS = ITEMS.register("arca_compass", id -> new ArcaCompassItem(properties(id)));
    public static final DeferredHolder<Item, Item> PATROL_PLAN = ITEMS.register("patrol_plan", id -> new PatrolPlan(properties(id)));
    public static final DeferredHolder<Item, Item> GRIMOIRE_OF_GRUDGES = ITEMS.register("grimoire_of_grudges", id -> new GrudgeGrimoire(properties(id)));
    public static final DeferredHolder<Item, Item> GRIMOIRE_OF_GOODWILL = ITEMS.register("grimoire_of_goodwill", id -> new GoodwillGrimoire(properties(id)));
    public static final DeferredHolder<Item, Item> GRIMOIRE_OF_GROUNDING = ITEMS.register("grimoire_of_grounding", id -> new GroundGrimoire(properties(id)));

    public static final DeferredHolder<Item, Item> RAVAGING_SCROLL = ITEMS.register("ravaging_scroll", id -> new Scroll(ResearchScroll.scrollProperties().setId(ResourceKey.create(Registries.ITEM, id)), ResearchList.RAVAGING));
    public static final DeferredHolder<Item, Item> WARRED_SCROLL = ITEMS.register("warred_scroll", id -> new Scroll(ResearchScroll.scrollProperties().setId(ResourceKey.create(Registries.ITEM, id)), ResearchList.WARRED));
    public static final DeferredHolder<Item, Item> BURIED_SCROLL = ITEMS.register("buried_scroll", id -> new Scroll(ResearchScroll.scrollProperties().setId(ResourceKey.create(Registries.ITEM, id)), ResearchList.BURIED));
    public static final DeferredHolder<Item, Item> HAUNTING_SCROLL = ITEMS.register("haunting_scroll", id -> new Scroll(ResearchScroll.scrollProperties().setId(ResourceKey.create(Registries.ITEM, id)), ResearchList.HAUNTING));
    public static final DeferredHolder<Item, Item> FRONT_SCROLL = ITEMS.register("front_scroll", id -> new Scroll(ResearchScroll.scrollProperties().setId(ResourceKey.create(Registries.ITEM, id)), ResearchList.FRONT));
    public static final DeferredHolder<Item, Item> MISTRAL_SCROLL = ITEMS.register("mistral_scroll", id -> new Scroll(ResearchScroll.scrollProperties().setId(ResourceKey.create(Registries.ITEM, id)), ResearchList.MISTRAL));
    public static final DeferredHolder<Item, Item> FLORAL_SCROLL = ITEMS.register("floral_scroll", id -> new Scroll(ResearchScroll.scrollProperties().setId(ResourceKey.create(Registries.ITEM, id)), ResearchList.FLORAL));
    public static final DeferredHolder<Item, Item> BYGONE_SCROLL = ITEMS.register("bygone_scroll", id -> new Scroll(ResearchScroll.fireResistant().setId(ResourceKey.create(Registries.ITEM, id)), ResearchList.BYGONE));
    public static final DeferredHolder<Item, Item> TERMINUS_SCROLL = ITEMS.register("terminus_scroll", id -> new ExtraScroll(ResearchScroll.fireResistant().setId(ResourceKey.create(Registries.ITEM, id)), ResearchList.TERMINUS, ResearchList.WARRED));
    public static final DeferredHolder<Item, Item> FORBIDDEN_SCROLL = ITEMS.register("forbidden_scroll", id -> new ForbiddenScroll(ResearchScroll.fireResistant().setId(ResourceKey.create(Registries.ITEM, id))));

    public static final DeferredHolder<Item, Item> UNDEATH_POTION = ITEMS.register("undeath_potion", id -> new UndeathPotionItem(properties(id)));

    public static final DeferredHolder<Item, Item> BREW = ITEMS.register("brew", id -> new BrewItem(properties(id)));
    public static final DeferredHolder<Item, Item> SPLASH_BREW = ITEMS.register("splash_brew", id -> new SplashBrewItem(properties(id)));
    public static final DeferredHolder<Item, Item> LINGERING_BREW = ITEMS.register("lingering_brew", id -> new LingeringBrewItem(properties(id)));
    public static final DeferredHolder<Item, Item> GAS_BREW = ITEMS.register("gas_brew", id -> new SplashBrewItem(properties(id)));

    public static final DeferredHolder<Item, Item> TREASURE_POUCH = ITEMS.register("treasure_pouch", id -> new TreasurePouchItem(properties(id)));

    public static final DeferredHolder<Item, Item> HAUNTED_BOAT = ITEMS.register("haunted_boat", id -> new ModBoatItem(false, ModBoat.Type.HAUNTED, properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, Item> HAUNTED_CHEST_BOAT = ITEMS.register("haunted_chest_boat", id -> new ModBoatItem(true, ModBoat.Type.HAUNTED, properties(id).stacksTo(1)));

    public static final DeferredHolder<Item, Item> ROTTEN_BOAT = ITEMS.register("rotten_boat", id -> new ModBoatItem(false, ModBoat.Type.ROTTEN, properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, Item> ROTTEN_CHEST_BOAT = ITEMS.register("rotten_chest_boat", id -> new ModBoatItem(true, ModBoat.Type.ROTTEN, properties(id).stacksTo(1)));

    public static final DeferredHolder<Item, Item> MARSH_BOAT = ITEMS.register("marsh_boat", id -> new ModBoatItem(false, ModBoat.Type.MARSH, properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, Item> MARSH_CHEST_BOAT = ITEMS.register("marsh_chest_boat", id -> new ModBoatItem(true, ModBoat.Type.MARSH, properties(id).stacksTo(1)));

    public static final DeferredHolder<Item, Item> WINDSWEPT_BOAT = ITEMS.register("windswept_boat", id -> new ModBoatItem(false, ModBoat.Type.WINDSWEPT, properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, Item> WINDSWEPT_CHEST_BOAT = ITEMS.register("windswept_chest_boat", id -> new ModBoatItem(true, ModBoat.Type.WINDSWEPT, properties(id).stacksTo(1)));

    public static final DeferredHolder<Item, Item> PINE_BOAT = ITEMS.register("pine_boat", id -> new ModBoatItem(false, ModBoat.Type.PINE, properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, Item> PINE_CHEST_BOAT = ITEMS.register("pine_chest_boat", id -> new ModBoatItem(true, ModBoat.Type.PINE, properties(id).stacksTo(1)));

    public static final DeferredHolder<Item, Item> CHORUS_BOAT = ITEMS.register("chorus_boat", id -> new ModBoatItem(false, ModBoat.Type.CHORUS, properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, Item> CHORUS_CHEST_BOAT = ITEMS.register("chorus_chest_boat", id -> new ModBoatItem(true, ModBoat.Type.CHORUS, properties(id).stacksTo(1)));

    public static final DeferredHolder<Item, Item> CORRUPT_CHORUS_BOAT = ITEMS.register("corrupt_chorus_boat", id -> new ModBoatItem(false, ModBoat.Type.CORRUPT_CHORUS, properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, Item> CORRUPT_CHORUS_CHEST_BOAT = ITEMS.register("corrupt_chorus_chest_boat", id -> new ModBoatItem(true, ModBoat.Type.CORRUPT_CHORUS, properties(id).stacksTo(1)));

    public static final DeferredHolder<Item, Item> HAUNTED_BROOM = ITEMS.register("haunted_broom", id -> new HauntedBroomItem(properties(id)));

    public static final DeferredHolder<Item, Item> HAUNTED_ARMOR_STAND = ITEMS.register("haunted_armor_stand", id -> new HauntedArmorStandItem(properties(id)));
    public static final DeferredHolder<Item, Item> HAUNTED_PAINTING = ITEMS.register("haunted_painting", id -> new HauntedPaintingItem(properties(id)));

    public static final DeferredHolder<Item, Item> CROSS_BANNER_PATTERN = ITEMS.register("cross_banner_pattern", id -> new Item(properties(id).stacksTo(1).delayedComponent(DataComponents.PROVIDES_BANNER_PATTERNS,
                    context -> context.getOrThrow(ModTags.BannerPatterns.PATTERN_ITEM_CROSS))));
    public static final DeferredHolder<Item, Item> GALE_BANNER_PATTERN = ITEMS.register("gale_banner_pattern", id -> new Item(properties(id).stacksTo(1).delayedComponent(DataComponents.PROVIDES_BANNER_PATTERNS,
                    context -> context.getOrThrow(ModTags.BannerPatterns.PATTERN_ITEM_GALE))));
    public static final DeferredHolder<Item, Item> MOON_BANNER_PATTERN = ITEMS.register("moon_banner_pattern", id -> new Item(properties(id).stacksTo(1).delayedComponent(DataComponents.PROVIDES_BANNER_PATTERNS,
                    context -> context.getOrThrow(ModTags.BannerPatterns.PATTERN_ITEM_MOON))));

    //Curios
    public static final DeferredHolder<Item, Item> FOCUS_BAG = ITEMS.register("focus_bag", id -> new FocusBag(properties(id)));
    public static final DeferredHolder<Item, Item> FOCUS_PACK = ITEMS.register("focus_pack", id -> new FocusPack(properties(id)));
    public static final DeferredHolder<Item, Item> BREW_BAG = ITEMS.register("brew_bag", id -> new BrewBag(properties(id)));
    public static final DeferredHolder<Item, SingleStackItem> RING_OF_WANT = ITEMS.register("ring_of_want", id -> new RingItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> RING_OF_THIRST = ITEMS.register("ring_of_thirst", id -> new RingItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> RING_OF_FORCE = ITEMS.register("ring_of_force", id -> new RingItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> RING_OF_THE_FORGE = ITEMS.register("ring_of_the_forge", id -> new RingItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> RING_OF_THE_DRAGON = ITEMS.register("ring_of_the_dragon", id -> new RingItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> RING_OF_WRECKING = ITEMS.register("ring_of_wrecking", id -> new RingItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> PENDANT_OF_HUNGER = ITEMS.register("pendant_of_hunger", id -> new PendantOfHungerItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> TARGETING_MONOCLE = ITEMS.register("targeting_monocle", id -> new TargetingMonocleItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> DARK_HAT = ITEMS.register("dark_hat", id -> new MagicHatItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> DARK_CROWN = ITEMS.register("dark_crown", id -> new MagicHatItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> GRAND_TURBAN = ITEMS.register("grand_turban", id -> new MagicHatItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> FROST_CROWN = ITEMS.register("frost_crown", id -> new MagicCrownItem(properties(id).stacksTo(1), SpellType.FROST));
    public static final DeferredHolder<Item, SingleStackItem> WIND_CROWN = ITEMS.register("wind_crown", id -> new MagicCrownItem(properties(id).stacksTo(1), SpellType.WIND));
    public static final DeferredHolder<Item, SingleStackItem> STORM_CROWN = ITEMS.register("storm_crown", id -> new MagicCrownItem(properties(id).stacksTo(1), SpellType.STORM));
    public static final DeferredHolder<Item, SingleStackItem> WILD_CROWN = ITEMS.register("wild_crown", id -> new MagicCrownItem(properties(id).stacksTo(1), SpellType.WILD));
    public static final DeferredHolder<Item, SingleStackItem> ABYSS_CROWN = ITEMS.register("abyss_crown", id -> new MagicCrownItem(properties(id).stacksTo(1), SpellType.ABYSS));
    public static final DeferredHolder<Item, SingleStackItem> VOID_CROWN = ITEMS.register("void_crown", id -> new MagicCrownItem(properties(id).stacksTo(1), SpellType.VOID));
    public static final DeferredHolder<Item, SingleStackItem> NETHER_CROWN = ITEMS.register("nether_crown", id -> new MagicCrownItem(properties(id).fireResistant().stacksTo(1), SpellType.NETHER));
    public static final DeferredHolder<Item, SingleStackItem> NECRO_CROWN = ITEMS.register("necro_crown", id -> new NecroGarbs.NecroCrownItem(false, properties(id)));
    public static final DeferredHolder<Item, SingleStackItem> NAMELESS_CROWN = ITEMS.register("nameless_crown", id -> new NecroGarbs.NecroCrownItem(true, properties(id)));
    public static final DeferredHolder<Item, SingleStackItem> AMETHYST_NECKLACE = ITEMS.register("amethyst_necklace", id -> new SingleStackItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> WITCH_HAT = ITEMS.register("witch_hat", id -> new WitchHatItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> WITCH_HAT_HEDGE = ITEMS.register("witch_hat_hedge", id -> new WitchHatItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> CRONE_HAT = ITEMS.register("crone_hat", id -> new WitchHatItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> UNHOLY_HAT = ITEMS.register("unholy_hat", id -> new UnholyHatItem(properties(id)));
    public static final DeferredHolder<Item, SingleStackItem> UNHOLY_HAT_HALO = ITEMS.register("unholy_hat_halo", id -> new UnholyHatItem(properties(id)));
    public static final DeferredHolder<Item, SingleStackItem> DARK_ROBE = ITEMS.register("dark_robe", id -> new MagicRobeItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> DARK_ROBE_FANCY = ITEMS.register("dark_robe_fancy", id -> new MagicRobeItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> GRAND_ROBE = ITEMS.register("grand_robe", id -> new MagicRobeItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> NECRO_CAPE = ITEMS.register("necro_cape", id -> new NecroGarbs.NecroCapeItem(false, properties(id)));
    public static final DeferredHolder<Item, SingleStackItem> NAMELESS_CAPE = ITEMS.register("nameless_cape", id -> new NecroGarbs.NecroCapeItem(true, properties(id)));
    public static final DeferredHolder<Item, SingleStackItem> ILLUSION_ROBE = ITEMS.register("illusion_robe", id -> new IllusionRobeItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> ILLUSION_ROBE_MIRROR = ITEMS.register("illusion_robe_mirror", id -> new IllusionRobeItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> GEO_ROBE = ITEMS.register("geo_robe", id -> new SingleStackItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> FROST_ROBE = ITEMS.register("frost_robe", id -> new FrostRobeItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> FROST_ROBE_CRYO = ITEMS.register("frost_robe_cryo", id -> new FrostRobeItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> WIND_ROBE = ITEMS.register("wind_robe", id -> new WindyRobeItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> STORM_ROBE = ITEMS.register("storm_robe", id -> new WindyRobeItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> WILD_ROBE = ITEMS.register("wild_robe", id -> new WildRobeItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> ABYSS_ROBE = ITEMS.register("abyss_robe", id -> new AbyssRobeItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> VOID_ROBE = ITEMS.register("void_robe", id -> new VoidRobeItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> WITCH_ROBE = ITEMS.register("witch_robe", id -> new WitchRobeItem(properties(id)));
    public static final DeferredHolder<Item, SingleStackItem> WITCH_ROBE_HEDGE = ITEMS.register("witch_robe_hedge", id -> new WitchRobeItem(properties(id)));
    public static final DeferredHolder<Item, SingleStackItem> WARLOCK_ROBE = ITEMS.register("warlock_robe", id -> new WarlockRobeItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> WARLOCK_ROBE_DARK = ITEMS.register("warlock_robe_dark", id -> new WarlockRobeItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> WARLOCK_SASH = ITEMS.register("warlock_sash", id -> new WarlockGarmentItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> NETHER_ROBE = ITEMS.register("nether_robe", id -> new NetherRobeItem(properties(id)));
    public static final DeferredHolder<Item, SingleStackItem> NETHER_ROBE_WARPED = ITEMS.register("nether_robe_warped", id -> new NetherRobeItem(properties(id)));
    public static final DeferredHolder<Item, SingleStackItem> UNHOLY_ROBE = ITEMS.register("unholy_robe", id -> new UnholyRobeItem(properties(id)));
    public static final DeferredHolder<Item, SingleStackItem> ETERNAL_CAULDRON = ITEMS.register("eternal_cauldron", id -> new EternalCauldronItem(properties(id)));
    public static final DeferredHolder<Item, SingleStackItem> SEA_AMULET = ITEMS.register("sea_amulet", id -> new SeaAmuletItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> FELINE_AMULET = ITEMS.register("feline_amulet", id -> new SingleStackItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> ALARMING_CHARM = ITEMS.register("alarming_charm", id -> new SingleStackItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> OMINOUS_CHARM = ITEMS.register("ominous_charm", id -> new OminousCharmItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> WAYFARERS_BELT = ITEMS.register("wayfarers_belt", id -> new WayfarersBeltItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> SPITEFUL_BELT = ITEMS.register("spiteful_belt", id -> new SingleStackItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> STAR_AMULET = ITEMS.register("star_amulet", id -> new SingleFoiledStackItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> GRAVE_GLOVE = ITEMS.register("grave_glove", id -> new GloveItem(properties(id).stacksTo(1)));
    public static final DeferredHolder<Item, SingleStackItem> THRASH_GLOVE = ITEMS.register("thrash_glove", id -> new GloveItem(properties(id).stacksTo(1)));

    //Artifacts
    public static final DeferredHolder<Item, SingleStackItem> SOUL_HEALER = ITEMS.register("soul_healer", id -> new SoulHealer(properties(id)));

    //Focus
    ///Magic
    public static final DeferredHolder<Item, Item> VEXING_FOCUS = ITEMS.register("vexing_focus", id -> new MagicFocus(properties(id), ModSpells.VEXING));
    public static final DeferredHolder<Item, Item> BITING_FOCUS = ITEMS.register("biting_focus", id -> new MagicFocus(properties(id), ModSpells.BITING));
    public static final DeferredHolder<Item, Item> FEAST_FOCUS = ITEMS.register("feast_focus", id -> new MagicFocus(properties(id), ModSpells.FEAST));
    public static final DeferredHolder<Item, Item> TEETH_FOCUS = ITEMS.register("teeth_focus", id -> new MagicFocus(properties(id), ModSpells.TEETH));
    public static final DeferredHolder<Item, Item> SHREDDING_FOCUS = ITEMS.register("shredding_focus", id -> new MagicFocus(properties(id), ModSpells.SHREDDING));
    public static final DeferredHolder<Item, Item> ILLUSION_FOCUS = ITEMS.register("illusion_focus", id -> new MagicFocus(properties(id), ModSpells.ILLUSION));
    public static final DeferredHolder<Item, Item> IGNITE_FOCUS = ITEMS.register("ignite_focus", id -> new MagicFocus(properties(id), ModSpells.IGNITE));
    public static final DeferredHolder<Item, Item> SOUL_BOLT_FOCUS = ITEMS.register("soul_bolt_focus", id -> new MagicFocus(properties(id), ModSpells.SOUL_BOLT));
    public static final DeferredHolder<Item, Item> MAGIC_BOLT_FOCUS = ITEMS.register("magic_bolt_focus", id -> new MagicFocus(properties(id), ModSpells.MAGIC_BOLT));
    public static final DeferredHolder<Item, Item> SWORD_FOCUS = ITEMS.register("sword_focus", id -> new MagicFocus(properties(id), ModSpells.SWORD));
    public static final DeferredHolder<Item, Item> SOUL_LIGHT_FOCUS = ITEMS.register("soul_light_focus", id -> new MagicFocus(properties(id), ModSpells.SOUL_LIGHT));
    public static final DeferredHolder<Item, Item> GLOW_LIGHT_FOCUS = ITEMS.register("glow_light_focus", id -> new MagicFocus(properties(id), ModSpells.GLOW_LIGHT));
    public static final DeferredHolder<Item, Item> ILLUMINATE_FOCUS = ITEMS.register("illuminate_focus", id -> new MagicFocus(properties(id), ModSpells.ILLUMINATE));
    public static final DeferredHolder<Item, Item> CRAFTING_FOCUS = ITEMS.register("crafting_focus", id -> new MagicFocus(properties(id), ModSpells.CRAFTING));
    public static final DeferredHolder<Item, Item> IRON_HIDE_FOCUS = ITEMS.register("iron_hide_focus", id -> new MagicFocus(properties(id), ModSpells.IRON_HIDE));
    public static final DeferredHolder<Item, Item> BULWARK_FOCUS = ITEMS.register("bulwark_focus", id -> new MagicFocus(properties(id), ModSpells.BULWARK));
    public static final DeferredHolder<Item, Item> SOUL_HEAL_FOCUS = ITEMS.register("soul_heal_focus", id -> new MagicFocus(properties(id), ModSpells.SOUL_HEAL));
    public static final DeferredHolder<Item, Item> SHOCKWAVE_FOCUS = ITEMS.register("shockwave_focus", id -> new MagicFocus(properties(id), ModSpells.SHOCKWAVE));
    public static final DeferredHolder<Item, Item> WEAKENING_FOCUS = ITEMS.register("weakening_focus", id -> new MagicFocus(properties(id), ModSpells.WEAKENING));
    public static final DeferredHolder<Item, Item> ARROW_RAIN_FOCUS = ITEMS.register("arrow_rain_focus", id -> new MagicFocus(properties(id), ModSpells.ARROW_RAIN));
    public static final DeferredHolder<Item, Item> TELEKINESIS_FOCUS = ITEMS.register("telekinesis_focus", id -> new MagicFocus(properties(id), ModSpells.TELEKINESIS));
    public static final DeferredHolder<Item, Item> COMMAND_FOCUS = ITEMS.register("command_focus", id -> new CommandFocus(properties(id)));
    public static final DeferredHolder<Item, Item> ORDER_FOCUS = ITEMS.register("order_focus", id -> new OrderFocus(properties(id)));
    public static final DeferredHolder<Item, Item> SONIC_BOOM_FOCUS = ITEMS.register("sonic_boom_focus", id -> new MagicFocus(properties(id), ModSpells.SONIC_BOOM));
    public static final DeferredHolder<Item, Item> CORRUPTION_FOCUS = ITEMS.register("corruption_focus", id -> new MagicFocus(properties(id), ModSpells.CORRUPTION));

    ///Necromancy
    public static final DeferredHolder<Item, Item> ROTTING_FOCUS = ITEMS.register("rotting_focus", id -> new MagicFocus(properties(id), ModSpells.ROTTING));
    public static final DeferredHolder<Item, Item> OSSEOUS_FOCUS = ITEMS.register("osseous_focus", id -> new MagicFocus(properties(id), ModSpells.OSSEOUS));
    public static final DeferredHolder<Item, Item> GHOST_FIRE_FOCUS = ITEMS.register("ghost_fire_focus", id -> new MagicFocus(properties(id), ModSpells.GHOST_FIRE));
    public static final DeferredHolder<Item, Item> REAPING_FOCUS = ITEMS.register("reaping_focus", id -> new MagicFocus(properties(id), ModSpells.REAPING));
    public static final DeferredHolder<Item, Item> SPOOKY_FOCUS = ITEMS.register("spooky_focus", id -> new MagicFocus(properties(id), ModSpells.SPOOKY));
    public static final DeferredHolder<Item, Item> PHANTASM_FOCUS = ITEMS.register("phantasm_focus", id -> new MagicFocus(properties(id), ModSpells.PHANTASM));
    public static final DeferredHolder<Item, Item> VANGUARD_FOCUS = ITEMS.register("vanguard_focus", id -> new MagicFocus(properties(id), ModSpells.VANGUARD));
    public static final DeferredHolder<Item, Item> BLACKGUARD_FOCUS = ITEMS.register("blackguard_focus", id -> new MagicFocus(properties(id), ModSpells.BLACKGUARD));
    public static final DeferredHolder<Item, Item> LEECHING_FOCUS = ITEMS.register("leeching_focus", id -> new MagicFocus(properties(id), ModSpells.LEECHING));
    public static final DeferredHolder<Item, Item> KILLING_FOCUS = ITEMS.register("killing_focus", id -> new MagicFocus(properties(id), ModSpells.KILLING));
    public static final DeferredHolder<Item, Item> SKULL_FOCUS = ITEMS.register("skull_focus", id -> new MagicFocus(properties(id), ModSpells.SKULL));

    ///Geomancy
    public static final DeferredHolder<Item, Item> BARRICADE_FOCUS = ITEMS.register("barricade_focus", id -> new MagicFocus(properties(id), ModSpells.BARRICADE));
    public static final DeferredHolder<Item, Item> QUAKING_FOCUS = ITEMS.register("quaking_focus", id -> new MagicFocus(properties(id), ModSpells.QUAKING));
    public static final DeferredHolder<Item, Item> EARTH_PUNCH_FOCUS = ITEMS.register("earth_punch_focus", id -> new MagicFocus(properties(id), ModSpells.EARTH_PUNCH));
    public static final DeferredHolder<Item, Item> SMACK_STONE_FOCUS = ITEMS.register("smack_stone_focus", id -> new MagicFocus(properties(id), ModSpells.SMACK_STONE));
    public static final DeferredHolder<Item, Item> TEMBLOR_CLAP_FOCUS = ITEMS.register("temblor_clap_focus", id -> new MagicFocus(properties(id), ModSpells.TEMBLOR_CLAP));
    public static final DeferredHolder<Item, Item> MINISTROUS_FOCUS = ITEMS.register("ministrous_focus", id -> new MagicFocus(properties(id), ModSpells.MINISTROUS));
    public static final DeferredHolder<Item, Item> PULVERIZE_FOCUS = ITEMS.register("pulverize_focus", id -> new MagicFocus(properties(id), ModSpells.PULVERIZE));
    public static final DeferredHolder<Item, Item> ROTATION_FOCUS = ITEMS.register("rotation_focus", id -> new MagicFocus(properties(id), ModSpells.ROTATION));
    public static final DeferredHolder<Item, Item> BURROWING_FOCUS = ITEMS.register("burrowing_focus", id -> new MagicFocus(properties(id), ModSpells.BURROWING));
    public static final DeferredHolder<Item, Item> SENSING_FOCUS = ITEMS.register("sensing_focus", id -> new MagicFocus(properties(id), ModSpells.SENSING));
    public static final DeferredHolder<Item, Item> SCATTER_FOCUS = ITEMS.register("scatter_focus", id -> new MagicFocus(properties(id), ModSpells.SCATTER));
    public static final DeferredHolder<Item, Item> ERUPTION_FOCUS = ITEMS.register("eruption_focus", id -> new MagicFocus(properties(id), ModSpells.ERUPTION));

    ///Frost
    public static final DeferredHolder<Item, Item> FROST_BREATH_FOCUS = ITEMS.register("frost_breath_focus", id -> new MagicFocus(properties(id), ModSpells.FROST_BREATH));
    public static final DeferredHolder<Item, Item> ICE_SPIKE_FOCUS = ITEMS.register("ice_spike_focus", id -> new MagicFocus(properties(id), ModSpells.ICE_SPIKE));
    public static final DeferredHolder<Item, Item> ICE_STORM_FOCUS = ITEMS.register("ice_storm_focus", id -> new MagicFocus(properties(id), ModSpells.ICE_STORM));
    public static final DeferredHolder<Item, Item> HAIL_FOCUS = ITEMS.register("hail_focus", id -> new MagicFocus(properties(id), ModSpells.HAIL));
    public static final DeferredHolder<Item, Item> ICEOLOGY_FOCUS = ITEMS.register("iceology_focus", id -> new MagicFocus(properties(id), ModSpells.ICEOLOGY));
    public static final DeferredHolder<Item, Item> BLIZZARD_FOCUS = ITEMS.register("blizzard_focus", id -> new MagicFocus(properties(id), ModSpells.BLIZZARD));
    public static final DeferredHolder<Item, Item> CHILLING_FOCUS = ITEMS.register("chilling_focus", id -> new MagicFocus(properties(id), ModSpells.CHILLING));
    public static final DeferredHolder<Item, Item> FROST_NOVA_FOCUS = ITEMS.register("frost_nova_focus", id -> new MagicFocus(properties(id), ModSpells.FROST_NOVA));
    public static final DeferredHolder<Item, Item> FROSTBORN_FOCUS = ITEMS.register("frostborn_focus", id -> new MagicFocus(properties(id), ModSpells.FROSTBORN));

    ///Wild
    public static final DeferredHolder<Item, Item> SWARM_FOCUS = ITEMS.register("swarm_focus", id -> new MagicFocus(properties(id), ModSpells.SWARM));
    public static final DeferredHolder<Item, Item> POISON_DART_FOCUS = ITEMS.register("poison_dart_focus", id -> new MagicFocus(properties(id), ModSpells.POISON_DART));
    public static final DeferredHolder<Item, Item> BLOSSOMING_FOCUS = ITEMS.register("blossoming_focus", id -> new MagicFocus(properties(id), ModSpells.BLOSSOMING));
    public static final DeferredHolder<Item, Item> GRAPPLE_FOCUS = ITEMS.register("grapple_focus", id -> new MagicFocus(properties(id), ModSpells.GRAPPLE));
    public static final DeferredHolder<Item, Item> HUNTING_FOCUS = ITEMS.register("hunting_focus", id -> new MagicFocus(properties(id), ModSpells.HUNTING));
    public static final DeferredHolder<Item, Item> MAULING_FOCUS = ITEMS.register("mauling_focus", id -> new MagicFocus(properties(id), ModSpells.MAULING));
    public static final DeferredHolder<Item, Item> SLIMY_FOCUS = ITEMS.register("slimy_focus", id -> new MagicFocus(properties(id), ModSpells.SLIMY));
    public static final DeferredHolder<Item, Item> CARRION_FOCUS = ITEMS.register("carrion_focus", id -> new MagicFocus(properties(id), ModSpells.CARRION));
    public static final DeferredHolder<Item, Item> OVERGROWTH_FOCUS = ITEMS.register("overgrowth_focus", id -> new MagicFocus(properties(id), ModSpells.OVERGROWTH));
    public static final DeferredHolder<Item, Item> ENTANGLING_FOCUS = ITEMS.register("entangling_focus", id -> new MagicFocus(properties(id), ModSpells.ENTANGLING));
    public static final DeferredHolder<Item, Item> WHISPERING_FOCUS = ITEMS.register("whispering_focus", id -> new MagicFocus(properties(id), ModSpells.WHISPERING));
    public static final DeferredHolder<Item, Item> LEAPING_FOCUS = ITEMS.register("leaping_focus", id -> new MagicFocus(properties(id), ModSpells.LEAPING));

    ///Wind
    public static final DeferredHolder<Item, Item> LAUNCH_FOCUS = ITEMS.register("launch_focus", id -> new MagicFocus(properties(id), ModSpells.LAUNCH));
    public static final DeferredHolder<Item, Item> FLYING_FOCUS = ITEMS.register("flying_focus", id -> new MagicFocus(properties(id), ModSpells.FLYING));
    public static final DeferredHolder<Item, Item> CUSHION_FOCUS = ITEMS.register("cushion_focus", id -> new MagicFocus(properties(id), ModSpells.CUSHION));
    public static final DeferredHolder<Item, Item> WHIRLWIND_FOCUS = ITEMS.register("whirlwind_focus", id -> new MagicFocus(properties(id), ModSpells.WHIRLWIND));
    public static final DeferredHolder<Item, Item> CYCLONE_FOCUS = ITEMS.register("cyclone_focus", id -> new MagicFocus(properties(id), ModSpells.CYCLONE));
    public static final DeferredHolder<Item, Item> UPDRAFT_FOCUS = ITEMS.register("updraft_focus", id -> new MagicFocus(properties(id), ModSpells.UPDRAFT));
    public static final DeferredHolder<Item, Item> WIND_BLAST_FOCUS = ITEMS.register("wind_blast_focus", id -> new MagicFocus(properties(id), ModSpells.WIND_BLAST));
    public static final DeferredHolder<Item, Item> RAZOR_WIND_FOCUS = ITEMS.register("razor_wind_focus", id -> new MagicFocus(properties(id), ModSpells.RAZOR_WIND));
    public static final DeferredHolder<Item, Item> TREMBLING_FOCUS = ITEMS.register("trembling_focus", id -> new MagicFocus(properties(id), ModSpells.TREMBLING));

    ///Storm
    public static final DeferredHolder<Item, Item> CHARGE_FOCUS = ITEMS.register("charge_focus", id -> new MagicFocus(properties(id), ModSpells.CHARGE));
    public static final DeferredHolder<Item, Item> SHOCKING_FOCUS = ITEMS.register("shocking_focus", id -> new MagicFocus(properties(id), ModSpells.SHOCKING));
    public static final DeferredHolder<Item, Item> THUNDERBOLT_FOCUS = ITEMS.register("thunderbolt_focus", id -> new MagicFocus(properties(id), ModSpells.THUNDERBOLT));
    public static final DeferredHolder<Item, Item> ELECTROCUTE_FOCUS = ITEMS.register("electrocute_focus", id -> new MagicFocus(properties(id), ModSpells.ELECTROCUTE));
    public static final DeferredHolder<Item, Item> SURGING_FOCUS = ITEMS.register("surging_focus", id -> new MagicFocus(properties(id), ModSpells.SURGING));
    public static final DeferredHolder<Item, Item> SPRIGHTLY_FOCUS = ITEMS.register("sprightly_focus", id -> new MagicFocus(properties(id), ModSpells.SPRIGHTLY));
    public static final DeferredHolder<Item, Item> MONSOON_FOCUS = ITEMS.register("monsoon_focus", id -> new MagicFocus(properties(id), ModSpells.MONSOON));
    public static final DeferredHolder<Item, Item> DISCHARGE_FOCUS = ITEMS.register("discharge_focus", id -> new MagicFocus(properties(id), ModSpells.DISCHARGE));
    public static final DeferredHolder<Item, Item> BOLTING_FOCUS = ITEMS.register("bolting_focus", id -> new MagicFocus(properties(id), ModSpells.BOLTING));
    public static final DeferredHolder<Item, Item> LIGHTNING_FOCUS = ITEMS.register("lightning_focus", id -> new MagicFocus(properties(id), ModSpells.LIGHTNING));
    public static final DeferredHolder<Item, Item> THUNDERSTORM_FOCUS = ITEMS.register("thunderstorm_focus", id -> new MagicFocus(properties(id), ModSpells.THUNDERSTORM));

    ///Abyss
    public static final DeferredHolder<Item, Item> WATER_JET_FOCUS = ITEMS.register("water_jet_focus", id -> new MagicFocus(properties(id), ModSpells.WATER_JET));
    public static final DeferredHolder<Item, Item> BOUNCY_BUBBLE_FOCUS = ITEMS.register("bouncy_bubble_focus", id -> new MagicFocus(properties(id), ModSpells.BOUNCY_BUBBLE));
    public static final DeferredHolder<Item, Item> STEAMING_FOCUS = ITEMS.register("steaming_focus", id -> new MagicFocus(properties(id), ModSpells.STEAMING));
    public static final DeferredHolder<Item, Item> TRIDENT_STORM_FOCUS = ITEMS.register("trident_storm_focus", id -> new MagicFocus(properties(id), ModSpells.TRIDENT_STORM));
    public static final DeferredHolder<Item, Item> PRISMA_BEAM_FOCUS = ITEMS.register("prisma_beam_focus", id -> new MagicFocus(properties(id), ModSpells.PRISMA_BEAM));
    public static final DeferredHolder<Item, Item> GUARDIAN_FOCUS = ITEMS.register("guardian_focus", id -> new MagicFocus(properties(id), ModSpells.GUARDIAN));
    public static final DeferredHolder<Item, Item> BIOMINE_FOCUS = ITEMS.register("biomine_focus", id -> new MagicFocus(properties(id), ModSpells.BIOMINE));
    public static final DeferredHolder<Item, Item> WATER_WHIP_FOCUS = ITEMS.register("water_whip_focus", id -> new MagicFocus(properties(id), ModSpells.WATER_WHIP));
    public static final DeferredHolder<Item, Item> TIDAL_FOCUS = ITEMS.register("tidal_focus", id -> new MagicFocus(properties(id), ModSpells.TIDAL));

    ///Nether
    public static final DeferredHolder<Item, Item> FIRE_BREATH_FOCUS = ITEMS.register("fire_breath_focus", id -> new MagicFocus(properties(id), ModSpells.FIRE_BREATH));
    public static final DeferredHolder<Item, Item> FIREBALL_FOCUS = ITEMS.register("fireball_focus", id -> new MagicFocus(properties(id), ModSpells.FIREBALL));
    public static final DeferredHolder<Item, Item> LAVABALL_FOCUS = ITEMS.register("lavaball_focus", id -> new MagicFocus(properties(id), ModSpells.LAVABALL));
    public static final DeferredHolder<Item, Item> BOMBARDMENT_FOCUS = ITEMS.register("bombardment_focus", id -> new MagicFocus(properties(id), ModSpells.BOMBARDMENT));
    public static final DeferredHolder<Item, Item> METEOR_SHOWER_FOCUS = ITEMS.register("meteor_shower_focus", id -> new MagicFocus(properties(id), ModSpells.METEOR_SHOWER));
    public static final DeferredHolder<Item, Item> MAGMA_BOMB_FOCUS = ITEMS.register("magma_bomb_focus", id -> new MagicFocus(properties(id), ModSpells.MAGMA_BOMB));
    public static final DeferredHolder<Item, Item> FIRE_BLAST_FOCUS = ITEMS.register("fire_blast_focus", id -> new MagicFocus(properties(id), ModSpells.FIRE_BLAST));
    public static final DeferredHolder<Item, Item> FLAME_STRIKE_FOCUS = ITEMS.register("flame_strike_focus", id -> new MagicFocus(properties(id), ModSpells.FLAME_STRIKE));
    public static final DeferredHolder<Item, Item> WITHER_SKULL_FOCUS = ITEMS.register("wither_skull_focus", id -> new MagicFocus(properties(id), ModSpells.WITHER_SKULL));
    public static final DeferredHolder<Item, Item> GHASTLY_FOCUS = ITEMS.register("ghastly_focus", id -> new MagicFocus(properties(id), ModSpells.GHASTLY));
    public static final DeferredHolder<Item, Item> BLAZING_FOCUS = ITEMS.register("blazing_focus", id -> new MagicFocus(properties(id), ModSpells.BLAZING));
    public static final DeferredHolder<Item, Item> HOGGING_FOCUS = ITEMS.register("hogging_focus", id -> new MagicFocus(properties(id), ModSpells.HOGGING));

    ///Void
    public static final DeferredHolder<Item, Item> CALL_FOCUS = ITEMS.register("call_focus", id -> new CallFocus(properties(id)));
    public static final DeferredHolder<Item, Item> TROOP_FOCUS = ITEMS.register("troop_focus", id -> new TroopFocus(properties(id)));
    public static final DeferredHolder<Item, Item> RECALL_FOCUS = ITEMS.register("recall_focus", id -> new RecallFocus(properties(id)));
    public static final DeferredHolder<Item, Item> ENDER_CHEST_FOCUS = ITEMS.register("ender_chest_focus", id -> new MagicFocus(properties(id), ModSpells.ENDER_CHEST));
    public static final DeferredHolder<Item, Item> END_WALK_FOCUS = ITEMS.register("end_walk_focus", id -> new MagicFocus(properties(id), ModSpells.END_WALK));
    public static final DeferredHolder<Item, Item> BLINK_FOCUS = ITEMS.register("blink_focus", id -> new MagicFocus(properties(id), ModSpells.BLINK));
    public static final DeferredHolder<Item, Item> BANISH_FOCUS = ITEMS.register("banish_focus", id -> new MagicFocus(properties(id), ModSpells.BANISH));
    public static final DeferredHolder<Item, Item> TUNNEL_FOCUS = ITEMS.register("tunnel_focus", id -> new MagicFocus(properties(id), ModSpells.TUNNEL));
    public static final DeferredHolder<Item, Item> RUPTURE_FOCUS = ITEMS.register("rupture_focus", id -> new MagicFocus(properties(id), ModSpells.RUPTURE));
    public static final DeferredHolder<Item, Item> STELLAR_FOCUS = ITEMS.register("stellar_focus", id -> new MagicFocus(properties(id), ModSpells.STELLAR));
    public static final DeferredHolder<Item, Item> VOID_FLASH_FOCUS = ITEMS.register("void_flash_focus", id -> new MagicFocus(properties(id), ModSpells.VOID_FLASH));
    public static final DeferredHolder<Item, Item> WATCHING_FOCUS = ITEMS.register("watching_focus", id -> new MagicFocus(properties(id), ModSpells.WATCHING));
    public static final DeferredHolder<Item, Item> BLASTING_FOCUS = ITEMS.register("blasting_focus", id -> new MagicFocus(properties(id), ModSpells.BLASTING));
    public static final DeferredHolder<Item, Item> SNARING_FOCUS = ITEMS.register("snaring_focus", id -> new MagicFocus(properties(id), ModSpells.SNARING));

    //Armors
    public static final DeferredHolder<Item, Item> CURSED_KNIGHT_HELMET = ITEMS.register("cursed_knight_helmet", id -> new CursedKnightArmor(ArmorType.HELMET, properties(id)));
    public static final DeferredHolder<Item, Item> CURSED_KNIGHT_CHESTPLATE = ITEMS.register("cursed_knight_chestplate", id -> new CursedKnightArmor(ArmorType.CHESTPLATE, properties(id)));
    public static final DeferredHolder<Item, Item> CURSED_KNIGHT_LEGGINGS = ITEMS.register("cursed_knight_leggings", id -> new CursedKnightArmor(ArmorType.LEGGINGS, properties(id)));
    public static final DeferredHolder<Item, Item> CURSED_KNIGHT_BOOTS = ITEMS.register("cursed_knight_boots", id -> new CursedKnightArmor(ArmorType.BOOTS, properties(id)));

    public static final DeferredHolder<Item, Item> CURSED_PALADIN_HELMET = ITEMS.register("cursed_paladin_helmet", id -> new CursedPaladinArmor(ArmorType.HELMET, properties(id)));
    public static final DeferredHolder<Item, Item> CURSED_PALADIN_CHESTPLATE = ITEMS.register("cursed_paladin_chestplate", id -> new CursedPaladinArmor(ArmorType.CHESTPLATE, properties(id)));
    public static final DeferredHolder<Item, Item> CURSED_PALADIN_LEGGINGS = ITEMS.register("cursed_paladin_leggings", id -> new CursedPaladinArmor(ArmorType.LEGGINGS, properties(id)));
    public static final DeferredHolder<Item, Item> CURSED_PALADIN_BOOTS = ITEMS.register("cursed_paladin_boots", id -> new CursedPaladinArmor(ArmorType.BOOTS, properties(id)));

    public static final DeferredHolder<Item, Item> BLACK_IRON_HELMET = ITEMS.register("black_iron_helmet", id -> new BlackIronArmor(ArmorType.HELMET, properties(id)));
    public static final DeferredHolder<Item, Item> BLACK_IRON_CHESTPLATE = ITEMS.register("black_iron_chestplate", id -> new BlackIronArmor(ArmorType.CHESTPLATE, properties(id)));
    public static final DeferredHolder<Item, Item> BLACK_IRON_LEGGINGS = ITEMS.register("black_iron_leggings", id -> new BlackIronArmor(ArmorType.LEGGINGS, properties(id)));
    public static final DeferredHolder<Item, Item> BLACK_IRON_BOOTS = ITEMS.register("black_iron_boots", id -> new BlackIronArmor(ArmorType.BOOTS, properties(id)));

    public static final DeferredHolder<Item, Item> DARK_HELMET = ITEMS.register("dark_helmet", id -> new DarkArmor(ArmorType.HELMET, properties(id)));
    public static final DeferredHolder<Item, Item> DARK_CHESTPLATE = ITEMS.register("dark_chestplate", id -> new DarkArmor(ArmorType.CHESTPLATE, properties(id)));
    public static final DeferredHolder<Item, Item> DARK_LEGGINGS = ITEMS.register("dark_leggings", id -> new DarkArmor(ArmorType.LEGGINGS, properties(id)));
    public static final DeferredHolder<Item, Item> DARK_BOOTS = ITEMS.register("dark_boots", id -> new DarkArmor(ArmorType.BOOTS, properties(id)));

    public static final DeferredHolder<Item, Item> MALEFIC_HELM = ITEMS.register("malefic_helm", id -> new MaleficHelm(properties(id)));

    //Tools & Weapons
    public static final DeferredHolder<Item, Item> DARK_WAND = ITEMS.register("dark_wand", id -> new DarkWand(properties(id)));
    public static final DeferredHolder<Item, Item> OMINOUS_STAFF = ITEMS.register("ominous_staff", id -> new DarkStaff(properties(id), ItemConfig.OminousStaffDamage.get(), SpellType.ILL));
    public static final DeferredHolder<Item, Item> NECRO_STAFF = ITEMS.register("necro_staff", id -> new DarkStaff(properties(id), ItemConfig.NecroStaffDamage.get(), SpellType.NECROMANCY));
    public static final DeferredHolder<Item, Item> GEO_STAFF = ITEMS.register("geo_staff", id -> new DarkStaff(properties(id), ItemConfig.GeoStaffDamage.get(), SpellType.GEOMANCY));
    public static final DeferredHolder<Item, Item> WIND_STAFF = ITEMS.register("wind_staff", id -> new DarkStaff(properties(id), ItemConfig.WindStaffDamage.get(), SpellType.WIND));
    public static final DeferredHolder<Item, Item> STORM_STAFF = ITEMS.register("storm_staff", id -> new DarkStaff(properties(id), ItemConfig.StormStaffDamage.get(), SpellType.STORM));
    public static final DeferredHolder<Item, Item> FROST_STAFF = ITEMS.register("frost_staff", id -> new DarkStaff(properties(id), ItemConfig.FrostStaffDamage.get(), SpellType.FROST));
    public static final DeferredHolder<Item, Item> WILD_STAFF = ITEMS.register("wild_staff", id -> new DarkStaff(properties(id), ItemConfig.WildStaffDamage.get(), SpellType.WILD));
    public static final DeferredHolder<Item, Item> ABYSS_STAFF = ITEMS.register("abyss_staff", id -> new DarkStaff(properties(id), ItemConfig.AbyssStaffDamage.get(), -2.9D, SpellType.ABYSS));
    public static final DeferredHolder<Item, Item> VOID_STAFF = ITEMS.register("void_staff", id -> new DarkStaff(properties(id), ItemConfig.VoidStaffDamage.get(), SpellType.VOID));
    public static final DeferredHolder<Item, Item> NETHER_STAFF = ITEMS.register("nether_staff", id -> new DarkStaff(properties(id).fireResistant(), ItemConfig.NetherStaffDamage.get(), SpellType.NETHER));
    public static final DeferredHolder<Item, Item> NAMELESS_STAFF = ITEMS.register("nameless_staff", id -> new NamelessStaff(properties(id)));
    public static final DeferredHolder<Item, Item> OMINOUS_SCYTHE = ITEMS.register("dark_scythe", id -> new DarkScytheItem(properties(id)));
    public static final DeferredHolder<Item, Item> DARK_SCYTHE = ITEMS.register("dark_metal_scythe", id -> new DarkMetalScythe(properties(id)));
    public static final DeferredHolder<Item, Item> DEATH_SCYTHE = ITEMS.register("death_scythe", id -> new DeathScytheItem(properties(id)));
    public static final DeferredHolder<Item, Item> GREAT_HAMMER = ITEMS.register("great_hammer", id -> new HammerItem(properties(id)));
    public static final DeferredHolder<Item, Item> BONEHEAD_HAMMER = ITEMS.register("bonehead_hammer", id -> new BoneheadHammerItem(properties(id)));
    public static final DeferredHolder<Item, Item> STORMLANDER = ITEMS.register("stormlander", id -> new StormlanderItem(properties(id)));
    public static final DeferredHolder<Item, Item> FANGED_DAGGER = ITEMS.register("fanged_dagger", id -> new FangedDaggerItem(properties(id)));
    public static final DeferredHolder<Item, Item> WICKED_BOLINE = ITEMS.register("wicked_boline", id -> new SickleItem(properties(id)));
    public static final DeferredHolder<Item, Item> EERIE_PICKAXE = ITEMS.register("eerie_pickaxe", id -> new EeriePickaxeItem(properties(id)));
    public static final DeferredHolder<Item, Item> RAMPAGING_AXE = ITEMS.register("rampaging_axe", id -> new RampagingAxeItem(properties(id)));
    public static final DeferredHolder<Item, Item> GRAVEROBBER_SHOVEL = ITEMS.register("graverobber_shovel", id -> new GraverobberShovelItem(properties(id)));
    public static final DeferredHolder<Item, Item> HUNTERS_BOW = ITEMS.register("hunters_bow", id -> new HuntersBowItem(properties(id)));
//    public static final DeferredHolder<Item, Item> REVOLVER_CROSSBOW = ITEMS.register("revolver_crossbow", id -> new RevolverCrossbowItem(properties(id)));
    public static final DeferredHolder<Item, Item> IRON_ICE_AXE = ITEMS.register("iron_ice_axe", id -> new IceAxeItem(ToolMaterial.IRON, properties(id)));
    public static final DeferredHolder<Item, Item> REINFORCED_ICE_AXE = ITEMS.register("reinforced_ice_axe", id -> new IceAxeItem(new ToolMaterial(ToolMaterial.IRON.incorrectBlocksForDrops(), 600, ToolMaterial.IRON.speed(),
                    ToolMaterial.IRON.attackDamageBonus(), ToolMaterial.IRON.enchantmentValue(), ToolMaterial.IRON.repairItems()), properties(id)));
    public static final DeferredHolder<Item, Item> DIAMOND_ICE_AXE = ITEMS.register("diamond_ice_axe", id -> new IceAxeItem(ToolMaterial.DIAMOND, properties(id)));
    public static final DeferredHolder<Item, Item> PHILOSOPHERS_MACE = ITEMS.register("philosophers_mace", id -> new PhilosophersMaceItem(properties(id)));
    public static final DeferredHolder<Item, Item> DARK_SWORD = ITEMS.register("dark_sword", id -> new ModToolItems.DarkSwordItem(properties(id)));
    public static final DeferredHolder<Item, Item> DARK_SHOVEL = ITEMS.register("dark_shovel", id -> new ModToolItems.DarkShovelItem(properties(id)));
    public static final DeferredHolder<Item, Item> DARK_PICKAXE = ITEMS.register("dark_pickaxe", id -> new ModToolItems.DarkPickaxeItem(properties(id)));
    public static final DeferredHolder<Item, Item> DARK_AXE = ITEMS.register("dark_axe", id -> new ModToolItems.DarkAxeItem(properties(id)));
    public static final DeferredHolder<Item, Item> DARK_HOE = ITEMS.register("dark_hoe", id -> new ModToolItems.DarkHoeItem(properties(id)));
    public static final DeferredHolder<Item, Item> HUNGRY_DAGGER = ITEMS.register("hungry_dagger", id -> new FangedDaggerItem(ModTiers.DARK.material(), properties(id)));
    public static final DeferredHolder<Item, Item> FELL_BLADE = ITEMS.register("fell_blade", id -> new Item(properties(id).sword(ModTiers.SPECIAL.material(), 3, -2.4F).durability(256)));
    public static final DeferredHolder<Item, Item> FROZEN_BLADE = ITEMS.register("frozen_blade", id -> new Item(properties(id).sword(ModTiers.SPECIAL.material(), 4, -2.4F)));
    public static final DeferredHolder<Item, Item> BLADE_OF_ENDER = ITEMS.register("blade_of_ender", id -> new BladeOfEnderItem(properties(id)));
    public static final DeferredHolder<Item, Item> INFERNAL_TOME = ITEMS.register("infernal_tome", id -> new InfernalTome(properties(id)));

    //Sherds
    public static final DeferredHolder<Item, Item> CROSS_POTTERY_SHERD = ITEMS.register("cross_pottery_sherd", id -> new ItemBase(properties(id).potPattern(ModPotPatterns.CROSS)));
    public static final DeferredHolder<Item, Item> DEAD_POTTERY_SHERD = ITEMS.register("dead_pottery_sherd", id -> new ItemBase(properties(id).potPattern(ModPotPatterns.DEAD)));
    public static final DeferredHolder<Item, Item> HAUNT_POTTERY_SHERD = ITEMS.register("haunt_pottery_sherd", id -> new ItemBase(properties(id).potPattern(ModPotPatterns.HAUNT)));
    public static final DeferredHolder<Item, Item> NIGHT_POTTERY_SHERD = ITEMS.register("night_pottery_sherd", id -> new ItemBase(properties(id).potPattern(ModPotPatterns.NIGHT)));
    public static final DeferredHolder<Item, Item> SOUL_POTTERY_SHERD = ITEMS.register("soul_pottery_sherd", id -> new ItemBase(properties(id).potPattern(ModPotPatterns.SOUL)));

    //Discs
    public static final DeferredHolder<Item, Item> MUSIC_DISC_ENDERMAN = registerDisc("music_disc_enderman");
    public static final DeferredHolder<Item, Item> MUSIC_DISC_CRONE = registerDisc("music_disc_crone");
    public static final DeferredHolder<Item, Item> MUSIC_DISC_HERESIARCH = registerDisc("music_disc_heresiarch");
    public static final DeferredHolder<Item, Item> MUSIC_DISC_SKULL_LORD = registerDisc("music_disc_skull_lord");
    public static final DeferredHolder<Item, Item> MUSIC_DISC_WITHER_NECROMANCER = registerDisc("music_disc_wither_necromancer");
    public static final DeferredHolder<Item, Item> MUSIC_DISC_RM = registerDisc("music_disc_rm");
    public static final DeferredHolder<Item, Item> MUSIC_DISC_VIZIER = registerDisc("music_disc_vizier");
    public static final DeferredHolder<Item, Item> MUSIC_DISC_KEEPER = registerDisc("music_disc_keeper");
    public static final DeferredHolder<Item, Item> MUSIC_DISC_APOSTLE = registerDisc("music_disc_apostle");

    //Dummies
    public static final DeferredHolder<Item, Item> PEDESTAL_DUMMY = ITEMS.register("pedestal_dummy",
            id -> new Item(properties(id)));
    public static final DeferredHolder<Item, DummyItem> JEI_DUMMY_NONE = ITEMS.register(
            "jei_dummy/none", id -> new DummyItem(properties(id)));
    public static final DeferredHolder<Item, DummyItem> JEI_DUMMY_REQUIRE_SACRIFICE = ITEMS.register(
            "jei_dummy/sacrifice", id -> new DummyItem(properties(id)));
    public static final DeferredHolder<Item, Item> BONE_SHARD = ITEMS.register("bone_shard",
            id -> new Item(properties(id)));
    public static final DeferredHolder<Item, Item> COOKING_LADLE = ITEMS.register("cooking_ladle",
            id -> new Item(properties(id)));
    public static final DeferredHolder<Item, Item> SOUL_ENERGY = ITEMS.register("soul_energy", id -> new SoulItem(properties(id)));

    private static DeferredHolder<Item, Item> registerDisc(String name) {
        return ITEMS.register(name, id -> new Item(properties(id).stacksTo(1).rarity(Rarity.RARE)
                .jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, id))));
    }

    public static Item.Properties properties(Identifier id) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id));
    }

    public static Item.Properties baseProperties(){
        return new Item.Properties();
    }

    public static boolean isFocus(Item item) {
        return item instanceof MagicFocus;
    }

    public static boolean shouldSkipCreativeModTab(Item item) {
        return item == JEI_DUMMY_NONE.get()
                || item == JEI_DUMMY_REQUIRE_SACRIFICE.get()
                || item == PEDESTAL_DUMMY.get()
                || item == BONE_SHARD.get()
                || item == COOKING_LADLE.get()
                || item instanceof TotemOfSouls
                || item instanceof BrewItem
                || item instanceof SoulItem;
    }
}
