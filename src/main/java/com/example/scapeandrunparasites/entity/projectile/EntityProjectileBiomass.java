package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.ai.misc.EntityCanSummon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityBiomass;
import com.example.scapeandrunparasites.init.SRPEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.DamagingProjectileEntity;
import net.minecraft.network.IPacket;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

public class EntityProjectileBiomass extends DamagingProjectileEntity {
   private LivingEntity target;
   private String parasite;
   private int point;
   private int kin;

   public EntityProjectileBiomass(EntityType<? extends EntityProjectileBiomass> type, World worldIn) {
      super(type, worldIn);
   }

   public EntityProjectileBiomass(World worldIn) {
      this(SRPEntities.BIOMASS_PROJ.get(), worldIn);
   }

   public EntityProjectileBiomass(World worldIn, LivingEntity shooter, double accelX, double accelY, double accelZ) {
      super(SRPEntities.BIOMASS_PROJ.get(), shooter, accelX, accelY, accelZ, worldIn);
   }

   public void setParasite(String in, int points, int type) {
      this.parasite = in;
      this.point = points;
      Entity owner = this.getOwner();
      if (owner instanceof EntityParasiteBase) {
         this.target = ((EntityParasiteBase) owner).getTarget();
      }
      this.kin = type;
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
   protected IParticleData getTrailParticle() {
      return ParticleTypes.POOF;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   @Override
   protected void onHit(RayTraceResult result) {
      if (!this.level.isClientSide) {
         Entity owner = this.getOwner();
         if (owner instanceof EntityParasiteBase && owner.isAlive()) {
            EntityBiomass entityout = new EntityBiomass(this.level, (EntityParasiteBase) owner, this.target);
            entityout.moveTo(this.getX(), this.getY(), this.getZ(), this.yRot, this.xRot);
            entityout.setFuse(80);
            entityout.setParasite(this.parasite, this.point);
            entityout.setSkin(this.kin);
            if (owner instanceof EntityCanSummon) {
               EntityCanSummon father = (EntityCanSummon) owner;
               father.setActualParasites(this.point);
               father.addID(entityout.getId(), this.point);
            }
            this.level.addFreshEntity(entityout);
         }
         this.remove();
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (this.tickCount > 140) {
         this.remove();
      }
   }

   @Override
   public IPacket<?> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }
}

