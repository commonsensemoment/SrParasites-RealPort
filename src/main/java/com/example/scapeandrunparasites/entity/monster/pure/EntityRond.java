package com.example.scapeandrunparasites.entity.monster.pure;

import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightLimits;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPure;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityBomb;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

public class EntityRond extends EntityPPure {
   protected static final DataParameter<Byte> VEX_FLAGS;

   public EntityRond(EntityType<? extends EntityRond> type, World worldIn) {
      super(type, worldIn);
      this.moveControl = new AIMoveControl(this);
      this.setNoGravity(true);
      this.goalSelector.removeGoal(this.folow);
      this.borderOrb = -1;
      if (SRPConfigMobs.ombooMaxY != 256) {
         this.goalSelector.addGoal(3, new EntityAIFlightLimits(this, SRPConfigMobs.ombooMaxY, true));
      }

      this.adaptationCap = 0.95F;
   }
   
   public EntityRond(World worldIn) {
      this(SRPEntities.ROND.get(), worldIn);
   }

   public int getParasiteIDRegister() {
      return 47;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, SRPConfig.pureFollow));
      this.goalSelector.addGoal(4, new AIChargeAttack());
      this.goalSelector.addGoal(6, new AIMoveRandom());
      this.goalSelector.addGoal(5, new AIBomb(this));
      this.goalSelector.addGoal(4, new EntityAIFlightLimits(this, 7, false));
      this.goalSelector.addGoal(4, new EntityAIFlightLimits(this, 20, true));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes();
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide && this.srpTicks == 10) {
         if (this.onGround) {
            this.moveControl.setWantedPosition(this.getX(), this.getY() + (double)5.0F, this.getZ(), (double)0.5F);
         }

         if ((this.level.getBlockState(this.blockPosition().below(1)).getBlock() != Blocks.AIR || this.level.getBlockState(this.blockPosition().below(2)).getBlock() != Blocks.AIR) && this.getTarget() != null) {
            this.yd = (double)0.5F;
         }
      }

   }

   public void tick() {
      super.tick();
      this.setNoGravity(true);
   }

   public void causeFallDamage(float distance, float damageMultiplier) {
   }

   public float getStandingEyeHeight() {
      return 2.4F;
   }

   public ILivingEntityData finalizeSpawn(DifficultyInstance difficulty, ILivingEntityData livingdata) {
      ILivingEntityData floo = super.finalizeSpawn(difficulty, livingdata);
      if (this.random.nextDouble() < SRPConfig.variantChance || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
         switch (this.random.nextInt(1)) {
            case 0:
               this.setSkin(7);
         }
      }

      return floo;
   }

   public void move(MoverType type, double x, double y, double z) {
      super.move(type, x, y, z);
      this.checkInsideBlocks();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(VEX_FLAGS, (byte)0);
   }

   private boolean getVexFlag(int mask) {
      int i = (Byte)this.entityData.get(VEX_FLAGS);
      return (i & mask) != 0;
   }

   private void setVexFlag(int mask, boolean value) {
      int i = (Byte)this.entityData.get(VEX_FLAGS);
      if (value) {
         i |= mask;
      } else {
         i &= ~mask;
      }

      this.entityData.set(VEX_FLAGS, (byte)(i & 255));
   }

   public boolean isCharging() {
      return this.getVexFlag(1);
   }

   public void setCharging(boolean charging) {
      this.setVexFlag(1, charging);
   }

   static {
      VEX_FLAGS = EntityDataManager.defineId(EntityRond.class, DataSerializers.BYTE);
   }

   class AIMoveControl extends MovementController {
      public AIMoveControl(EntityRond vex) {
         super(vex);
      }

      public void tick() {
         if (this.operation == Action.MOVE_TO) {
            double d0 = this.wantedX - EntityRond.this.getX();
            double d1 = this.wantedY - EntityRond.this.getY();
            double d2 = this.wantedZ - EntityRond.this.getZ();
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            d3 = (double)MathHelper.sqrt(d3);
            if (d3 < EntityRond.this.getBoundingBox().getSize()) {
               this.operation = Action.WAIT;
               EntityRond var10000 = EntityRond.this;
               var10000.xd *= (double)0.5F;
               var10000 = EntityRond.this;
               var10000.yd *= (double)0.5F;
               var10000 = EntityRond.this;
               var10000.zd *= (double)0.5F;
            } else {
               EntityRond var16 = EntityRond.this;
               var16.xd += d0 / d3 * 0.05 * this.speedModifier;
               var16 = EntityRond.this;
               var16.yd += d1 / d3 * 0.05 * this.speedModifier;
               var16 = EntityRond.this;
               var16.zd += d2 / d3 * 0.05 * this.speedModifier;
               if (EntityRond.this.getTarget() == null) {
                  EntityRond.this.yRot = -((float)MathHelper.atan2(EntityRond.this.xd, EntityRond.this.zd)) * (180F / (float)Math.PI);
                  EntityRond.this.yBodyRot = EntityRond.this.yRot;
               } else {
                  double d4 = EntityRond.this.getTarget().getX() - EntityRond.this.getX();
                  double d5 = EntityRond.this.getTarget().getZ() - EntityRond.this.getZ();
                  EntityRond.this.yRot = -((float)MathHelper.atan2(d4, d5)) * (180F / (float)Math.PI);
                  EntityRond.this.yBodyRot = EntityRond.this.yRot;
               }
            }
         }

      }
   }

   class AIMoveRandom extends Goal {
      public AIMoveRandom() {
         this.setFlags(1);
      }

      public boolean canUse() {
         return !EntityRond.this.getMoveControl().hasWanted() && EntityRond.this.random.nextInt(7) == 0;
      }

      public boolean canContinueToUse() {
         return false;
      }

      public void tick() {
         BlockPos blockpos = new BlockPos(EntityRond.this);
         byte flag = 1;
         double speed = 0.2;
         if (EntityRond.this.getTarget() != null) {
            if (EntityRond.this.distanceToSqr(EntityRond.this.getTarget()) > (double)100.0F) {
               blockpos = new BlockPos(EntityRond.this.getTarget());
               flag = 2;
               speed += 0.1;
            } else if (EntityRond.this.distanceToSqr(EntityRond.this.getTarget()) < (double)36.0F) {
               blockpos = new BlockPos(EntityRond.this.getTarget());
               flag = 3;
               speed += 0.1;
            }
         }

         for(int i = 0; i < 3; ++i) {
            BlockPos blockpos1 = blockpos.offset(EntityRond.this.random.nextInt(15) - 7, EntityRond.this.random.nextInt(11) - 5, EntityRond.this.random.nextInt(15) - 7);
            if (flag == 2) {
               blockpos1 = blockpos.offset(EntityRond.this.random.nextInt(6) - 2, EntityRond.this.random.nextInt(7) - 2, EntityRond.this.random.nextInt(6) - 2);
            } else if (flag == 3) {
               blockpos1 = blockpos.offset(EntityRond.this.random.nextInt(4) + 3, EntityRond.this.random.nextInt(5) + 4, EntityRond.this.random.nextInt(4) + 3);
            }

            if (EntityRond.this.level.isEmptyBlock(blockpos1)) {
               EntityRond.this.moveControl.setWantedPosition((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)1.0F, (double)blockpos1.getZ() + (double)0.5F, speed);
               if (EntityRond.this.getTarget() == null) {
                  EntityRond.this.getLookControl().setLookAt((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)1.0F, (double)blockpos1.getZ() + (double)0.5F, 180.0F, 20.0F);
               }
               break;
            }
         }

      }
   }

   class AIChargeAttack extends Goal {
      public AIChargeAttack() {
         this.setFlags(1);
      }

      public boolean canUse() {
         if (EntityRond.this.getTarget() != null && EntityRond.this.random.nextInt(7) == 0) {
            return EntityRond.this.distanceToSqr(EntityRond.this.getTarget()) > (double)3.0F;
         } else {
            return false;
         }
      }

      public boolean canContinueToUse() {
         return EntityRond.this.getMoveControl().hasWanted() && EntityRond.this.isCharging() && EntityRond.this.getTarget() != null && EntityRond.this.getTarget().isAlive();
      }

      public void start() {
         LivingEntity entitylivingbase = EntityRond.this.getTarget();
         Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
         EntityRond.this.moveControl.setWantedPosition(vec3d.x, vec3d.y + (double)10.0F, vec3d.z, (double)1.0F);
         EntityRond.this.setCharging(true);
      }

      public void stop() {
         EntityRond.this.setCharging(false);
      }

      public void tick() {
         LivingEntity entitylivingbase = EntityRond.this.getTarget();
         if (entitylivingbase != null && entitylivingbase.isAlive()) {
            if (EntityRond.this.getBoundingBox().intersects(entitylivingbase.getBoundingBox())) {
               EntityRond.this.doHurtTarget(entitylivingbase);
               EntityRond.this.setCharging(false);
            } else {
               double d0 = EntityRond.this.distanceToSqr(entitylivingbase);
               if (d0 < (double)9.0F) {
                  Vector3d vec3d = entitylivingbase.getEyePosition(1.0F);
                  EntityRond.this.moveControl.setWantedPosition(vec3d.x, vec3d.y + (double)10.0F, vec3d.z, (double)1.0F);
               }
            }
         }

      }
   }

   class AIBomb extends Goal {
      private final EntityParasiteBase parent;
      private int ccc;

      public AIBomb(EntityParasiteBase parentIn) {
         this.parent = parentIn;
         this.ccc = 0;
      }

      public boolean canUse() {
         ++this.ccc;
         if (this.ccc >= 15) {
            this.ccc = 0;
            if (this.parent.getTarget() != null) {
               LivingEntity target = this.parent.getTarget();
               if (!target.onGround) {
                  this.ccc = 7;
                  return false;
               }

               if (target.distanceToSqr(this.parent.getX(), target.getY(), this.parent.getZ()) < (double)25.0F) {
                  return true;
               }
            }
         }

         return false;
      }

      public void tick() {
         EntityBomb out = new EntityBomb(this.parent.level, this.parent, SRPConfigMobs.ombooGriefing);
         out.copyPosition(this.parent);
         out.setFuse(80);
         out.setStren(1.0F);
         out.setDamage((float)SRPAttributes.OMBOO_BOMBDAMAGE, 4);
         this.parent.level.addFreshEntity(out);
         out.updateSTR();
      }
   }
}
