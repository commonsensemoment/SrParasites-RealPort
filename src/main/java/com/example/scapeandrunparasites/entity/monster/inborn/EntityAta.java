package com.example.scapeandrunparasites.entity.monster.inborn;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.ClimberPathNavigator;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.PacketDistributor;

public class EntityAta extends EntityParasiteBase {
    private static final DataParameter<Byte> DATA_FLAGS_ID = EntityDataManager.defineId(EntityAta.class, DataSerializers.BYTE);
    private int lifespan = 0;

   public EntityAta(EntityType<? extends EntityAta> type, World worldIn) {
      super(type, worldIn);
      this.type = 5;
      this.lifespan = 0;
      this.goalSelector.removeGoal(this.folow);
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, true, false, (Predicate)null, SRPConfig.pureSneakPen, SRPConfig.pureInviPen));
      if (SRPConfig.mobattacking) {
         this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, true, false, new Predicate<MobEntity>() {
            public boolean apply(@Nullable MobEntity entity) {
               return !(entity instanceof WaterMobEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
            }
         }, SRPConfig.pureSneakPen, SRPConfig.pureInviPen));
      }

      this.attackSpeedT = 6;
   }

    public EntityAta(World worldIn) {
        this(SRPEntities.ATA.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 91;
    }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new EntityAISkill(this, 20, 100, 5, true, 14));
      this.setskillLeapValues(0.4F, (double)1.0F, 0);
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, false, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.12));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)-1.0F));
      this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.4F));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
   }

    @Override
    public void aiStep() {
        super.aiStep();
        ++this.lifespan;
        if (this.lifespan > 1200 && !this.level.isClientSide) {
            SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte) 11));
            this.remove();
        }
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.ATA_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.ATA_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.34559D)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.ATA_ATTACK_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.ATA_KD_RESISTANCE)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      return false;
   }

    @Override
    protected void doPush(Entity entityIn) {
        super.doPush(entityIn);
        if (!this.level.isClientSide && entityIn == this.getTarget() && entityIn instanceof LivingEntity) {
            LivingEntity target = (LivingEntity) entityIn;
            ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
            float dmg = dmgAttr != null ? (float) dmgAttr.getValue() : 1.0F;
            if (target.getMaxHealth() * SRPConfigSystems.hijackHealth >= target.getHealth()) {
                if (!ParasiteEventEntity.convertEntityFeral(target, target.getPersistentData(), true, SRPConfigSystems.COTHVictimParasite) && !ParasiteEventEntity.hijackEntity(target, SRPConfigSystems.HIJACKVictimParasite)) {
                    target.hurt(DamageSource.mobAttack(this), dmg);
                    SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte) 10));
                } else {
                    SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte) 11));
                    SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte) 11));
                }
            } else {
                target.hurt(DamageSource.mobAttack(this), dmg);
                SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte) 10));
            }
         this.playSound(SRPSounds.BUTHOL_BOOM.get(), 0.3F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);

            SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte) 10));
            SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte) 10));
            SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte) 10));
            SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), target, 120, 2);
            this.remove();
        }
    }

    @Override
    protected void tickDeath() {
        if (!this.level.isClientSide) {
            SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), 0.5F, 0.5F, (byte) 10));
        }
        this.remove();
    }

    @Override
    public void killed(net.minecraft.world.server.ServerWorld world, LivingEntity entityLivingIn) {
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        if (distance >= 60.0F) {
            return super.causeFallDamage(distance, damageMultiplier);
        }
        return false;
    }

    @Override
    public double getPassengersRidingOffset() {
        return (double) (this.getBbHeight() * 0.5F);
    }

    @Override
    protected PathNavigator createNavigation(World worldIn) {
        return new ClimberPathNavigator(this, worldIn);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_FLAGS_ID, (byte) 0);
    }

    @Override
    public boolean onClimbable() {
        return this.isBesideClimbableBlock();
    }

    public boolean isBesideClimbableBlock() {
        return (this.entityData.get(DATA_FLAGS_ID) & 1) != 0;
    }

    public void setBesideClimbableBlock(boolean climbing) {
        byte b0 = this.entityData.get(DATA_FLAGS_ID);
        if (this.getTarget() != null) {
            if (!this.canSee(this.getTarget())) {
                if (100.0D > this.distanceToSqr(this.getTarget())) {
                    b0 = (byte) (b0 & -2);
                    this.entityData.set(DATA_FLAGS_ID, b0);
                    return;
                }
            } else if (this.getY() > this.getTarget().getY() + 1.0D) {
                b0 = (byte) (b0 & -2);
                this.entityData.set(DATA_FLAGS_ID, b0);
                return;
            }
        }

        if (climbing) {
            b0 = (byte) (b0 | 1);
        } else {
            b0 = (byte) (b0 & -2);
        }
        this.entityData.set(DATA_FLAGS_ID, b0);
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, net.minecraft.entity.EntitySize sizeIn) {
        return 0.8F;
    }

   protected boolean onDeathDislo(DamageSource cause) {
      return false;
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
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(this.getStepSound(), this.getSoundVolume(), this.getVoicePitch());
    }
    protected SoundEvent getStepSound() {
        return SRPSounds.SMALL_STEPS.get();
    }
}