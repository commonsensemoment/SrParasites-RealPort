package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteNexusProtection2;
import java.util.Random;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public abstract class EntityPBeckon extends EntityPStationaryArchitect {
   int lifeLeftBeckon = -1000;

   public EntityPBeckon(EntityType<? extends EntityPBeckon> type, World worldIn) {
      super(type, worldIn);
      this.setScentHPMultiplier(1.0F);
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide && this.lifeLeftBeckon > 0) {
         --this.lifeLeftBeckon;
         if (this.lifeLeftBeckon <= 0 && this.lifeLeftBeckon > -500) {
            this.hurt(DamageSource.OUT_OF_WORLD, 5000000.0F);
         }
      }

   }

   public void setLifeB(int in) {
      this.lifeLeftBeckon = in;
   }

   public int getLifeB() {
      return this.lifeLeftBeckon;
   }

   public void generateStructure() {
      if (SRPConfig.nexusStructures) {
         WorldGenParasiteNexusProtection2 p1 = new WorldGenParasiteNexusProtection2(false, 1);
         p1.generate(this.level, new Random(), this.blockPosition());
      }

   }

   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      compound.putInt("beckonlifeleft", this.lifeLeftBeckon);
   }

   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("beckonlifeleft", 99)) {
         this.lifeLeftBeckon = compound.getInt("beckonlifeleft");
      }

   }
}
