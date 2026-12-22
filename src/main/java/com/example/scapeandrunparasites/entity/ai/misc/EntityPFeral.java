package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityRemain;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityAta;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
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
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class EntityPFeral extends EntityParasiteBase implements EntityCanSpawn {

   public EntityPFeral(EntityType<? extends EntityPFeral> type, World worldIn) {
      super(type, worldIn);
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, true, false, (Predicate)null, SRPConfig.feralSneakPen, SRPConfig.feralInviPen));
      if (SRPConfig.mobattacking) {
         this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, true, false, (entity) -> !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite), SRPConfig.feralSneakPen, SRPConfig.feralInviPen));
      }

      this.goalSelector.addGoal(2, new EntityAIEvade(this, 30, 5, (double)3.0F));
      this.goalSelector.removeGoal(this.folow);
      this.xpReward = SRPAttributes.XP_FERAL;
      this.damageCap = SRPConfig.feralCap;
      this.canD = SRPConfig.feraldespawn;
      this.MiniDamage = SRPConfig.feralMinDamage;
      this.oneMindDeathValue = SRPConfig.feralOneMindDeathV;
      this.foodSteal = SRPConfig.feralFoodSteal;
      this.regen = SRPConfig.feralRegen * SRPConfig.globalHealthMultiplier;
      this.regenEff = 10;
      this.cothSpread = SRPConfigSystems.cothFeral;
      this.valueEvDeath = SRPConfig.feralLoosingEPValue;
      this.attackSpeedT = 14;
      this.setScentHPMultiplier(1.5F);
   }

   public void aiStep() {
      super.aiStep();
      if (this.level.isClientSide) {
         if (this.random.nextInt(25) == 0) {
            for(int i = 0; i <= 1; ++i) {
               this.spawnParticlesGoreBox(SRPEnumParticle.GSPLASH, 0, -1, -1, 0.1, (double)0.0F);
            }
         }
      } else if (this.srpTicks == 10 && !this.removed && this.getHealth() > 0.0F && !this.isOnFire() && this.regen > 0.0F && this.killcount > (double)1.0F && this.getHealth() < this.getMaxHealth()) {
         this.setHealth(this.getHealth() + this.regen);
         --this.regenUse;
         if (this.regenUse <= 0) {
            --this.killcount;
            this.regenUse = this.regenEff;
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
         float before = target.getHealth() + target.getAbsorptionAmount();
         boolean hit = super.doHurtTarget(entityIn);
         if (hit && !this.level.isClientSide) {
            float after = target.getHealth() + target.getAbsorptionAmount();
            float dealt = Math.max(0.0F, before - after);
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
            if (attacker.hasEffect(SRPPotions.KILLFER_E)) {
               int amp = ((EffectInstance)Objects.requireNonNull(attacker.getEffect(SRPPotions.KILLFER_E))).getAmplifier();
               float totalRed = MathHelper.clamp(SRPConfigSystems.parasiteKillingReduction * ((float)amp + 1.0F), 0.0F, 0.95F);
               float reduced = amount * (1.0F - totalRed);
               return super.hurt(source, Math.max(0.0F, reduced));
            }
         }

         boolean tookDamage = super.hurt(source, amount);
         if (tookDamage && source.getEntity() instanceof LivingEntity && this.random.nextDouble() < SRPConfig.feralMult) {
            double d0 = (double)((float)this.getX() + this.level.random.nextFloat());
            double d1 = (double)((float)this.getY() + this.level.random.nextFloat());
            double d2 = (double)((float)this.getZ() + this.level.random.nextFloat());
            double d3 = d0 - this.getX();
            double d4 = d1 - this.getY();
            double d5 = d2 - this.getZ();
            double d6 = (double)MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
            if (d6 < 1.0E-4) {
               d6 = 1.0E-4;
            }

            d3 /= d6;
            d4 /= d6;
            d5 /= d6;
            double d7 = 0.8 / (d6 / (double)4.0F + 0.1);
            d7 *= (double)(this.level.random.nextFloat() * this.level.random.nextFloat() + 0.3F);
            d3 = d3 * d7 * (double)0.5F;
            d4 = d4 * d7 * (double)1.0F;
            d5 = d5 * d7 * (double)0.5F;
            EntityGore bomb = new EntityGore(this.level);
            bomb.setType((byte)111);
            bomb.entityName = EntityList.getType(this) != null ? ((ResourceLocation)Objects.requireNonNull(EntityList.getType(this))).toString() : "unknown";
            bomb.copyPosition(this);
            bomb.setMotion(d3, d4, d5, 0.2, (double)0.5F);
            this.level.addFreshEntity(bomb);
         }

         return tookDamage;
      }
   }

   protected void attackEntityFromEffects(int range, int count) {
      this.particleStatus((byte)51);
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
               this.level.setBlock(blockpos, SRPBlocks.goreFer.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.FLAT));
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
         bomb.setType((byte)1);
         bomb.copyPosition(this);
         bomb.setMotion(d3, d4, d5, 0.2, 0.8);
         this.level.addFreshEntity(bomb);
      }

   }

    @Override
    public void killed(net.minecraft.world.server.ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
    }

   protected boolean onDeathDislo(DamageSource cause) {
      if (SRPConfigSystems.disloSameVersionDyeing && this.disloNumberTwentytwo) {
         boolean flag = super.onDeathDislo(cause);
         if (!flag && cause.getEntity() instanceof LivingEntity) {
            int count = SRPSaveData.get(this.level).getCurrentCode(SRPSaveData.getDimId(this.level), 22);
            LivingEntity target = (LivingEntity)cause.getEntity();
            if (count >= 1) {
               target.removeEffect(SRPPotions.KILLPRI_E);
               target.removeEffect(SRPPotions.KILLADA_E);
               target.removeEffect(SRPPotions.KILLPUR_E);
               target.removeEffect(SRPPotions.KILLCRU_E);
               target.removeEffect(SRPPotions.KILLNEX_E);
               SRPPotions.applyStackPotion(SRPPotions.KILLFER_E, target, 1200, count);
            }
         }

         return flag;
      } else {
         return super.onDeathDislo(cause);
      }
   }

    protected void spawnGore() {
      this.attackEntityFromEffects(2, 100);
      List<Entity> serverList = this.level.field_72996_f;
      int count = 0;

      for(Entity entity : serverList) {
         if (entity instanceof EntityParasiteBase) {
            ++count;

                }
            }
      if (count < SRPConfig.worldMobCap) {
         EntityAta ata = new EntityAta(this.level);
         ata.copyPosition(this);
         this.level.addFreshEntity(ata);
        }

        BlockPos pos = this.blockPosition();
        if (this.level.getBlockState(pos.below()).isSolidRender(this.level, pos.below()) && (this.level.getBlockState(pos).getBlock() instanceof BushBlock || this.level.getBlockState(pos).getBlock() == Blocks.AIR)) {
         this.level.setBlock(this.blockPosition(), SRPBlocks.goreFer.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.BIG));
            EntityRemain nnn = new EntityRemain(this.level);
            nnn.moveTo((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D, 0.0F, 0.0F);
            ResourceLocation reg = this.getType().getRegistryName();
            if (reg != null) {
         nnn.setParasite(((ResourceLocation)Objects.requireNonNull(EntityList.getType(this))).toString());
            }
            nnn.setSkin((byte) this.getSkin());
            nnn.setGoal(20 * SRPConfig.feralRemainValue);
            this.level.addFreshEntity(nnn);
        }

      this.attackEntityFromCap(3);
        }

    @OnlyIn(Dist.CLIENT)
    public void spawnEffectsGore() {
        for (int i = 0; 100 >= i; ++i) {
            if (i % 5 == 0) {
                this.spawnParticlesGore(SRPEnumParticle.GSPLASH, 0, -1, -1);
            }
        }

        for (int i = 0; 20 >= i; ++i) {
            if (i % 5 == 0) {
                this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
            }
            if (i % 5 == 0) {
                this.spawnParticles(SRPEnumParticle.GSPLASH, 0, -1, -1);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
    }
   protected float regen;
   protected int regenEff;
   protected int regenUse;
}

