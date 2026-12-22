package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityPredicates;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.network.NetworkHooks;

public class EntityBomb extends Entity {
   private static final DataParameter<Integer> FUSE = EntityDataManager.defineId(EntityBomb.class, DataSerializers.INT);
   @Nullable
   private EntityParasiteBase tntPlacedBy;
   private int fuse;
   private float str;
   private float damage;
   private boolean grief;
   private int rangeRad;
   private static final DataParameter<Byte> SKIN = EntityDataManager.defineId(EntityBomb.class, DataSerializers.BYTE);

   public EntityBomb(EntityType<? extends EntityBomb> type, World worldIn) {
      super(type, worldIn);
      this.fuse = 80;
      this.str = 4.0F;
      this.blocksBuilding = true;
      this.noCulling = true;
   }

   public EntityBomb(World worldIn) {
      this(SRPEntities.BOMB.get(), worldIn);
   }

   public EntityBomb(World worldIn, EntityParasiteBase igniter, boolean canGrief) {
      this(worldIn);
      this.tntPlacedBy = igniter;
      this.setPos(igniter.getX(), igniter.getY() + (double) igniter.getEyeHeight() - 0.1D, igniter.getZ());
      this.grief = canGrief;
   }

   public EntityBomb(World worldIn, double x, double y, double z, EntityParasiteBase igniter, float stren) {
      this(worldIn);
      this.setPos(x, y, z);
      float f = (float) (Math.random() * (Math.PI * 2.0D));
      this.setDeltaMovement((double) (-MathHelper.sin(f) * 0.02F), 0.2D, (double) (-MathHelper.cos(f) * 0.02F));
      this.setFuse(80);
      this.xo = x;
      this.yo = y;
      this.zo = z;
      this.tntPlacedBy = igniter;
      this.str = stren;
   }

   @Override
   protected void defineSynchedData() {
      this.entityData.define(FUSE, 80);
      this.entityData.define(SKIN, (byte) 0);
   }

   @Override
   protected boolean isMovementNoisy() {
      return false;
   }

   @Override
   public boolean isPickable() {
      return this.isAlive();
   }

