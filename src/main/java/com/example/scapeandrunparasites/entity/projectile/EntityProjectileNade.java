package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntityProjectileNade extends EntitySRPProjectile {
    private int duration;
    private int fuse;

    public EntityProjectileNade(EntityType<? extends EntityProjectileNade> type, World worldIn) {
        super(type, worldIn);
    }

    public EntityProjectileNade(World worldIn) {
        this(SRPEntities.NADE_BALL.get(), worldIn);
    }

    public EntityProjectileNade(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ, int fuse, int duration) {
        super(SRPEntities.NADE_BALL.get(), worldIn, shooter, accelX, accelY, accelZ);
        this.fuse = fuse;
        this.duration = duration;
    }

    @Override
    protected IParticleData getTrailParticle() {
        return ParticleTypes.ITEM_SLIME;
    }

    @Override
    protected void onHit(RayTraceResult result) {
        if (!this.level.isClientSide) {
            Entity owner = this.getOwner();
            if (!(owner instanceof EntityPMalleable) || !owner.isAlive()) {
                return;
            }

            EntityNade nade = new EntityNade(this.level, this.fuse, this.duration);
         if (this.field_70235_a instanceof EntityParasiteBase) {
            nade.setFatherS((EntityParasiteBase)this.field_70235_a);
         }
            nade.copyPosition(this);
            this.level.addFreshEntity(nade);
            this.remove();
        }
    }
}

