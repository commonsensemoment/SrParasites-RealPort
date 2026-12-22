package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.entity.monster.deterrent.EntityLeemB;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteNexusProtection3;
import java.util.List;
import java.util.Random;
import javax.annotation.Nonnull;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class EntityPRooter extends EntityPStationaryArchitect {
   protected int leemRange;
   protected int leemRangeEffect;
   protected int leemBalls;
   protected int leemCooldown;
   protected int leemCooldownReset;
   private int blockR;
   private static final DataParameter<Boolean> RTTS;
   protected int rangeB = 0;

   public EntityPRooter(EntityType<? extends EntityPRooter> type, World worldIn) {
      super(type, worldIn);
      this.setScentHPMultiplier(1.0F);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(RTTS, false);
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         if (this.srpTicks == 5) {
            --this.leemCooldown;
            ++this.blockR;
            if (this.blockR >= 7) {
               this.checkRTTS();
               this.blockR = 0;
            }
         }

         if (this.srpTicks == 10 && this.leemCooldown <= 0) {
            this.leemCooldown = this.leemCooldownReset;
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)this.leemRangeEffect, (double)this.leemRangeEffect, (double)this.leemRangeEffect);

            for(EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
               if (mob != this && mob.isAlive() && !(mob instanceof EntityPRooter) && mob.getParasiteIDRegister() != 314) {
                  mob.addEffect(new EffectInstance(SRPPotions.PIVOT_E.get(), 300, this.stage - 1, false, false));
                  mob.addEffect(new EffectInstance(SRPPotions.PARATE_E, 300, this.stage - 1, false, false));
                  mob.SetRooter(this);
                  mob.applyGene(new boolean[]{true, true, true, true, true, true, true, true, true, true}, new float[]{2.5F, 3.0F, 0.5F});
               }
            }
         }
      }

   }

   public void addEffect(EffectInstance potioneffectIn) {
      if (potioneffectIn.getEffect() != SRPPotions.PIVOT_E.get()) {
         super.addEffect(potioneffectIn);
      }
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      if (this.level.isClientSide) {
         return false;
      } else {
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)(this.leemRange + 1), (double)this.leemRange, (double)(this.leemRange + 1));
         List<EntityLeemB> moblist = this.level.getEntitiesOfClass(EntityLeemB.class, axisalignedbb);
         if (moblist.size() <= 0) {
            this.spawnLeemB(this.leemBalls);
            return super.hurt(source, amount);
         } else {
            float part = amount / (float)moblist.size();

            for(EntityLeemB mob : moblist) {
               mob.hurt(source, part);
            }

            return super.hurt(source, 0.0F);
         }
      }
   }

   protected void spawnLeemB(int in) {
      int cap = this.random.nextInt(this.leemBalls) + 1;

      for(int i = 0; i < cap; ++i) {
         ParasiteSummon.SummonM(this, new String[]{"srparasites:rooterball;1;1"}, 2, 5, (LivingEntity)null);
      }

   }

   public void checkRTTS() {
      if (this.rangeB != 0) {
         double l1 = this.getX();
         double i2 = this.getZ();

         for(int k2 = -1 * this.rangeB; k2 <= 1 * this.rangeB; ++k2) {
            for(int l2 = -1 * this.rangeB; l2 <= 1 * this.rangeB; ++l2) {
               double i3 = l1 + (double)k2;
               double l = i2 + (double)l2;
               BlockState iblockstate = this.level.getBlockState(new BlockPos(i3, this.getY() - (double)0.5F, l));
               Block block = iblockstate.getBlock();
               if (block == Blocks.AIR) {
                  this.setRTTS(false);
                  return;
               }
            }
         }

         this.setRTTS(true);
      }
   }

   public void generateStructure() {
      if (SRPConfig.nexusStructures) {
         WorldGenParasiteNexusProtection3 p1 = new WorldGenParasiteNexusProtection3(false, 1);
         p1.generate(this.level, new Random(), this.blockPosition());
      }

   }

   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
   }

   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
   }

   public boolean getRTTS() {
      return (Boolean)this.entityData.get(RTTS);
   }

   public void setRTTS(boolean in) {
      this.entityData.set(RTTS, in);
   }

   static {
      RTTS = EntityDataManager.defineId(EntityPRooter.class, DataSerializers.BOOLEAN);
   }
}
