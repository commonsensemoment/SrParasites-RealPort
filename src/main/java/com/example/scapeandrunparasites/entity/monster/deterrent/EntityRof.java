package com.example.scapeandrunparasites.entity.monster.deterrent;

import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfig;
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
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

public class EntityRof extends EntityPStationary {
   public LivingEntity targetScent;
   public int minmob;
   public int maxmob;
   private float attackTimer;
   private boolean upT;

   public EntityRof(EntityType<? extends EntityRof> type, World worldIn) {
      super(type, worldIn);
      this.xpReward = 0;
      this.type = 40;
      this.buriedT = 5.7D;
      this.damageCap = SRPConfig.turretCap;
      this.pointCap = SRPConfig.turretPointCap;
      this.pointReduction = SRPConfig.turretPointRed;
      this.chanceLearn = SRPConfig.turretChanceLe;
      this.chanceLearnFire = SRPConfig.turretChanceLeFire;
      this.DamageTypeCap = SRPConfig.turretPointDamCap;
      this.MiniDamage = SRPConfig.turretMinDamage;
      this.regen = SRPConfig.turretRegen;
      this.valueEvDeath = 0;
      this.delayBuried = 40;
   }

   public EntityRof(World worldIn) {
      this(SRPEntities.ROF.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 308;
   }

   @Override
   protected void registerGoals() {
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, 10.0D)
              .add(Attributes.ARMOR, 10.0D)
              .add(Attributes.MOVEMENT_SPEED, 0.0D)
              .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
              .add(Attributes.FOLLOW_RANGE, 16.0D);
   }

   public void aiStep() {
      super.aiStep();
      if (this.upT) {
         this.attackTimer += 0.2F;
         if (this.attackTimer > 3.0F) {
            this.upT = false;
         }
      } else {
         this.attackTimer -= 0.1F;
      }

      if (!this.level.isClientSide) {
         if (this.getTarget() != null && this.getTarget().distanceToSqr(this) > (double)256.0F) {
            this.level.broadcastEntityEvent(this, (byte)51);
            this.up = true;
         }

         if (this.tickCount > 160 && this.targetScent == null) {
            this.level.broadcastEntityEvent(this, (byte)51);
            this.up = true;
         }

         if (this.tickCount == 100) {
            this.upT = true;
            this.attackTimer = 0.0F;
            this.level.broadcastEntityEvent(this, (byte)112);
         }

         if (!this.up && this.tickCount > 120 && !this.buried() && this.targetScent != null) {
            for(int i = 0; i <= this.maxmob; ++i) {
               this.spawnWaves();
               if (i >= this.minmob && this.random.nextInt(3) == 0) {
                  this.targetScent = null;
               }
            }

            this.playSound(SRPSounds.ROF_SPIT_OUT.get(), 1.2F, this.getVoicePitch());
            this.targetScent = null;
         }
      }

   }

   protected void retreat(boolean dead) {
      if (this.up) {
         this.playSound(SRPSounds.ROF_EMERGE.get(), 1.0F, this.getVoicePitch() - 0.1F);
         this.setParasiteStatus(3);
         this.buried += this.getBuriedSpeed();
         if (this.buried > this.buriedT + 0.7 && !this.level.isClientSide) {
            this.remove();
         }
      }

   }

   public double getBuriedSpeed() {
      return 0.12D;
   }

   public void setMob(String[] in) {
      this.mobL = in;
   }

   private MobEntity getMobFromList() {
      String mob = this.mobL[this.random.nextInt(this.mobL.length)];
      return (MobEntity)EntityList.create(new ResourceLocation(mob), this.level);
   }

