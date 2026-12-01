package com.Polarice3.Goety.init;

import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.config.MobsConfig;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.raid.Raider;

import java.util.ArrayList;
import java.util.List;

public class RaidAdditions {

    public static List<WaveMember> configuredRaiders() {
        List<WaveMember> members = new ArrayList<>();
        if (MobsConfig.WarlockRaid.get()) {
            members.add(new WaveMember(ModEntityType.WARLOCK.get(), MobsConfig.WarlockRaidCount.get()));
        }
        if (MobsConfig.MaverickRaid.get()) {
            members.add(new WaveMember(ModEntityType.MAVERICK.get(), MobsConfig.MaverickRaidCount.get()));
        }
        if (MobsConfig.ReprobateRaid.get()) {
            members.add(new WaveMember(ModEntityType.REPROBATE.get(), MobsConfig.ReprobateRaidCount.get()));
        }
        if (MobsConfig.HereticRaid.get()) {
            members.add(new WaveMember(ModEntityType.HERETIC.get(), MobsConfig.HereticRaidCount.get()));
        }
        if (MobsConfig.IllagerRaid.get()) {
            if (MobsConfig.PikerRaid.get()) {
                members.add(new WaveMember(ModEntityType.PIKER.get(), MobsConfig.PikerRaidCount.get()));
            }
            if (MobsConfig.RipperRaid.get()) {
                members.add(new WaveMember(ModEntityType.RIPPER.get(), MobsConfig.RipperRaidCount.get()));
            }
            if (MobsConfig.CrusherRaid.get()) {
                members.add(new WaveMember(ModEntityType.CRUSHER.get(), MobsConfig.CrusherRaidCount.get()));
            }
            if (MobsConfig.StormCasterRaid.get()) {
                members.add(new WaveMember(ModEntityType.STORM_CASTER.get(), MobsConfig.StormCasterRaidCount.get()));
            }
            if (MobsConfig.CryologerRaid.get()) {
                members.add(new WaveMember(ModEntityType.CRYOLOGER.get(), MobsConfig.CryologerRaidCount.get()));
            }
            if (MobsConfig.PreacherRaid.get()) {
                members.add(new WaveMember(ModEntityType.PREACHER.get(), MobsConfig.PreacherRaidCount.get()));
            }
            if (MobsConfig.ConquillagerRaid.get()) {
                members.add(new WaveMember(ModEntityType.CONQUILLAGER.get(), MobsConfig.ConquillagerRaidCount.get()));
            }
            if (MobsConfig.InquillagerRaid.get()) {
                members.add(new WaveMember(ModEntityType.INQUILLAGER.get(), MobsConfig.InquillagerRaidCount.get()));
            }
            if (MobsConfig.EnviokerRaid.get()) {
                members.add(new WaveMember(ModEntityType.ENVIOKER.get(), MobsConfig.EnviokerRaidCount.get()));
            }
            if (MobsConfig.SorcererRaid.get()) {
                members.add(new WaveMember(ModEntityType.SORCERER.get(), MobsConfig.SorcererRaidCount.get()));
            }
            if (MobsConfig.HostileRedstoneGolemRaid.get()){
                members.add(new WaveMember(ModEntityType.HOSTILE_REDSTONE_GOLEM.get(), MobsConfig.HostileRedstoneGolemRaidCount.get()));
            }
            if (MobsConfig.HostileRedstoneMonstrosityRaid.get()){
                EntityType<? extends Raider> entityType = ModEntityType.HOSTILE_REDSTONE_MONSTROSITY.get();
                if (MobsConfig.HRMSpawnNoRaiders.get()) {
                    entityType = ModEntityType.RAID_BOSS_SUMMON.get();
                }
                members.add(new WaveMember(entityType, MobsConfig.HostileRedstoneMonstrosityRaidCount.get()));
            }
            if (MobsConfig.MinisterRaid.get()) {
                members.add(new WaveMember(ModEntityType.MINISTER.get(), MobsConfig.MinisterRaidCount.get()));
            }
        }
        return members;
    }

    public record WaveMember(EntityType<? extends Raider> type, List<? extends Integer> counts) {
    }
}
