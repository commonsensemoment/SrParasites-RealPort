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
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class EntityPPrimitive extends EntityPMalleable {

   public EntityPPrimitive(EntityType<? extends EntityPPrimitive> type, World worldIn) {
      super(type, worldIn);
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, SRPConfig.primitiveWalls, false, (Predicate)null, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
      if (SRPConfig.canOrbAttack) {
         this.goalSelector.addGoal(2, new EntityAISkill(this, 80, 4, false, 21));
      }

      if (SRPConfig.mobattacking) {
         this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, SRPConfig.primitiveWalls, false, new Predicate<MobEntity>() {
            public boolean apply(@Nullable MobEntity entity) {
               return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
            }
         }, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
      }

      this.xpReward = SRPAttributes.XP_PRIMITIVE;
      this.damageCap = SRPConfig.primitiveCap;
      this.canD = SRPConfig.primitivedespawn;
      this.canModRender = 1;
      this.type = 31;
      this.fuseOrb = 11;
      this.orbStartTimer = 30;
      this.foodSteal = SRPConfig.primitiveFoodSteal;
      this.orbItemCool = SRPConfig.primitiveItemOrbCooldown * 20;
      this.pointCap = SRPConfig.primitivePointCap;
      this.pointReduction = SRPConfig.primitivePointRed;
      this.chanceLearn = SRPConfig.primitiveChanceLe;
      this.chanceLearnFire = SRPConfig.primitiveChanceLeFire;
      this.DamageTypeCap = SRPConfig.primitivePointDamCap;
      this.MiniDamage = SRPConfig.primitiveMinDamage;
      this.regen = SRPConfig.primitiveRegen * SRPConfig.globalHealthMultiplier;
      this.oneMindDeathValue = SRPConfig.primitiveOneMindDeathV;
      this.regenEff = 5;
      this.foodRott = SRPConfig.primitiveFoodChance;
      this.foodRootNumber = SRPConfig.primitiveFoodAmount;
      this.cothSpread = SRPConfigSystems.cothPrimitive;
      this.valueEvDeath = SRPConfig.primitiveLoosingEPValue;
      this.setScentHPMultiplier(1.5F);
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

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      if (this.canRandomBlock() && amount > 0.0F && !source.isBypassArmor() && this.tickCount > 5 && this.random.nextFloat() < 0.1F) {
         this.level.playSound((PlayerEntity)null, this.getX(), this.getY() + (double)this.height * (double)0.5F, this.getZ(), SoundEvents.field_187767_eL, SoundCategory.HOSTILE, 0.7F, 1.15F + this.random.nextFloat() * 0.15F);
         if (this.level instanceof ServerWorld) {
            ((ServerWorld)this.level).sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + (double)this.height * 0.6, this.getZ(), 6, 0.08, 0.08, 0.08, 0.01, new int[0]);
         }

         Entity src = source.getEntity();
         if (src instanceof LivingEntity) {
            this.setLastHurtByMob((LivingEntity)src);
         }

         return false;
      } else if (this.level.isClientSide) {
         return super.hurt(source, amount);
      } else {
         if (source.getEntity() instanceof LivingEntity) {
            LivingEntity attacker = (LivingEntity)source.getEntity();
            if (attacker.hasEffect(SRPPotions.KILLPRI_E)) {
               int amp = attacker.getEffect(SRPPotions.KILLPRI_E).getAmplifier();
               float totalRed = MathHelper.clamp(SRPConfigSystems.parasiteKillingReduction * ((float)amp + 1.0F), 0.0F, 0.95F);
               float reduced = amount * (1.0F - totalRed);
               return super.hurt(source, Math.max(0.0F, reduced));
            }
         }

         return super.hurt(source, amount);
      }
   }

   protected void attackEntityFromEffects(int range, int count) {
      this.particleStatus((byte)51);
      double i1 = (double)MathHelper.floor(this.getY() + 0.1);
      double l1 = this.getX();
      double i2 = this.getZ();
      int counttt = 0;

      for(int k2 = -1 * range; k2 <= 1 * range && SRPConfig.paraGore; ++k2) {
         for(int l2 = -1 * range; l2 <= 1 * range; ++l2) {
            double i3 = l1 + (double)k2;
            double l = i2 + (double)l2;
            BlockPos blockpos = new BlockPos(i3, i1, l);
            Block block = this.level.getBlockState(blockpos).getBlock();
            Block blockDown = this.level.getBlockState(blockpos.below()).getBlock();
            if (block == Blocks.AIR && blockDown != Blocks.AIR && this.level.getBlockState(blockpos.below()).isSolidRender() && blockDown != SRPBlocks.InfestedStain.get() && this.level.random.nextInt(4) == 0) {
               this.level.setBlock(blockpos, SRPBlocks.gorePri.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.FLAT));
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
         bomb.setType((byte)2);
         bomb.copyPosition(this);
         bomb.setMotion(d3, d4, d5, 0.2, 0.8);
         this.level.addFreshEntity(bomb);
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

   protected boolean onDeathDislo(DamageSource cause) {
      if (SRPConfigSystems.disloSameVersionDyeing && this.disloNumberTwentytwo) {
         boolean flag = super.onDeathDislo(cause);
         if (!flag && cause.getEntity() instanceof LivingEntity) {
            int count = SRPSaveData.get(this.level).getCurrentCode(SRPSaveData.getDimId(this.level), 22);
            LivingEntity target = (LivingEntity)cause.getEntity();
            if (count >= 1) {
               target.removeEffect(SRPPotions.KILLADA_E);
               target.removeEffect(SRPPotions.KILLPUR_E);
               target.removeEffect(SRPPotions.KILLFER_E);
               target.removeEffect(SRPPotions.KILLCRU_E);
               target.removeEffect(SRPPotions.KILLNEX_E);
               SRPPotions.applyStackPotion(SRPPotions.KILLPRI_E, target, 1200, count);
            }
         }

         return flag;
      } else {
         return super.onDeathDislo(cause);
      }
   }

   protected boolean canRandomBlock() {
      return true;
   }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        if (distance >= 40.0F) {
            return super.causeFallDamage(distance, damageMultiplier);
        }
        return false;
    }

   protected void spawnGore() {
      this.attackEntityFromEffects(2, 100);
      if (this.level.getBlockState(this.blockPosition().below()).isSolidRender() && (this.level.getBlockState(this.blockPosition()).getBlock() instanceof BushBlock || this.level.getBlockState(this.blockPosition()).getBlock() == Blocks.AIR)) {
         this.level.setBlock(this.blockPosition(), SRPBlocks.gorePri.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.BIG));
         EntityRemain nnn = new EntityRemain(this.level);
         nnn.moveTo((double)this.blockPosition().getX() + (double)0.5F, (double)this.blockPosition().getY(), (double)this.blockPosition().getZ() + (double)0.5F, 0.0F, 0.0F);
         nnn.setParasite(EntityList.getType(this).toString());
         nnn.setSkin((byte)this.getSkin());
         nnn.setGoal(20 * SRPConfig.primitiveRemainValue);
         this.level.addFreshEntity(nnn);
      }

      this.attackEntityFromCap(4);
   }

    @OnlyIn(Dist.CLIENT)
    public void spawnEffectsGore() {
        for (int i = 0; 60 >= i; ++i) {
            if (i % 4 == 0) {
                this.spawnParticles(SRPEnumParticle.GCLOUD, 150, 0, 0);
            }
            if (i % 5 == 0) {
                this.spawnParticles(SRPEnumParticle.GSPLASH, 2, -1, -1);
            }
        }
    }

    @Override
    public boolean scaryOrbEffect(LivingEntity in, int mobs) {
        return super.scaryOrbEffect(in, mobs);
    }
   private static final float PRIMITIVE_BLOCK_CHANCE = 0.1F;
}