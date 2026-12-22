package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class EntityProjectileKirinSlash extends Entity {
   private LivingEntity owner;
   private static final DataParameter<Float> SYNC_YAW;
   private static final DataParameter<Float> SYNC_PITCH;
   private static final DataParameter<Float> SYNC_ROLL;
   private static final DataParameter<Float> SYNC_LENGTH;
   private static final DataParameter<Integer> SYNC_DELAY;
   private static final DataParameter<Integer> SYNC_GROW_TICKS;
   private static final DataParameter<Integer> SYNC_LIFE;
   private static final DataParameter<Boolean> SYNC_FADING;
   private static final DataParameter<Boolean> SYNC_HIT_POP;
   private static final DataParameter<Integer> SYNC_HIT_POP_AGE;
   private int age;
   private int delayTicks;
   private int growTicks;
   private int life;
   private float damage;
   private float maxLength;
   private int targetEntityId;
   private double dirX;
   private double dirZ;
   private double beforeTarget;
   private double sideOffset;
   private double verticalOffset;
   private boolean startPositionFixed;
   private double startX;
   private double startY;
   private double startZ;
   private boolean fading;
   private int fadeAge;
   private int fadeTicks;
   private boolean hitPop;
   private int hitPopAge;
   private int hitPopTicks;
   private final Set<Integer> hitEntities;

   public EntityProjectileKirinSlash(EntityType<? extends EntityProjectileKirinSlash> type, World worldIn) {
      super(type, worldIn);
      this.delayTicks = 0;
      this.growTicks = 5;
      this.life = 60;
      this.damage = 12.0F;
      this.maxLength = 80.0F;
      this.targetEntityId = -1;
      this.startPositionFixed = false;
      this.fading = false;
      this.fadeAge = 0;
      this.fadeTicks = 10;
      this.hitPop = false;
      this.hitPopAge = 0;
      this.hitPopTicks = 6;
      this.hitEntities = new HashSet();
      this.field_70145_X = true;
      this.noCulling = true;
   }
   
   public EntityProjectileKirinSlash(World worldIn) {
      this(SRPEntities.PROJECTILEKIRINSLASH.get(), worldIn);
   }

   public EntityProjectileKirinSlash(World worldIn, LivingEntity ownerIn, double x, double y, double z, float yaw, float pitch, float roll, float length, float damageIn) {
      this(worldIn, ownerIn, x, y, z, yaw, pitch, roll, length, damageIn, 0, 5, 60);
   }

   public EntityProjectileKirinSlash(World worldIn, LivingEntity ownerIn, double x, double y, double z, float yaw, float pitch, float roll, float length, float damageIn, int delayTicksIn, int growTicksIn, int lifeIn) {
      this(worldIn);
      this.owner = ownerIn;
      this.damage = damageIn;
      this.maxLength = length;
      this.delayTicks = Math.max(0, delayTicksIn);
      this.growTicks = Math.max(1, growTicksIn);
      this.life = Math.max(10, lifeIn);
      this.startX = x;
      this.startY = y;
      this.startZ = z;
      this.startPositionFixed = true;
      this.setPos(x, y, z);
      this.entityData.set(SYNC_YAW, yaw);
      this.entityData.set(SYNC_PITCH, pitch);
      this.entityData.set(SYNC_ROLL, roll);
      this.entityData.set(SYNC_LENGTH, length);
      this.entityData.set(SYNC_DELAY, this.delayTicks);
      this.entityData.set(SYNC_GROW_TICKS, this.growTicks);
      this.entityData.set(SYNC_LIFE, this.life);
      this.entityData.set(SYNC_FADING, false);
      this.entityData.set(SYNC_HIT_POP, false);
      this.entityData.set(SYNC_HIT_POP_AGE, 0);
   }

   public EntityProjectileKirinSlash(World worldIn, LivingEntity ownerIn, LivingEntity targetIn, double dirXIn, double dirZIn, double beforeTargetIn, double sideOffsetIn, double verticalOffsetIn, float yaw, float pitch, float roll, float length, float damageIn, int delayTicksIn, int growTicksIn, int lifeIn) {
      this(worldIn);
      this.owner = ownerIn;
      if (targetIn != null) {
         this.targetEntityId = targetIn.getId();
      }

      this.dirX = dirXIn;
      this.dirZ = dirZIn;
      this.beforeTarget = beforeTargetIn;
      this.sideOffset = sideOffsetIn;
      this.verticalOffset = verticalOffsetIn;
      this.damage = damageIn;
      this.maxLength = length;
      this.delayTicks = Math.max(0, delayTicksIn);
      this.growTicks = Math.max(1, growTicksIn);
      this.life = Math.max(10, lifeIn);
      this.updateStartFromTarget(true);
      this.entityData.set(SYNC_YAW, yaw);
      this.entityData.set(SYNC_PITCH, pitch);
      this.entityData.set(SYNC_ROLL, roll);
      this.entityData.set(SYNC_LENGTH, length);
      this.entityData.set(SYNC_DELAY, this.delayTicks);
      this.entityData.set(SYNC_GROW_TICKS, this.growTicks);
      this.entityData.set(SYNC_LIFE, this.life);
      this.entityData.set(SYNC_FADING, false);
      this.entityData.set(SYNC_HIT_POP, false);
      this.entityData.set(SYNC_HIT_POP_AGE, 0);
   }

   protected void defineSynchedData() {
      this.entityData.define(SYNC_YAW, 0.0F);
      this.entityData.define(SYNC_PITCH, 0.0F);
      this.entityData.define(SYNC_ROLL, 0.0F);
      this.entityData.define(SYNC_LENGTH, 80.0F);
      this.entityData.define(SYNC_DELAY, 0);
      this.entityData.define(SYNC_GROW_TICKS, 5);
      this.entityData.define(SYNC_LIFE, 60);
      this.entityData.define(SYNC_FADING, false);
      this.entityData.define(SYNC_HIT_POP, false);
      this.entityData.define(SYNC_HIT_POP_AGE, 0);
   }

   public void tick() {
      super.tick();
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      ++this.age;
      if (this.getVisibleAge() < 0 && this.targetEntityId != -1) {
         this.updateStartFromTarget(false);
      } else if (!this.startPositionFixed) {
         this.startX = this.getX();
         this.startY = this.getY();
         this.startZ = this.getZ();
         this.startPositionFixed = true;
      }

      this.setPos(this.startX, this.startY, this.startZ);
      if (this.hitPop) {
         ++this.hitPopAge;
         if (!this.level.isClientSide) {
            this.entityData.set(SYNC_HIT_POP, true);
            this.entityData.set(SYNC_HIT_POP_AGE, this.hitPopAge);
         }

         if (this.hitPopAge >= this.hitPopTicks) {
            this.remove();
            return;
         }
      }

      if (this.fading) {
         ++this.fadeAge;
         if (!this.level.isClientSide) {
            this.entityData.set(SYNC_FADING, true);
         }

         if (this.fadeAge >= this.fadeTicks) {
            this.remove();
            return;
         }
      }

      if (!this.level.isClientSide) {
         if (this.owner == null || this.owner.removed) {
            this.remove();
            return;
         }

         if (!this.fading && !this.hitPop && this.getVisibleAge() > this.life) {
            this.remove();
            return;
         }

         if (!this.fading && !this.hitPop && this.getVisibleAge() >= 0) {
            this.checkEntityImpact();
         }
      }

   }

   private void updateStartFromTarget(boolean forcePosition) {
      Entity entity = this.level.getEntity(this.targetEntityId);
      if (entity instanceof LivingEntity) {
         LivingEntity target = (LivingEntity)entity;
         double cx = target.getX();
         double var10001 = (double)target.height;
         double cy = target.getBoundingBox().minY + var10001 * 0.55;
         double cz = target.getZ();
         double sideX = -this.dirZ;
         double sideZ = this.dirX;
         this.startX = cx - this.dirX * this.beforeTarget + sideX * this.sideOffset;
         this.startY = cy + this.verticalOffset;
         this.startZ = cz - this.dirZ * this.beforeTarget + sideZ * this.sideOffset;
         this.startPositionFixed = true;
         if (forcePosition) {
            this.setPos(this.startX, this.startY, this.startZ);
         }

      }
   }

   private int getVisibleAge() {
      return this.age - this.delayTicks;
   }

   public float getGrowth(float partialTicks) {
      float visibleAge = (float)this.tickCount + partialTicks - (float)this.getDelayTicks();
      if (visibleAge <= 0.0F) {
         return 0.0F;
      } else {
         float raw = MathHelper.clamp(visibleAge / (float)this.getGrowTicks(), 0.0F, 1.0F);
         return 1.0F - (1.0F - raw) * (1.0F - raw);
      }
   }

   private float getServerGrowth() {
      int visibleAge = this.getVisibleAge();
      if (visibleAge <= 0) {
         return 0.0F;
      } else {
         float raw = MathHelper.clamp((float)visibleAge / (float)this.growTicks, 0.0F, 1.0F);
         return 1.0F - (1.0F - raw) * (1.0F - raw);
      }
   }

   private void checkEntityImpact() {
      float growth = this.getServerGrowth();
      if (!(growth <= 0.0F)) {
         float currentLength = Math.max(1.0F, this.maxLength * growth);
         AxisAlignedBB searchBox = this.getBoundingBox().inflate((double)currentLength, Math.max((double)4.0F, (double)currentLength * (double)0.25F), (double)currentLength);
         List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, searchBox);
         Vector3d start = new Vector3d(this.startX, this.startY, this.startZ);
         Vector3d dir = this.getSlashDirection();
         Vector3d a = start;
         Vector3d b = start.add(dir.scale((double)currentLength));
         Iterator var9 = list.iterator();

         while(true) {
            LivingEntity living;
            while(true) {
               if (!var9.hasNext()) {
                  return;
               }

               living = (LivingEntity)var9.next();
               if (living != null && !living.removed && living != this.owner && !this.hitEntities.contains(living.getId()) && !isSRParasitesMob(living)) {
                  if (!(living instanceof PlayerEntity)) {
                     break;
                  }

                  PlayerEntity player = (PlayerEntity)living;
                  if (!player.isSpectator()) {
                     break;
                  }
               }
            }

            AxisAlignedBB hitBox = living.getBoundingBox().inflate(0.35, (double)0.25F, 0.35);
            if (hitBox.func_72327_a(a, b) != null || hitBox.func_72318_a(a) || hitBox.func_72318_a(b)) {
               this.onSliceTouched(living);
               return;
            }
         }
      }
   }

   private void onSliceTouched(LivingEntity living) {
      if (living != null && !living.removed) {
         if (!this.hitEntities.contains(living.getId())) {
            if (living instanceof PlayerEntity) {
               PlayerEntity player = (PlayerEntity)living;
               if (player.isSpectator()) {
                  return;
               }
            }

            this.hitEntities.add(living.getId());
            this.spawnContactSmoke(living);
            this.level.playSound((PlayerEntity)null, living.getX(), living.getY() + (double)living.height * (double)0.5F, living.getZ(), SRPSounds.KIRIN_PROJECTILE_IMPACT.get(), SoundCategory.HOSTILE, 0.45F, 0.92F + this.random.nextFloat() * 0.16F);
            if (living instanceof PlayerEntity) {
               PlayerEntity player = (PlayerEntity)living;
               if (!player.isCreative()) {
                  this.forceExactHealthDamage(player, 2.0F);
               }
            } else {
               living.hurt(new DamageSourceKirinSlash(this, this.owner), this.damage);
            }

            this.beginHitPop();
         }
      }
   }

   private void forceExactHealthDamage(LivingEntity living, float amount) {
      if (living != null && !living.removed && !(amount <= 0.0F)) {
         float newHealth = Math.max(0.0F, living.getHealth() - amount);
         living.setHealth(newHealth);
         if (newHealth <= 0.0F) {
            living.die(new DamageSourceKirinSlash(this, this.owner));
         }

      }
   }

   private void spawnContactSmoke(LivingEntity living) {
      if (!this.level.isClientSide && this.level instanceof ServerWorld && living != null) {
         ServerWorld worldServer = (ServerWorld)this.level;
         double x = living.getX();
         double y = living.getBoundingBox().minY + 0.05;
         double z = living.getZ();
         worldServer.func_180505_a(ParticleTypes.SMOKE_NORMAL, true, x, y, z, 4, (double)0.25F, 0.05, (double)0.25F, 0.012, new int[0]);
         worldServer.func_180505_a(ParticleTypes.CLOUD, true, x, y, z, 2, 0.18, 0.03, 0.18, 0.006, new int[0]);
      }
   }

   private void beginHitPop() {
      if (!this.hitPop) {
         this.hitPop = true;
         this.hitPopAge = 0;
         this.fading = false;
         if (!this.level.isClientSide) {
            this.entityData.set(SYNC_HIT_POP, true);
            this.entityData.set(SYNC_HIT_POP_AGE, 0);
            this.entityData.set(SYNC_FADING, false);
         }

      }
   }

   private Vector3d getSlashDirection() {
      float yawRad = this.getSlashYaw() * ((float)Math.PI / 180F);
      float pitchRad = this.getSlashPitch() * ((float)Math.PI / 180F);
      double x = (double)(MathHelper.sin(yawRad) * MathHelper.cos(pitchRad));
      double y = (double)(-MathHelper.sin(pitchRad));
      double z = (double)(MathHelper.cos(yawRad) * MathHelper.cos(pitchRad));
      Vector3d dir = new Vector3d(x, y, z);
      return dir.length() < 1.0E-4 ? new Vector3d((double)0.0F, (double)0.0F, (double)1.0F) : dir.normalize();
   }

   private static double distancePointToSegmentSq(Vector3d p, Vector3d a, Vector3d b) {
      Vector3d ab = b.subtract(a);
      double abLenSq = ab.func_72430_b(ab);
      if (abLenSq <= 1.0E-4) {
         return p.func_72436_e(a);
      } else {
         double t = p.subtract(a).func_72430_b(ab) / abLenSq;
         t = MathHelper.clamp(t, (double)0.0F, (double)1.0F);
         Vector3d closest = a.add(ab.scale(t));
         return p.func_72436_e(closest);
      }
   }

   private static boolean isSRParasitesMob(LivingEntity living) {
      String className = living.getClass().getName();
      return className.startsWith("com.example.scapeandrunparasites.entity.monster.");
   }

   public float getSlashYaw() {
      return (Float)this.entityData.get(SYNC_YAW);
   }

   public float getSlashPitch() {
      return (Float)this.entityData.get(SYNC_PITCH);
   }

   public float getSlashRoll() {
      return (Float)this.entityData.get(SYNC_ROLL);
   }

   public float getSlashLength() {
      return (Float)this.entityData.get(SYNC_LENGTH);
   }

   public int getDelayTicks() {
      return (Integer)this.entityData.get(SYNC_DELAY);
   }

   public int getGrowTicks() {
      return Math.max(1, (Integer)this.entityData.get(SYNC_GROW_TICKS));
   }

   public int getLife() {
      return Math.max(1, (Integer)this.entityData.get(SYNC_LIFE));
   }

   public boolean isFading() {
      return (Boolean)this.entityData.get(SYNC_FADING);
   }

   public boolean isHitPopping() {
      return (Boolean)this.entityData.get(SYNC_HIT_POP);
   }

   public int getHitPopAge() {
      return (Integer)this.entityData.get(SYNC_HIT_POP_AGE);
   }

   public int getHitPopTicks() {
      return this.hitPopTicks;
   }

   protected void readAdditionalSaveData(CompoundNBT compound) {
      this.age = compound.getInt("Age");
      this.life = compound.getInt("Life");
      this.damage = compound.getFloat("Damage");
      this.maxLength = compound.getFloat("SlashLength");
      this.growTicks = compound.getInt("GrowTicks");
      this.delayTicks = compound.getInt("DelayTicks");
      this.startX = compound.getDouble("StartX");
      this.startY = compound.getDouble("StartY");
      this.startZ = compound.getDouble("StartZ");
      this.startPositionFixed = true;
      this.targetEntityId = compound.getInt("TargetEntityId");
      this.dirX = compound.getDouble("DirX");
      this.dirZ = compound.getDouble("DirZ");
      this.beforeTarget = compound.getDouble("BeforeTarget");
      this.sideOffset = compound.getDouble("SideOffset");
      this.verticalOffset = compound.getDouble("VerticalOffset");
      this.fading = compound.getBoolean("Fading");
      this.fadeAge = compound.getInt("FadeAge");
      this.hitPop = compound.getBoolean("HitPop");
      this.hitPopAge = compound.getInt("HitPopAge");
      if (this.life <= 0) {
         this.life = 60;
      }

      if (this.growTicks <= 0) {
         this.growTicks = 5;
      }

      if (this.maxLength <= 0.0F) {
         this.maxLength = 80.0F;
      }

      this.entityData.set(SYNC_YAW, compound.getFloat("SlashYaw"));
      this.entityData.set(SYNC_PITCH, compound.getFloat("SlashPitch"));
      this.entityData.set(SYNC_ROLL, compound.getFloat("SlashRoll"));
      this.entityData.set(SYNC_LENGTH, this.maxLength);
      this.entityData.set(SYNC_DELAY, this.delayTicks);
      this.entityData.set(SYNC_GROW_TICKS, this.growTicks);
      this.entityData.set(SYNC_LIFE, this.life);
      this.entityData.set(SYNC_FADING, this.fading);
      this.entityData.set(SYNC_HIT_POP, this.hitPop);
      this.entityData.set(SYNC_HIT_POP_AGE, this.hitPopAge);
   }

   protected void addAdditionalSaveData(CompoundNBT compound) {
      compound.putInt("Age", this.age);
      compound.putInt("Life", this.life);
      compound.putFloat("Damage", this.damage);
      compound.putFloat("SlashLength", this.maxLength);
      compound.putInt("GrowTicks", this.growTicks);
      compound.putInt("DelayTicks", this.delayTicks);
      compound.putDouble("StartX", this.startX);
      compound.putDouble("StartY", this.startY);
      compound.putDouble("StartZ", this.startZ);
      compound.putInt("TargetEntityId", this.targetEntityId);
      compound.putDouble("DirX", this.dirX);
      compound.putDouble("DirZ", this.dirZ);
      compound.putDouble("BeforeTarget", this.beforeTarget);
      compound.putDouble("SideOffset", this.sideOffset);
      compound.putDouble("VerticalOffset", this.verticalOffset);
      compound.putBoolean("Fading", this.fading);
      compound.putInt("FadeAge", this.fadeAge);
      compound.putBoolean("HitPop", this.hitPop);
      compound.putInt("HitPopAge", this.hitPopAge);
      compound.putFloat("SlashYaw", this.getSlashYaw());
      compound.putFloat("SlashPitch", this.getSlashPitch());
      compound.putFloat("SlashRoll", this.getSlashRoll());
   }

   public boolean isPickable() {
      return false;
   }

   public boolean isAttackable() {
      return false;
   }

   static {
      SYNC_YAW = EntityDataManager.defineId(EntityProjectileKirinSlash.class, DataSerializers.FLOAT);
      SYNC_PITCH = EntityDataManager.defineId(EntityProjectileKirinSlash.class, DataSerializers.FLOAT);
      SYNC_ROLL = EntityDataManager.defineId(EntityProjectileKirinSlash.class, DataSerializers.FLOAT);
      SYNC_LENGTH = EntityDataManager.defineId(EntityProjectileKirinSlash.class, DataSerializers.FLOAT);
      SYNC_DELAY = EntityDataManager.defineId(EntityProjectileKirinSlash.class, DataSerializers.INT);
      SYNC_GROW_TICKS = EntityDataManager.defineId(EntityProjectileKirinSlash.class, DataSerializers.INT);
      SYNC_LIFE = EntityDataManager.defineId(EntityProjectileKirinSlash.class, DataSerializers.INT);
      SYNC_FADING = EntityDataManager.defineId(EntityProjectileKirinSlash.class, DataSerializers.BOOLEAN);
      SYNC_HIT_POP = EntityDataManager.defineId(EntityProjectileKirinSlash.class, DataSerializers.BOOLEAN);
      SYNC_HIT_POP_AGE = EntityDataManager.defineId(EntityProjectileKirinSlash.class, DataSerializers.INT);
   }

   public static class DamageSourceKirinSlash extends DamageSource {
      private final Entity slash;
      private final Entity owner;

      public DamageSourceKirinSlash(Entity slashIn, Entity ownerIn) {
         super("kirinSlash");
         this.slash = slashIn;
         this.owner = ownerIn;
         this.func_82726_p();
      }

      public Entity getEntity() {
         return this.slash;
      }

      public Entity getEntity() {
         return this.owner;
      }
   }
}
