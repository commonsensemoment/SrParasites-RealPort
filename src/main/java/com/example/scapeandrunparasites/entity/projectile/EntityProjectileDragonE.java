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
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityProjectileDragonE extends EntitySRPProjectile {
   private int ticksInAir;

   public EntityProjectileDragonE(EntityType<? extends EntityProjectileDragonE> type, World worldIn) {
      super(type, worldIn);
   }

   public EntityProjectileDragonE(World worldIn) {
      this(SRPEntities.DRAGON_E_BALL.get(), worldIn);
   }

   public EntityProjectileDragonE(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ) {
      super(SRPEntities.DRAGON_E_BALL.get(), worldIn, shooter, accelX, accelY, accelZ);
   }

   @Override
   protected IParticleData getTrailParticle() {
      return ParticleTypes.DRAGON_BREATH;
   }

   @Override
   protected void onHit(RayTraceResult result) {
      if (!this.level.isClientSide) {
         Entity owner = this.getOwner();
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(4.0D);

         for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
            if (!(mob instanceof EntityParasiteBase) || mob instanceof EntityNak) {
               SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), mob, 200, 1);
               DamageSource damagesource = owner == null ? DamageSource.indirectMagic(this, this) : DamageSource.indirectMagic(this, owner);
               mob.hurt(damagesource, (float) SRPAttributes.INFDRAGONE_RANGED_ATTACK_DAMAGE);
               if (owner instanceof EntityParasiteBase) {
                  this.attackEntityAsMobMinimum(mob, (EntityParasiteBase) owner);
               }
            }
         }

         EntityToxicCloud entityareaeffectcloud = new EntityToxicCloud(this.level, this.getX(), this.getY(), this.getZ());
         entityareaeffectcloud.setRadius(3.5F, 0.5F);
         entityareaeffectcloud.setRadiusOnUse(-0.5F);
         entityareaeffectcloud.setWaitTime(10);
         entityareaeffectcloud.setDuration(100);
         entityareaeffectcloud.setParticle(ParticleTypes.DRAGON_BREATH);
         entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float) entityareaeffectcloud.getDuration());
         entityareaeffectcloud.addEffect(new EffectInstance(Effects.POISON, 300, 0));
         entityareaeffectcloud.addEffect(new EffectInstance(Effects.HARM, 1, 1));
         this.level.addFreshEntity(entityareaeffectcloud);
         this.remove();
      }
   }

   @Override
   public void tick() {
      Entity owner = this.getOwner();
      if (this.level.isClientSide || (owner == null || owner.isAlive()) && this.level.hasChunkAt(this.blockPosition())) {
         super.tick();
         if (this.shouldBurn()) {
            this.setSecondsOnFire(1);
         }

         ++this.ticksInAir;
         RayTraceResult raytraceresult = ProjectileHelper.getHitResult(this, (e) -> !e.isSpectator() && e.isPickable() && (e != owner || this.ticksInAir >= 25));
         if (raytraceresult != null && raytraceresult.getType() != RayTraceResult.Type.MISS && !ForgeEventFactory.onProjectileImpact(this, raytraceresult)) {
            this.onHit(raytraceresult);
         }

         this.setPos(this.getX() + this.getDeltaMovement().x, this.getY() + this.getDeltaMovement().y, this.getZ() + this.getDeltaMovement().z);
         ProjectileHelper.rotateTowardsMovement(this, 0.2F);
         float f = this.getInertia();
         if (this.isInWater()) {
            for (int i = 0; 4 > i; ++i) {
               this.level.addParticle(ParticleTypes.BUBBLE, this.getX() - this.getDeltaMovement().x * 0.25D, this.getY() - this.getDeltaMovement().y * 0.25D, this.getZ() - this.getDeltaMovement().z * 0.25D, this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
            }
            f = 0.8F;
         }

         this.setDeltaMovement(this.getDeltaMovement().add(this.xPower, this.yPower, this.zPower).scale((double) f));

         for (int i = 0; 4 >= i; ++i) {
            double d0 = this.random.nextGaussian() * 0.02D;
            double d1 = this.random.nextGaussian() * 0.02D;
            double d2 = this.random.nextGaussian() * 0.02D;
            this.level.addParticle(this.getTrailParticle(), this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(), this.getY() + 0.5D + (double) (this.random.nextFloat() * this.getBbHeight()), this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(), d0, d1, d2);
         }

         this.setPos(this.getX(), this.getY(), this.getZ());
      } else {
         this.remove();
      }
   }
}

