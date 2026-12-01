package com.Polarice3.Goety.common.entities.projectiles;

import org.joml.Vector3fc;
import org.joml.Vector3f;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import com.Polarice3.Goety.mixin.ProjectileAccess;
import com.Polarice3.Goety.api.entities.ISpellEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public abstract class WaterHurtingProjectile extends AbstractHurtingProjectile implements ISpellEntity {
    private static final EntityDataAccessor<Vector3fc> FLIGHT_ACCELERATION =
            SynchedEntityData.defineId(WaterHurtingProjectile.class, EntityDataSerializers.VECTOR3);

    protected WaterHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public WaterHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, double x, double y, double z, double xPower, double yPower, double zPower, Level level) {
        super(entityType, x, y, z, level);
        this.setFlightAcceleration(new Vec3(xPower, yPower, zPower).normalize().scale(INITAL_ACCELERATION_POWER));
    }

    public WaterHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, LivingEntity shooter, double xPower, double yPower, double zPower, Level level) {
        this(entityType, shooter.getX(), shooter.getY(), shooter.getZ(), xPower, yPower, zPower, level);
        this.setOwner(shooter);
        this.setRot(shooter.getYRot(), shooter.getXRot());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FLIGHT_ACCELERATION, new Vector3f());
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("power", Vec3.CODEC, this.getFlightAcceleration());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setFlightAcceleration(input.read("power", Vec3.CODEC).orElse(Vec3.ZERO));
    }

    protected Vec3 getFlightAcceleration() {
        return new Vec3(this.entityData.get(FLIGHT_ACCELERATION));
    }

    private void setFlightAcceleration(Vec3 direction) {
        this.entityData.set(FLIGHT_ACCELERATION, direction.toVector3f());
    }

    public boolean isAffectedByWater(){
        return false;
    }

    public void tick() {
        Entity entity = this.getOwner();
        if (this.level().isClientSide() || (entity == null || !entity.isRemoved()) && this.level().isLoaded(this.blockPosition())) {
            ProjectileAccess projectile = (ProjectileAccess) this;
            if (!projectile.goety$hasBeenShot()) {
                this.gameEvent(GameEvent.PROJECTILE_SHOOT, entity);
                projectile.goety$setHasBeenShot(true);
            }
            this.checkLeftOwner();
            this.baseTick();
            projectile.goety$setLeftOwnerChecked(false);
            if (this.shouldBurn()) {
                this.igniteForSeconds(1);
            }

            this.hitDetection();

            this.applyEffectsFromBlocks();
            this.travel();
            this.trailParticle();
        } else {
            this.discard();
        }
    }

    /**
     * Stole these methods from @Iron:<a href="https://github.com/iron431/irons-spells-n-spellbooks/blob/1.20.1/src/main/java/io/redspace/ironsspellbooks/entity/spells/AbstractMagicProjectile.java">...</a>
     * From here
     */
    public void shoot(Vec3 rotation) {
        this.setDeltaMovement(rotation.scale(this.getInertia()));
    }

    public void hitDetection(){
        HitResult hitresult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hitresult.getType() != HitResult.Type.MISS && !net.neoforged.neoforge.event.EventHooks.onProjectileImpact(this, hitresult)) {
            this.onHit(hitresult);
        }
    }

    public void travel(){
        Vec3 vec3 = this.getDeltaMovement();
        double d0 = this.getX() + vec3.x;
        double d1 = this.getY() + vec3.y;
        double d2 = this.getZ() + vec3.z;
        ProjectileUtil.rotateTowardsMovement(this, 0.2F);
        float f = this.getInertia();
        if (this.isInWater()) {
            if (this.isAffectedByWater()) {
                f = 0.8F;
            }
        }

        this.setDeltaMovement(vec3.add(this.getFlightAcceleration()).scale(f));
        this.setDeltaMovement(this.getDeltaMovement().subtract(0.0D, this.getGravity(), 0.0D));
        this.setPos(d0, d1, d2);
    }
    /**
     * To here
     */

    public void trailParticle(){
        Vec3 vec3 = this.getDeltaMovement();
        double d0 = this.getX() + vec3.x;
        double d1 = this.getY() + vec3.y;
        double d2 = this.getZ() + vec3.z;
        if (this.isInWater()) {
            for(int i = 0; i < 4; ++i) {
                float f1 = 0.25F;
                this.level().addParticle(ParticleTypes.BUBBLE, d0 - vec3.x * f1, d1 - vec3.y * f1, d2 - vec3.z * f1, vec3.x, vec3.y, vec3.z);
            }
        }
        this.level().addParticle(this.getTrailParticle(), d0, d1 + 0.5D, d2, 0.0D, 0.0D, 0.0D);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }
}
