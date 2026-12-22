package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class EntityProjectileHebluLight extends Entity {
   private LivingEntity owner;
   private LivingEntity target;
   private static long lastSpeedSoundTick = -100L;
   private static long lastImpactSoundTick = -100L;
   public static boolean DEBUG_IGNORE_CREATIVE_AND_SPECTATOR_PLAYERS = true;
   private static final int PARRY_IMMUNITY_TICKS = 25;
   private static final Map<UUID, Long> PLAYER_PARRY_IMMUNITY = new HashMap();
   private static final DataParameter<Boolean> SYNC_PARRIED;
   private static final DataParameter<Float> SYNC_DANGER;
   private int age;
   private int parryAge;
   private boolean parried;
   private double arcX;
   private double arcY;
   private double arcZ;
   private double stopHomingDistance;

   public EntityProjectileHebluLight(EntityType<? extends EntityProjectileHebluLight> type, World worldIn) {
      super(type, worldIn);
      this.field_70145_X = false;
      this.noCulling = true;
   }
   
   public EntityProjectileHebluLight(World worldIn) {
      this(SRPEntities.PROJECTILEHEBLULIGHT.get(), worldIn);
   }

   public EntityProjectileHebluLight(World worldIn, LivingEntity ownerIn, LivingEntity targetIn, double x, double y, double z) {
      this(worldIn, ownerIn, targetIn, x, y, z, false);
   }

   public EntityProjectileHebluLight(World worldIn, LivingEntity ownerIn, LivingEntity targetIn, double x, double y, double z, boolean forceTarget) {
      super(worldIn);
      this.owner = ownerIn;
      this.target = targetIn;
      if (!forceTarget && this.target instanceof PlayerEntity && shouldIgnorePlayer((PlayerEntity)this.target)) {
         this.target = null;
      }

      if (this.target == null) {
         this.target = this.findFallbackPlayerTarget(x, y, z);
      }

      this.refreshDimensions(0.65F, 0.65F);
      this.setPos(x, y, z);
      Vector3d toTarget;
      if (this.target != null) {
         toTarget = new Vector3d(this.target.getX() - x, this.target.getY() + (double)this.target.getStandingEyeHeight() * (double)0.5F - y, this.target.getZ() - z);
         if (toTarget.length() < 1.0E-4) {
            toTarget = new Vector3d((double)0.0F, (double)0.0F, (double)1.0F);
         }

         toTarget = toTarget.normalize();
      } else {
         toTarget = (new Vector3d(this.random.nextDouble() - (double)0.5F, this.random.nextDouble() - 0.2, this.random.nextDouble() - (double)0.5F)).normalize();
      }

      Vector3d side = toTarget.cross(new Vector3d((double)0.0F, (double)1.0F, (double)0.0F));
      if (side.length() < 1.0E-4) {
         side = new Vector3d((double)1.0F, (double)0.0F, (double)0.0F);
      }

      side = side.normalize();
      Vector3d up = side.cross(toTarget).normalize();
      double angle = this.random.nextDouble() * Math.PI * (double)2.0F;
      double sideAmount = Math.cos(angle);
      double upAmount = Math.sin(angle);
      Vector3d outward = side.scale(sideAmount).add(up.scale(upAmount)).add(toTarget.scale((double)-0.25F));
      if (outward.length() < 1.0E-4) {
         outward = side;
      }

      outward = outward.normalize();
      this.arcX = outward.x;
      this.arcY = outward.y;
      this.arcZ = outward.z;
      double startSpeed = 1.65 + this.random.nextDouble() * 1.15;
      this.xd = outward.x * startSpeed;
      this.yd = outward.y * startSpeed;
      this.zd = outward.z * startSpeed;
      this.stopHomingDistance = (double)5.0F + this.random.nextDouble() * (double)5.0F;
   }

   protected void defineSynchedData() {
      this.entityData.define(SYNC_PARRIED, false);
      this.entityData.define(SYNC_DANGER, 0.0F);
   }

   public void tick() {
      super.tick();
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      if (this.level.isClientSide || this.owner != null && !this.owner.removed) {
         ++this.age;
         this.updateSyncedRenderState();
         if (this.age > 95) {
            this.pop();
         } else {
            if (this.parried) {
               this.updateParriedMotion();
            } else {
               this.updateLightMotion();
            }

            Vector3d from = new Vector3d(this.getX(), this.getY(), this.getZ());
            Vector3d to = new Vector3d(this.getX() + this.xd, this.getY() + this.yd, this.getZ() + this.zd);
            RayTraceResult blockHit = this.level.func_147447_a(from, to, false, true, false);
            if (blockHit != null) {
               if (!this.level.isClientSide) {
                  this.pop();
               }

            } else {
               this.move(MoverType.SELF, this.xd, this.yd, this.zd);
               if (!this.level.isClientSide) {
                  this.checkEntityImpact();
               }

               this.spawnClientParticles();
            }
         }
      } else {
         this.remove();
      }
   }

   private void updateLightMotion() {
      if (this.age < 5) {
         this.xd *= 0.995;
         this.yd *= 0.995;
         this.zd *= 0.995;
      } else if (this.age < 10) {
         this.xd *= 0.88;
         this.yd *= 0.88;
         this.zd *= 0.88;
      } else {
         if (this.age == 10 && !this.level.isClientSide) {
            this.level.broadcastEntityEvent(this, (byte)4);
         }

         if (this.target != null && !this.target.removed) {
            double var10004 = (double)this.target.height;
            Vector3d targetPos = new Vector3d(this.target.getX(), this.target.getBoundingBox().minY + var10004 * 0.55, this.target.getZ());
            Vector3d toTarget = targetPos.func_178786_a(this.getX(), this.getY(), this.getZ());
            double dist = toTarget.length();
            if (dist <= this.stopHomingDistance) {
               this.target = null;
               this.xd *= 1.12;
               this.yd *= 1.12;
               this.zd *= 1.12;
               this.limitSpeed(2.65);
            } else {
               int homingEnd = 54;
               if (this.age >= homingEnd) {
                  this.target = null;
                  this.xd *= 1.04;
                  this.yd *= 1.04;
                  this.zd *= 1.04;
                  this.limitSpeed(2.45);
               } else if (!(dist < 1.0E-4)) {
                  double progress = MathHelper.clamp((double)(this.age - 10) / (double)44.0F, (double)0.0F, (double)1.0F);
                  Vector3d desired = toTarget.normalize();
                  double arcStrength = ((double)1.0F - progress) * ((double)1.0F - progress) * 1.05;
                  desired = desired.add(this.arcX * arcStrength, this.arcY * arcStrength, this.arcZ * arcStrength).normalize();
                  double targetSpeed = 0.95 + progress * 2.15;
                  double turnStrength = (double)0.25F + progress * 0.17;
                  this.xd += (desired.x * targetSpeed - this.xd) * turnStrength;
                  this.yd += (desired.y * targetSpeed - this.yd) * turnStrength;
                  this.zd += (desired.z * targetSpeed - this.zd) * turnStrength;
                  this.limitSpeed(targetSpeed + 0.55);
               }
            }
         } else {
            this.xd *= 0.99;
            this.yd *= 0.99;
            this.zd *= 0.99;
         }
      }
   }

   private void updateParriedMotion() {
      ++this.parryAge;
      if (this.target != null && !this.target.removed) {
         if (this.parryAge < 13) {
            this.xd *= 0.975;
            this.yd *= 0.975;
            this.zd *= 0.975;
         } else {
            double var10004 = (double)this.target.height;
            Vector3d targetPos = new Vector3d(this.target.getX(), this.target.getBoundingBox().minY + var10004 * 0.55, this.target.getZ());
            Vector3d toTarget = targetPos.func_178786_a(this.getX(), this.getY(), this.getZ());
            if (!(toTarget.length() < 1.0E-4)) {
               Vector3d desired = toTarget.normalize();
               double targetSpeed = (double)2.25F;
               double turnStrength = 0.28;
               this.xd += (desired.x * targetSpeed - this.xd) * turnStrength;
               this.yd += (desired.y * targetSpeed - this.yd) * turnStrength;
               this.zd += (desired.z * targetSpeed - this.zd) * turnStrength;
               this.limitSpeed(2.65);
            }
         }
      } else {
         this.xd *= 0.985;
         this.yd *= 0.985;
         this.zd *= 0.985;
         if (this.parryAge > 35) {
            this.pop();
         }

      }
   }

   private void limitSpeed(double max) {
      double speed = Math.sqrt(this.xd * this.xd + this.yd * this.yd + this.zd * this.zd);
      if (speed > max && speed > 1.0E-4) {
         double scale = max / speed;
         this.xd *= scale;
         this.yd *= scale;
         this.zd *= scale;
      }

   }

   private static void giveParryImmunity(LivingEntity entity, World world) {
      if (entity instanceof PlayerEntity) {
         PLAYER_PARRY_IMMUNITY.put(entity.getUUID(), world.getGameTime() + 25L);
      }
   }

   private static boolean hasParryImmunity(LivingEntity entity, World world) {
      if (!(entity instanceof PlayerEntity)) {
         return false;
      } else {
         Long endTime = (Long)PLAYER_PARRY_IMMUNITY.get(entity.getUUID());
         if (endTime == null) {
            return false;
         } else if (world.getGameTime() > endTime) {
            PLAYER_PARRY_IMMUNITY.remove(entity.getUUID());
            return false;
         } else {
            return true;
         }
      }
   }

   private void checkEntityImpact() {
      AxisAlignedBB box = this.getBoundingBox().inflate(0.45);

      for(Entity entity : this.level.getEntities(this, box)) {
         if ((entity != this.owner || this.parried) && !(entity instanceof EntityProjectileHebluLight) && entity.isPickable()) {
            if (!(entity instanceof LivingEntity)) {
               this.pop();
               return;
            }

            LivingEntity living = (LivingEntity)entity;
            if (this.parried || living != this.owner) {
               if (!this.parried && living instanceof PlayerEntity) {
                  PlayerEntity player = (PlayerEntity)living;
                  if (!shouldIgnorePlayer(player) && !hasParryImmunity(living, this.level)) {
                     living.hurt(new DamageSourceHebluLight(this, this.owner), 10.0F);
                     living.addEffect(new EffectInstance(SRPPotions.DISTORTED_ENLIGHTENMENT_E, 400, 0, false, true));
                     this.pop();
                     return;
                  }
               } else {
                  if (!this.parried) {
                     living.hurt(new DamageSourceHebluLightNeutral(), 7.0F);
                     this.pop();
                     return;
                  }

                  if (living == this.target) {
                     living.hurt(new DamageSourceHebluLightNeutral(), 24.0F);
                     this.pop();
                     return;
                  }
               }
            }
         }
      }

   }

   private LivingEntity findParryTarget(Entity attacker) {
      AxisAlignedBB box = this.getBoundingBox().inflate((double)32.0F, (double)18.0F, (double)32.0F);
      List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, box);
      LivingEntity best = null;
      double bestDist = Double.MAX_VALUE;

      for(LivingEntity living : list) {
         if (living != null && !living.removed && living != this.owner && living != attacker && !(living instanceof PlayerEntity)) {
            String className = living.getClass().getName();
            if (className.startsWith("com.example.scapeandrunparasites.entity.monster.")) {
               double dist = living.distanceToSqr(this);
               if (dist < bestDist) {
                  bestDist = dist;
                  best = living;
               }
            }
         }
      }

      return best;
   }

   private LivingEntity getThrower() {
      return this.owner;
   }

   public boolean hurt(DamageSource source, float amount) {
      if (!this.level.isClientSide && !this.removed) {
         Entity trueSource = source.getEntity();
         if (trueSource instanceof LivingEntity) {
            LivingEntity attacker = (LivingEntity)trueSource;
            if (!isSentientParryWeapon(attacker)) {
               return false;
            } else {
               this.parryNearbyLights(attacker, this);
               return true;
            }
         } else {
            this.pop();
            return true;
         }
      } else {
         return true;
      }
   }

   private void parryNearbyLights(LivingEntity attacker, EntityProjectileHebluLight mainLight) {
      double radiusXZ = (double)6.0F;
      double radiusY = (double)4.0F;
      AxisAlignedBB box = mainLight.getBoundingBox().inflate(radiusXZ, radiusY, radiusXZ);
      List<EntityProjectileHebluLight> nearby = this.level.getEntitiesOfClass(EntityProjectileHebluLight.class, box);
      boolean playedEffects = false;

      for(EntityProjectileHebluLight light : nearby) {
         if (light != null && !light.removed && !light.parried) {
            light.parryFrom(attacker, !playedEffects);
            playedEffects = true;
         }
      }

      if (!playedEffects && mainLight != null && !mainLight.removed && !mainLight.parried) {
         mainLight.parryFrom(attacker, true);
      }

   }

   private void parryFrom(LivingEntity attacker, boolean playEffects) {
      Vector3d look = attacker.func_70040_Z();
      if (look == null || look.length() < 1.0E-4) {
         look = (new Vector3d(this.getX() - attacker.getX(), this.getY() - attacker.getY(), this.getZ() - attacker.getZ())).normalize();
      }

      Vector3d randomSpread = new Vector3d(this.random.nextDouble() - (double)0.5F, this.random.nextDouble() * (double)0.75F - 0.15, this.random.nextDouble() - (double)0.5F);
      if (randomSpread.length() < 1.0E-4) {
         randomSpread = new Vector3d((double)0.0F, 0.3, (double)1.0F);
      }

      randomSpread = randomSpread.normalize();
      Vector3d bounce = look.scale((double)0.75F).add(randomSpread.scale((double)1.25F));
      if (bounce.length() < 1.0E-4) {
         bounce = look;
      }

      bounce = bounce.normalize();
      this.parried = true;
      this.entityData.set(SYNC_PARRIED, true);
      this.entityData.set(SYNC_DANGER, 0.0F);
      this.parryAge = 0;
      this.age = 20;
      this.target = this.findParryTarget(attacker);
      this.xd = bounce.x * (1.85 + this.random.nextDouble() * 0.65);
      this.yd = bounce.y * (1.85 + this.random.nextDouble() * 0.65) + 0.12;
      this.zd = bounce.z * (1.85 + this.random.nextDouble() * 0.65);
      giveParryImmunity(attacker, this.level);
      if (playEffects) {
         this.playSound(SRPSounds.HEBLU_PARRY.get(), 1.2F, 0.95F + this.random.nextFloat() * 0.12F);
         if (this.level instanceof ServerWorld) {
            ((ServerWorld)this.level).func_180505_a(ParticleTypes.SWEEP_ATTACK, true, attacker.getX() + look.x * 1.2, attacker.getY() + (double)attacker.getStandingEyeHeight() * 0.65, attacker.getZ() + look.z * 1.2, 1, 0.15, 0.15, 0.15, (double)0.0F, new int[0]);
            ((ServerWorld)this.level).func_180505_a(ParticleTypes.SWEEP_ATTACK, true, attacker.getX() - look.z * (double)0.75F, attacker.getY() + (double)attacker.getStandingEyeHeight() * 0.7, attacker.getZ() + look.x * (double)0.75F, 1, 0.1, 0.1, 0.1, (double)0.0F, new int[0]);

            for(int i = 0; i < 12; ++i) {
               ((ServerWorld)this.level).func_180505_a(ParticleTypes.FIREWORKS_SPARK, true, attacker.getX() + look.x * 1.1, attacker.getY() + (double)attacker.getStandingEyeHeight() * 0.65, attacker.getZ() + look.z * 1.1, 1, 0.45, 0.28, 0.45, 0.09, new int[0]);
            }
         }
      }

   }

   private void pop() {
      if (!this.level.isClientSide) {
         this.level.broadcastEntityEvent(this, (byte)3);
         this.remove();
      }

   }

   public void handleEntityEvent(byte id) {
      if (id == 3) {
         long time = this.level.getGameTime();
         if (time - lastImpactSoundTick > 2L) {
            lastImpactSoundTick = time;
            this.level.playLocalSound(this.getX(), this.getY(), this.getZ(), SRPSounds.HEBLU_LIGHT_IMPACT.get(), this.getSoundSource(), 0.48F, 0.92F + this.random.nextFloat() * 0.16F, false);
         }

         for(int i = 0; i < 8; ++i) {
            this.level.addParticle(ParticleTypes.FIREWORKS_SPARK, this.getX(), this.getY(), this.getZ(), (this.random.nextDouble() - (double)0.5F) * 0.22, (this.random.nextDouble() - (double)0.5F) * 0.22, (this.random.nextDouble() - (double)0.5F) * 0.22, new int[0]);
         }

         this.level.playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.field_187619_bk, this.getSoundSource(), 0.22F, 1.8F + this.random.nextFloat() * 0.25F, false);
      } else if (id == 4) {
         for(int i = 0; i < 10; ++i) {
            this.level.addParticle(ParticleTypes.FIREWORKS_SPARK, this.getX(), this.getY(), this.getZ(), (this.random.nextDouble() - (double)0.5F) * 0.35, (this.random.nextDouble() - (double)0.5F) * 0.35, (this.random.nextDouble() - (double)0.5F) * 0.35, new int[0]);
         }

         for(int i = 0; i < 4; ++i) {
            this.level.addParticle(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), -this.xd * 0.12 + (this.random.nextDouble() - (double)0.5F) * 0.08, -this.yd * 0.12 + (this.random.nextDouble() - (double)0.5F) * 0.08, -this.zd * 0.12 + (this.random.nextDouble() - (double)0.5F) * 0.08, new int[0]);
         }

         this.level.playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.field_187619_bk, this.getSoundSource(), 0.18F, 2.0F + this.random.nextFloat() * 0.2F, false);
      } else {
         super.handleEntityEvent(id);
      }

   }

   private void spawnClientParticles() {
      if (this.level.isClientSide) {
         if (this.tickCount % 3 == 0) {
            this.level.addParticle(ParticleTypes.END_ROD, this.getX() - this.xd * (double)0.25F, this.getY() - this.yd * (double)0.25F, this.getZ() - this.zd * (double)0.25F, -this.xd * 0.015, -this.yd * 0.015, -this.zd * 0.015, new int[0]);
         }
      }
   }

   public boolean isParriedLight() {
      return (Boolean)this.entityData.get(SYNC_PARRIED);
   }

   public float getPlayerDangerColorAmount() {
      return (Float)this.entityData.get(SYNC_DANGER);
   }

   private static boolean shouldIgnorePlayer(PlayerEntity player) {
      if (!DEBUG_IGNORE_CREATIVE_AND_SPECTATOR_PLAYERS) {
         return false;
      } else {
         return player.isCreative() || player.isSpectator();
      }
   }

   protected void readAdditionalSaveData(CompoundNBT compound) {
      this.age = compound.getInt("Age");
      this.parryAge = compound.getInt("ParryAge");
      this.parried = compound.getBoolean("Parried");
      this.arcX = compound.getDouble("ArcX");
      this.arcY = compound.getDouble("ArcY");
      this.arcZ = compound.getDouble("ArcZ");
      this.stopHomingDistance = compound.getDouble("StopHomingDistance");
   }

   protected void addAdditionalSaveData(CompoundNBT compound) {
      compound.putInt("Age", this.age);
      compound.putInt("ParryAge", this.parryAge);
      compound.putBoolean("Parried", this.parried);
      compound.putDouble("ArcX", this.arcX);
      compound.putDouble("ArcY", this.arcY);
      compound.putDouble("ArcZ", this.arcZ);
      compound.putDouble("StopHomingDistance", this.stopHomingDistance);
   }

   public boolean isPickable() {
      return true;
   }

   public boolean isAttackable() {
      return true;
   }

   public float func_70111_Y() {
      return 1.15F;
   }

   private static boolean isSentientParryWeapon(LivingEntity attacker) {
      if (!(attacker instanceof PlayerEntity)) {
         return false;
      } else {
         PlayerEntity player = (PlayerEntity)attacker;
         return isSentientParryWeaponStack(player.getMainHandItem()) || isSentientParryWeaponStack(player.getOffhandItem());
      }
   }

   private static boolean isSentientParryWeaponStack(ItemStack stack) {
      if (stack != null && !stack.isEmpty() && stack.getItem() != null) {
         ResourceLocation id = stack.getItem().getRegistryName();
         if (id != null && "srparasites".equals(id.getNamespace())) {
            String path = id.getPath();
            return "weapon_scythe_sentient".equals(path) || "weapon_axe_sentient".equals(path) || "weapon_sword_sentient".equals(path) || "weapon_cleaver_sentient".equals(path) || "weapon_maul_sentient".equals(path) || "weapon_lance_sentient".equals(path);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void updateSyncedRenderState() {
      if (!this.level.isClientSide) {
         this.entityData.set(SYNC_PARRIED, this.parried);
         if (!this.parried && this.target != null && !this.target.removed && this.target instanceof PlayerEntity) {
            double dist = (double)this.distanceTo(this.target);
            float danger;
            if (dist >= (double)18.0F) {
               danger = 0.0F;
            } else if (dist <= (double)5.0F) {
               danger = 1.0F;
            } else {
               danger = (float)(((double)18.0F - dist) / (double)13.0F);
            }

            this.entityData.set(SYNC_DANGER, danger);
         } else {
            this.entityData.set(SYNC_DANGER, 0.0F);
         }
      }
   }

   private LivingEntity findFallbackPlayerTarget(double x, double y, double z) {
      PlayerEntity best = null;
      double bestDist = Double.MAX_VALUE;

      for(PlayerEntity player : this.level.players) {
         if (player != null && !player.removed && !player.isSpectator() && !shouldIgnorePlayer(player)) {
            double dist = player.distanceToSqr(x, y, z);
            if (dist < bestDist) {
               bestDist = dist;
               best = player;
            }
         }
      }

      return best;
   }

   static {
      SYNC_PARRIED = EntityDataManager.defineId(EntityProjectileHebluLight.class, DataSerializers.BOOLEAN);
      SYNC_DANGER = EntityDataManager.defineId(EntityProjectileHebluLight.class, DataSerializers.FLOAT);
   }

   public static class DamageSourceHebluLight extends DamageSource {
      private final Entity projectile;
      private final Entity owner;

      public DamageSourceHebluLight(Entity projectile, Entity owner) {
         super("hebluLight");
         this.projectile = projectile;
         this.owner = owner;
         this.func_82726_p();
      }

      public Entity getEntity() {
         return this.projectile;
      }

      public Entity getEntity() {
         return this.owner;
      }
   }

   public static class DamageSourceHebluLightNeutral extends DamageSource {
      public DamageSourceHebluLightNeutral() {
         super("hebluLightNeutral");
         this.func_82726_p();
      }
   }
}
