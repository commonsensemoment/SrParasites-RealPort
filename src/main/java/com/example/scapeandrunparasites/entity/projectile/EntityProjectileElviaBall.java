package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityNak;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.util.SRPAttributes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntityProjectileElviaBall extends EntitySRPProjectile {
    public EntityProjectileElviaBall(EntityType<? extends EntityProjectileElviaBall> type, World worldIn) {
        super(type, worldIn);
    }

    public EntityProjectileElviaBall(World worldIn) {
        this(SRPEntities.ELVIA_BALL.get(), worldIn);
    }

    public EntityProjectileElviaBall(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ) {
        super(SRPEntities.ELVIA_BALL.get(), worldIn, shooter, accelX, accelY, accelZ);
    }

    @Override
    protected IParticleData getTrailParticle() {
        return ParticleTypes.POOF;
    }

    @Override
    protected void onHit(RayTraceResult result) {
        if (!this.level.isClientSide) {
            Entity owner = this.getOwner();
            if (result.getType() == RayTraceResult.Type.ENTITY) {
                Entity hit = ((EntityRayTraceResult) result).getEntity();
                if (hit instanceof LivingEntity) {
                    if (hit instanceof EntityParasiteBase && !(hit instanceof EntityNak)) {
                        this.remove();
                        return;
                    }

                    DamageSource damagesource = owner == null ? DamageSource.indirectMagic(this, this) : DamageSource.indirectMagic(this, owner);
                    hit.hurt(damagesource, (float) SRPAttributes.ELVIA_ATTACK_DAMAGE);
                    if (owner instanceof EntityParasiteBase) {
                        this.attackEntityAsMobMinimum(hit, (EntityParasiteBase) owner);
                    }
                }
            }

            this.remove();
        }
    }
}
