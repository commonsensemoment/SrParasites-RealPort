package com.example.scapeandrunparasites.entity.monster.infected;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackProjectile;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanShoot;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileWebball;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityDorpa extends EntityPInfected implements EntityCanShoot {
    public EntityDorpa(EntityType<? extends EntityDorpa> type, World worldIn) {
        super(type, worldIn);
        this.maxUpStep = 1.0F;
        this.canModRender = 1;
        this.type = 14;
        this.killcount = -10.0D;
    }

    public EntityDorpa(World worldIn) {
        this(SRPEntities.DORPA.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 2;
    }

    @Override
    public int canSpawnByIDData() {
        return 0;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.5D, false, 0.0D));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
        this.goalSelector.addGoal(6, new EntityAIAttackProjectile(this, 60, 15, 3));
        this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 1, 16));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityPInfected.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.DORPA_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.DORPA_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.DORPA_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.DORPA_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.infectedFollow);
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, net.minecraft.entity.EntitySize sizeIn) {
        return 1.75F;
    }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      if (this.getSkin() == 1) {
         boolean flag = super.doHurtTarget(entityIn);
         if (flag && entityIn instanceof LivingEntity) {
            ((LivingEntity)entityIn).addEffect(new EffectInstance(Effects.POISON, 40));
         }

         return flag;
      } else {
         return super.doHurtTarget(entityIn);
      }
   }

    @Override
    protected void selfExplode() {
        super.selfExplode();
      ParasiteSummon.spawnM(this, new String[]{SRPConfigMobs.dorpamob}, 0, false, this.getCustomName());
    }

    @Override
    protected void spawnGore() {
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void spawnEffectsGore() {
        for (int i = 0; 60 >= i; ++i) {
            if (i % 5 == 0) {
                this.spawnParticles(SRPEnumParticle.GCLOUD, 0, 0, 127);
            }
            if (i % 5 == 0) {
                this.spawnParticles(SRPEnumParticle.GSPLASH, 1, -1, -1);
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INFECTEDSPIDER_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.INFECTEDSPIDER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.INFECTEDSPIDER_DEATH.get();
    }

    protected SoundEvent getStepSound() {
        return SRPSounds.INFECTEDSPIDER_STEP.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
    }

    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
        if (this.random.nextInt(3) == 0) {
            this.setSkin(1);
            ModifiableAttributeInstance hpAttr = this.getAttribute(Attributes.MAX_HEALTH);
            if (hpAttr != null) {
                hpAttr.setBaseValue(SRPAttributes.DORPA_HEALTH * 0.5D);
            }
            ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
            if (dmgAttr != null) {
                dmgAttr.setBaseValue(SRPAttributes.DORPA_ATTACK_DAMAGE * 1.25D);
            }
            this.setHealth(this.getMaxHealth());
        }
        return floo;
    }

    @Override
    public Entity getProj(double accelX, double accelY, double accelZ) {
        this.playSound(SRPSounds.DORPA_RANGE.get(), 2.0F, 1.0F);
        LivingEntity entitylivingbase = this.getTarget();
        if (entitylivingbase != null) {
            accelY = entitylivingbase.getBoundingBox().minY + (double) (entitylivingbase.getBbHeight() / 3.0F) - (1.0D + this.getY() + (double) (this.getBbHeight() / 2.0F));
        }
        return new EntityProjectileWebball(this.level, this, accelX, accelY, accelZ);
    }

    @Override
    public void playProjSound() {
    }
}
