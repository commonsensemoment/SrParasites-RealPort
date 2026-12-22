package com.example.scapeandrunparasites.entity.monster.pure.preeminent;

import com.example.scapeandrunparasites.block.IMetaName;
import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeRangeSwitch;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackProjectile;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackRangedStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvadeDash;
import com.example.scapeandrunparasites.entity.ai.EntityAIFlightAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanColony;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPreeminent;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileHomming;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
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
import net.minecraft.entity.player.ServerPlayerEntity;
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
import net.minecraftforge.event.ForgeEventFactory;

public class EntityPheon extends EntityPPreeminent implements EntityCanColony, EntityBodyParts, IRangedAttackMob, EntityCutomAttack, EntityCanShoot {
   private EntityBody head;
   private EntityBody middle;

   public EntityPheon(EntityType<? extends EntityPheon> type, World worldIn) {
      super(type, worldIn);
      this.noCulling = true;
      this.type = 63;
      this.borderOrb = -1;
      this.maxUpStep = 1.0F;
      this.head = new EntityBody(this, 2.0F, 7.3F, 1.0F, -2.5F, 0.0F, -1, 1, false, 0.2F);
      this.middle = new EntityBody(this, 1.9F, 3.5F, 1.0F, 0.0F, 3.7F, 1, 2, false, 0.2F);
   }

