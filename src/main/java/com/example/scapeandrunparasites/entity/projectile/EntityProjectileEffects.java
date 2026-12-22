package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import com.example.scapeandrunparasites.init.SRPEntities;
import java.util.ArrayList;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntityProjectileEffects extends EntitySRPProjectile {
   private ArrayList<EffectInstance> eff;

   public EntityProjectileEffects(EntityType<? extends EntityProjectileEffects> type, World worldIn) {
      super(type, worldIn);
      this.eff = new ArrayList();
   }
   
   public EntityProjectileEffects(World worldIn) {
      this(SRPEntities.PROJECTILEEFFECTS.get(), worldIn);
   }

   public EntityProjectileEffects(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ) {
      super(worldIn, shooter, accelX, accelY, accelZ);
      this.refreshDimensions(0.3F, 0.3F);
      this.eff = new ArrayList();
   }

   protected ParticleTypes getTrailParticle() {
      return ParticleTypes.EXPLOSION_NORMAL;
   }

   public void addEffect(EffectInstance in) {
      this.eff.add(in);
   }

   public void tick() {
      super.tick();
      if (!this.level.isClientSide) {
         this.yd -= 0.1;
      }

   }

   protected void onHit(RayTraceResult result) {
      if (!this.level.isClientSide) {
         EntityToxicCloud entityareaeffectcloud = new EntityToxicCloud(this.level, this.getX(), this.getY() - (double)1.0F, this.getZ());
         entityareaeffectcloud.setRadius(2.3F, 0.5F);
         entityareaeffectcloud.setRadiusOnUse(-0.5F);
         entityareaeffectcloud.setWaitTime(10);
         entityareaeffectcloud.setDuration(100);
         entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float)entityareaeffectcloud.getDuration());

         for(EffectInstance in : this.eff) {
            entityareaeffectcloud.addEffect(in);
         }

         this.level.addFreshEntity(entityareaeffectcloud);
         this.remove();
      }

   }
}
