package com.example.scapeandrunparasites.entity.monster.inborn;

import com.example.scapeandrunparasites.block.BlockInfestedRemain;
import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackSwell;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityGothol extends EntityParasiteBase {
    public EntityGothol(EntityType<? extends EntityGothol> type, World worldIn) {
        super(type, worldIn);
        this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, true, false, (Predicate<LivingEntity>) null, SRPConfig.adaptedSneakPen, SRPConfig.adaptedInviPen));
        if (SRPConfig.mobattacking) {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, true, false, new Predicate<LivingEntity>() {
                @Override
                public boolean test(@Nullable LivingEntity entity) {
                    return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                }
            }, SRPConfig.adaptedSneakPen, SRPConfig.adaptedInviPen));
        }

        this.xpReward = SRPAttributes.XP_PRIMITIVE;
        this.fuseTime = 70;
        this.type = 41;
        this.killcount = -10.0D;
    }

    public EntityGothol(World worldIn) {
        this(SRPEntities.GOTHOL.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 304;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, new EntityAIAttackSwell(this));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.1D, false));
        this.goalSelector.addGoal(6, new LookRandomlyGoal(this));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.GOTHOL_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.GOTHOL_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.GOTHOL_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.GOTHOL_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.CARRIER_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.CARRIER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.CARRIER_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putShort("Fuse", (short) this.fuseTime);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("Fuse", 99)) {
            this.fuseTime = compound.getShort("Fuse");
        }
    }

    @Override
    public void tick() {
        if (this.isAlive()) {
            this.lastActiveTime = this.timeSinceIgnited;
            if ((double) this.getMaxHealth() * 0.05D > (double) this.getHealth()) {
                this.setSelfeState(1);
            }
            this.dyingBurst(false, 2);
        }
        super.tick();
    }

    @Override
    protected void tickDeath() {
        if (this.isOnFire()) {
            super.tickDeath();
        } else {
            this.setSelfeState(1);
            this.dyingBurst(true, 2);
        }
    }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      return true;
   }

    @Override
    protected void selfExplode() {
        if (!this.level.isClientSide) {
            double i1 = (double) MathHelper.floor(this.getY() + 0.1D);
            double l1 = this.getX();
            double i2 = this.getZ();
            int range = 3;

            for (int k2 = -1 * range; 1 * range >= k2; ++k2) {
                for (int l2 = -1 * range; 1 * range >= l2; ++l2) {
                    double i3 = l1 + (double) k2;
                    double l = i2 + (double) l2;
                    BlockPos blockpos = new BlockPos(i3, i1, l);
                    blockpos = ParasiteEventEntity.getFloor(this.level, blockpos, 3);
                    if (blockpos != null && this.level.random.nextInt(2) == 0) {
                        this.level.setBlockAndUpdate(blockpos, SRPBlocks.InfestRemain.get().defaultBlockState());
                    }
                }
            }
        }

        boolean flag = ForgeEventFactory.getMobGriefingEvent(this.level, this) && SRPConfigMobs.gotholGriefing;
        ParasiteEventEntity.createExplosion(this.level, this, this.getX(), this.getY(), this.getZ(), 4.0F, flag);
        if (!this.level.isClientSide) {
            if (this.getSkin() == 1) {
                AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(11.0D);
                ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
                float dmg = dmgAttr != null ? (float) dmgAttr.getValue() : 1.0F;

                for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                    if (!(mob instanceof EntityParasiteBase)) {
                        mob.hurt(DamageSource.MAGIC, dmg);
                        SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), mob, 400, 4);
                     mob.addEffect(new EffectInstance(SRPPotions.VOMIT_E, 500, 0, false, true));
                    }
                }

                this.playSound(SRPSounds.RATHOL_BOOM.get(), 2.0F, 1.0F);
                this.dead = true;
                this.remove();
                this.spawnLingeringCloud();
            } else {
                AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(7.0D);

                for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                    if (!(mob instanceof EntityParasiteBase)) {
                        SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), mob, 400, 2);
                     mob.addEffect(new EffectInstance(SRPPotions.VOMIT_E, 500, 0, false, true));
                    }
                }

                this.playSound(SRPSounds.RATHOL_BOOM.get(), 2.0F, 1.0F);
                this.dead = true;
                this.remove();
                this.spawnLingeringCloud();
               ParasiteSummon.spawnM(this, SRPConfigMobs.gotholMobs, 0, false, this.getCustomName());
            }
        }
    }

    private void spawnLingeringCloud() {
        EntityToxicCloud entityareaeffectcloud = new EntityToxicCloud(this.level, this.getX(), this.getY(), this.getZ());
        if (this.getSkin() == 1) {
            entityareaeffectcloud.setRadius(this.orbHeight * 2.5F, 0.5F);
            entityareaeffectcloud.setWaitTime(4);
            entityareaeffectcloud.setDuration(entityareaeffectcloud.getDuration() * 2);
            entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float) entityareaeffectcloud.getDuration());
            entityareaeffectcloud.addEffect(new EffectInstance(Effects.POISON, 300, 2));
            entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 2, false, false));
            entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.VIRA_E.get(), 3600, 2, false, false));
        } else {
            entityareaeffectcloud.setRadius(this.orbHeight * 2.5F, 0.5F);
            entityareaeffectcloud.setWaitTime(10);
            entityareaeffectcloud.setDuration(entityareaeffectcloud.getDuration() * 2);
            entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float) entityareaeffectcloud.getDuration());
            entityareaeffectcloud.addEffect(new EffectInstance(Effects.POISON, 300, 0));
            entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
            entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.VIRA_E.get(), 3600, 0, false, false));
        }
        this.level.addFreshEntity(entityareaeffectcloud);
    }
    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
        if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant) {
            ModifiableAttributeInstance speedAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speedAttr != null) {
                speedAttr.setBaseValue(0.3D);
            }
            this.setSkin(1);
        }
        return floo;
    }
}