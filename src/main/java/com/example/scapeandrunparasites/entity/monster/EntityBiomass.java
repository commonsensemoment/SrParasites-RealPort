package com.example.scapeandrunparasites.entity.monster;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanSummon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

public class EntityBiomass extends EntityParasiteBase {
   private int fuse;
   private EntityParasiteBase entityin;
   private LivingEntity target;
   private String parasite;
   private int point;
   private static final DataParameter<Float> STAGE = EntityDataManager.defineId(EntityBiomass.class, DataSerializers.FLOAT);
   private boolean payfather;
   private float currentWidth;
   private float currentHeight;
   private float capWidth;
   private float capHeight;
   private float growWidth;
   private float growHeight;

   public EntityBiomass(EntityType<? extends EntityBiomass> type, World worldIn) {
      super(type, worldIn);
      this.goalSelector.removeGoal(this.folow);
      this.goalSelector.removeGoal(this.aiWander);
      this.fuse = 777;
      this.maxUpStep = 1.0F;
      this.type = 100;
      this.currentWidth = 0.98F;
      this.currentHeight = 0.98F;
      this.capWidth = 0.98F;
      this.capHeight = 0.98F;
   }

   public EntityBiomass(World worldIn) {
      this(SRPEntities.BIOMASS.get(), worldIn);
   }

