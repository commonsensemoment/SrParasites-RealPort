package com.example.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.example.scapeandrunparasites.entity.EntityBodyModel;
import com.example.scapeandrunparasites.entity.ai.EntityAIAncientSummon;
import com.example.scapeandrunparasites.entity.ai.EntityAIDodAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPDispatcher;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.Arrays;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.BossInfo;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerBossInfo;

public class EntityDodSIV extends EntityPDispatcher implements EntityBodyParts {
   private EntityBodyModel head;
   private int ticksss;
   private final ServerBossInfo bossInfo = (ServerBossInfo) (new ServerBossInfo(this.getDisplayName(), BossInfo.Color.RED, BossInfo.Overlay.PROGRESS)).setDarkenScreen(false);

   public EntityDodSIV(EntityType<? extends EntityDodSIV> type, World worldIn) {
      super(type, worldIn);
      this.noCulling = true;
      this.xpReward = SRPAttributes.XP_ADAPTED * 4;
      this.buried = 0.1D;
      this.setParasiteStatus(3);
      this.damageCap = SRPConfig.nexussivCap;
      this.pointCap = SRPConfig.nexussivPointCap;
      this.pointReduction = SRPConfig.nexussivPointRed;
      this.chanceLearn = SRPConfig.nexussivChanceLe;
      this.chanceLearnFire = SRPConfig.nexussivChanceLeFire;
      this.DamageTypeCap = SRPConfig.nexussivPointDamCap;
      this.totalP = SRPConfigMobs.dodsivTotalActiveMobs;
      this.mobID = new int[3];
      this.mobPT = new int[3];
      this.stage = 4;
      Arrays.fill(this.mobID, -777);

      this.head = new EntityBodyModel(this, 1.2F, 2.5F, 1.0F, 0.0F, 6.3F, -1, 1, false, 0.2F);
      this.head.setSkin(0);
      this.valueEvDeath = SRPConfig.nexussivLoosingEPValue;
   }

   public EntityDodSIV(World worldIn) {
      this(SRPEntities.DODSIV.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 79;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(2, new EntityAIDodAttack(this, 4, (byte) 52, 30.0F));
      this.goalSelector.addGoal(4, new EntityAIAncientSummon(this, 120, 4, new String[]{"srparasites:ancientpod;1;1"}));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.DODSIV_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.DODSIV_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.0D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.DODSIV_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.nexussivFollow * (double) SRPConfigMobs.dodsivFollowRangeMult);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      this.head.tick();
      this.placeColony();
   }

   @Override
   public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
      if (this.random.nextBoolean()) {
         SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), this, 80, 0);
      }

      return this.hurt(source, amount * 3.0F);
   }

   @Override
   public void remove() {
      if (this.head != null) {
         this.head.remove();
      }

      super.remove();
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 2.5F;
   }

   private void placeColony() {
      if (this.random.nextInt(10) == 0) {
         if (this.tickCount >= 1200) {
            if (!this.level.isClientSide) {
               ++this.ticksss;
               if (this.ticksss >= 200) {
                  this.ticksss = 0;
                  if (ParasiteEventWorld.numberofColonies(this.level) >= 1) {
                     this.ticksss = -1000;
                  } else {
                     int range = 7;
                     int attemp = 3;
                     int mini = 5;

                     while (attemp > 0) {
                        --attemp;
                        double randomx = (double) this.random.nextInt(range);
                        double randomz = (double) this.random.nextInt(range);
                        double negative = (double) this.random.nextInt(2);
                        if (negative == 0.0D) {
                           randomx = randomx * -1.0D - (double) mini;
                        } else {
                           randomx += (double) mini;
                        }

                        negative = (double) this.random.nextInt(2);
                        if (negative == 0.0D) {
                           randomz = randomz * -1.0D - (double) mini;
                        } else {
                           randomz += (double) mini;
                        }

                        BlockPos pos = new BlockPos(this.getX() + randomx, this.getY(), this.getZ() + randomz);
                        pos = ParasiteEventEntity.getFloor(this.level, pos, 5);
                        if (pos != null && ParasiteEventWorld.placeColonyInWorld(this.level, pos) == 1) {
                           this.ticksss = -1000;
                           return;
                        }
                     }

                     this.ticksss = -100;
                  }
               }
            }
         }
      }
   }

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      this.bossInfo.setPercent(this.getHealth() / this.getMaxHealth());
   }

   @Override
   public void setCustomName(@Nullable ITextComponent name) {
      super.setCustomName(name);
      this.bossInfo.setName(this.getDisplayName());
   }

   @Override
   public void startSeenByPlayer(ServerPlayerEntity player) {
   }

   @Override
   public void stopSeenByPlayer(ServerPlayerEntity player) {
      super.stopSeenByPlayer(player);
      this.bossInfo.removePlayer(player);
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      boolean flag = super.hurt(source, amount);
      if (flag && source.getEntity() != null && source.getEntity() instanceof ServerPlayerEntity) {
         this.bossInfo.addPlayer((ServerPlayerEntity)source.getEntity());
      }

      return flag;
   }

   @Override
   public void setBodyPartDead(int id) {
   }

   @Override
   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return SRPConfig.rsDespawn;
   }

   @Override
   public float getBombDamage() {
      return (float) SRPAttributes.DODSIV_ATTACK_DAMAGE;
   }

   @Override
   public boolean storeParasite(EntityParasiteBase in) {
      if (super.storeParasite(in)) {
         return true;
      } else if (this.storeLodo(in, true)) {
         return true;
      } else if (this.storeInf(in, true)) {
         return true;
      } else if (this.storeCrude(in, true)) {
         return true;
      } else if (this.storeMudo(in, true)) {
         return true;
      } else if (this.storeMangler(in, true)) {
         return true;
      } else {
         this.storeAll(in);
         return false;
      }
   }

   @Override
   public void die(DamageSource cause) {
      if (!this.level.isClientSide) {
         if (!SRPConfigWorld.coloniesActivated && !this.canChangeVariant) {
            super.die(cause);
         } else if (ParasiteEventWorld.numberofColonies(this.level) < 1 && !this.canChangeVariant) {
            super.die(cause);
         } else {
            ParasiteEventEntity.checkColony(this.level, cause, this);
            ParasiteEventEntity.spawnNext(this, new EntityDodSIII(this.level), true, false);
         }
      }
   }

   protected boolean onDeathDislo(DamageSource cause) {
      ParasiteEventWorld.setDisloWorldPhase(this.level, SRPAttributes.EVENTPARANEXUSIVD, SRPConfigSystems.chanceEventParaNexusIVD, 0, (BlockPos)null);
      return super.onDeathDislo(cause);
   }
}
