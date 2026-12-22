package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.EntityOrbBoom;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.network.MsgQlipShake;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteMeteorCrash;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityMeteor extends Entity {
   private int ticksAlive;
   private int ticksInAir;
   public double accelerationX;
   public double accelerationY;
   public double accelerationZ;
   public float prevRenderYawOffset;
   public float renderYawOffset;
   public float prevRotationYawHead;
   public float rotationYawHead;
   public float prevLimbSwingAmount;
   public float limbSwingAmount;
   public float limbSwing;
   public int hurtTime;
   public int deathTime;
   public static final DataParameter<Boolean> FATHER;

   public EntityMeteor(EntityType<? extends EntityMeteor> type, World worldIn) {
      super(type, worldIn);
      this.noCulling = true;
      this.setRoot(true);
   }
   
   public EntityMeteor(World worldIn) {
      this(SRPEntities.METEOR.get(), worldIn);
   }

   public EntityMeteor(World worldIn, double x, double y, double z, double accelX, double accelY, double accelZ) {
      this(worldIn);
      this.moveTo(x, y, z, this.yRot, this.xRot);
      this.setPos(x, y, z);
      double d0 = (double)MathHelper.sqrt(accelX * accelX + accelY * accelY + accelZ * accelZ);
      this.accelerationX = accelX / d0 * 0.1;
      this.accelerationY = accelY / d0 * 0.1;
      this.accelerationZ = accelZ / d0 * 0.1;
   }

   public void remove() {
      super.remove();
   }

   protected void defineSynchedData() {
      this.entityData.define(FATHER, false);
   }

   @OnlyIn(Dist.CLIENT)
   public boolean shouldRenderAtSqrDistance(double distance) {
      return distance < (double)65536.0F;
   }

   public void tick() {
      super.tick();
      if (!this.level.isClientSide && this.getRoot() && this.tickCount % 20 == 0) {
         for(PlayerEntity mob : this.level.players) {
            float str = getDistancePack(this.blockPosition(), mob.blockPosition(), 150);
            if (str > 0.0F) {
               SRPNetwork.CHANNEL.sendTo(new MsgQlipShake(20, 0, false, true, str * 2.0F), (ServerPlayerEntity)mob);
            }
         }

         if (this.random.nextInt(2) == 0) {
            double spread = 0.9;
            double vx = this.xd + (this.level.random.nextDouble() - (double)0.5F) * spread;
            double vy = this.yd + (this.level.random.nextDouble() - (double)0.5F) * spread;
            double vz = this.zd + (this.level.random.nextDouble() - (double)0.5F) * spread;
            EntityMeteor fragment = new EntityMeteor(this.level, this.getX(), this.getY(), this.getZ(), vx, vy, vz);
            fragment.setRoot(false);
            this.level.addFreshEntity(fragment);
         }
      }

      ++this.ticksInAir;
      RayTraceResult raytraceresult = ProjectileHelper.getHitResult(this, true, this.ticksInAir >= 25, this);
      if (raytraceresult != null && !ForgeEventFactory.onProjectileImpact(this, raytraceresult)) {
         this.onImpact();
      }

      this.getX() += this.xd;
      this.getY() += this.yd;
      this.getZ() += this.zd;
      ProjectileHelper.rotateTowardsMovement(this, 0.2F);
      float f = this.getMotionFactor();
      if (this.isInWater()) {
         for(int i = 0; i < 4; ++i) {
            float f1 = 0.25F;
            this.level.addParticle(ParticleTypes.WATER_BUBBLE, this.getX() - this.xd * (double)0.25F, this.getY() - this.yd * (double)0.25F, this.getZ() - this.zd * (double)0.25F, this.xd, this.yd, this.zd, new int[0]);
         }

         f = 0.8F;
      }

      this.xd += this.accelerationX;
      this.yd += this.accelerationY;
      this.zd += this.accelerationZ;
      this.xd *= (double)f;
      this.yd *= (double)f;
      this.zd *= (double)f;
      this.level.addParticle(this.getParticleType(), this.getX(), this.getY() + (double)0.5F, this.getZ(), (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
      this.setPos(this.getX(), this.getY(), this.getZ());
      if (this.ticksInAir > 1200 || this.getY() <= (double)0.0F) {
         this.onImpact();
      }

      if (this.level.isClientSide) {
         for(int i = 0; i < 5; ++i) {
            double offsetX = (this.level.random.nextDouble() - (double)0.5F) * (double)this.orbHeight;
            double offsetY = (this.level.random.nextDouble() - (double)0.5F) * (double)this.height * (double)4.0F;
            double offsetZ = (this.level.random.nextDouble() - (double)0.5F) * (double)this.orbHeight;
            double particleX = this.getX() + offsetX;
            double particleY = this.getY() + offsetY + (double)this.height * (double)0.5F * (double)2.0F;
            double particleZ = this.getZ() + offsetZ;
            double particleVX = -this.xd + this.level.random.nextGaussian() * 0.05;
            double particleVY = -this.yd + this.level.random.nextGaussian() * 0.05;
            double particleVZ = -this.zd + this.level.random.nextGaussian() * 0.05;
            this.level.addParticle(ParticleTypes.FLAME, particleX, particleY, particleZ, particleVX, particleVY, particleVZ, new int[0]);
            if (!this.getRoot()) {
               this.level.addParticle(ParticleTypes.EXPLOSION_LARGE, particleX, particleY, particleZ, particleVX, particleVY, particleVZ, new int[0]);
            } else {
               this.level.addParticle(ParticleTypes.EXPLOSION_HUGE, particleX, particleY, particleZ, particleVX, particleVY, particleVZ, new int[0]);
            }
         }
      }

   }

   protected void onImpact() {
      if (!this.level.isClientSide) {
         if (this.getRoot()) {
            List<Entity> mobs = Lists.newArrayList();
            mobs.addAll(this.level.field_72996_f);
            if (mobs.size() != 0) {
               for(Entity mob : mobs) {
                  if (mob instanceof LivingEntity) {
                     if (mob instanceof PlayerEntity) {
                        float str = getDistancePack(this.blockPosition(), mob.blockPosition(), 400);
                        if (str > 0.0F) {
                           SRPNetwork.CHANNEL.sendTo(new MsgQlipShake(150, 0, false, true, str * 8.0F), (ServerPlayerEntity)mob);
                        }
                     }

                     float str = getDistancePack(this.blockPosition(), mob.blockPosition(), SRPConfigWorld.meteorDamage);
                     if (str > 0.0F) {
                        mob.hurt(DamageSource.field_82729_p, str * 450.0F);
                     }

                     str = getDistancePack(this.blockPosition(), mob.blockPosition(), 800);
                     if ((double)str > (double)0.5F) {
                        ((LivingEntity)mob).addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 1200, 0, false, false));
                     }
                  }
               }
            }
         }

         int rad = 40;
         if (!this.getRoot()) {
            rad = 8;
         }

         EntityOrbBoom orb = new EntityOrbBoom(this.level, (EntityPMalleable)null, rad, 1);
         orb.copyPosition(this);
         this.level.addFreshEntity(orb);
         WorldGenParasiteMeteorCrash ccc = new WorldGenParasiteMeteorCrash(false, this.getRoot() ? 5 : 1);
         ccc.generate(this.level, new Random(), this.blockPosition());
         if (this.getRoot() && SRPConfigWorld.originActivated) {
            ParasiteEventWorld.placeOriginInWorld(this.level, new BlockPos(this.getX(), this.getY(), this.getZ()), SRPConfigWorld.originHealth, SRPConfigWorld.originRadius);
         }

         this.remove();
      }

   }

   protected ParticleTypes getParticleType() {
      return ParticleTypes.SMOKE_NORMAL;
   }

   protected float getMotionFactor() {
      return 0.95F;
   }

   public void addAdditionalSaveData(CompoundNBT compound) {
      compound.put("direction", this.func_70087_a(new double[]{this.xd, this.yd, this.zd}));
      compound.put("power", this.func_70087_a(new double[]{this.accelerationX, this.accelerationY, this.accelerationZ}));
      compound.putInt("life", this.ticksAlive);
      compound.putBoolean("bigmet", this.getRoot());
   }

   public void readAdditionalSaveData(CompoundNBT compound) {
      if (compound.contains("bigmet")) {
         this.setRoot(compound.getBoolean("bigmet"));
      }

      if (compound.contains("power", 9)) {
         ListNBT nbttaglist = compound.getList("power", 6);
         if (nbttaglist.size() == 3) {
            this.accelerationX = nbttaglist.getDouble(0);
            this.accelerationY = nbttaglist.getDouble(1);
            this.accelerationZ = nbttaglist.getDouble(2);
         }
      }

      this.ticksAlive = compound.getInt("life");
      if (compound.contains("direction", 9) && compound.getList("direction", 6).size() == 3) {
         ListNBT nbttaglist1 = compound.getList("direction", 6);
         this.xd = nbttaglist1.getDouble(0);
         this.yd = nbttaglist1.getDouble(1);
         this.zd = nbttaglist1.getDouble(2);
      }

   }

   public boolean isPickable() {
      return false;
   }

   public float func_70111_Y() {
      return 1.0F;
   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.isInvulnerableTo(source)) {
         return false;
      } else {
         this.func_70018_K();
         return true;
      }
   }

   public float getBrightness() {
      return 1.0F;
   }

   public void lookAt(Entity in) {
      this.lookAt(in.getX(), in.getY(), in.getZ());
   }

   public void lookAt(double x, double y, double z) {
      double dx = x - this.getX();
      double dy = y - (this.getY() + (double)this.getStandingEyeHeight());
      double dz = z - this.getZ();
      double yaw = Math.atan2(dz, dx) * (180D / Math.PI) - (double)90.0F;
      double distance = Math.sqrt(dx * dx + dz * dz);
      double pitch = -Math.atan2(dy, distance) * (180D / Math.PI);
      this.yRot = (float)yaw;
      this.xRot = (float)pitch;
   }

   @OnlyIn(Dist.CLIENT)
   public int func_70070_b() {
      return 15728880;
   }

   public void setRoot(boolean in) {
      this.entityData.set(FATHER, in);
   }

   public boolean getRoot() {
      return (Boolean)this.entityData.get(FATHER);
   }

   public static float getDistancePack(BlockPos pos1, BlockPos pos2, int maxDistance) {
      if (maxDistance <= 0) {
         return 0.0F;
      } else {
         double maxDistSq = (double)(maxDistance * maxDistance);
         double distSq = pos1.func_177951_i(pos2);
         double value = (double)1.0F - distSq / maxDistSq;
         return (float)Math.max((double)0.0F, Math.min((double)1.0F, value));
      }
   }

   static {
      FATHER = EntityDataManager.defineId(EntityMeteor.class, DataSerializers.BOOLEAN);
   }
}
