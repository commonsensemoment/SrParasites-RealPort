package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.DamagingProjectileEntity;
import net.minecraft.network.IPacket;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

public abstract class EntitySRPProjectile extends DamagingProjectileEntity {
    public EntitySRPProjectile(EntityType<? extends EntitySRPProjectile> type, World worldIn) {
        super(type, worldIn);
    }

    public EntitySRPProjectile(EntityType<? extends EntitySRPProjectile> type, World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ) {
        super(type, shooter, accelX, accelY, accelZ, worldIn);
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    protected boolean attackEntityAsMobMinimum(Entity entityIn, EntityParasiteBase attacker) {
        if (entityIn != null && attacker != null) {
            if (!attacker.isAlive()) {
                return false;
            } else {
                return entityIn instanceof LivingEntity && !(entityIn instanceof EntityParasiteBase) ? attacker.attackEntityAsMobMinimum((LivingEntity) entityIn) : false;
            }
        } else {
            return false;
        }
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}