   private String getMob() {
      String mob = "minecraft:zombie";
      byte area = this.dangerArea;
      switch (area) {
         case 0:
            mob = SRPConfigSystems.scentLevelZero[this.random.nextInt(SRPConfigSystems.scentLevelZero.length)];
            break;
         case 1:
            mob = SRPConfigSystems.scentLevelOne[this.random.nextInt(SRPConfigSystems.scentLevelOne.length)];
            break;
         case 2:
            mob = SRPConfigSystems.scentLevelTwo[this.random.nextInt(SRPConfigSystems.scentLevelTwo.length)];
            break;
         case 3:
            mob = SRPConfigSystems.scentLevelThree[this.random.nextInt(SRPConfigSystems.scentLevelThree.length)];
            break;
         case 4:
            mob = SRPConfigSystems.scentLevelFour[this.random.nextInt(SRPConfigSystems.scentLevelFour.length)];
            break;
         case 5:
            mob = SRPConfigSystems.scentLevelFive[this.random.nextInt(SRPConfigSystems.scentLevelFive.length)];
            break;
         case 6:
            mob = SRPConfigSystems.scentLevelSix[this.random.nextInt(SRPConfigSystems.scentLevelSix.length)];
            break;
         case 7:
            mob = SRPConfigSystems.scentLevelSeven[this.random.nextInt(SRPConfigSystems.scentLevelSeven.length)];
            break;
         case 8:
            mob = SRPConfigSystems.scentLevelEight[this.random.nextInt(SRPConfigSystems.scentLevelEight.length)];
            break;
      }

      return mob;
   }

   public int spawnWaves() {
      if (this.mobL == null) {
         return 0;
      } else {
         MobEntity out = this.getMobFromList();
         if (out == null) {
         EntityType<?> entityType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(mob));
            return 0;
         } else {
            Entity rawEntity = entityType.create(this.level);
            if (!(rawEntity instanceof MobEntity)) {
               return 0;
            }
            if (this.level instanceof IServerWorld) {
               entityliving.finalizeSpawn((IServerWorld) this.level, this.level.getCurrentDifficultyAt(entityliving.blockPosition()), SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
            }
            out.finalizeSpawn(this.level.finalizeSpawn(new BlockPos(out)), (ILivingEntityData)null);
            out.setTarget(this.getTarget());
            double d0 = (double) ((float) this.getX() + this.level.random.nextFloat());
            double d1 = (double) ((float) this.getY() + this.level.random.nextFloat());
            double d2 = (double) ((float) this.getZ() + this.level.random.nextFloat());
            double d3 = d0 - this.getX();
            double d4 = d1 - this.getY();
            double d5 = d2 - this.getZ();
            double d6 = (double) MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
            d3 /= d6;
            d4 /= d6;
            d5 /= d6;
            double d7 = 0.5D / (d6 / 4.0D + 0.1D);
            d7 *= (double) (this.level.random.nextFloat() * this.level.random.nextFloat() + 0.3F);
            d3 *= d7;
            d4 = d4 * d7 * 6.0D;
            d5 *= d7;
            out.copyPosition(this);
            out.getY() = this.getY() + (double)this.height + (double)0.5F;
            this.setMotion(out, d3, d4, d5, 0.03, 1.2);
            this.level.addFreshEntity(out);
            out.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 1200, 1, false, false));
            out.addEffect(new EffectInstance(Effects.ABSORPTION, 100, 15, false, false));
            return 1;
         }
      }
   }

   public void setMotion(LivingEntity in, double xSpeedIn, double ySpeedIn, double zSpeedIn, double capX, double capY) {
      xSpeedIn = Math.min(xSpeedIn, capX);
      ySpeedIn = Math.min(ySpeedIn, capY);
      zSpeedIn = Math.min(zSpeedIn, capX);
      in.setDeltaMovement(xSpeedIn * (Math.random() * 2.0D - 1.0D), ySpeedIn, zSpeedIn * (Math.random() * 2.0D - 1.0D));
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.8F;
   }

   @OnlyIn(Dist.CLIENT)
   public float getAttackTimer() {
      return this.attackTimer;
   }

   public void setminMax(int minn, int maxx) {
      this.minmob = minn;
      this.maxmob = maxx;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void handleEntityEvent(byte id) {
      if (id == 112) {
         this.upT = true;
         this.attackTimer = 0.0F;
      } else {
         super.handleEntityEvent(id);
      }
   }
   private String[] mobL;
}
