package com.example.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.ai.EntityAIVenkrolSummon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityTendril;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityBano;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityCanra;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityEmana;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityHull;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityNogla;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityRanrac;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityShyco;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.BossInfo;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerBossInfo;

public class EntityVenkrolSIV extends EntityPStationaryArchitect implements EntityBodyParts {
   public EntityAIVenkrolSummon summonV;
   private int count;
   private int tCount;
   private int ticksss;
   private EntityBody head;
   private final ServerBossInfo bossInfo = (ServerBossInfo) (new ServerBossInfo(this.getDisplayName(),
         BossInfo.Color.RED, BossInfo.Overlay.PROGRESS)).setDarkenScreen(false);

   public EntityVenkrolSIV(EntityType<? extends EntityVenkrolSIV> type, World worldIn) {
      super(type, worldIn);
      this.summonV = new EntityAIVenkrolSummon(this, SRPConfigMobs.venkrolsivlimit,
            20 * SRPConfigMobs.venkrolsivCooldown, 4, SRPConfigMobs.venkrolsivCAMinimumV,
            (double) SRPConfigMobs.venkrolsivCAExtraM);
      this.noCulling = true;
      this.head = new EntityBody(this, 1.9F, 1.9F, 1.0F, 0.0F, 7.0F, -1, 1, false, 0.2F);
      this.totalP = SRPConfigMobs.venkrolsivTotalActiveMobs;
      this.mobID = new int[this.totalP + SRPConfigMobs.venkrolsivlimit];
      this.mobPT = new int[this.totalP + SRPConfigMobs.venkrolsivlimit];
      this.stage = 4;
      this.xpReward = SRPAttributes.XP_ADAPTED * 4;

      for (int i = 0; i < this.mobID.length; ++i) {
         this.mobID[i] = -777;
      }

      this.setBODY(1.0F);
      this.goalSelector.addGoal(2, this.summonV);
      this.damageCap = SRPConfig.nexussivCap;
      this.count = 200;
      this.tCount = 300;
      this.ticksss = 0;
      this.pointCap = SRPConfig.nexussivPointCap;
      this.pointReduction = SRPConfig.nexussivPointRed;
      this.chanceLearn = SRPConfig.nexussivChanceLe;
      this.chanceLearnFire = SRPConfig.nexussivChanceLeFire;
      this.DamageTypeCap = SRPConfig.nexussivPointDamCap;
      this.valueEvDeath = SRPConfig.nexussivLoosingEPValue;
   }

   public EntityVenkrolSIV(World worldIn) {
      this(SRPEntities.VENKROLSIV.get(), worldIn);
   }

   public void setSkillBreakBlocksValues(float hardness, int heightIn, int rangeIn) {
      this.blockH = hardness;
      this.BGheight = heightIn + 2;
      this.BGrange = rangeIn;
   }

