package com.example.scapeandrunparasites.entity.monster.ancient;

import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeRangeSwitch;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackRangedStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAncient;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileHomming;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.BossInfo;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerBossInfo;

public class EntityDharma extends EntityPAncient implements EntityBodyParts, IRangedAttackMob, EntityCutomAttack {
   private EntityBody head;
   private EntityBody middle;
   private final ServerBossInfo bossInfo = (ServerBossInfo) (new ServerBossInfo(this.getDisplayName(), BossInfo.Color.RED, BossInfo.Overlay.PROGRESS)).setDarkenScreen(false);

   public EntityDharma(EntityType<? extends EntityDharma> type, World worldIn) {
      super(type, worldIn);
      this.goalSelector.removeGoal(this.folow);
      this.noCulling = true;
      this.type = 63;
      this.borderOrb = -1;
      this.head = new EntityBody(this, 2.4F, 7.5F, 1.0F, -3.0F, 0.0F, -1, 1, false, 0.2F);
      this.middle = new EntityBody(this, 2.4F, 4.5F, 1.0F, 0.0F, 3.0F, 1, 2, false, 0.2F);
   }

   public EntityDharma(World worldIn) {
      this(SRPEntities.DHARMA.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 0;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new SwimGoal(this));
      this.goalSelector.addGoal(6, new EntityAIAttackMeleeRangeSwitch(this, 10.0F));
      this.goalSelector.addGoal(2, new EntityAIAttackMeleeStatusAOE(this, (double)1.0F, false, (double)100.0F, (double)5.0F));
      this.goalSelector.addGoal(4, new EntityAIAttackRangedStatus(this, (double)1.0F, 80, 40.0F, false));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.TERLA_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.TERLA_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, (double) 0.23F)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.TERLA_ATTACK_DAMAGE)
              .add(Attributes.FOLLOW_RANGE, SRPConfig.ancientFollow)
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
      this.bossInfo.setPercent(this.getHealth() / this.getMaxHealth());
   }

   @Override
   public void setCustomName(@Nullable ITextComponent name) {
      super.setCustomName(name);
      this.bossInfo.setName(this.getDisplayName());
   }

   @Override
   public void startSeenByPlayer(ServerPlayerEntity player) {
   }

   @Override
   public void stopSeenByPlayer(ServerPlayerEntity player) {
      super.stopSeenByPlayer(player);
      this.bossInfo.removePlayer(player);
   }

   @Override
   public void performRangedAttack(LivingEntity target, float distanceFactor) {
      Vector3d vec3d = this.getViewVector(1.0F);
      double var10000 = target.getX() - (this.getX() + vec3d.x);
      var10000 = target.getBoundingBox().minY + (double) (target.getBbHeight() / 2.0F) - (0.5D + this.getY() + (double) (this.getBbHeight() / 2.0F));
      var10000 = target.getZ() - (this.getZ() + vec3d.z);
      this.playSound(SRPSounds.EMANA_SHOOTING.get(), 2.0F, 1.0F);
      var10000 = target.getBoundingBox().minY + (double) (target.getBbHeight() / 4.0F) - (1.0D + this.getY() + (double) (this.getBbHeight() / 2.0F));
      EntityProjectileHomming entitylargefireball = new EntityProjectileHomming(this.level, this, target, SRPAttributes.ORONCO_ATTACK_DAMAGE);
      entitylargefireball.setPos(this.getX() + vec3d.x, this.getY() + (double) this.getEyeHeight() - 0.2D, this.getZ() + vec3d.z);
      this.level.addFreshEntity(entitylargefireball);
   }

   @Override
   public boolean attackEntityAsMobAOE(Entity entityIn) {
      AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entityIn.getX(), entityIn.getY(), entityIn.getZ(), entityIn.getX() + 1.0D, entityIn.getY() + 1.0D, entityIn.getZ() + 1.0D)).inflate(5.0D, 2.0D, 5.0D);
      List<LivingEntity> moblist = this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);
      if (moblist.size() > 4) {
         axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(5.0D, 3.0D, 5.0D);
         moblist = this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);
         float luck = (float) (SRPAttributes.TERLA_ATTACK_DAMAGE * 2.0D);

         for (LivingEntity mob : moblist) {
            if (mob != null && !(mob instanceof EntityParasiteBase) && mob != this) {
               EntityDamage damage = new EntityDamage(this.level, mob.getX(), mob.getY(), mob.getZ(), 0.0F, this, luck, false, 3.0F);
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
      if (flag && source.getEntity() instanceof ServerPlayerEntity) {
         this.bossInfo.addPlayer((ServerPlayerEntity)source.getEntity());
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
      return SRPSounds.MOBSILENCE.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.MOBSILENCE.get();
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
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
}
