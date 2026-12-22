package com.example.scapeandrunparasites.entity.monster.adapted;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.EntityHitbox;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIBlockResidue;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityTendril;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityNogla;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.SRPPacketEntityBodyDead;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.PacketDistributor;

public class EntityNoglaAdapted extends EntityPAdapted implements EntityBodyParts {
   private EntityBody leftTendril;
   private EntityBody rightTendril;
   private float leftTendrilHealth;
   private float rightTendrilHealth;
   private EntityHitbox head;
   private int attacking;
   private double targetX;
   private double targetY;
   private double targetZ;
   private boolean skillCharge;

   public EntityNoglaAdapted(EntityType<? extends EntityNoglaAdapted> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.leftTendril = new EntityBody(this, 0.6F, 2.0F, 1.0F, 0.9F, 0.9F, 1, 1, true);
      this.rightTendril = new EntityBody(this, 0.6F, 2.0F, 1.0F, 0.9F, 0.9F, -1, 2, true);
      this.leftTendrilHealth = (float)((double)this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.rightTendrilHealth = (float)((double)this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.head = new EntityHitbox(this, 1.6F, 1.35F, 1.9F, 0.9F, 0.9F, 1.25F);
      this.hitboxes = new EntityHitbox[]{this.head};
      this.skillCharge = false;
   }

   public EntityNoglaAdapted(World worldIn) {
      this(SRPEntities.NOGLA_ADAPTED.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 54;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.11));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, (double)1.5F, 3, 20, 0));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)8.0F));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 40, 32, 8, true, 1));
      if (SRPConfig.parasiteGenResidue) {
         this.goalSelector.addGoal(9, new EntityAIBlockResidue(this, 2));
      }

      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 3, 32));
      this.goalSelector.addGoal(2, new EntityAIEvade(this, 25, 10, (double)4.0F));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.NOGLA_HEALTH + SRPAttributes.NOGLA_A_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.NOGLA_ARMOR + SRPAttributes.NOGLA_A_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.31234D)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.NOGLA_KD_RESISTANCE + SRPAttributes.NOGLA_A_KD_RESISTANCE)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.NOGLA_ATTACK_DAMAGE + SRPAttributes.NOGLA_A_ATTACK_DAMAGE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.adaptedFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.leftTendrilHealth > 0.0F) {
         this.leftTendril.tick();
      }

      if (this.rightTendrilHealth > 0.0F) {
         this.rightTendril.tick();
      }
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag && entityIn instanceof LivingEntity) {
         ((LivingEntity)entityIn).addEffect(new EffectInstance(Effects.POISON, 120, 1));
         switch (this.getSkin()) {
            case 5:
               SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity)entityIn, 100, 0);
               break;
            case 6:
               SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity)entityIn, 100, 0);
         }
      }

      return flag;
   }

   @Override
   public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
      if (this.level.isClientSide) {
         return false;
      } else {
         boolean flag = this.hurt(source, amount);
         if (!flag) {
            return false;
         } else {
            if (this.leftTendril.getId() == id) {
               this.leftTendrilHealth -= amount;
               if (0.0F >= this.leftTendrilHealth) {
                  EntityTendril tendril = new EntityTendril(this.level);
                  tendril.setSkin(2);
                  tendril.copyPosition(this.leftTendril);
                  this.level.addFreshEntity(tendril);
                  this.leftTendril.remove();
                  this.level.broadcastEntityEvent(this, (byte) 11);
                  this.cutResistances(SRPConfig.adaptedPointDamCap / 2);
                  SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketEntityBodyDead(this.getId(), id));
               }
            } else if (this.rightTendril.getId() == id) {
               this.rightTendrilHealth -= amount;
               if (0.0F >= this.rightTendrilHealth) {
                  EntityTendril tendril = new EntityTendril(this.level);
                  tendril.setSkin(2);
                  tendril.copyPosition(this.rightTendril);
                  this.level.addFreshEntity(tendril);
                  this.rightTendril.remove();
                  this.level.broadcastEntityEvent(this, (byte) 22);
                  this.cutResistances(SRPConfig.adaptedPointDamCap / 2);
                  SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketEntityBodyDead(this.getId(), id));
               }
            }

            return flag;
         }
      }
   }

   @Override
   public void setBodyPartDead(int id) {
      if (this.leftTendril.getId() == id) {
         this.leftTendril.remove();
      } else if (this.rightTendril.getId() == id) {
         this.rightTendril.remove();
      }
   }

   @Override
   protected void doPush(Entity entityIn) {
      super.doPush(entityIn);
      if (!this.level.isClientSide && entityIn instanceof LivingEntity && !(entityIn instanceof EntityParasiteBase) && this.getSkin() == 5) {
         SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity) entityIn, 100, 0);
      }
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 2.4F;
   }

   @Override
   public void die(DamageSource cause) {
      if (!this.level.isClientSide) {
         if (!SRPConfigWorld.coloniesActivated && !this.canChangeVariant) {
            super.die(cause);
         } else if (1 > ParasiteEventWorld.numberofColonies(this.level) && !this.canChangeVariant) {
            super.die(cause);
         } else {
            ParasiteEventEntity.checkColony(this.level, cause, this);
            ParasiteEventEntity.spawnNext(this, new EntityNogla(this.level), true, false);
         }
      }
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ANOGLA_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ANOGLA_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.ANOGLA_DEATH.get();
   }
   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.noglaadaptedOrbEffects, mobs);
      }
      return flag;
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(SRPSounds.HEAVY_STEPS_TWO.get(), 0.15F, 1.0F);
   }
   @Override
   public void remove() {
      if (this.leftTendril != null) {
         this.leftTendril.remove();
      }
      if (this.rightTendril != null) {
         this.rightTendril.remove();
      }
      super.remove();
   }
   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason, @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
         switch (this.random.nextInt(3)) {
            case 0:
               this.setSkin(5);
               break;
            case 1:
               this.setSkin(6);
               break;
            case 2:
               this.setSkin(7);
               break;
         }
      }
      return floo;
   }
   @Override
   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("parasiteleftTendril", this.leftTendrilHealth);
      compound.putFloat("parasiterightTendril", this.rightTendrilHealth);
   }
   @Override
   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("parasiteleftTendril", 99)) {
         this.leftTendrilHealth = compound.getFloat("parasiteleftTendril");
         if (0.0F >= this.leftTendrilHealth) {
            this.level.broadcastEntityEvent(this, (byte) 11);
         }
      }
      if (compound.contains("parasiterightTendril", 99)) {
         this.rightTendrilHealth = compound.getFloat("parasiterightTendril");
         if (0.0F >= this.rightTendrilHealth) {
            this.level.broadcastEntityEvent(this, (byte) 22);
         }
      }
   }
   @OnlyIn(Dist.CLIENT)
   public float getLeft() {
      return this.leftTendrilHealth;
   }
   @OnlyIn(Dist.CLIENT)
   public float getRight() {
      return this.rightTendrilHealth;
   }
   @OnlyIn(Dist.CLIENT)
   @Override
   public void handleEntityEvent(byte id) {
      if (id == 11) {
         this.leftTendrilHealth = 0.0F;
      } else if (id == 22) {
         this.rightTendrilHealth = 0.0F;
      } else if (id == 100) {
         for (int i = 0; 1 >= i; ++i) {
            this.spawnParticles(ParticleTypes.FLAME);
         }
      } else {
         super.handleEntityEvent(id);
      }
   }
   @Override
   public boolean getFinished(byte attID) {
      if (attID == 1) {
         return this.skillCharge;
      }
      return super.getFinished(attID);
   }
   @Override
   public void setFinished(byte attID, boolean in) {
      if (attID == 1) {
         this.skillCharge = in;
         return;
      }
      super.setFinished(attID, in);
   }
   @Override
   public void doSpecialSkill(byte id) {
      if (id == 1) {
         this.charge();
         return;
      }
      super.doSpecialSkill(id);
   }

   private void charge() {
      ++this.attacking;
      this.miniCapA = true;
      if (this.attacking < 20) {
         this.level.broadcastEntityEvent(this, (byte)100);
         if (this.attacking == 2) {
            float v = this.random.nextFloat() * 0.4F + 1.0F;
            this.playSound(SRPSounds.ATTACKNOGLA.get(), 4.0F, v);
         }

         LivingEntity entitylivingbase = this.getTarget();
         if (entitylivingbase == null || !this.onGround || this.isInWater() || entitylivingbase.getY() > this.getY() && entitylivingbase.onGround) {
            this.skillCharge = true;
            this.attacking = 0;
            this.miniCapA = false;
            this.setParasiteStatus(0);
            return;
         }

         if (!entitylivingbase.isAlive()) {
            this.skillCharge = true;
            this.attacking = 0;
            this.miniCapA = false;
            this.setParasiteStatus(0);
            return;
         }

         if (this.attacking <= 19) {
            double dis = (double)this.distanceTo(entitylivingbase);
            this.setParasiteStatus(3);
            this.getNavigation().stop();
            this.targetX = this.getX() + (double)15.0F * (entitylivingbase.getX() - this.getX()) / dis;
            this.targetY = this.getY() + (double)15.0F * (entitylivingbase.getY() - this.getY()) / dis;
            this.targetZ = this.getZ() + (double)15.0F * (entitylivingbase.getZ() - this.getZ()) / dis;
         }
      }

      if (this.attacking == 20) {
         this.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, (double)3.0F);
      }

      if (this.attacking >= 20) {
         for(LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)2.0F, (double)0.0F, (double)2.0F))) {
            if (mob != this && !(mob instanceof EntityParasiteBase)) {
               float f = (float)MathHelper.atan2(mob.getZ() - this.getZ(), mob.getX() - this.getX());
               EntityDamage damage = new EntityDamage(this.level, mob.getX(), mob.getY(), mob.getZ(), f, this, 1.0F, false, 0.5F);
               this.level.addFreshEntity(damage);
            }
         }
      }

      this.skillBreakBlocks();
      if (!this.onGround) {
         this.xd *= 0.7;
         this.zd *= 0.7;
      }

      if (this.attacking >= 60 && this.getX() == this.xo && this.getZ() == this.zo) {
         this.attacking = 0;
         this.miniCapA = false;
         this.skillCharge = true;
         this.setParasiteStatus(2);
      }

   }
}