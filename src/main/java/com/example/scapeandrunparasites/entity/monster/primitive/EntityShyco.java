package com.example.scapeandrunparasites.entity.monster.primitive;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityWaveShock;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityShycoAdapted;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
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
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityShyco extends EntityPPrimitive implements EntityCutomAttack {
    private float attackTimer;
    private boolean up;
    private double extraDamage;
    private double currentDamage;
    private double hpLeft;
    private int border;
    private boolean skillshockwave;

    public EntityShyco(EntityType<? extends EntityShyco> type, World worldIn) {
        super(type, worldIn);
        ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
        this.extraDamage = dmgAttr != null ? dmgAttr.getBaseValue() : SRPAttributes.SHYCO_ATTACK_DAMAGE;
    }

    public EntityShyco(World worldIn) {
        this(SRPEntities.SHYCO.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 1;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.095D));
        this.goalSelector.addGoal(2, new EntityAISkill(this, 100, (int) (SRPConfig.primitiveFollow * 0.7D), 2, false, 1));
        this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, 1.5D, 3, 20, 0));
        this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatusAOE(this, 1.3D, false, 8.0D, 2.5D));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
        this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 2, 16));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.SHYCO_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.SHYCO_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.SHYCO_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.SHYCO_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
    }

   private void maybeLaunchTarget(Entity target) {
      if (!this.level.isClientSide && target instanceof LivingEntity) {
         if (!(this.getRandom().nextFloat() >= 0.1F)) {
            boolean isPlayer = target instanceof PlayerEntity;
            double BASE_Y = 1.05;
            double VERT = isPlayer ? 0.525 : 1.05;
            double HORIZ = 0.4;
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len < 1.0E-4) {
               dx = this.getRandom().nextDouble() - (double)0.5F;
               dz = this.getRandom().nextDouble() - (double)0.5F;
               len = Math.sqrt(dx * dx + dz * dz);
            }

            dx /= len;
            dz /= len;
            target.push(dx * 0.4, VERT, dz * 0.4);
            target.hurtMarked = true;
         }
      }
   }

   public void aiStep() {
      super.aiStep();
      if (this.up) {
         this.attackTimer = (float)((double)this.attackTimer + 0.3);
         if ((double)this.attackTimer > (double)2.0F) {
            this.up = false;
         }
      } else {
         this.attackTimer = (float)((double)this.attackTimer - 0.15);
      }

      if (this.random.nextDouble() < this.hpLeft && this.level.isClientSide) {
         this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 106, 0);
      }

      if (!this.level.isClientSide && this.tickCount % 20 == 0 && this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
         ParasiteEventEntity.spawnNext(this, new EntityShycoAdapted(this.level), true, true);
      }

   }

    @Override
    protected void doPush(Entity entityIn) {
        super.doPush(entityIn);
        if (!this.level.isClientSide && entityIn instanceof LivingEntity && !(entityIn instanceof EntityParasiteBase) && this.getSkin() == 5) {
            SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity) entityIn, 40, 0);
        }
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 2.7F;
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
                ParasiteEventEntity.spawnNext(this, new EntityLesh(this.level), true, false);
            }
        }
    }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      boolean flag = super.hurt(source, amount);
      if (flag) {
         this.currentDamage = this.extraDamage * ((double)1.0F - (double)(this.getHealth() / this.getMaxHealth()) * SRPAttributes.SHYCO_I_DAMAGE);
      }

      this.hpLeft = (double)(1.0F - this.getHealth() / this.getMaxHealth());
      return flag;
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
         if (entityIn instanceof LivingEntity) {
            entityIn.hurt(DamageSource.mobAttack(this), (float)this.currentDamage);
            switch (this.getSkin()) {
               case 5:
                  SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity)entityIn, 40, 0);
                  break;
               case 6:
                  SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity)entityIn, 40, 0);
            }
         }

         this.maybeLaunchTarget(entityIn);
      }

      this.hpLeft = (double)(1.0F - this.getHealth() / this.getMaxHealth());
      return flag;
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
            this.playSound(SRPSounds.SWIPE.get(), 2.0F, 1.0F);
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entityIn.getX(), entityIn.getY(), entityIn.getZ(), entityIn.getX() + 1.0D, entityIn.getY() + 1.0D, entityIn.getZ() + 1.0D)).inflate(1.5D);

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

    @Override
    public void killed(ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
        this.particleStatus((byte) 5);
        if (!this.level.isClientSide && this.killcount > SRPConfig.adaptedKills && this.isAlive() && ParasiteEventEntity.canSpawnNext) {
            ParasiteEventEntity.spawnNext(this, new EntityShycoAdapted(this.level), true, true);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.SHYCO_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.SHYCO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.SHYCO_DEATH.get();
    }

    @Override
    public boolean scaryOrbEffect(LivingEntity in, int mobs) {
        boolean flag = super.scaryOrbEffect(in, mobs);
        if (flag) {
            ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.shycoOrbEffects, mobs);
        }
        return flag;
    }
    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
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
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(SRPSounds.MONSTER_STEP.get(), 0.15F, 1.0F);
    }
    @OnlyIn(Dist.CLIENT)
    public float getAttackTimer() {
        return this.attackTimer;
    }
    @OnlyIn(Dist.CLIENT)
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 12) {
            this.up = true;
            this.attackTimer = 0.0F;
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
            return this.skillshockwave;
        }
        return super.getFinished(attID);
    }
    @Override
    public void setFinished(byte attID, boolean in) {
        if (attID == 1) {
            this.skillshockwave = in;
            return;
        }
        super.setFinished(attID, in);
    }
    @Override
    public void doSpecialSkill(byte id) {
        if (id == 1) {
            this.shockwave();
            return;
        }
        super.doSpecialSkill(id);
    }
    private void shockwave() {
        if (!this.onGround) {
            this.skillshockwave = true;
            this.setParasiteStatus(0);
            this.border = 0;
        } else {
            this.setParasiteStatus(10);
            this.getNavigation().stop();
            if (this.border == 0) {
                float v = (this.random.nextFloat() - this.random.nextFloat()) * 0.4F + 2.0F;
                this.playSound(this.getHurtSound(DamageSource.GENERIC), 4.0F, v);
                ++this.border;
            } else {
                if (2 >= this.border) {
                    this.level.broadcastEntityEvent(this, (byte) 100);
                }
                if (this.tickCount % 20 == 0) {
                    ++this.border;
                    LivingEntity target = this.getTarget();
                    if (target == null || !this.canSee(target)) {
                        this.skillshockwave = true;
                        this.setParasiteStatus(0);
                        this.border = 0;
                    } else if (!(target.getY() >= this.getY() + 4.0D) && !(this.getY() - 2.0D > target.getY())) {
                        if (this.border == 4) {
                            this.spawnShock();
                            this.up = true;
                            this.attackTimer = 0.0F;
                            this.level.broadcastEntityEvent(this, (byte) 12);
                            this.playSound(SRPSounds.SWIPE.get(), 2.0F, 1.0F);
                        }
                        if (this.border > 5) {
                            this.skillshockwave = true;
                            this.setParasiteStatus(0);
                            this.border = 0;
                        }
                    } else {
                        this.skillshockwave = true;
                        this.setParasiteStatus(0);
                        this.border = 0;
                    }
                }
            }
        }
    }
    private void spawnShock() {
        EntityWaveShock wa = new EntityWaveShock(this.level, this);
        wa.setPos(this.getX(), this.getY(), this.getZ());
        if (!this.level.noCollision(wa, wa.getBoundingBox())) {
            wa.remove();
            this.skillshockwave = true;
            this.setParasiteStatus(0);
            this.border = 0;
        } else {
            ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
            double dmg = dmgAttr != null ? dmgAttr.getValue() * 0.3D : 1.0D;
            wa.setDamages(dmg, this.MiniDamage, 1, 12);
            this.level.addFreshEntity(wa);
            wa.setTarget(this.getTarget());
        }
    }
}