package com.Polarice3.Goety.compat.jade;

import com.Polarice3.Goety.common.blocks.*;
import com.Polarice3.Goety.common.blocks.entities.OwnedBlockEntity;
import com.Polarice3.Goety.common.entities.ally.AnimalSummon;
import com.Polarice3.Goety.common.entities.ally.Summoned;
import com.Polarice3.Goety.common.entities.ally.illager.AbstractIllagerServant;
import com.Polarice3.Goety.common.entities.ally.illager.Neollager;
import com.Polarice3.Goety.common.entities.ally.illager.raider.AnimalRaiderServant;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.common.entities.ally.spider.AbstractSpiderServant;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieRavager;
import com.Polarice3.Goety.common.entities.ally.undead.zombie.ZombieVillagerServant;
import com.Polarice3.Goety.common.entities.neutral.AbstractZombieVindicator;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.common.entities.projectiles.SpellEntity;
import com.Polarice3.Goety.common.entities.util.AbstractTrap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.Accessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.JadeIds;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class JadePlugin implements IWailaPlugin {
    public static IWailaClientRegistration CLIENT_REGISTRATION;

    @Override
    public void register(IWailaCommonRegistration registration) {
        var summonOwner = new ServerData<>(SummonOwnerProvider.INSTANCE);
        var hostileIndicator = new ServerData<>(HostileIndicatorProvider.INSTANCE);
        var summonLifespan = new ServerData<>(SummonLifespanProvider.INSTANCE);
        var summonBreed = new ServerData<>(SummonBreedProvider.INSTANCE);
        var summonGrowth = new ServerData<>(SummonGrowthProvider.INSTANCE);
        var raiderLeader = new ServerData<>(RaiderLeaderProvider.INSTANCE);
        var raiderCapture = new ServerData<>(RaiderCaptureProvider.INSTANCE);
        var servantMode = new ServerData<>(ServantModeProvider.INSTANCE);
        var trainable = new ServerData<>(TrainableProvider.INSTANCE);
        var zConvertServant = new ServerData<>(ZConvertServantProvider.INSTANCE);
        var trainTo = new ServerData<>(TrainToProvider.INSTANCE);
        var blockOwner = new ServerData<>(BlockOwnerProvider.INSTANCE);

        registration.registerEntityDataProvider(summonOwner, Owned.class);
        registration.registerEntityDataProvider(summonOwner, AbstractSpiderServant.class);
        registration.registerEntityDataProvider(summonOwner, SpellEntity.class);
        registration.registerEntityDataProvider(summonOwner, AbstractTrap.class);
        registration.registerEntityDataProvider(hostileIndicator, Owned.class);
        registration.registerEntityDataProvider(hostileIndicator, AbstractSpiderServant.class);
        registration.registerEntityDataProvider(summonLifespan, Owned.class);
        registration.registerEntityDataProvider(summonLifespan, AbstractSpiderServant.class);
        registration.registerEntityDataProvider(summonBreed, AnimalSummon.class);
        registration.registerEntityDataProvider(summonBreed, AnimalRaiderServant.class);
        registration.registerEntityDataProvider(summonBreed, AbstractIllagerServant.class);
        registration.registerEntityDataProvider(summonGrowth, AnimalSummon.class);
        registration.registerEntityDataProvider(summonGrowth, AnimalRaiderServant.class);
        registration.registerEntityDataProvider(summonGrowth, Neollager.class);
        registration.registerEntityDataProvider(raiderLeader, RaiderServant.class);
        registration.registerEntityDataProvider(raiderCapture, RaiderServant.class);
        registration.registerEntityDataProvider(servantMode, Summoned.class);
        registration.registerEntityDataProvider(servantMode, AbstractSpiderServant.class);
        registration.registerEntityDataProvider(trainable, Owned.class);
        registration.registerEntityDataProvider(zConvertServant, ZombieVillagerServant.class);
        registration.registerEntityDataProvider(zConvertServant, AbstractZombieVindicator.class);
        registration.registerEntityDataProvider(zConvertServant, ZombieRavager.class);
        registration.registerEntityDataProvider(trainTo, Neollager.class);

        registration.registerBlockDataProvider(blockOwner, OwnedBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        CLIENT_REGISTRATION = registration;
        registration.registerEntityComponent(SummonOwnerProvider.INSTANCE, Owned.class);
        registration.registerEntityComponent(SummonOwnerProvider.INSTANCE, AbstractSpiderServant.class);
        registration.registerEntityComponent(SummonOwnerProvider.INSTANCE, SpellEntity.class);
        registration.registerEntityComponent(SummonOwnerProvider.INSTANCE, AbstractTrap.class);
        ClientTooltips.register(registration);

        registration.registerEntityComponent(HostileIndicatorProvider.INSTANCE, Owned.class);
        registration.registerEntityComponent(HostileIndicatorProvider.INSTANCE, AbstractSpiderServant.class);
        registration.registerEntityComponent(SummonLifespanProvider.INSTANCE, Owned.class);
        registration.registerEntityComponent(SummonLifespanProvider.INSTANCE, AbstractSpiderServant.class);
        registration.registerEntityComponent(SummonBreedProvider.INSTANCE, AnimalSummon.class);
        registration.registerEntityComponent(SummonBreedProvider.INSTANCE, AnimalRaiderServant.class);
        registration.registerEntityComponent(SummonBreedProvider.INSTANCE, AbstractIllagerServant.class);
        registration.registerEntityComponent(SummonGrowthProvider.INSTANCE, AnimalSummon.class);
        registration.registerEntityComponent(SummonGrowthProvider.INSTANCE, AnimalRaiderServant.class);
        registration.registerEntityComponent(SummonGrowthProvider.INSTANCE, Neollager.class);
        registration.registerEntityComponent(RaiderLeaderProvider.INSTANCE, RaiderServant.class);
        registration.registerEntityComponent(RaiderCaptureProvider.INSTANCE, RaiderServant.class);
        registration.registerEntityComponent(ServantModeProvider.INSTANCE, Summoned.class);
        registration.registerEntityComponent(ServantModeProvider.INSTANCE, AbstractSpiderServant.class);
        registration.registerEntityComponent(TrainableProvider.INSTANCE, Owned.class);
        registration.registerEntityComponent(ModProfessionProvider.INSTANCE, ZombieVillagerServant.class);
        registration.registerEntityComponent(ZConvertServantProvider.INSTANCE, ZombieVillagerServant.class);
        registration.registerEntityComponent(ZConvertServantProvider.INSTANCE, AbstractZombieVindicator.class);
        registration.registerEntityComponent(ZConvertServantProvider.INSTANCE, ZombieRavager.class);
        registration.registerEntityComponent(TrainToProvider.INSTANCE, Neollager.class);

        registration.registerBlockComponent(SoulEnergyProvider.INSTANCE, ArcaBlock.class);
        registration.registerBlockComponent(SoulEnergyProvider.INSTANCE, CursedCageBlock.class);
        registration.registerBlockComponent(BlockOwnerProvider.INSTANCE, ArcaBlock.class);
        registration.registerBlockComponent(BlockOwnerProvider.INSTANCE, IceBouquetTrapBlock.class);
        registration.registerBlockComponent(BlockOwnerProvider.INSTANCE, SculkDevourerBlock.class);
        registration.registerBlockComponent(BlockOwnerProvider.INSTANCE, TrainingBlock.class);
        registration.registerBlockComponent(BlockOwnerProvider.INSTANCE, BarracksBlock.class);
    }

    private static final class ClientTooltips {
        private static void register(IWailaClientRegistration registration) {
            registration.addTooltipCollectedCallback((box, accessor) -> {
                if (accessor instanceof EntityAccessor) {
                    ITooltip tooltip = box.getTooltip();
                    // Keep Goety's fallback when Jade's owner provider is disabled or has no name.
                    if (!tooltip.get(JadeIds.MC_ANIMAL_OWNER).isEmpty()) {
                        tooltip.remove(SummonOwnerProvider.INSTANCE.getUid());
                    }
                }
            });
        }
    }

    private record ServerData<T extends Accessor<?>>(IServerDataProvider<T> delegate) implements IServerDataProvider<T> {
        @Override
        public void appendServerData(CompoundTag tag, T accessor) {
            delegate.appendServerData(tag, accessor);
        }

        @Override
        public boolean shouldRequestData(T accessor) {
            return delegate.shouldRequestData(accessor);
        }

        @Override
        public Identifier getUid() {
            return delegate.getUid();
        }

        @Override
        public int getDefaultPriority() {
            return delegate.getDefaultPriority();
        }
    }
}
