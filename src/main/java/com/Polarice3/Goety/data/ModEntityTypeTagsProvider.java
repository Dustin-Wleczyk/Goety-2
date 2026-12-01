package com.Polarice3.Goety.data;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.init.ModTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModEntityTypeTagsProvider extends TagsProvider<EntityType<?>> {

    public ModEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, Registries.ENTITY_TYPE, provider, Goety.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider p_255894_) {
        this.tag(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES).add(
                ModEntityType.WRAITH.getKey(),
                ModEntityType.WRAITH_SERVANT.getKey(),
                ModEntityType.BORDER_WRAITH.getKey(),
                ModEntityType.BORDER_WRAITH_SERVANT.getKey(),
                ModEntityType.MUCK_WRAITH.getKey(),
                ModEntityType.MUCK_WRAITH_SERVANT.getKey(),
                ModEntityType.REAPER.getKey(),
                ModEntityType.REAPER_SERVANT.getKey(),
                ModEntityType.FROZEN_ZOMBIE_SERVANT.getKey(),
                ModEntityType.STRAY_SERVANT.getKey(),
                ModEntityType.ICY_SPIDER_SERVANT.getKey(),
                ModEntityType.MOUNTAINEER_SERVANT.getKey(),
                ModEntityType.ICEOLOGER_SERVANT.getKey(),
                ModEntityType.CRYOLOGER_SERVANT.getKey(),
                ModEntityType.POLAR_BEAR_SERVANT.getKey(),
                ModEntityType.BOUND_ICEOLOGER.getKey(),
                ModEntityType.ICY_SPIDER.getKey(),
                ModEntityType.WINTER_WOLF.getKey(),
                ModEntityType.CAIRN_NECROMANCER.getKey(),
                ModEntityType.CAIRN_NECROMANCER_SERVANT.getKey(),
                ModEntityType.WIGHT.getKey(),
                ModEntityType.BONE_LORD.getKey(),
                ModEntityType.SKULL_LORD.getKey(),
                ModEntityType.HAUNTED_ARMOR.getKey(),
                ModEntityType.HAUNTED_ARMOR_SERVANT.getKey(),
                ModEntityType.ICE_GOLEM.getKey(),
                ModEntityType.CRYOLOGER.getKey(),
                ModEntityType.GLACIAL_WALL.getKey());
        this.tag(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES).add(
                ModEntityType.BLAZE_SERVANT.getKey(),
                ModEntityType.WILDFIRE.getKey(),
                ModEntityType.INFERNO.getKey(),
                ModEntityType.MAGMA_CUBE_SERVANT.getKey());
        this.tag(EntityTypeTags.POWDER_SNOW_WALKABLE_MOBS).add(
                ModEntityType.WRAITH.getKey(),
                ModEntityType.WRAITH_SERVANT.getKey(),
                ModEntityType.BORDER_WRAITH.getKey(),
                ModEntityType.BORDER_WRAITH_SERVANT.getKey(),
                ModEntityType.MUCK_WRAITH.getKey(),
                ModEntityType.MUCK_WRAITH_SERVANT.getKey(),
                ModEntityType.REAPER.getKey(),
                ModEntityType.REAPER_SERVANT.getKey(),
                ModEntityType.ICY_SPIDER_SERVANT.getKey(),
                ModEntityType.MOUNTAINEER_SERVANT.getKey(),
                ModEntityType.ICEOLOGER_SERVANT.getKey(),
                ModEntityType.CRYOLOGER_SERVANT.getKey(),
                ModEntityType.BOUND_ICEOLOGER.getKey(),
                ModEntityType.ICY_SPIDER.getKey(),
                ModEntityType.WINTER_WOLF.getKey(),
                ModEntityType.ICE_GOLEM.getKey(),
                ModEntityType.CRUSHER.getKey(),
                ModEntityType.STORM_CASTER.getKey(),
                ModEntityType.CRYOLOGER.getKey(),
                ModEntityType.GLACIAL_WALL.getKey());
        this.tag(EntityTypeTags.FALL_DAMAGE_IMMUNE).add(
                ModEntityType.WRAITH.getKey(),
                ModEntityType.WRAITH_SERVANT.getKey(),
                ModEntityType.BORDER_WRAITH.getKey(),
                ModEntityType.BORDER_WRAITH_SERVANT.getKey(),
                ModEntityType.MUCK_WRAITH.getKey(),
                ModEntityType.MUCK_WRAITH_SERVANT.getKey(),
                ModEntityType.REAPER.getKey(),
                ModEntityType.REAPER_SERVANT.getKey(),
                ModEntityType.INFERNO.getKey(),
                ModEntityType.MAGMA_CUBE_SERVANT.getKey(),
                ModEntityType.MINI_GHAST.getKey(),
                ModEntityType.GHAST_SERVANT.getKey(),
                ModEntityType.MALGHAST.getKey(),
                ModEntityType.WILDFIRE.getKey(),
                ModEntityType.ENDERSENT.getKey(),
                ModEntityType.CRYPT_SLIME.getKey(),
                ModEntityType.CRYPT_SLIME_SERVANT.getKey(),
                ModEntityType.PHANTOM_SERVANT.getKey(),
                ModEntityType.WIND_CALLER_SERVANT.getKey(),
                ModEntityType.BOUND_EVOKER.getKey(),
                ModEntityType.BOUND_GEOMANCER.getKey(),
                ModEntityType.BOUND_ICEOLOGER.getKey(),
                ModEntityType.BOUND_CRYOLOGER.getKey(),
                ModEntityType.BOUND_WIND_CALLER.getKey(),
                ModEntityType.BOUND_STORM_CASTER.getKey(),
                ModEntityType.BLACK_BEAST.getKey(),
                ModEntityType.LEAPLEAF.getKey(),
                ModEntityType.WIGHT.getKey(),
                ModEntityType.CARRION_MAGGOT.getKey(),
                ModEntityType.CARRION_FLY.getKey(),
                ModEntityType.BROOD_MOTHER.getKey(),
                ModEntityType.BROOD_MOTHER_SERVANT.getKey(),
                ModEntityType.STORM_CASTER.getKey(),
                ModEntityType.STONE_MINISTROSITY.getKey(),
                ModEntityType.REDSTONE_MINISTROSITY.getKey(),
                ModEntityType.FLAME_CONSTRUCT.getKey(),
                ModEntityType.ICE_GOLEM.getKey(),
                ModEntityType.SQUALL_GOLEM.getKey(),
                ModEntityType.GRAVE_GOLEM.getKey(),
                ModEntityType.HAUNT.getKey(),
                ModEntityType.REDSTONE_GOLEM.getKey(),
                ModEntityType.HOSTILE_REDSTONE_GOLEM.getKey(),
                ModEntityType.REDSTONE_MONSTROSITY.getKey(),
                ModEntityType.HOSTILE_REDSTONE_MONSTROSITY.getKey(),
                ModEntityType.SKULL_LORD.getKey(),
                ModEntityType.BONE_LORD.getKey(),
                ModEntityType.APOSTLE.getKey(),
                ModEntityType.ENDER_KEEPER.getKey(),
                ModEntityType.VIZIER.getKey());
        this.tag(EntityTypeTags.RAIDERS).add(
                ModEntityType.ARMORED_RAVAGER.getKey(),
                ModEntityType.WARLOCK.getKey(),
                ModEntityType.MAVERICK.getKey(),
                ModEntityType.REPROBATE.getKey(),
                ModEntityType.HERETIC.getKey(),
                ModEntityType.CRONE.getKey(),
                ModEntityType.HERESIARCH.getKey(),
                ModEntityType.SORCERER.getKey(),
                ModEntityType.ENVIOKER.getKey(),
                ModEntityType.INQUILLAGER.getKey(),
                ModEntityType.CONQUILLAGER.getKey(),
                ModEntityType.PIKER.getKey(),
                ModEntityType.RIPPER.getKey(),
                ModEntityType.TRAMPLER.getKey(),
                ModEntityType.CRUSHER.getKey(),
                ModEntityType.STORM_CASTER.getKey(),
                ModEntityType.CRYOLOGER.getKey(),
                ModEntityType.PREACHER.getKey(),
                ModEntityType.MINISTER.getKey(),
                ModEntityType.HOSTILE_REDSTONE_GOLEM.getKey(),
                ModEntityType.HOSTILE_REDSTONE_MONSTROSITY.getKey(),
                ModEntityType.APOSTLE.getKey(),
                ModEntityType.VIZIER.getKey());
        this.tag(EntityTypeTags.ARROWS).add(
                ModEntityType.GHOST_ARROW.getKey(),
                ModEntityType.RAIN_ARROW.getKey(),
                ModEntityType.HEAVY_ARROW.getKey(),
                ModEntityType.DEATH_ARROW.getKey());
        this.tag(EntityTypeTags.IMPACT_PROJECTILES).add(
                ModEntityType.SOUL_BOLT.getKey(),
                ModEntityType.POISON_BOLT.getKey(),
                ModEntityType.STEAM_MISSILE.getKey(),
                ModEntityType.WITHER_BOLT.getKey(),
                ModEntityType.HELL_BOLT.getKey(),
                ModEntityType.HELL_BLAST.getKey(),
                ModEntityType.NECRO_BOLT.getKey(),
                ModEntityType.MAGIC_BOLT.getKey(),
                ModEntityType.SHIELD_DEBRIS.getKey(),
                ModEntityType.ILL_BOMB.getKey(),
                ModEntityType.SCATTER_BOMB.getKey(),
                ModEntityType.SMACK_STONE.getKey(),
                ModEntityType.SCYTHE.getKey(),
                ModEntityType.SWORD.getKey(),
                ModEntityType.ICE_SPIKE.getKey(),
                ModEntityType.MOD_FIREBALL.getKey(),
                ModEntityType.LAVABALL.getKey(),
                ModEntityType.HAUNTED_SKULL_SHOT.getKey(),
                ModEntityType.MOD_WITHER_SKULL.getKey());
        this.tag(EntityTypeTags.FROG_FOOD).add(
                ModEntityType.SLIME_SERVANT.getKey(),
                ModEntityType.MAGMA_CUBE_SERVANT.getKey(),
                ModEntityType.CRYPT_SLIME_SERVANT.getKey(),
                ModEntityType.TROPICAL_SLIME_SERVANT.getKey(),
                ModEntityType.CRYPT_SLIME.getKey());
        this.tag(ModTags.EntityTypes.WANTING_ENTITIES).add(
                EntityTypes.WITHER_SKULL.builtInRegistryHolder().key(),
                EntityTypes.FIREBALL.builtInRegistryHolder().key(),
                EntityTypes.SMALL_FIREBALL.builtInRegistryHolder().key()
        );

        //Based on https://github.com/ochotonida/artifacts/blob/1.20.x/data/src/main/java/artifacts/data/providers/EntityTypeTags.java for max compat
        this.tag(ModTags.EntityTypes.CREEPERS).add(EntityTypes.CREEPER.builtInRegistryHolder().key());

        List<String> creepers = Arrays.asList(
                "jungle_creeper",
                "bamboo_creeper",
                "desert_creeper",
                "badlands_creeper",
                "hills_creeper",
                "savannah_creeper",
                "mushroom_creeper",
                "swamp_creeper",
                "dripstone_creeper",
                "cave_creeper",
                "dark_oak_creeper",
                "spruce_creeper",
                "beach_creeper",
                "snowy_creeper"
        );
        for (String creeper : creepers) {
            this.tag(ModTags.EntityTypes.CREEPERS).addOptional(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("creeperoverhaul", creeper)));
        }

        this.tag(ModTags.EntityTypes.ENDERMEN).add(EntityTypes.ENDERMAN.builtInRegistryHolder().key());

        List<String> endermen = Arrays.asList(
                "badlands_enderman",
                "cave_enderman",
                "crimson_forest_enderman",
                "dark_oak_enderman",
                "desert_enderman",
                "end_enderman",
                "end_islands_enderman",
                "flower_fields_enderman",
                "ice_spikes_enderman",
                "mushroom_fields_enderman",
                "nether_wastes_enderman",
                "coral_enderman",
                "savanna_enderman",
                "snowy_enderman",
                "soulsand_valley_enderman",
                "swamp_enderman",
                "warped_forest_enderman",
                "windswept_hills_enderman",
                "pet_enderman",
                "hammerhead_pet_enderman",
                "axolotl_pet_enderman"
        );
        for (String enderman : endermen) {
            this.tag(ModTags.EntityTypes.ENDERMEN).addOptional(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("endermanoverhaul", enderman)));
        }
    }
}