   @Override
   public void tick() {
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      if (!this.isNoGravity()) {
         this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.04D, 0.0D));
      }

      this.move(MoverType.SELF, this.getDeltaMovement());
      this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));
      if (this.onGround) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.7D, -0.5D, 0.7D));
      }

      --this.fuse;
      if (0 >= this.fuse) {
         this.explode();
      } else {
         this.updateInWaterStateAndDoFluidPushing();
      }

      this.onLivingUpdate();
   }

   public void onLivingUpdate() {
      this.collideWithNearbyEntities();
   }

   protected void collideWithNearbyEntities() {
      List<Entity> list = this.level.getEntities(this, this.getBoundingBox(), EntityPredicates.pushableBy(this));
      if (!list.isEmpty()) {
         int i = this.level.getGameRules().getInt(GameRules.RULE_MAX_ENTITY_CRAMMING);
         if (i > 0 && list.size() > i - 1 && this.random.nextInt(4) == 0) {
            int j = 0;
            for (int k = 0; list.size() > k; ++k) {
               if (!list.get(k).isPassenger()) {
                  ++j;
               }
            }
            if (j > i - 1) {
               this.hurt(DamageSource.CRAMMING, 6.0F);
            }
         }

         for (int l = 0; list.size() > l; ++l) {
            Entity entity = list.get(l);
            this.collideWithEntity(entity);
         }
      }
   }

   protected void collideWithEntity(Entity entityIn) {
      entityIn.push(this);
   }

   private void explode() {
      if (this.str > 0.0F) {
         boolean flag = ForgeEventFactory.getMobGriefingEvent(this.level, this) && this.grief;
         ParasiteEventEntity.createExplosion(this.level, this, this.getX(), this.getY(), this.getZ(), this.str, flag);
      }

      if (!this.level.isClientSide) {
         this.level.playSound((PlayerEntity)null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE, SoundCategory.BLOCKS, 0.5F, (1.0F + (this.level.random.nextFloat() - this.level.random.nextFloat()) * 0.2F) * 0.7F);
         float f = 4.0F;
         if (this.tntPlacedBy != null) {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)this.rangeRad);

            for(LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
               if (!(mob instanceof EntityParasiteBase) && mob.canSee(this)) {
                  mob.hurt(DamageSource.indirectMagic(this, this.tntPlacedBy), this.damage);
                  SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), mob, 300, 0);
                  if (this.tntPlacedBy.isAlive()) {
                     this.tntPlacedBy.attackEntityAsMobMinimum(mob, this.tntPlacedBy.getMiniDamage() * 3.0F);
                  }
               }
            }
         }

         if (this.getSkin() == 2) {
            ParasiteEventEntity.spawnFromList(this, SRPConfigMobs.jinjoMobs, (LivingEntity)null);
         }

         EntityToxicCloud entityareaeffectcloud = new EntityToxicCloud(this.level, this.getX(), this.getY(), this.getZ());
         entityareaeffectcloud.setRadius((float)this.rangeRad, 0.5F);
         entityareaeffectcloud.setWaitTime(5);
         entityareaeffectcloud.setDuration(60);
         entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float)entityareaeffectcloud.getDuration());
         entityareaeffectcloud.addEffect(new EffectInstance(Effects.POISON, 300, 0));
         entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
         entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.VIRA_E.get(), 3600, 0, false, false));
         this.level.addFreshEntity(entityareaeffectcloud);
         this.remove();
      }
   }

   public void setMotion(double xSpeedIn, double ySpeedIn, double zSpeedIn, double capX, double capY) {
      xSpeedIn = Math.min(xSpeedIn, capX);
      ySpeedIn = Math.min(ySpeedIn, capY);
      zSpeedIn = Math.min(zSpeedIn, capX);
      this.setDeltaMovement(xSpeedIn * (Math.random() * 2.0D - 1.0D), ySpeedIn, zSpeedIn * (Math.random() * 2.0D - 1.0D));
   }

   public void shoot(Entity entityThrower, float rotationPitchIn, float rotationYawIn, float pitchOffset, float velocity, float inaccuracy) {
      float f = -MathHelper.sin(rotationYawIn * ((float) Math.PI / 180.0F)) * MathHelper.cos(rotationPitchIn * ((float) Math.PI / 180.0F));
      float f1 = -MathHelper.sin((rotationPitchIn + pitchOffset) * ((float) Math.PI / 180.0F));
      float f2 = MathHelper.cos(rotationYawIn * ((float) Math.PI / 180.0F)) * MathHelper.cos(rotationPitchIn * ((float) Math.PI / 180.0F));
      this.shootTwo((double) f, (double) f1, (double) f2, velocity, inaccuracy);
      this.setDeltaMovement(this.getDeltaMovement().add(entityThrower.getDeltaMovement().x, entityThrower.isOnGround() ? 0.0D : entityThrower.getDeltaMovement().y, entityThrower.getDeltaMovement().z));
   }

   public void shootTwo(double x, double y, double z, float velocity, float inaccuracy) {
      float f = MathHelper.sqrt(x * x + y * y + z * z);
      x /= (double) f;
      y /= (double) f;
      z /= (double) f;
      x += this.random.nextGaussian() * (double) 0.0075F * (double) inaccuracy;
      y += this.random.nextGaussian() * (double) 0.0075F * (double) inaccuracy;
      z += this.random.nextGaussian() * (double) 0.0075F * (double) inaccuracy;
      x *= (double) velocity;
      y *= (double) velocity;
      z *= (double) velocity;
      this.setDeltaMovement(x, y, z);
      float f1 = MathHelper.sqrt(x * x + z * z);
      this.yRot = (float) (MathHelper.atan2(x, z) * (180.0D / Math.PI));
      this.xRot = (float) (MathHelper.atan2(y, (double) f1) * (180.0D / Math.PI));
      this.yRotO = this.yRot;
      this.xRotO = this.xRot;
   }

   @Override
   protected void addAdditionalSaveData(CompoundNBT compound) {
      compound.putShort("Fuse", (short) this.getFuse());
      compound.putInt("parasitetype", this.getSkin());
      compound.putFloat("stren", this.str);
      compound.putBoolean("cangrief", this.grief);
   }

   @Override
   protected void readAdditionalSaveData(CompoundNBT compound) {
      this.setFuse(compound.getShort("Fuse"));
      if (compound.contains("parasitetype", 99)) {
         this.setSkin(compound.getInt("parasitetype"));
      }
      if (compound.contains("stren", 99)) {
         this.str = compound.getFloat("stren");
      }
      if (compound.contains("cangrief", 99)) {
         this.grief = compound.getBoolean("cangrief");
      }
   }
   @Nullable
   public LivingEntity getTntPlacedBy() {
      return this.tntPlacedBy;
   }
   @Override
   public float getEyeHeight(net.minecraft.entity.Pose pose) {
      return 0.0F;
   }
   public void setFuse(int fuseIn) {
      this.entityData.set(FUSE, fuseIn);
      this.fuse = fuseIn;
   }
   public void setStren(float in) {
      this.str = in;
   }
   public void updateSTR() {
      this.level.broadcastEntityEvent(this, (byte) ((int) this.str));
   }
   @Override
   public void onSyncedDataUpdated(DataParameter<?> key) {
      if (FUSE.equals(key)) {
         this.fuse = this.getFuseDataManager();
      }
   }
   public int getFuseDataManager() {
      return this.entityData.get(FUSE);
   }
   public int getFuse() {
      return this.fuse;
   }
   public byte getSkin() {
      return this.entityData.get(SKIN);
   }
   public void setSkin(int texture) {
      this.entityData.set(SKIN, (byte) texture);
   }
   public void setDamage(float in, int radius) {
      this.damage = in;
      this.rangeRad = radius;
   }
   @Override
   public void handleEntityEvent(byte id) {
      this.str = (float) id;
      if (id >= 2) {
         this.grief = true;
      }
   }
   @Override
   public IPacket<?> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }
   @Override
   public boolean fireImmune() {
      return true;
   }
}