   public EntityBiomass(World worldIn, double x, double y, double z) {
      this(worldIn);
      this.setPos(x, y, z);
      float f = (float) (Math.random() * (Math.PI * 2.0D));
      this.setDeltaMovement((double) (-MathHelper.sin(f) * 0.02F), 0.2D, (double) (-MathHelper.cos(f) * 0.02F));
      this.setFuse(80);
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   public EntityBiomass(World worldIn, EntityParasiteBase fatherEntity, float stage, LivingEntity target, boolean payfather) {
      this(worldIn);
      this.entityin = fatherEntity;
      this.setStage(stage);
      this.target = target;
      this.payfather = payfather;
   }

   public EntityBiomass(World worldIn, EntityParasiteBase entityin, LivingEntity target) {
      this(worldIn);
      this.entityin = entityin;
      this.target = target;
      this.setStage(1.0F);
      this.payfather = true;
   }

   @Override
   public int getParasiteIDRegister() {
      return 205;
   }

   @Override
   public EntitySize getDimensions(Pose poseIn) {
      return EntitySize.scalable(this.currentWidth, this.currentHeight);
   }

   @Override
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      if (distance >= 18.0F) {
         return super.causeFallDamage(distance, damageMultiplier);
      }
      return false;
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, 15.0D)
              .add(Attributes.ARMOR, 0.0D)
              .add(Attributes.MOVEMENT_SPEED, 0.0D)
              .add(Attributes.ATTACK_DAMAGE, 0.0D)
              .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
              .add(Attributes.FOLLOW_RANGE, 0.0D);
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(STAGE, 0.0F);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         if (!this.isAlive() || 0.0F >= this.getHealth()) {
            return;
         }
         if (this.getMaxHealth() > this.getHealth()) {
            this.setHealth(this.getHealth() + 0.1F);
         }
      }

      if (this.level.isClientSide) {
         switch ((int) this.getStage()) {
            case 1:
            case 4:
            case 5:
               if (this.tickCount % 10 == 0) {
                  for (int i = 0; 1 >= i; ++i) {
                     this.spawnParticles(SRPEnumParticle.BIOMASS, 0, 0, 0);
                  }
               }
               break;
            case 2:
            case 6:
               if (this.tickCount % 5 == 0) {
                  for (int i = 0; 1 >= i; ++i) {
                     this.spawnParticles(SRPEnumParticle.BIOMASS, 0, 0, 0);
                  }
               }
               break;
            case 3:
               if (this.tickCount % 3 == 0) {
                  for (int i = 0; 2 >= i; ++i) {
                     this.spawnParticles(SRPEnumParticle.BIOMASS, 0, 0, 0);
                  }
               }
               break;
         }
      } else if (this.tickCount % 10 == 0) {
         this.applyCOTH(2);
      }

      if (this.isOnGround()) {
         --this.fuse;
      }
      if (this.tickCount >= 200) {
         --this.fuse;
      }

      if (0 >= this.fuse) {
         this.particleStatus((byte) 7);
         this.remove();
         if (!this.level.isClientSide) {
            this.explode();
            this.level.broadcastEntityEvent(this, (byte) 18);
         }
      } else if (this.isOnGround()) {
         switch ((int) this.getStage()) {
            case 1:
               this.growWidth += 0.005F;
               this.growHeight += 0.006F;
               this.level.broadcastEntityEvent(this, (byte) 11);
               break;
            case 2:
               this.growWidth += 0.007F;
               this.growHeight += 0.009F;
               this.level.broadcastEntityEvent(this, (byte) 12);
               break;
            case 3:
               this.growWidth += 0.015F;
               this.growHeight += 0.02F;
               this.level.broadcastEntityEvent(this, (byte) 13);
               break;
            case 4:
               this.growWidth += 0.007F;
               this.growHeight += 0.009F;
               this.level.broadcastEntityEvent(this, (byte) 15);
               break;
            case 5:
               this.growWidth += 0.005F;
               this.growHeight += 0.006F;
               this.level.broadcastEntityEvent(this, (byte) 16);
               break;
            case 6:
               this.growWidth += 0.007F;
               this.growHeight += 0.009F;
               this.level.broadcastEntityEvent(this, (byte) 17);
               break;
         }
      }
   }

   public void applyCOTH(int r) {
      AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate((double) r);
      for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
         if (mob != this && !(mob instanceof EntityParasiteBase)) {
            mob.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 200, 1, false, false));
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public float getGrowW() {
      return this.growWidth;
   }

   @OnlyIn(Dist.CLIENT)
   public float getGrowHeight() {
      return this.growHeight;
   }

   private boolean explode() {
      this.applyCOTH(2);
      this.playSound(SRPSounds.FLESH_PRIMITIVE.get(), 1.0F, 1.0F);
      if (this.fuse == 777 || this.parasite == null) {
         return false;
      } else if (this.entityin == null) {
         return this.explode2();
      } else {
         EntityType<?> outType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(this.parasite));
         Entity created = outType != null ? outType.create(this.level) : null;
         if (!(created instanceof MobEntity)) {
            return false;
         } else {
            MobEntity entityout = (MobEntity) created;
            ModifiableAttributeInstance followAttr = entityout.getAttribute(Attributes.FOLLOW_RANGE);
            if (followAttr != null) {
               followAttr.setBaseValue((double) (16.0F + (this.getStage() - 1.0F) * 8.0F));
            }
            entityout.moveTo(this.getX(), this.getY(), this.getZ(), this.entityin.yRot, this.entityin.xRot);
            if (this.entityin.level instanceof IServerWorld) {
               entityout.finalizeSpawn((IServerWorld) this.entityin.level, this.entityin.level.getCurrentDifficultyAt(entityout.blockPosition()), SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
            }
            if (SRPConfigSystems.rageEnable) {
               entityout.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 1200, 1, false, false));
            }
            entityout.addEffect(new EffectInstance(SRPPotions.DEBAR_E.get(), 120000, 1, false, false));
            if (this.isOnFire()) {
               entityout.setHealth(entityout.getMaxHealth() * 0.5F);
               entityout.setSecondsOnFire(8);
            }
            this.entityin.level.addFreshEntity(entityout);
            if (this.target != null) {
               entityout.setTarget(this.target);
            }
            if (this.payfather && this.entityin instanceof EntityCanSummon) {
               EntityCanSummon father = (EntityCanSummon) this.entityin;
               father.setActualParasites(this.point);
               father.addID(entityout.getId(), this.point);
            }
            return true;
         }
      }
   }
   private boolean explode2() {
      if (this.fuse != 777 && this.parasite != null) {
         EntityType<?> outType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(this.parasite));
         Entity created = outType != null ? outType.create(this.level) : null;
         if (!(created instanceof MobEntity)) {
            return false;
         } else {
            MobEntity entityout = (MobEntity) created;
            ModifiableAttributeInstance followAttr = entityout.getAttribute(Attributes.FOLLOW_RANGE);
            if (followAttr != null) {
               followAttr.setBaseValue((double) (16.0F + (this.getStage() - 1.0F) * 8.0F));
            }
            entityout.moveTo(this.getX(), this.getY(), this.getZ(), this.yRot, this.xRot);
            if (this.level instanceof IServerWorld) {
               entityout.finalizeSpawn((IServerWorld) this.level, this.level.getCurrentDifficultyAt(entityout.blockPosition()), SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
            }
            if (SRPConfigSystems.rageEnable) {
               entityout.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 1200, 1, false, false));
            }
            entityout.addEffect(new EffectInstance(SRPPotions.DEBAR_E.get(), 120000, 1, false, false));
            if (this.isOnFire()) {
               entityout.setHealth(entityout.getMaxHealth() * 0.5F);
               entityout.setSecondsOnFire(8);
            }
            this.level.addFreshEntity(entityout);
            if (this.target != null) {
               entityout.setTarget(this.target);
            }
            return true;
         }
      } else {
         return false;
      }
   }
   @OnlyIn(Dist.CLIENT)
   private void explotionParticles() {
      double b = 0.0D;
      switch ((int) this.getStage()) {
         case 2:
         case 4:
         case 6:
            b = 0.3D;
            break;
         case 3:
            b = 0.6D;
            break;
      }
      for (int i = 0; 10 >= i; ++i) {
         double d0 = (double) ((float) this.getX() + this.random.nextFloat());
         double d1 = (double) ((float) this.getY() + this.random.nextFloat()) + 1.0D;
         double d2 = (double) ((float) this.getZ() + this.random.nextFloat());
         double d3 = d0 - this.getX();
         double d4 = d1 - this.getY();
         double d5 = d2 - this.getZ();
         double d6 = (double) MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
         d3 /= d6;
         d4 /= d6;
         d5 /= d6;
         double d7 = 0.5D / (d6 / 1.0D + 0.1D);
         d7 *= (double) (this.random.nextFloat() * this.random.nextFloat() + 0.7F);
         d3 = d3 * d7 * b;
         d4 = d4 * d7 * b * 0.5D;
         d5 = d5 * d7 * b;
         this.spawnParticles(SRPEnumParticle.BIOMASS, 0, 0, 0, d0, d1, d2, d3, d4, d5);
      }
   }
   public void setMotion(double xSpeedIn, double ySpeedIn, double zSpeedIn, double capX, double capY) {
      xSpeedIn = Math.min(xSpeedIn, capX);
      ySpeedIn = Math.min(ySpeedIn, capY);
      zSpeedIn = Math.min(zSpeedIn, capX);
      this.setDeltaMovement(xSpeedIn * (Math.random() * 2.0D - 1.0D), ySpeedIn, zSpeedIn * (Math.random() * 2.0D - 1.0D));
   }
   public void setSizeGrow(float width, float height, float capWidht, float capHeight) {
      this.currentWidth = width;
      this.currentHeight = height;
      this.capWidth = capWidht;
      this.capHeight = capHeight;
      this.refreshDimensions();
   }
   public void setFuse(int fuseIn) {
      this.fuse = fuseIn;
   }
   public void setParasite(String in, int points) {
      this.parasite = in;
      this.point = points;
   }
   public int getFuse() {
      return this.fuse;
   }
   @Override
   public int getSkin() {
      return super.getSkin();
   }
   @Override
   public void setSkin(int texture) {
      super.setSkin(texture);
   }
   public float getStage() {
      return this.entityData.get(STAGE);
   }
   public void setStage(float in) {
      this.entityData.set(STAGE, in);
   }
   @Override
   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      compound.putShort("Fuse", (short) this.getFuse());
      if (this.entityin != null) {
         compound.putInt("parasitefather", this.entityin.getId());
      }
      if (this.target != null) {
         compound.putInt("parasitetarget", this.target.getId());
      }
      if (this.parasite != null) {
         compound.putString("parasiteparasite", this.parasite);
      }
      compound.putInt("parasitepoint", this.point);
      compound.putBoolean("parasitepayfather", this.payfather);
   }
   @Override
   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
      this.setFuse(compound.getShort("Fuse"));
      if (compound.contains("parasitefather", 99) && this.level.getEntity(compound.getInt("parasitefather")) instanceof EntityParasiteBase) {
         this.entityin = (EntityParasiteBase) this.level.getEntity(compound.getInt("parasitefather"));
      }
      if (compound.contains("parasitetarget", 99)) {
         Entity t = this.level.getEntity(compound.getInt("parasitetarget"));
         if (t instanceof LivingEntity) {
            this.target = (LivingEntity) t;
         }
      }
      if (compound.contains("parasiteparasite", 8)) {
         this.parasite = compound.getString("parasiteparasite");
      }
      if (compound.contains("parasitepoint", 99)) {
         this.point = compound.getInt("parasitepoint");
      }
      if (compound.contains("parasitepayfather", 99)) {
         this.payfather = compound.getBoolean("parasitepayfather");
      }
   }
   @OnlyIn(Dist.CLIENT)
   @Override
   public void handleEntityEvent(byte id) {
      if (id == 11) {
         this.growWidth += 0.005F;
         this.growHeight += 0.006F;
      } else if (id == 12) {
         this.growWidth += 0.01F;
         this.growHeight += 0.012F;
      } else if (id == 13) {
         this.growWidth += 0.001F;
         this.growHeight += 0.001F;
      } else if (id == 15) {
         this.growWidth += 0.01F;
         this.growHeight += 0.012F;
      } else if (id == 16) {
         this.growWidth += 0.005F;
         this.growHeight += 0.006F;
      } else if (id == 17) {
         this.growWidth += 0.01F;
         this.growHeight += 0.012F;
      } else if (id == 18) {
         this.explotionParticles();
      } else {
         super.handleEntityEvent(id);
      }
   }
}