package com.example.scapeandrunparasites.entity.monster.adapted;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.EntityRemain;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeRangeSwitch;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackRangedStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIBlockResidue;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanSummon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityTendril;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityCanra;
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
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.PacketDistributor;

public class EntityCanraAdapted extends EntityPAdapted implements EntityCanSummon, EntityBodyParts, IRangedAttackMob {
   private EntityBody leftTendril;
   private EntityBody rightTendril;
   private float leftTendrilHealth;
   private float rightTendrilHealth;
   private int totalP;
   private int actualP;
   private int[] mobID;
   private int[] mobPT;
   int vomit;
   private int limit;
   private int border;
   private boolean skillSummon;

   public EntityCanraAdapted(EntityType<? extends EntityCanraAdapted> type, World worldIn) {
      super(type, worldIn);
      this.totalP = SRPConfigMobs.canraadaptedtotalactivemobs;
      this.actualP = 0;
      this.mobID = new int[this.totalP + SRPConfigMobs.canraadaptedlimit];
      this.mobPT = new int[this.totalP + SRPConfigMobs.canraadaptedlimit];
      this.maxUpStep = 1.0F;

      for (int i = 0; i < this.mobID.length; ++i) {
         this.mobID[i] = -777;
      }

      this.leftTendril = new EntityBody(this, 0.6F, 1.7F, 1.0F, 0.9F, 1.8F, 1, 1, true);
      this.rightTendril = new EntityBody(this, 0.6F, 1.7F, 1.0F, 0.9F, 1.8F, -1, 2, true);
      this.leftTendrilHealth = (float) ((double) this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.rightTendrilHealth = (float) ((double) this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.skillSummon = false;
   }

   public EntityCanraAdapted(World worldIn) {
      this(SRPEntities.CANRA_ADAPTED.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 53;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.11));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, (double)1.5F, 3, 20, 0));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 20 * SRPConfigMobs.canraadaptedsummoningcooldown, 16, true, 1));
      this.goalSelector.addGoal(6, new EntityAIAttackMeleeRangeSwitch(this, 5.0F));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)8.0F));
      this.goalSelector.addGoal(4, new EntityAIAttackRangedStatus(this, (double)1.0F, 140, 9.0F, false));
      if (SRPConfig.parasiteGenResidue) {
         this.goalSelector.addGoal(9, new EntityAIBlockResidue(this, 2));
      }

      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 3, 32));
      this.goalSelector.addGoal(2, new EntityAIEvade(this, 25, 10, (double)4.0F));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
            .add(Attributes.MAX_HEALTH, SRPAttributes.CANRA_HEALTH + SRPAttributes.CANRA_A_HEALTH)
            .add(Attributes.ARMOR, SRPAttributes.CANRA_ARMOR + SRPAttributes.CANRA_A_ARMOR)
            .add(Attributes.MOVEMENT_SPEED, 0.29)
            .add(Attributes.KNOCKBACK_RESISTANCE,
                  SRPAttributes.CANRA_KD_RESISTANCE + SRPAttributes.CANRA_A_KD_RESISTANCE)
            .add(Attributes.ATTACK_DAMAGE, SRPAttributes.CANRA_ATTACK_DAMAGE + SRPAttributes.CANRA_A_ATTACK_DAMAGE)
            .add(Attributes.FOLLOW_RANGE, SRPConfig.adaptedFollow);
   }

   public void aiStep() {
      super.aiStep();
      if (this.leftTendrilHealth > 0.0F) {
         this.leftTendril.tick();
      }

      if (this.rightTendrilHealth > 0.0F) {
         this.rightTendril.tick();
      }

      if (!this.level.isClientSide && this.random.nextInt(2) == 0 && this.tickCount % 60 == 0) {
         boolean flag = false;
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)16.0F);

         for(EntityRemain mob : this.level.getEntitiesOfClass(EntityRemain.class, axisalignedbb)) {
            if (!mob.getActive()) {
               mob.setPlus(SRPConfigMobs.canraadaptedremainplus);
               mob.setHealth(SRPConfigMobs.canraadaptedremainhealth);
               flag = true;
            }
         }

         if (flag) {
            this.playSound(SRPSounds.ACANRA_SPECIAL.get(), 3.0F, 1.0F);
            this.particleStatus((byte)8);
         }
      }

      if (this.level.isClientSide && this.vomit > 0) {
         --this.vomit;

         for(int i = 0; i < 6; ++i) {
            Vector3d vec3d = this.getViewVector(1.0F);
            double bon = 1.2;
            double offsetX = this.getX() + vec3d.x * bon;
            double offsetY = this.getY() + (double)this.getStandingEyeHeight() - 0.2;
            double offsetZ = this.getZ() + vec3d.z * bon;
            double motionX = (double)(-MathHelper.sin(this.yRot * (float)Math.PI / 180.0F)) * 0.2;
            double motionZ = (double)MathHelper.cos(this.yRot * (float)Math.PI / 180.0F) * 0.2;
            double motionY = 0.01 + this.random.nextDouble() * 0.1;
            double spreadFactor = (double)0.25F;
            motionX += (this.random.nextDouble() - (double)0.5F) * spreadFactor;
            motionZ += (this.random.nextDouble() - (double)0.5F) * spreadFactor;
            this.spawnParticles(SRPEnumParticle.GCLOUD, 123, 0, 196, offsetX, offsetY, offsetZ, motionX, motionY, motionZ);
         }
      }

   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag && entityIn instanceof LivingEntity) {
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
               if (this.leftTendrilHealth <= 0.0F) {
                  EntityTendril tendril = new EntityTendril(this.level);
                  tendril.setSkin(3);
                  tendril.copyPosition(this.leftTendril);
                  this.level.addFreshEntity(tendril);
                  this.leftTendril.remove();
                  this.level.broadcastEntityEvent(this, (byte) 11);
                  this.cutResistances(SRPConfig.adaptedPointDamCap / 2);
                  SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketEntityBodyDead(this.getId(), id));
               }
            } else if (this.rightTendril.getId() == id) {
               this.rightTendrilHealth -= amount;
               if (this.rightTendrilHealth <= 0.0F) {
                  EntityTendril tendril = new EntityTendril(this.level);
                  tendril.setSkin(3);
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
      if (!this.level.isClientSide) {
         if (entityIn instanceof LivingEntity && !(entityIn instanceof EntityParasiteBase) && this.getSkin() == 5) {
            SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity) entityIn, 100, 0);
         }
      }
   }

   @Override
   public int getTotalParasites() {
      return this.totalP;
   }

   @Override
   public int getActualParasites() {
      return this.actualP;
   }

   @Override
   public void setActualParasites(int i) {
      this.actualP += i;
   }

   @Override
   public void addID(int id, int points) {
      for (int i = 0; i < this.mobID.length; ++i) {
         if (this.mobID[i] == -777) {
            this.mobID[i] = id;
            this.mobPT[i] = points;
            return;
         }
      }
   }

   @Override
   public int IDable() {
      int flag = 0;
      for (int i = 0; i < this.mobID.length; ++i) {
         if (this.mobID[i] == -777) {
            ++flag;
         }
      }
      if (flag > this.totalP) {
         flag = this.totalP;
      }
      return flag;
   }

   @Override
   public void checkID() {
      for (int i = 0; i < this.mobID.length; ++i) {
         if (this.mobID[i] > 0) {
            Entity flag = this.level.getEntity(this.mobID[i]);
            if (flag == null) {
               this.mobID[i] = -777;
               int negative = this.mobPT[i] * -1;
               this.setActualParasites(negative);
            }
         }
      }
   }

   @Override
   public int[] getIDList() {
      return null;
   }

   @Override
   public int[] getPointList() {
      return null;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.8F;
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
            ParasiteEventEntity.spawnNext(this, new EntityCanra(this.level), true, false);
         }
      }
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ACANRA_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get()
            : SRPSounds.ACANRA_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.ACANRA_DEATH.get();
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.canraadaptedOrbEffects, mobs);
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
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason,
         @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (this.random.nextDouble() < SRPConfig.variantChance
            || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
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
         if (this.leftTendrilHealth <= 0.0F) {
            this.level.broadcastEntityEvent(this, (byte) 11);
         }
      }
      if (compound.contains("parasiterightTendril", 99)) {
         this.rightTendrilHealth = compound.getFloat("parasiterightTendril");
         if (this.rightTendrilHealth <= 0.0F) {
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

   public void performRangedAttack(LivingEntity target, float distanceFactor) {
      this.level.broadcastEntityEvent(this, (byte)100);
      Vector3d vec3d = this.getViewVector(1.0F);
      double bon = (double)6.5F;
      AreaEffectCloudEntity entityareaeffectcloud = new AreaEffectCloudEntity(this.level, this.getX() + vec3d.x * bon, this.getY(), this.getZ() + vec3d.z * bon);
      entityareaeffectcloud.setRadius(5.0F);
      entityareaeffectcloud.setDuration(100);
      entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float)entityareaeffectcloud.getDuration());
      entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.VOMIT_E, 300, 0, false, true));
      entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.VIRA_E.get(), 300, 40, false, true));
      entityareaeffectcloud.addEffect(new EffectInstance(Effects.WEAKNESS, 300, 40, false, true));
      entityareaeffectcloud.addEffect(new EffectInstance(Effects.REGENERATION, 300, 40, false, true));
      entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.CORRO_E.get(), 300, 40, false, true));
      this.level.addFreshEntity(entityareaeffectcloud);
      this.lookAt(target);
      this.setWait(60);
   }

   public void addAdditionalSaveData(boolean swingingArms) {
   }

   @OnlyIn(Dist.CLIENT)
   public void handleEntityEvent(byte id) {
      if (id == 11) {
         this.leftTendrilHealth = 0.0F;
      } else if (id == 22) {
         this.rightTendrilHealth = 0.0F;
      } else if (id == 100) {
         this.vomit = 40;
      } else {
         super.handleEntityEvent(id);
      }

   }

   @Override
   public boolean getFinished(byte attID) {
      switch (attID) {
         case 1:
            return this.skillSummon;
         default:
            return super.getFinished(attID);
      }
   }

   @Override
   public void setFinished(byte attID, boolean in) {
      switch (attID) {
         case 1:
            this.skillSummon = in;
            return;
         default:
            super.setFinished(attID, in);
      }
   }

   @Override
   public void doSpecialSkill(byte id) {
      switch (id) {
         case 1:
            this.summon();
            return;
         default:
            super.doSpecialSkill(id);
      }
   }

   private void summon() {
      this.setParasiteStatus(10);
      this.getNavigation().stop();
      if (this.tickCount % 20 == 0) {
         ++this.border;
         if (this.level.getBlockState(this.blockPosition()).getBlock() instanceof FlowingFluidBlock) {
            this.skillSummon = true;
            this.setParasiteStatus(0);
            this.border = 0;
            this.limit = 0;
         } else {
            this.checkID();
            if (this.getActualParasites() < this.getTotalParasites() && this.limit < SRPConfigMobs.canraadaptedlimit) {
               this.playSound(SRPSounds.ACANRA_SPECIAL.get(), 3.0F, 1.0F);
               if (ParasiteEventEntity.spawnBiomassFromVomit(this, SRPConfigMobs.canraadaptedmoblist,
                     this.getTarget())) {
                  ++this.limit;
                  --this.border;
                  this.particleStatus((byte) 8);
               }
            } else {
               ++this.border;
            }
            if (this.limit >= SRPConfigMobs.canraadaptedlimit || this.border > 4) {
               this.skillSummon = true;
               this.setParasiteStatus(0);
               this.border = 0;
               this.limit = 0;
            }
         }
      }
   }
}