   @Override
   public int getParasiteIDRegister() {
      return 41;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
            .add(Attributes.MAX_HEALTH, SRPAttributes.VENKROLSIV_HEALTH)
            .add(Attributes.ARMOR, SRPAttributes.VENKROLSIV_ARMOR)
            .add(Attributes.MOVEMENT_SPEED, 0.0D)
            .add(Attributes.ATTACK_DAMAGE, SRPAttributes.VENKROLSIV_ATTACK_DAMAGE)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
            .add(Attributes.FOLLOW_RANGE, SRPConfig.nexussivFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      this.head.tick();
      --this.count;
      --this.tCount;
      if (this.getParasiteStatus() == 0) {
         this.setBODY(0.04F);
      } else {
         this.setBODY(-0.04F);
      }

      this.spawnThunder();
      this.placeBiome();
   }

   private void spawnThunder() {
      if (!this.level.isClientSide && this.random.nextDouble() < 0.015D) {
         if (this.tCount > 0) {
            return;
         }

         if (this.count < 0 && this.upgradeParasites()) {
            this.tCount = 300;
            this.count = 300;
            return;
         }

         int range = 64;
         double randomx = (double) this.random.nextInt(range);
         double randomz = (double) this.random.nextInt(range);
         double negative = (double) this.random.nextInt(2);
         if (negative == 0.0D) {
            randomx *= -1.0D;
         }

         negative = (double) this.random.nextInt(2);
         if (negative == 0.0D) {
            randomz *= -1.0D;
         }

         BlockPos ray = ParasiteEventEntity.getFloor(this.level,
               new BlockPos(randomx + this.getX(), this.getY(), randomz + this.getZ()), 5);
         if (ray != null) {
            if (SRPConfig.thunderEnable) {
               LightningBoltEntity lightning = EntityType.LIGHTNING_BOLT.create(this.level);
               if (lightning != null) {
                  lightning.moveTo((double) ray.getX(), (double) ray.getY(), (double) ray.getZ());
                  lightning.setVisualOnly(true);
                  this.level.addFreshEntity(lightning);
               }
            }

            this.tCount = 200;
         }
      }
   }

   private boolean upgradeParasites() {
      int count = 3;
      int current = 0;
      AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D,
            this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(48.0D, 34.0D, 48.0D);
      List<EntityPInfected> moblist = this.level.getEntitiesOfClass(EntityPInfected.class, axisalignedbb);

      for (EntityParasiteBase mob : moblist) {
         if (mob instanceof EntityPStationaryArchitect && (mob.getParasiteIDRegister() == 16
               || mob.getParasiteIDRegister() == 18 || mob.getParasiteIDRegister() == 19)) {
            ((EntityPStationaryArchitect) mob).setActualT(0);
         }
      }

      if (moblist.size() > SRPConfig.nexussivCapUpgrade) {
         return true;
      } else {
         for (EntityParasiteBase mob : moblist) {
            if (mob.getParasiteIDRegister() != 64) {
               ++current;
               this.thunderParasite(mob, 1);
               if (current >= count) {
                  return true;
               }
            }
         }

         if (current >= count) {
            return true;
         } else {
            for (EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityPPrimitive.class, axisalignedbb)) {
               ++current;
               this.thunderParasite(mob, 2);
               if (current >= count) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   private void thunderParasite(EntityParasiteBase in, int type) {
      if (ParasiteEventEntity.canSpawnNext) {
         switch (type) {
            case 1:
               EntityParasiteBase out = new EntityTendril(this.level);
               switch (this.random.nextInt(7)) {
                  case 0:
                     if (SRPConfigMobs.emanaEnabled) {
                        out = new EntityEmana(in.level);
                     }
                     break;
                  case 1:
                     if (SRPConfigMobs.canraEnabled) {
                        out = new EntityCanra(in.level);
                     }
                     break;
                  case 2:
                     if (SRPConfigMobs.zetmoEnabled) {
                        out = new EntityBano(in.level);
                     }
                     break;
                  case 3:
                     if (SRPConfigMobs.shycoEnabled) {
                        out = new EntityShyco(in.level);
                     }
                     break;
                  case 4:
                     if (SRPConfigMobs.arachnidaEnabled) {
                        out = new EntityRanrac(in.level);
                     }
                     break;
                  case 5:
                     if (SRPConfigMobs.noglaEnabled) {
                        out = new EntityNogla(in.level);
                     }
                     break;
                  case 6:
                     if (SRPConfigMobs.hullEnabled) {
                        out = new EntityHull(in.level);
                     }
                     break;
               }
               if (SRPConfig.thunderEnable) {
                  LightningBoltEntity lightning = EntityType.LIGHTNING_BOLT.create(in.level);
                  if (lightning != null) {
                     lightning.moveTo(in.getX(), in.getY(), in.getZ());
                     lightning.setVisualOnly(true);
                     in.level.addFreshEntity(lightning);
                  }
               }
               ParasiteEventEntity.spawnNext(in, out, true, true);
               break;
            case 2:
               if (SRPConfig.thunderEnable) {
                  LightningBoltEntity lightning = EntityType.LIGHTNING_BOLT.create(in.level);
                  if (lightning != null) {
                     lightning.moveTo(in.getX(), in.getY(), in.getZ());
                     lightning.setVisualOnly(true);
                     in.level.addFreshEntity(lightning);
                  }
               }
               in.setKillC(in.getKillC() + 1000.0D);
               break;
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

   @Override
   public boolean hurt(DamageSource source, float amount) {
      boolean flag = super.hurt(source, amount);
      if (flag && source.getEntity() != null && source.getEntity() instanceof ServerPlayerEntity) {
         this.bossInfo.addPlayer((ServerPlayerEntity) source.getEntity());
      }
      return flag;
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
      return 8.1F;
   }

   public void setBODY(float in) {
      in += this.getBODY();
      if (in > 0.5F) {
         in = 0.5F;
      }
      if (in < 0.0F) {
         in = 0.0F;
      }
      this.body = in;
   }

   private void placeBiome() {
      if (this.tickCount >= 1200) {
         if (!this.level.isClientSide) {
            ++this.ticksss;
            if (this.ticksss >= 20) {
               this.ticksss = 0;
               if (ParasiteEventWorld.canBiomeStillExist(this.level, this.blockPosition(), true) >= 1) {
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
                     if (pos != null && ParasiteEventWorld.placeHeartInWorld(this.level, pos) == 1) {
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

   @Override
   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return SRPConfig.rsDespawn;
   }

   @Override
   public void setBodyPartDead(int id) {
   }

   @Override
   public float getBombDamage() {
      return (float) SRPAttributes.VENKROLSIV_ATTACK_DAMAGE;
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
            ParasiteEventEntity.spawnNext(this, new EntityVenkrolSIII(this.level), true, false);
         }
      }
   }
}