   public EntityPheon(World worldIn) {
      this(SRPEntities.PHEON.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 87;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.15));
      this.goalSelector.addGoal(6, new EntityAIAttackMeleeRangeSwitch(this, 10.0F));
      this.goalSelector.addGoal(2, new EntityAIAttackMeleeStatusAOE(this, (double)1.0F, false, (double)100.0F, (double)5.0F));
      this.goalSelector.addGoal(4, new EntityAIAttackRangedStatus(this, (double)1.0F, 40, 40.0F, false));
      this.goalSelector.addGoal(6, new EntityAIAttackProjectile(this, 60, 10, 3));
      this.goalSelector.addGoal(3, new EntityAIFlightAttack(this, SRPConfig.preeminentFollow, true, 3));
      this.goalSelector.addGoal(2, new EntityAIEvadeDash(this, 40, 2, 4, (double)5.0F, 100));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
            .add(Attributes.MAX_HEALTH, SRPAttributes.PHEON_HEALTH)
            .add(Attributes.ARMOR, SRPAttributes.PHEON_ARMOR)
            .add(Attributes.MOVEMENT_SPEED, 0.283D)
            .add(Attributes.ATTACK_DAMAGE, SRPAttributes.PHEON_ATTACK_DAMAGE)
            .add(Attributes.FOLLOW_RANGE, SRPConfig.preeminentFollow)
            .add(Attributes.KNOCKBACK_RESISTANCE, 2.0D);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      this.head.tick();
      this.middle.tick();
   }

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
   }

   @Override
   public void startSeenByPlayer(ServerPlayerEntity player) {
   }

   @Override
   public void stopSeenByPlayer(ServerPlayerEntity player) {
      super.stopSeenByPlayer(player);
   }

   @Override
   public void performRangedAttack(LivingEntity target, float distanceFactor) {
   }

   @Override
   public boolean attackEntityAsMobAOE(Entity entityIn) {
      AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entityIn.getX(), entityIn.getY(), entityIn.getZ(),
            entityIn.getX() + 1.0D, entityIn.getY() + 1.0D, entityIn.getZ() + 1.0D)).inflate(5.0D, 2.0D, 5.0D);
      List<LivingEntity> moblist = this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);
      if (moblist.size() > 4) {
         axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D,
               this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(5.0D, 3.0D, 5.0D);
         moblist = this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);
         float luck = (float) (SRPAttributes.TERLA_ATTACK_DAMAGE * 2.0D);

         for (LivingEntity mob : moblist) {
            if (mob != null && !(mob instanceof EntityParasiteBase) && mob != this) {
               EntityDamage damage = new EntityDamage(this.level, mob.getX(), mob.getY(), mob.getZ(), 0.0F, this, luck,
                     false, 3.0F);
               this.level.addFreshEntity(damage);
            }
         }

         return true;
      } else {
         for (LivingEntity mob : moblist) {
            if (mob != null && !(mob instanceof EntityParasiteBase)) {
               this.doHurtTarget(mob);
            }
         }

         return !moblist.isEmpty();
      }
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      boolean flag = super.hurt(source, amount);
      if (flag) {
      }

      return flag;
   }

   @Override
   public boolean attackEntityBodyFrom(DamageSource source, float amount, int id, boolean notify) {
      boolean flag = this.hurt(source, amount);
      return flag;
   }

   @Override
   public void setBodyPartDead(int id) {
   }

   @Override
   public int getMaxSpawnClusterSize() {
      return 3;
   }

   @Override
   public boolean canBeAffected(EffectInstance potioneffectIn) {
      return potioneffectIn.getEffect() == Effects.POISON ? false : super.canBeAffected(potioneffectIn);
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 4.7F;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SRPSounds.MOBSILENCE.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get()
            : SRPSounds.MOBSILENCE.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.MOBSILENCE.get();
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.pheonOrbEffects, mobs);
      }

      return flag;
   }

   @Override
   protected float getSoundVolume() {
      return 5.0F;
   }

   @Override
   public void remove() {
      if (this.head != null) {
         this.head.remove();
      }

      if (this.middle != null) {
         this.middle.remove();
      }

      super.remove();
   }

   @Nullable
   @Override
   public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason,
         @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
      ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (SRPConfig.variantChance > this.random.nextDouble()
            || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant) {
         switch (this.random.nextInt(1)) {
            case 0:
               this.setSkin(1);
               this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(SRPAttributes.PHEON_HEALTH * 0.5D);
               this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(SRPAttributes.PHEON_ATTACK_DAMAGE * 1.5D);
               this.setHealth((float) this.getAttribute(Attributes.MAX_HEALTH).getBaseValue());
               break;
         }
      }

      return floo;
   }

   @Override
   public Entity getProj(double accelX, double accelY, double accelZ) {
      this.playSound(SRPSounds.DORPA_RANGE.get(), 2.0F, 1.0F);
      Vector3d vec3d = this.getViewVector(1.0F);
      EntityProjectileHomming entitylargefireball = new EntityProjectileHomming(this.level, this, this.getTarget(),
            SRPAttributes.ORONCO_ATTACK_DAMAGE);
      entitylargefireball.setPos(this.getX() + vec3d.x, this.getY() + (double) this.getEyeHeight() - 0.2D,
            this.getZ() + vec3d.z);
      return entitylargefireball;
   }

   @Override
   public void playProjSound() {
   }

   public void skillBreakBlocks() {
      if (this.getBlockH() != 0.0F) {
         int blocksbroke = 0;
         int i1 = MathHelper.floor(this.getY() + 0.1);
         double l1 = this.getX();
         double i2 = this.getZ();
         boolean flag = false;
         int Brangeatm = this.BGrange;
         int offsetT = 0;
         if (this.getTarget() != null) {
            LivingEntity target = this.getTarget();
            if (target.distanceToSqr(this.getX(), target.getY(), this.getZ()) < (double)9.0F) {
               if (target.getY() - this.getY() < (double)-1.0F) {
                  offsetT -= 2;
                  if (!this.onGround) {
                     --offsetT;
                  }
               } else if (target.getY() - this.getY() > (double)2.0F) {
                  ++offsetT;
                  this.BGrange = 0;
               }
            }
         }

         for(int k2 = -1 * this.BGrange; k2 <= 1 * this.BGrange; ++k2) {
            for(int l2 = -1 * this.BGrange; l2 <= 1 * this.BGrange; ++l2) {
               for(int j = 1 + offsetT; j <= 8 + offsetT; ++j) {
                  double i3 = l1 + (double)k2;
                  double k = (double)(i1 + j);
                  double l = i2 + (double)l2;
                  BlockPos blockpos = new BlockPos(i3, k, l);
                  BlockState iblockstate = this.level.getBlockState(blockpos);
                  Block block = iblockstate.getBlock();
                  float bHard = iblockstate.getDestroySpeed(this.level, blockpos);
                  if (bHard <= this.getBlockH() && bHard >= 0.0F && (!(block instanceof IMetaName) || block == SRPBlocks.ParasiteCanister.get()) && block != SRPBlocks.BiomeHeart.get() && block != SRPBlocks.ColonyHeart.get() && block != SRPBlocks.ParasiteRubbleDense.get() && block != SRPBlocks.ParasiteCanisterActive.get()) {
                     String name = block.getRegistryName().toString();
                     if (!this.blockException(name) && block != Blocks.AIR && block.canEntityDestroy(iblockstate, this.level, blockpos, this) && ForgeEventFactory.onEntityDestroyBlock(this, blockpos, iblockstate)) {
                        if (!SRPConfig.cystActive) {
                           this.destroyBlockPos(blockpos, SRPConfig.doTileDrops);
                        } else {
                           int meta = block.getValue(iblockstate);
                           flag = this.destroyBlockPos(blockpos, false) || flag;
                           if (SRPConfig.doTileDrops) {
                              this.addToBlockInv(name + ";" + meta);
                           }
                        }

                        ++blocksbroke;
                     }
                  }
               }
            }
         }

         this.BGrange = Brangeatm;
         this.SkillBGflag = true;
      }
   }

   public boolean onlySpawnInside() {
      return false;
   }
}