package com.Polarice3.Goety.common.items;

import com.Polarice3.Goety.common.entities.vehicle.ModBoat;
import com.Polarice3.Goety.common.entities.vehicle.ModChestBoat;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Predicate;

public class ModBoatItem extends Item {
    private static final Predicate<Entity> ENTITY_PREDICATE = EntitySelector.NO_SPECTATORS.and(Entity::isPickable);
    private final ModBoat.Type type;
    private final boolean hasChest;

    public ModBoatItem(boolean p_220013_, ModBoat.Type pType, Properties pProperties) {
        super(pProperties);
        this.hasChest = p_220013_;
        this.type = pType;
    }

    public InteractionResult use(Level pLevel, Player pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        HitResult raytraceresult = getPlayerPOVHitResult(pLevel, pPlayer, ClipContext.Fluid.ANY);
        if (raytraceresult.getType() == HitResult.Type.MISS) {
            return InteractionResult.PASS;
        } else {
            Vec3 vector3d = pPlayer.getViewVector(1.0F);
            List<Entity> list = pLevel.getEntities(pPlayer, pPlayer.getBoundingBox().expandTowards(vector3d.scale(5.0D)).inflate(1.0D), ENTITY_PREDICATE);
            if (!list.isEmpty()) {
                Vec3 vector3d1 = pPlayer.getEyePosition(1.0F);

                for(Entity entity : list) {
                    AABB axisalignedbb = entity.getBoundingBox().inflate((double)entity.getPickRadius());
                    if (axisalignedbb.contains(vector3d1)) {
                        return InteractionResult.PASS;
                    }
                }
            }

            if (raytraceresult.getType() == HitResult.Type.BLOCK) {
                AbstractBoat boatentity = this.getBoat(pLevel, raytraceresult.getLocation());
                boatentity.setCustomName(itemstack.get(DataComponents.CUSTOM_NAME));
                boatentity.setYRot(pPlayer.getYRot());
                if (!pLevel.noCollision(boatentity, boatentity.getBoundingBox().inflate(-0.1D))) {
                    return InteractionResult.FAIL;
                } else {
                    if (pLevel instanceof ServerLevel serverLevel) {
                        if (!serverLevel.addFreshEntity(boatentity)) {
                            return InteractionResult.FAIL;
                        }
                        itemstack.consume(1, pPlayer);
                    }

                    pPlayer.awardStat(Stats.ITEM_USED.get(this));
                    return (pLevel.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
                }
            } else {
                return InteractionResult.PASS;
            }
        }
    }

    private AbstractBoat getBoat(Level level, Vec3 position) {
        if (this.hasChest) {
            ModChestBoat boat = new ModChestBoat(level, position.x, position.y, position.z);
            boat.setType(this.type);
            return boat;
        }
        ModBoat boat = new ModBoat(level, position.x, position.y, position.z);
        boat.setType(this.type);
        return boat;
    }
}
