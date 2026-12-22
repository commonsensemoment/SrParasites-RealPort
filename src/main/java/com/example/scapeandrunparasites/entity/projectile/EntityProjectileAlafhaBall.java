package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.EntityOrbBoom;
import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.derived.EntityHeblu;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.SRPAttributes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntityProjectileAlafhaBall extends EntitySRPProjectile {
   public EntityProjectileAlafhaBall(EntityType<? extends EntityProjectileAlafhaBall> type, World worldIn) {
      super(type, worldIn);
   }

   public EntityProjectileAlafhaBall(World worldIn) {
      this(SRPEntities.ALAFHA_BALL.get(), worldIn);
   }

   public EntityProjectileAlafhaBall(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ) {
      super(SRPEntities.ALAFHA_BALL.get(), worldIn, shooter, accelX, accelY, accelZ);
   }

   @Override
   protected IParticleData getTrailParticle() {
      return ParticleTypes.POOF;
   }

   @Override
   protected void onHit(RayTraceResult result) {
      if (!this.level.isClientSide) {
         Entity owner = this.getOwner();
         DamageSource damagesource = owner == null ? DamageSource.indirectMagic(this, this) : DamageSource.indirectMagic(this, owner);

         for (LivingEntity entitylivingbase : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0D, 3.0D, 3.0D))) {
            if (!(entitylivingbase instanceof EntityParasiteBase)) {
               SRPPotions.applyStackPotion(SRPPotions.DLER_E.get(), entitylivingbase, 300, 0);
               entitylivingbase.hurt(damagesource, SRPAttributes.ALAFHA_ATTACK_DAMAGE);
               if (owner instanceof EntityParasiteBase) {
                  this.attackEntityAsMobMinimum(entitylivingbase, (EntityParasiteBase) owner);
               }
            }
         }

         this.level.playSound((PlayerEntity) null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE, SoundCategory.BLOCKS, 4.0F, (1.0F + (this.level.random.nextFloat() - this.level.random.nextFloat()) * 0.2F) * 0.7F);
         this.spawnLingeringCloud();
         this.remove();
      }
   }

   private void spawnLingeringCloud() {
      if (this.field_70235_a != null && this.field_70235_a instanceof EntityHeblu) {
         EntityToxicCloud entityareaeffectcloud = new EntityToxicCloud(this.level, this.getX(), this.getY(), this.getZ());
         entityareaeffectcloud.setRadius(5.0F, 0.9F);
         entityareaeffectcloud.setDuration(60);
         entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float)entityareaeffectcloud.getDuration());
         entityareaeffectcloud.setOwner((EntityParasiteBase)this.field_70235_a);
         entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 300, 0, false, true));
         this.level.addFreshEntity(entityareaeffectcloud);
         this.level.broadcastEntityEvent(entityareaeffectcloud, (byte)77);
         EntityOrbBoom orb = new EntityOrbBoom(this.level, (EntityPMalleable)this.field_70235_a, 15, 1);
         orb.copyPosition(entityareaeffectcloud);
         this.level.addFreshEntity(orb);
      } else {
         EntityToxicCloud entityareaeffectcloud = new EntityToxicCloud(this.level, this.getX(), this.getY(), this.getZ());
         entityareaeffectcloud.setRadius(2.0F, 0.5F);
         entityareaeffectcloud.setRadiusOnUse(-0.5F);
         entityareaeffectcloud.setWaitTime(30);
         entityareaeffectcloud.setDuration(60);
         entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float)entityareaeffectcloud.getDuration());
         entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.DLER_E.get(), 360, 0, false, false));
         this.level.addFreshEntity(entityareaeffectcloud);
      }
   }
}
