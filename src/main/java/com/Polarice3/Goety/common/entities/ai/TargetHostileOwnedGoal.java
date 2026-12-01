package com.Polarice3.Goety.common.entities.ai;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.ally.illager.raider.Prisoner;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.init.ModTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.golem.IronGolem;

import java.util.function.Predicate;

public class TargetHostileOwnedGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {

    public TargetHostileOwnedGoal(Mob mob, Class<T> pClass) {
        super(mob, pClass, 5, false, false, targetSelector(mob));
    }

    private static TargetingConditions.Selector targetSelector(Mob mob) {
        Predicate<LivingEntity> filter = mob.getType().builtInRegistryHolder().is(ModTags.EntityTypes.VILLAGE_GUARDS)
                ? villageGuardPredicate(mob) : predicate();
        return (entity, level) -> filter.test(entity);
    }

    public static Predicate<LivingEntity> predicate(){
        return (entity) ->
                entity instanceof IOwned owned
                        && !(owned instanceof Prisoner)
                        && owned.isHostile();
    }

    public static Predicate<LivingEntity> villageGuardPredicate(Mob mob){
        return (entity) ->
                entity instanceof IOwned owned
                        && !(owned instanceof Prisoner)
                        && (owned.isHostile() || (!(mob instanceof IronGolem golem && golem.isPlayerCreated()) && owned instanceof RaiderServant raider && raider.isRaiding()));
    }
}
