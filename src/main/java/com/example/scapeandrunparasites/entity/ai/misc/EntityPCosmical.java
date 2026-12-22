package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.entity.EntityOrbScary;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class EntityPCosmical extends EntityPMalleable {
    protected int shakeee;
    protected int showC;
   private boolean skillHack;
   protected int borderHack;

   public EntityPCosmical(EntityType<? extends EntityPCosmical> type, World worldIn) {
      super(type, worldIn);
      this.victims.add(TARGET_ENTITY);
      this.victims.add(TARGET_ENTITY1);
      this.victims.add(TARGET_ENTITY2);
      this.victims.add(TARGET_ENTITY3);
      this.victims.add(TARGET_ENTITY4);
      this.hackHeal = 0.01F;
      this.cothSpread = 1.0F;
      this.goalSelector.addGoal(2, new EntityAISkill(this, 160, 100, 10, false, 32, true));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 240, 100, 0, false, 33, true));
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHADOW, true);
      this.entityData.define(CLONE, false);
      this.entityData.define(TARGET_ENTITY, 0);
      this.entityData.define(TARGET_ENTITY1, 0);
      this.entityData.define(TARGET_ENTITY2, 0);
      this.entityData.define(TARGET_ENTITY3, 0);
      this.entityData.define(TARGET_ENTITY4, 0);
   }

   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("SRPShadow", this.getShadowStatus());
      compound.putBoolean("SRPClone", this.getCloneC());
      compound.putInt("SRPLimitClones", this.limitClones);
      compound.putInt("SRPLimitClonesLife", this.limitClonesLife);
      compound.putInt("SRPLimitClonesCooldown", this.limitClonesCooldown);
      compound.putFloat("SRPShadowDamage", this.shadowDamage);
      compound.putInt("SRPShadowDamageTick", this.shadowDamageTick);
   }

   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("SRPShadow")) {
         this.entityData.set(SHADOW, compound.getBoolean("SRPShadow"));
      }

      if (compound.contains("SRPClone")) {
         this.entityData.set(CLONE, compound.getBoolean("SRPClone"));
      }

      if (compound.contains("SRPLimitClones")) {
         this.limitClones = compound.getInt("SRPLimitClones");
      }

      if (compound.contains("SRPLimitClonesLife")) {
         this.limitClonesLife = compound.getInt("SRPLimitClonesLife");
      }

      if (compound.contains("SRPLimitClonesCooldown")) {
         this.limitClonesCooldown = compound.getInt("SRPLimitClonesCooldown");
      }

      if (compound.contains("SRPShadowDamage")) {
         this.shadowDamage = compound.getFloat("SRPShadowDamage");
      }

      if (compound.contains("SRPShadowDamageTick")) {
         this.shadowDamageTick = compound.getInt("SRPShadowDamageTick");
      }

   }

   public void aiStep() {
      super.aiStep();
      if (this.shakeee > 0) {
         --this.shakeee;
      }

      if ((float)this.shadowDamageRCooldown > 0.0F) {
         --this.shadowDamageRCooldown;
      }

      if (this.shadowDamageR > 0.0F && this.shadowDamageRCooldown == 0) {
         this.shadowDamageR -= 0.01F;
      }

      if (this.showC > -10) {
         --this.showC;
      }

      if (this.random.nextInt(10) == 0 && this.showC <= -10) {
         this.showC = this.random.nextInt(1) * 60;
      }

      if (this.srpTicks == 10 && this.random.nextInt(10) == 0) {
         this.shadowDamageR = 0.6F;
         this.shadowDamageRCooldown = 40;
         this.level.broadcastEntityEvent(this, (byte)42);
      }

      if (!this.level.isClientSide) {
         if (this.srpTicks == 5 || this.srpTicks == 15) {
            this.setEffectsTargets(true);
         }

         --this.shadowDamageTick;
         if (this.shadowDamageTick <= 0) {
            this.shadowDamage = 0.0F;
         }

         if (this.srpTicks == 10) {
            this.checkShadow(100);
         }
      }

   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      if (this.level.isClientSide) {
         return false;
      } else if (source != DamageSource.OUT_OF_WORLD && source != DamageSource.IN_WALL) {
         if (!this.getShadowStatus() && !this.getCloneC()) {
            boolean flag = super.hurt(source, amount);
            if (flag && source.getEntity() instanceof LivingEntity) {
               ((LivingEntity)((LivingEntity)source.getEntity())).hurt(DamageSource.mobAttack(this), this.damageAmountReduced / 2.0F);
               this.attackEntityAsMobMinimum((LivingEntity)source.getEntity(), this.damageAmountReduced / 2.0F);
            }

            return flag;
         } else if (this.level.getMaxLocalRawBrightness(this.blockPosition()) <= 0.46666667F && this.level.getBrightness(LightType.BLOCK, this.blockPosition()) <= 7) {
            this.shakeee = 15;
            this.shadowDamageR = 0.6F;
            this.shadowDamageRCooldown = 40;
            this.showC = 15;
            this.level.broadcastEntityEvent(this, (byte)41);
            boolean flag = super.hurt(source, 0.0F);
            if (flag) {
               this.entityData.set(HIT, (byte)3);
            }

            return flag;
         } else {
            this.shadowDamage += amount;
            this.shadowDamageTick = 100;
            if (this.shadowDamage >= this.getMaxHealth() * 0.1F && !this.getCloneC()) {
               this.setShadowStatus(false);
               EntityPCosmical lol = this.getThis();
               if (lol != null) {
                  this.spawnCloneCosmical(lol);
               }

               this.shadowDamageTick = 200;
               this.shadowDamage = 0.0F;
            }

            this.shakeee = 15;
            this.shadowDamageR = 0.6F;
            this.shadowDamageRCooldown = 40;
            this.showC = 15;
            this.level.broadcastEntityEvent(this, (byte)41);
            this.entityData.set(HIT, (byte)3);
            boolean flag = super.hurt(source, 0.0F);
            if (flag) {
               this.entityData.set(HIT, (byte)3);
            }

            return flag;
         }
      } else {
         return super.hurt(source, amount);
      }
   }

   public void setTarget(LivingEntity entitylivingbaseIn) {
      super.setTarget(entitylivingbaseIn);
   }

   public void die(DamageSource cause) {
      super.die(cause);
      if (!this.level.isClientSide) {
         Entity flag = this.level.getEntity(this.limitClones);
         if (flag != null && !this.getCloneC()) {
            flag.hurt(DamageSource.OUT_OF_WORLD, 100000.0F);
         }
      }

   }

   protected abstract EntityPCosmical getThis();

   public void causeFallDamage(float distance, float damageMultiplier) {
   }

   protected void checkShadow(int chance) {
      if (this.getParasiteStatus() < 3) {
         if (this.getCloneC()) {
            ++this.limitClonesLife;
            if (this.limitClonesLife > 22) {
               this.particleStatus((byte)7);
               Entity flag = this.level.getEntity(this.limitClones);
               if (flag instanceof EntityPCosmical) {
                  EntityPCosmical original = (EntityPCosmical)flag;
                  original.particleStatus((byte)7);
                  original.limitClones = 0;
                  original.setShadowStatus(true);
                  original.limitClonesCooldown = 10;
               }

               this.remove();
            }
         } else {
            if (this.getShadowStatus()) {
               --this.limitClonesCooldown;
               if (this.random.nextInt(chance) == 0 && this.limitClonesCooldown <= 0) {
                  EntityPCosmical lol = this.getThis();
                  if (lol != null) {
                     this.spawnCloneCosmical(lol);
                  }
               }
            } else {
               Entity flag = this.level.getEntity(this.limitClones);
               if (flag == null) {
                  if (this.shadowDamageTick <= 0) {
                     this.particleStatus((byte)7);
                     this.limitClones = 0;
                     this.setShadowStatus(true);
                     this.limitClonesCooldown = 10;
                  }
               } else if (this.getTarget() != null) {
                  ((EntityPCosmical)flag).setTarget(this.getTarget());
               }
            }

         }
      }
   }

   protected void spawnCloneCosmical(EntityPCosmical entityout) {
      entityout.moveTo(this.getX(), this.getY(), this.getZ(), this.yRot, this.xRot);
      entityout.finalizeSpawn(this.level.finalizeSpawn(new BlockPos(entityout)), (ILivingEntityData)null);
      if (this.hasCustomName()) {
         entityout.setCustomName("--" + this.getCustomName() + "--");
         entityout.setCustomNameVisible(this.isCustomNameVisible());
      }

      this.level.addFreshEntity(entityout);
      entityout.particleStatus((byte)7);
      this.limitClones = entityout.getId();
      entityout.limitClones = this.getId();
      this.setShadowStatus(false);
      entityout.setCloneC();
      entityout.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(entityout.getAttribute(Attributes.MOVEMENT_SPEED).getBaseValue() * 1.33);
      entityout.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(entityout.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() * (double)0.5F);
   }

    public int shakingC() {
        return this.shakeee;
    }

    public int showC() {
        return this.showC;
    }

   public boolean getShadowStatus() {
      return (Boolean)this.entityData.get(SHADOW);
   }

   public void setShadowStatus(boolean in) {
      this.entityData.set(SHADOW, in);
      if (in) {
         this.shadowDamageR = 0.6F;
         this.shadowDamageRCooldown = 40;
         this.level.broadcastEntityEvent(this, (byte)41);
      }

   }

   public boolean getCloneC() {
      return (Boolean)this.entityData.get(CLONE);
   }

   public void setCloneC() {
      this.entityData.set(CLONE, true);
   }

   private void setTargetedEntity(int entityId) {
      for(DataParameter<Integer> mob : this.victims) {
         if ((Integer)this.entityData.get(mob) == entityId) {
            return;
         }
      }

      for(DataParameter<Integer> mob : this.victims) {
         if ((Integer)this.entityData.get(mob) == 0) {
            this.entityData.set(mob, entityId);
            return;
         }
      }

   }

   private void updateTargets() {
      for(DataParameter<Integer> mob : this.victims) {
         if ((Integer)this.entityData.get(mob) != 0) {
            Entity entity = this.level.getEntity((Integer)this.entityData.get(mob));
            if (entity == null) {
               this.entityData.set(mob, 0);
            } else {
               if (!((LivingEntity)entity).isAlive()) {
                  this.entityData.set(mob, 0);
                  return;
               }

               if (((LivingEntity)entity).distanceToSqr(this) > (double)576.0F) {
                  this.entityData.set(mob, 0);
                  return;
               }
            }
         }
      }

   }

   private boolean hasTargetedEntity() {
      this.updateTargets();

      for(DataParameter<Integer> mob : this.victims) {
         if ((Integer)this.entityData.get(mob) != 0) {
            return true;
         }
      }

      return false;
   }

   private boolean fullTargets() {
      this.updateTargets();
      int size = this.victims.size();
      int count = 0;

      for(DataParameter<Integer> mob : this.victims) {
         if ((Integer)this.entityData.get(mob) != 0) {
            ++count;
         }
      }

      return size == count;
   }

   private void resetTargets() {
      for(DataParameter<Integer> mob : this.victims) {
         this.entityData.set(mob, 0);
      }

   }

   private void setEffectsTargets(boolean effects) {
      for(DataParameter<Integer> mob : this.victims) {
         if ((Integer)this.entityData.get(mob) != 0) {
            Entity entity = this.level.getEntity((Integer)this.entityData.get(mob));
            if (entity == null) {
               this.entityData.set(mob, 0);
            } else {
               LivingEntity mobis = (LivingEntity)entity;
               this.shadowDamageR = 0.6F;
               this.shadowDamageRCooldown = 40;
               this.level.broadcastEntityEvent(this, (byte)41);
               if (!mobis.isAlive()) {
                  this.entityData.set(mob, 0);
               } else {
                  Collection<EffectInstance> potionsTarget = mobis.func_70651_bq();
                  List<Effect> potionsToRemove = new ArrayList();

                  for(EffectInstance potion : potionsTarget) {
                     if (!potion.getEffect().func_76398_f()) {
                        float amp = (float)(potion.getAmplifier() + 1);
                        potionsToRemove.add(potion.getEffect());
                        this.heal(this.getMaxHealth() * this.hackHeal * amp);
                     }
                  }

                  for(Effect potion : potionsToRemove) {
                     mobis.removeEffect(potion);
                  }

                  if (effects && this.hackEffects.length > 0) {
                     String rando = this.hackEffects[this.random.nextInt(this.hackEffects.length)];
                     String[] here = rando.split(";");
                     Effect potion = Effect.func_180142_b(here[1]);
                     if (potion != null) {
                        SRPPotions.applyStackPotion(potion, mobis, Integer.parseInt(here[0]), Integer.parseInt(here[2]));
                     }
                  }
               }
            }
         }
      }

   }

   public ArrayList<LivingEntity> getTargetedEntityVictims() {
      if (!this.hasTargetedEntity()) {
         return new ArrayList();
      } else {
         ArrayList<LivingEntity> mobs = new ArrayList();

         for(DataParameter<Integer> mob : this.victims) {
            if ((Integer)this.entityData.get(mob) != 0) {
               Entity entity = this.level.getEntity((Integer)this.entityData.get(mob));
               if (entity != null) {
                  mobs.add((LivingEntity)entity);
               }
            }
         }

         return mobs;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public void handleEntityEvent(byte id) {
      switch (id) {
         case 41:
            this.shakeee = 15;
            this.shadowDamageR = 0.6F;
            this.shadowDamageRCooldown = 40;
            this.showC = 15;
            break;
         case 42:
            this.shadowDamageR = 0.6F;
            this.shadowDamageRCooldown = 40;
            break;
         default:
            super.handleEntityEvent(id);
      }

   }

   public boolean getFinished(byte attID) {
      switch (attID) {
         case 32:
            return this.skillOrb;
         case 33:
            return this.skillHack;
         default:
            return super.getFinished(attID);
      }
   }

   public void setFinished(byte attID, boolean in) {
      switch (attID) {
         case 32:
            this.skillOrb = in;
            return;
         case 33:
            this.skillHack = in;
            return;
         default:
            super.setFinished(attID, in);
      }
   }

   public void doSpecialSkill(byte id) {
      switch (id) {
         case 32:
            this.cosmicOrb();
            return;
         case 33:
            this.cosmicHacking();
         default:
            super.doSpecialSkill(id);
      }
   }

   private void cosmicOrb() {
      if (this.getTarget() == null) {
         this.skillOrb = true;
         this.setParasiteStatus(0);
         this.borderOrb = 0;
         this.limitOrb = 0;
      } else if (this.borderOrb != -1 && (this.orbVersionCooldown <= 0 || this.borderOrb != 0) && this.getTarget().isAlive() && !this.getCloneC()) {
         if (this.borderOrb == 0) {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)(this.fuseOrb / 2 + 1));

            for(EntityPMalleable mob : this.level.getEntitiesOfClass(EntityPMalleable.class, axisalignedbb)) {
               if (mob != this && mob.getParasiteType() <= this.getParasiteType()) {
                  mob.setOrbVersionCooldown(4);
               }
            }
         }

         this.setParasiteStatus(19);
         this.getNavigation().stop();
         if (this.tickCount % 20 == 0) {
            ++this.borderOrb;
            if (this.borderOrb < 6) {
               if (this.borderOrb % 2 != 0) {
                  Entity ttt = new EntityOrbScary(this.level, this, this.fuseOrb, this.orbStartTimer, false);
                  ttt.copyPosition(this.getTarget());
                  ttt.getY() -= (double)this.getTarget().getStandingEyeHeight();
                  this.level.addFreshEntity(ttt);
                  this.playSound(SRPSounds.ORB_S.get(), 1.0F, 1.0F);
               }
            } else {
               if (this.borderOrb > 10) {
                  this.skillOrb = true;
                  this.setParasiteStatus(0);
                  this.borderOrb = 0;
                  this.limitOrb = 0;
               }

            }
         }
      } else {
         this.skillOrb = true;
         this.setParasiteStatus(0);
         this.borderOrb = 0;
         this.limitOrb = 0;
      }
   }

   private void cosmicHacking() {
      if (this.getTarget() != null && !this.getCloneC() && this.onGround && this.getShadowStatus()) {
         this.setParasiteStatus(20);
         this.getNavigation().stop();
         if (this.tickCount % 20 == 0) {
            ++this.borderHack;
            if (this.borderHack >= 3) {
               if (!this.fullTargets()) {
                  AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)24.0F);

                  for(LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                     if (mob != this && !(mob instanceof EntityParasiteBase) && mob.isAlive()) {
                        if (mob instanceof PlayerEntity) {
                           if (((PlayerEntity)mob).isCreative()) {
                              continue;
                           }

                           this.func_184195_f(true);
                        }

                        this.setTargetedEntity(mob.getId());
                     }
                  }
               }
            } else {
               this.shadowDamageR = 0.6F;
               this.shadowDamageRCooldown = 40;
               this.level.broadcastEntityEvent(this, (byte)41);
               this.particleStatus((byte)7);
            }

            if (this.borderHack >= 7) {
               this.resetTargets();
               this.skillHack = true;
               this.setParasiteStatus(0);
               this.func_184195_f(false);
               this.borderHack = 0;
            }

         }
      } else {
         this.resetTargets();
         this.skillHack = true;
         this.setParasiteStatus(0);
         this.borderHack = 0;
         this.func_184195_f(false);
      }
   }

   static {
      SHADOW = EntityDataManager.defineId(EntityPCosmical.class, DataSerializers.BOOLEAN);
      CLONE = EntityDataManager.defineId(EntityPCosmical.class, DataSerializers.BOOLEAN);
      TARGET_ENTITY = EntityDataManager.defineId(EntityPCosmical.class, DataSerializers.INT);
      TARGET_ENTITY1 = EntityDataManager.defineId(EntityPCosmical.class, DataSerializers.INT);
      TARGET_ENTITY2 = EntityDataManager.defineId(EntityPCosmical.class, DataSerializers.INT);
      TARGET_ENTITY3 = EntityDataManager.defineId(EntityPCosmical.class, DataSerializers.INT);
      TARGET_ENTITY4 = EntityDataManager.defineId(EntityPCosmical.class, DataSerializers.INT);
   }
   private static final DataParameter<Boolean> SHADOW;
   private static final DataParameter<Boolean> CLONE;
   protected int cloneLife;
   protected float hackHeal;
   protected String[] hackEffects;
   private ArrayList<DataParameter<Integer>> victims = new ArrayList();
   private static final DataParameter<Integer> TARGET_ENTITY;
   private static final DataParameter<Integer> TARGET_ENTITY1;
   private static final DataParameter<Integer> TARGET_ENTITY2;
   private static final DataParameter<Integer> TARGET_ENTITY3;
   private static final DataParameter<Integer> TARGET_ENTITY4;
   public int limitClones;
   protected int limitClonesLife;
   protected int limitClonesCooldown;
   protected float shadowDamage;
   protected int shadowDamageTick;
   public float shadowDamageR;
   public int shadowDamageRCooldown;
}

