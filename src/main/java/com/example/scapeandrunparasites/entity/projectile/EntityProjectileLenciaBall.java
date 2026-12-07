package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityNak;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityProjectileLenciaBall extends EntitySRPProjectile {
    public EntityProjectileLenciaBall(EntityType<? extends EntityProjectileLenciaBall> type, World worldIn) {
        super(type, worldIn);
    }

    public EntityProjectileLenciaBall(World worldIn) {
        this(SRPEntities.LENCIA_BALL.get(), worldIn);
    }

    public EntityProjectileLenciaBall(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ) {
        super(SRPEntities.LENCIA_BALL.get(), worldIn, shooter, accelX, accelY, accelZ);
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
                    hit.hurt(damagesource, (float) SRPAttributes.LENCIA_ATTACK_DAMAGE);
                    if (owner instanceof EntityParasiteBase) {
                        this.attackEntityAsMobMinimum(hit, (EntityParasiteBase) owner);
                    }
                }
            }

            boolean flag = ForgeEventFactory.getMobGriefingEvent(this.level, this) && SRPConfigMobs.lenciaGriefing;
            ParasiteEventEntity.createExplosion(this.level, owner, this.getX(), this.getY(), this.getZ(), 10.0F, flag);
            this.remove();
        }
    }
}
