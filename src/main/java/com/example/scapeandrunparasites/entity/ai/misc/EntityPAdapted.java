package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityRemain;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.Objects;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.eventbus.api.Event;

public abstract class EntityPAdapted extends EntityPMalleable {
   public EntityPAdapted(EntityType<? extends EntityPAdapted> type, World worldIn) {
      super(type, worldIn);
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, SRPConfig.adaptedWalls, false, (Predicate)null, SRPConfig.adaptedSneakPen, SRPConfig.adaptedInviPen));
      if (SRPConfig.canOrbAttack) {
         this.goalSelector.addGoal(2, new EntityAISkill(this, 80, 4, false, 21));
      }

      if (SRPConfig.mobattacking) {
         this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, SRPConfig.adaptedWalls, false, (entity) -> !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite), SRPConfig.adaptedSneakPen, SRPConfig.adaptedInviPen));
      }

      this.xpReward = SRPAttributes.XP_ADAPTED;
      this.canD = SRPConfig.adapteddespawn;
      this.damageCap = SRPConfig.adaptedCap;
      this.canModRender = 1;
      this.type = 41;
      this.fuseOrb = 16;
      this.orbStartTimer = 15;
      this.foodSteal = SRPConfig.adaptedFoodSteal;
      this.orbItemCool = SRPConfig.adaptedItemOrbCooldown * 20;
      this.pointCap = SRPConfig.adaptedPointCap;
      this.pointReduction = SRPConfig.adaptedPointRed;
      this.chanceLearn = SRPConfig.adaptedChanceLe;
      this.chanceLearnFire = SRPConfig.adaptedChanceLeFire;
      this.DamageTypeCap = SRPConfig.adaptedPointDamCap;
      this.MiniDamage = SRPConfig.adaptedMinDamage;
      this.regen = SRPConfig.adaptedRegen * SRPConfig.globalHealthMultiplier;
      this.oneMindDeathValue = SRPConfig.adaptedOneMindDeathV;
      this.regenEff = 10;
      this.foodRott = SRPConfig.adaptedFoodChance;
      this.foodRootNumber = SRPConfig.adaptedFoodAmount;
      this.cothSpread = SRPConfigSystems.cothAdapted;
      this.valueEvDeath = SRPConfig.adaptedLoosingEPValue;
      this.setScentHPMultiplier(0.75F);
   }

    @Override
    public void aiStep() {
        super.aiStep();
    }

   protected void checkDespawn() {
      if (!SRPConfigSystems.useEvolution) {
         super.checkDespawn();
      } else if (!this.level.isClientSide) {
         boolean flag = this.isPersistenceRequired();
         if (this.isNoAi()) {
            this.noActionTime = 0;
         } else {
            Event.Result result;
            if ((this.noActionTime & 31) == 31 && (result = ForgeEventFactory.canEntityDespawn(this)) != Result.DEFAULT) {
               if (result == Result.DENY) {
                  this.noActionTime = 0;
               } else {
                  SRPSaveData data = SRPSaveData.get(this.level);
                  if (this.tickCount > 10) {
                     data.setTotalKills(SRPSaveData.getDimId(this.level), SRPConfigSystems.valueEvolutionDespawn, true, this.level, true, 34);
                  }

                  this.spawnCyst();
                  this.storeBefDes();
                  this.remove();
               }
            } else {
               Entity entity = this.level.getNearestPlayer(this, (double)-1.0F);
               if (entity != null) {
                  double d0 = entity.getX() - this.getX();
                  double d1 = entity.getY() - this.getY();
                  double d2 = entity.getZ() - this.getZ();
                  double d3 = d0 * d0 + d1 * d1 + d2 * d2;
                  if (flag && d3 > (double)16384.0F) {
                     SRPSaveData data = SRPSaveData.get(this.level);
                     if (this.tickCount > 10) {
                        data.setTotalKills(SRPSaveData.getDimId(this.level), SRPConfigSystems.valueEvolutionDespawn, true, this.level, true, 35);
                     }

                     this.spawnCyst();
                     this.storeBefDes();
                     this.remove();
                  }

                  if (this.noActionTime > 600 && this.random.nextInt(800) == 0 && d3 > (double)1024.0F && flag) {
                     SRPSaveData data = SRPSaveData.get(this.level);
                     if (this.tickCount > 10) {
                        data.setTotalKills(SRPSaveData.getDimId(this.level), SRPConfigSystems.valueEvolutionDespawn, true, this.level, true, 36);
                     }

                     this.spawnCyst();
                     this.storeBefDes();
                     this.remove();
                  } else if (d3 < (double)1024.0F) {
                     this.noActionTime = 0;
                  }
               }
            }
         }
      }

   }

   protected void fearPlayer(LivingEntity player) {
   }

   protected void fearPlayer(LivingEntity player, float damageDealt) {
      if (player != null && !player.level.isClientSide) {
         if (!(damageDealt <= 8.0F)) {
            int level = 1 + Math.max(0, (int)Math.floor((double)((damageDealt - 8.0F) / 4.0F)));
            int cap = 3;
            level = Math.min(level, cap);
            int duration = 300 + 40 * (level - 1);
            duration = MathHelper.clamp(duration, 200, 500);
            int amplifier = level - 1;
            player.addEffect(new EffectInstance(SRPPotions.FEAR_E.get(), duration, amplifier, false, true));
         }
      }
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      if (!(entityIn instanceof LivingEntity)) {
         return super.doHurtTarget(entityIn);
      } else {
         LivingEntity target = (LivingEntity)entityIn;
         float beforeH = target.getHealth();
         float beforeA = target.getAbsorptionAmount();
         boolean hit = super.doHurtTarget(entityIn);
         if (hit && !this.level.isClientSide) {
            float afterH = target.getHealth();
            float afterA = target.getAbsorptionAmount();
            float dealt = Math.max(0.0F, beforeH + beforeA - (afterH + afterA));
            if (dealt > 0.0F) {
               this.fearPlayer(target, dealt);
            }
         }

         return hit;
      }
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      if (this.level.isClientSide) {
         return super.hurt(source, amount);
      } else {
         if (source.getEntity() instanceof LivingEntity) {
            LivingEntity attacker = (LivingEntity)source.getEntity();
            if (attacker.hasEffect(SRPPotions.KILLADA_E)) {
               int amp = ((EffectInstance)Objects.requireNonNull(attacker.getEffect(SRPPotions.KILLADA_E))).getAmplifier();
               float totalRed = MathHelper.clamp(SRPConfigSystems.parasiteKillingReduction * ((float)amp + 1.0F), 0.0F, 0.95F);
               float reduced = amount * (1.0F - totalRed);
               return super.hurt(source, Math.max(0.0F, reduced));
            }
         }

         return super.hurt(source, amount);
      }
   }

   protected void attackEntityFromEffects(int range, int count) {
      this.particleStatus((byte)52);
      double i1 = (double)MathHelper.floor(this.getY() + 0.1);
      double l1 = this.getX();
      double i2 = this.getZ();
      int counttt = 0;

      for(int k2 = -1 * range; k2 <= range && SRPConfig.paraGore; ++k2) {
         for(int l2 = -1 * range; l2 <= range; ++l2) {
            double i3 = l1 + (double)k2;
            double l = i2 + (double)l2;
            BlockPos blockpos = new BlockPos(i3, i1, l);
            Block block = this.level.getBlockState(blockpos).getBlock();
            Block blockDown = this.level.getBlockState(blockpos.below()).getBlock();
            if (block == Blocks.AIR && blockDown != Blocks.AIR && this.level.getBlockState(blockpos.below()).isSolidRender() && blockDown != SRPBlocks.InfestedStain.get() && this.level.random.nextInt(4) == 0) {
               this.level.setBlock(blockpos, SRPBlocks.goreAda.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.FLAT));
               ++counttt;
               if (counttt >= count) {
                  return;
               }
            }
         }
      }

   }

   protected void attackEntityFromCap(int go) {
      for(int i = 0; i < go && SRPConfig.paraGore; ++i) {
         double d0 = (double)((float)this.getX() + this.level.random.nextFloat());
         double d1 = (double)((float)this.getY() + this.level.random.nextFloat());
         double d2 = (double)((float)this.getZ() + this.level.random.nextFloat());
         double d3 = d0 - this.getX();
         double d4 = d1 - this.getY();
         double d5 = d2 - this.getZ();
         double d6 = (double)MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
         d3 /= d6;
         d4 /= d6;
         d5 /= d6;
         double d7 = 0.8 / (d6 / (double)4.0F + 0.1);
         d7 *= (double)(this.level.random.nextFloat() * this.level.random.nextFloat() + 0.3F);
         d3 *= d7;
         d4 = d4 * d7 * (double)2.0F;
         d5 *= d7;
         EntityGore bomb = new EntityGore(this.level);
         bomb.setType((byte)3);
         bomb.copyPosition(this);
         bomb.setMotion(d3, d4, d5, 0.2, 0.8);
         this.level.addFreshEntity(bomb);
      }

   }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        if (distance >= 60.0F) {
            return super.causeFallDamage(distance, damageMultiplier);
        }
        return false;
    }

   protected void spawnGore() {
      this.attackEntityFromEffects(3, 100);
      if (this.level.getBlockState(this.blockPosition().below()).isSolidRender() && (this.level.getBlockState(this.blockPosition()).getBlock() instanceof BushBlock || this.level.getBlockState(this.blockPosition()).getBlock() == Blocks.AIR)) {
         this.level.setBlock(this.blockPosition(), SRPBlocks.goreAda.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.BIG));
         EntityRemain nnn = new EntityRemain(this.level);
         nnn.moveTo((double)this.blockPosition().getX() + (double)0.5F, (double)this.blockPosition().getY(), (double)this.blockPosition().getZ() + (double)0.5F, 0.0F, 0.0F);
         nnn.setParasite(((ResourceLocation)Objects.requireNonNull(EntityList.getType(this))).toString());
         nnn.setSkin((byte)this.getSkin());
         nnn.setGoal(20 * SRPConfig.adaptedRemainValue);
         this.level.addFreshEntity(nnn);
      }

      this.attackEntityFromCap(5);
   }

   protected boolean onDeathDislo(DamageSource cause) {
      if (SRPConfigSystems.disloSameVersionDyeing && this.disloNumberTwentytwo) {
         boolean flag = super.onDeathDislo(cause);
         if (!flag && cause.getEntity() instanceof LivingEntity) {
            int count = SRPSaveData.get(this.level).getCurrentCode(SRPSaveData.getDimId(this.level), 22);
            LivingEntity target = (LivingEntity)cause.getEntity();
            if (count >= 1) {
               target.removeEffect(SRPPotions.KILLPRI_E);
               target.removeEffect(SRPPotions.KILLPUR_E);
               target.removeEffect(SRPPotions.KILLFER_E);
               target.removeEffect(SRPPotions.KILLCRU_E);
               target.removeEffect(SRPPotions.KILLNEX_E);
               SRPPotions.applyStackPotion(SRPPotions.KILLADA_E, target, 1200, count);
            }
         }

         return flag;
      } else {
         return super.onDeathDislo(cause);
      }
   }
    @OnlyIn(Dist.CLIENT)
    public void spawnEffectsGore() {
        for (int i = 0; 80 >= i; ++i) {
            if (i % 3 == 0) {
                this.spawnParticles(SRPEnumParticle.GCLOUD, 200, 200, 0);
            }
            if (i % 5 == 0) {
                this.spawnParticles(SRPEnumParticle.GSPLASH, 3, -1, -1);
            }
        }
    }

   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      return super.scaryOrbEffect(in, mobs);
   }
}