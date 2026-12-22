package com.example.scapeandrunparasites.entity.monster.adapted;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAIBlockResidue;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAIGiveEffectsArea;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityTendril;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityBano;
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
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.PacketDistributor;

public class EntityBanoAdapted extends EntityPAdapted implements EntityCutomAttack, EntityBodyParts {
   private float attackTimer;
   private boolean up;
   private EntityBody leftTendril;
   private EntityBody rightTendril;
   private float leftTendrilHealth;
   private float rightTendrilHealth;
   private int border;
   private boolean skillEnraged;

   public EntityBanoAdapted(EntityType<? extends EntityBanoAdapted> type, World worldIn) {
      super(type, worldIn);
      this.leftTendril = new EntityBody(this, 0.8F, 1.1F, 1.0F, 1.1F, 2.2F, 1, 1, true);
      this.rightTendril = new EntityBody(this, 0.8F, 1.1F, 1.0F, 1.1F, 2.2F, -1, 2, true);
      this.leftTendrilHealth = (float) ((double) this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.rightTendrilHealth = (float) ((double) this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.noCulling = true;
   }

   public EntityBanoAdapted(World worldIn) {
      this(SRPEntities.BANO_ADAPTED.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 56;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.11));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 140, 10, true, 1));
      this.goalSelector.addGoal(2, new EntityAIAttackMeleeStatusAOE(this, 1.3, false, (double)8.0F, (double)5.0F));
      this.goalSelector.addGoal(3, new EntityAIGiveEffectsArea(this, SRPAttributes.ZETMO_A_CD, SRPAttributes.ZETMO_A_RANGE, SRPConfigMobs.zetmoadaptedeffects));
      if (SRPConfig.parasiteGenResidue) {
         this.goalSelector.addGoal(9, new EntityAIBlockResidue(this, 3));
      }

      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 3, 32));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
            .add(Attributes.MAX_HEALTH, SRPAttributes.ZETMO_HEALTH + SRPAttributes.ZETMO_A_HEALTH)
            .add(Attributes.ARMOR, SRPAttributes.ZETMO_ARMOR + SRPAttributes.ZETMO_A_ARMOR)
            .add(Attributes.MOVEMENT_SPEED, 0.22D)
            .add(Attributes.KNOCKBACK_RESISTANCE,
                  SRPAttributes.ZETMO_KD_RESISTANCE + SRPAttributes.ZETMO_A_KD_RESISTANCE)
            .add(Attributes.ATTACK_DAMAGE, SRPAttributes.ZETMO_ATTACK_DAMAGE + SRPAttributes.ZETMO_A_ATTACK_DAMAGE)
            .add(Attributes.FOLLOW_RANGE, SRPConfig.adaptedFollow);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.up) {
         this.attackTimer = (float) ((double) this.attackTimer + 0.2D);
         if ((double) this.attackTimer > 1.5D) {
            this.up = false;
         }
      } else {
         this.attackTimer = (float) ((double) this.attackTimer - 0.1D);
      }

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
                  tendril.setSkin(4);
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
                  tendril.setSkin(4);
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
      if (!this.level.isClientSide && entityIn instanceof LivingEntity && !(entityIn instanceof EntityParasiteBase)
            && this.getSkin() == 5) {
         SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity) entityIn, 100, 0);
      }
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 3.3F;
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
            ParasiteEventEntity.spawnNext(this, new EntityBano(this.level), true, false);
         }
      }
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.AZETMO_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get()
            : SRPSounds.AZETMO_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.AZETMO_DEATH.get();
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.zetmoadaptedOrbEffects, mobs);
      }
      return flag;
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

   @Override
   public boolean attackEntityAsMobAOE(Entity entityIn) {
      if (this.borderOrb != 0) {
         return false;
      } else {
         this.up = true;
         this.attackTimer = 0.0F;
         this.level.broadcastEntityEvent(this, (byte) 12);
         boolean flag = false;
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entityIn.getX(), entityIn.getY(), entityIn.getZ(),
               entityIn.getX() + 1.0D, entityIn.getY() + 1.0D, entityIn.getZ() + 1.0D)).inflate(2.0D);
         for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
            if (mob instanceof EntityParasiteBase) {
               if (this.getTarget() == mob) {
                  this.setTarget((LivingEntity) null);
                  return false;
               }
            } else if (mob != this && this.canSee(mob) && this.doHurtTarget(mob)) {
               flag = true;
            }
         }
         return flag;
      }
   }

   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason,
         @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (SRPConfig.variantChance > this.random.nextDouble()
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
   public float getAttackTimer() {
      return this.attackTimer;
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
      } else if (id == 12) {
         this.up = true;
         this.attackTimer = 0.0F;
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
         return this.skillEnraged;
      }
      return super.getFinished(attID);
   }

   @Override
   public void setFinished(byte attID, boolean in) {
      if (attID == 1) {
         this.skillEnraged = in;
         return;
      }
      super.setFinished(attID, in);
   }

   @Override
   public void doSpecialSkill(byte id) {
      if (id == 1) {
         this.smash();
         return;
      }
      super.doSpecialSkill(id);
   }

   private void smash() {
      if (!this.onGround) {
         this.skillEnraged = true;
         this.setParasiteStatus(0);
         this.border = 0;
      } else {
         if (this.border == 2) {
            float v = this.random.nextFloat() * 0.4F + 1.0F;
            this.playSound(SRPSounds.ATTACKBANO.get(), 4.0F, v);
         }

         if (this.border < 20) {
            this.level.broadcastEntityEvent(this, (byte)100);
            this.setParasiteStatus(25);
            this.getNavigation().stop();
            this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 110, 100, false, false));
         }

         ++this.border;
         if (this.border >= 20) {
            this.setParasiteStatus(3);
            if (this.border == 0) {
               this.playSound(SRPSounds.SWIPE.get(), 5.0F, 1.0F);
            }

            if (this.border % 7 == 0) {
               this.playSound(SRPSounds.SWIPE.get(), 5.0F, 1.0F);
            }

            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)7.0F, (double)3.0F, (double)7.0F);

            for(LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
               if (mob != this && !(mob instanceof EntityParasiteBase) && this.canSee(mob)) {
                  this.doHurtTarget(mob);
                  mob.knockback(mob, 2.0F, mob.getX() - this.getX(), mob.getZ() - this.getZ());
               }
            }
         }

         if (this.border > 100) {
            this.skillEnraged = true;
            this.setParasiteStatus(0);
            this.border = 0;
         }

      }
   }
}