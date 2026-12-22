package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityNak;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.SRPAttributes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntityProjectileAngedball extends EntitySRPProjectile {
   public EntityProjectileAngedball(EntityType<? extends EntityProjectileAngedball> type, World worldIn) {
      super(type, worldIn);
   }

   public EntityProjectileAngedball(World worldIn) {
      this(SRPEntities.ANGED_BALL.get(), worldIn);
   }

   public EntityProjectileAngedball(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ) {
      super(SRPEntities.ANGED_BALL.get(), worldIn, shooter, accelX, accelY, accelZ);
   }

   @Override
   protected IParticleData getTrailParticle() {
      return ParticleTypes.ITEM_SLIME;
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
               hit.hurt(damagesource, (float) SRPAttributes.ANGED_RANGED_ATTACK_DAMAGE);
               if (owner instanceof EntityParasiteBase) {
                  this.attackEntityAsMobMinimum(hit, (EntityParasiteBase) owner);
               }
            }
         }

         EntityToxicCloud entityareaeffectcloud = new EntityToxicCloud(this.level, this.getX(), this.getY(), this.getZ());
         entityareaeffectcloud.setRadius(2.5F, 0.5F);
         entityareaeffectcloud.setRadiusOnUse(-0.5F);
         entityareaeffectcloud.setWaitTime(10);
         entityareaeffectcloud.setDuration(100);
         entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float) entityareaeffectcloud.getDuration());
         entityareaeffectcloud.addEffect(new EffectInstance(Effects.POISON, 300, 0, false, false));
         entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.CORRO_E.get(), 100, 0, false, false));
         this.level.addFreshEntity(entityareaeffectcloud);
         this.remove();
      }
   }
}

