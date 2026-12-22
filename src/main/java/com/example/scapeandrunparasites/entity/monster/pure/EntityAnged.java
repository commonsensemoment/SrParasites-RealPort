package com.example.scapeandrunparasites.entity.monster.pure;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeRangeSwitch;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackRangedStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPure;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityTendril;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileAngedball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.SRPPacketEntityBodyDead;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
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
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.PacketDistributor;

public class EntityAnged extends EntityPPure implements IRangedAttackMob, EntityBodyParts {
   private EntityBody leftTendril;
   private EntityBody rightTendril;
   private float leftTendrilHealth;
   private float rightTendrilHealth;

   public EntityAnged(EntityType<? extends EntityAnged> type, World worldIn) {
      super(type, worldIn);
      this.type = 51;
      this.maxUpStep = 1.0F;
      this.leftTendril = new EntityBody(this, 0.7F, 0.9F, 1.0F, 1.1F, 2.3F, 1, 1, true);
      this.rightTendril = new EntityBody(this, 0.7F, 0.9F, 1.0F, 1.1F, 2.3F, -1, 2, true);
      this.leftTendrilHealth = (float)((double)this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.rightTendrilHealth = (float)((double)this.getMaxHealth() * SRPConfig.tendrilHealth);
   }

   public EntityAnged(World worldIn) {
      this(SRPEntities.ANGED.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 25;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new SwimGoal(this));
      this.goalSelector.addGoal(6, new EntityAIAttackMeleeRangeSwitch(this, 5.0F));
      this.goalSelector.addGoal(2, new EntityAIAttackMeleeStatus(this, (double)1.5F, false, (double)0.0F));
      this.goalSelector.addGoal(4, new EntityAIAttackRangedStatus(this, (double)1.5F, 20, (float)SRPConfig.pureFollow / 2.0F, false));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.ANGED_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.ANGED_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.2D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.ANGED_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.ANGED_KD_RESISTANCE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.pureFollow);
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

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 3.0F;
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag && entityIn instanceof LivingEntity) {
         ((LivingEntity)entityIn).knockback(entityIn, 1.0F, this.getX() - entityIn.getX(), this.getZ() - entityIn.getZ());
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
                  tendril.setSkin(6);
                  tendril.copyPosition(this.leftTendril);
                  this.level.addFreshEntity(tendril);
                  this.leftTendril.remove();
                  this.level.broadcastEntityEvent(this, (byte)11);
                  this.cutResistances(SRPConfig.purePointDamCap / 2);
                  SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketEntityBodyDead(this.getId(), id));
               }
            } else if (this.rightTendril.getId() == id) {
               this.rightTendrilHealth -= amount;
               if (this.rightTendrilHealth <= 0.0F) {
                  EntityTendril tendril = new EntityTendril(this.level);
                  tendril.setSkin(6);
                  tendril.copyPosition(this.rightTendril);
                  this.level.addFreshEntity(tendril);
                  this.rightTendril.remove();
                  this.level.broadcastEntityEvent(this, (byte)22);
                  this.cutResistances(SRPConfig.purePointDamCap / 2);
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
   protected SoundEvent getAmbientSound() {
      return SRPSounds.ANGED_GROWL.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ANGED_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.ANGED_DEATH.get();
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.angedOrbEffects, mobs);
      }

      return flag;
   }

   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason, @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (this.random.nextDouble() < SRPConfig.variantChance || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
         switch (this.random.nextInt(1)) {
            case 0:
               this.setSkin(7);
               break;
         }
      }

      return floo;
   }

   @Override
   public void performRangedAttack(LivingEntity target, float distanceFactor) {
      Vector3d vec3d = this.getViewVector(1.0F);
      double d2 = target.getX() - (this.getX() + vec3d.x);
      double var10000 = target.getBoundingBox().minY + (double)(target.getBbHeight() / 2.0F) - (0.5D + this.getY() + (double)(this.getBbHeight() / 2.0F));
      double d4 = target.getZ() - (this.getZ() + vec3d.z);
      this.playSound(SRPSounds.EMANA_SHOOTING.get(), 2.0F, 1.0F);
      double d3 = target.getBoundingBox().minY + (double)(target.getBbHeight() / 4.0F) - (1.0D + this.getY() + (double)(this.getBbHeight() / 2.0F));
      EntityProjectileAngedball entitylargefireball = new EntityProjectileAngedball(this.level, this, d2, d3, d4);
      entitylargefireball.setPos(this.getX() + vec3d.x, this.getY() + (double)this.getEyeHeight() - 0.2D, this.getZ() + vec3d.z);
      this.level.addFreshEntity(entitylargefireball);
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
            this.level.broadcastEntityEvent(this, (byte)11);
         }
      }

      if (compound.contains("parasiterightTendril", 99)) {
         this.rightTendrilHealth = compound.getFloat("parasiterightTendril");
         if (this.rightTendrilHealth <= 0.0F) {
            this.level.broadcastEntityEvent(this, (byte)22);
         }
      }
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
      } else {
         super.handleEntityEvent(id);
      }
   }
}