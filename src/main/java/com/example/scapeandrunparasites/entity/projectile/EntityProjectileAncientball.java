package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityNak;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.SRPAttributes;
import net.minecraft.entity.AreaEffectCloudEntity;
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

public class EntityProjectileAncientball extends EntitySRPProjectile {
   public EntityProjectileAncientball(EntityType<? extends EntityProjectileAncientball> type, World worldIn) {
      super(type, worldIn);
   }

   public EntityProjectileAncientball(World worldIn) {
      this(SRPEntities.ANCIENT_BALL.get(), worldIn);
   }

   public EntityProjectileAncientball(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ) {
      super(SRPEntities.ANCIENT_BALL.get(), worldIn, shooter, accelX, accelY, accelZ);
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
               LivingEntity target = (LivingEntity) hit;
               if (target instanceof EntityParasiteBase && !(target instanceof EntityNak)) {
                  this.remove();
                  return;
               }

               float damageR = SRPAttributes.ORONCO_ATTACK_DAMAGE;
               DamageSource damagesource = owner == null ? DamageSource.indirectMagic(this, this) : DamageSource.indirectMagic(this, owner);
               target.hurt(damagesource, damageR);
               target.addEffect(new EffectInstance(Effects.WITHER, 60, 0));
               if (owner instanceof EntityParasiteBase) {
                  this.attackEntityAsMobMinimum(target, (EntityParasiteBase) owner);
               }
            }
         }

         AreaEffectCloudEntity entityareaeffectcloud = new AreaEffectCloudEntity(this.level, this.getX(), this.getY(), this.getZ());
         entityareaeffectcloud.setRadius(this.getBbWidth() * 4.0F);
         entityareaeffectcloud.setRadiusOnUse(-0.5F);
         entityareaeffectcloud.setWaitTime(5);
         entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float) entityareaeffectcloud.getDuration());
         entityareaeffectcloud.addEffect(new EffectInstance(Effects.WITHER, 300, 0));
         entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
         this.level.addFreshEntity(entityareaeffectcloud);
         this.remove();
      }
   }
}

