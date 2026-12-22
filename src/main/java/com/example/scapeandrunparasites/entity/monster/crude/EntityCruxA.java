package com.example.scapeandrunparasites.entity.monster.crude;

import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatusAOE;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPCrude;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.item.FallingBlockEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityCruxA extends EntityPCrude implements EntityCutomAttack {
    private float attackTimerM;
    private boolean upM;
    private float attackTimerR;
    private boolean upR;
    private int extraDamageCap;
    private int currentDamageTimes;
    private double baseDamage;
    private byte cooldownBack;
    private boolean canBack;
    private int limit;
    private int border;
    private double targetX;
    private double targetZ;
    private double mottY;
    private boolean skillThrow;

   public EntityCruxA(EntityType<? extends EntityCruxA> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.goalSelector.removeGoal(this.folow);
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, false, false, (Predicate)null, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
      if (SRPConfig.mobattacking) {
         this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, false, false, new Predicate<MobEntity>() {
            public boolean apply(@Nullable MobEntity entity) {
               return !(entity instanceof WaterMobEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
            }
         }, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
      }

      this.type = 41;
      this.skillThrow = false;
      this.currentDamageTimes = 0;
      this.extraDamageCap = SRPConfigMobs.cruxaDamageCap;
      this.baseDamage = (double)-1.0F;
      this.cooldownBack = 0;
      this.canBack = true;
   }
   
   public EntityCruxA(World worldIn) {
      this(SRPEntities.CRUXA.get(), worldIn);
   }

    public EntityCruxA(EntityType<? extends EntityCruxA> type, World worldIn) {
        super(type, worldIn);
        this.maxUpStep = 1.0F;
        this.goalSelector.removeGoal(this.folow);
        if (SRPConfig.mobattacking) {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, false, false, new Predicate<LivingEntity>() {
                @Override
                public boolean test(@Nullable LivingEntity entity) {
                    return !(entity instanceof WaterMobEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                }
            }, SRPConfig.adaptedSneakPen, SRPConfig.adaptedInviPen));
        }

        this.type = 41;
        this.skillThrow = false;
        this.currentDamageTimes = 0;
        this.extraDamageCap = SRPConfigMobs.cruxaDamageCap;
        this.baseDamage = -1.0D;
        this.cooldownBack = 0;
        this.canBack = true;
    }

    @Override
    public int getParasiteIDRegister() {
        return 62;
    }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.11));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, (double)1.5F, 3, 20, 0));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 60, 20, 12, true, 1));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatusAOE(this, 1.3, true, (double)0.0F, (double)3.0F));
   }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.CRUXA_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.CRUXA_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.CRUXA_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.CRUXA_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.upM) {
            this.attackTimerM = (float) ((double) this.attackTimerM + 0.2D);
            if ((double) this.attackTimerM > 0.9D) {
                this.upM = false;
            }
        } else {
            this.attackTimerM = (float) ((double) this.attackTimerM - 0.1D);
        }

        if (this.upR) {
            this.attackTimerR = (float) ((double) this.attackTimerR + 0.4D);
            if ((double) this.attackTimerR > 2.2D) {
                this.upR = false;
            }
        } else {
            this.attackTimerR = (float) ((double) this.attackTimerR - 0.2D);
        }
    }

   private void popBack() {
      if (this.canBack) {
         if (this.srpTicks == 10) {
            ++this.cooldownBack;
         }

         if (this.cooldownBack < 20) {
            return;
         }

         this.canBack = false;
         this.playSound(SRPSounds.MOBEXPLOTION.get(), 3.0F, 1.0F);
         this.cooldownBack = 0;
         if (this.level.isClientSide) {
            for(int i = 0; i <= 180; ++i) {
               if (i % 5 == 0) {
                  this.spawnParticlesGore(SRPEnumParticle.GSPLASH, 0, -1, -1, (double)5.0F, (double)9.0F);
               }
            }

            for(int i = 0; i <= 80; ++i) {
               if (i % 5 == 0) {
                  this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
               }

               if (i % 5 == 0) {
                  this.spawnParticles(SRPEnumParticle.GSPLASH, 0, -1, -1);
               }
            }

            return;
         }

         int range = 4;
         double i1 = (double)MathHelper.floor(this.getY() + 0.1);
         double l1 = this.getX();
         double i2 = this.getZ();

         for(int k2 = -1 * range; k2 <= 1 * range && SRPConfig.paraGore; ++k2) {
            for(int l2 = -1 * range; l2 <= 1 * range; ++l2) {
               double i3 = l1 + (double)k2;
               double l = i2 + (double)l2;
               BlockPos blockpos = new BlockPos(i3, i1, l);
               Block block = this.level.getBlockState(blockpos).getBlock();
               Block blockDown = this.level.getBlockState(blockpos.below()).getBlock();
               if (block == Blocks.AIR && blockDown != Blocks.AIR && this.level.getBlockState(blockpos.below()).isSolidRender() && blockDown != SRPBlocks.InfestedStain.get() && this.level.random.nextInt(4) == 0) {
                  this.level.setBlock(blockpos, SRPBlocks.goreFer.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.FLAT));
               }
            }
         }

         for(int i = 0; i < 7 && SRPConfig.paraGore; ++i) {
            double d0 = (double)((float)this.getX() + this.level.random.nextFloat());
            double d1 = (double)((float)this.getY() + this.level.random.nextFloat());
            double d2 = (double)((float)this.getZ() + this.level.random.nextFloat());
            double d3 = d0 - this.getX();
            double d4 = d1 - this.getY();
            double d5 = d2 - this.getZ();
            double d6 = (double)MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
            d3 /= d6;
            d4 /= d6;
            d5 /= d6;
            double d7 = (double)0.5F / (d6 / (double)4.0F + 0.1);
            d7 *= (double)(this.level.random.nextFloat() * this.level.random.nextFloat() + 0.3F);
            d3 = d3 * d7 * (double)7.0F;
            d4 = d4 * d7 * (double)12.0F;
            d5 = d5 * d7 * (double)7.0F;
            EntityGore bomb = new EntityGore(this.level);
            bomb.setType((byte)1);
            bomb.copyPosition(this);
            bomb.setMotion(d3, d4, d5, 0.28, 0.55);
            bomb.getY() += (double)3.5F;
            this.level.addFreshEntity(bomb);
         }
      } else {
         if (this.srpTicks == 10) {
            ++this.cooldownBack;
         }

         if (this.cooldownBack > 15) {
            this.cooldownBack = 0;
            this.canBack = true;
         }
      }

   }
    @Override
    public void killed(ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
        if (this.currentDamageTimes >= this.extraDamageCap) {
            ++this.currentDamageTimes;
            ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
            if (dmgAttr != null) {
                if (this.baseDamage == -1.0D) {
                    this.baseDamage = dmgAttr.getBaseValue() * SRPConfigMobs.cruxaDamageGain;
                }
                dmgAttr.setBaseValue(dmgAttr.getValue() + this.baseDamage);
            }
        }
    }
    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 3.3F;
    }
    @OnlyIn(Dist.CLIENT)
    public boolean getBack() {
        return this.canBack;
    }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.CRUX_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.CRUX_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.CRUX_DEATH.get();
   }
    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(SRPSounds.MONSTER_STEP.get(), 0.15F, 1.0F);
    }
    @Override
    public boolean attackEntityAsMobAOE(Entity entityIn) {
        this.upM = true;
        this.attackTimerM = 0.0F;
        this.level.broadcastEntityEvent(this, (byte) 22);
        boolean flag = false;
        this.playSound(SRPSounds.SWIPE.get(), 2.0F, 1.0F);
        AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entityIn.getX(), entityIn.getY(), entityIn.getZ(), entityIn.getX() + 1.0D, entityIn.getY() + 1.0D, entityIn.getZ() + 1.0D)).inflate(1.0D);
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
    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
        if (SRPConfigSystems.rageEnable) {
            this.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 1333320, 0, false, false));
        }
        return floo;
    }
    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putDouble("parasitecruxdamage", this.baseDamage);
        compound.putInt("parasitecruxtimes", this.currentDamageTimes);
    }
    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("parasitecruxdamage", 99)) {
            this.baseDamage = compound.getDouble("parasitecruxdamage");
        }
        if (compound.contains("parasitecruxtimes", 99)) {
            this.currentDamageTimes = compound.getInt("parasitecruxtimes");
        }
    }
    @OnlyIn(Dist.CLIENT)
    public float getAttackTimerM() {
        return this.attackTimerM;
    }
    @OnlyIn(Dist.CLIENT)
    public float getAttackTimerR() {
        return this.attackTimerR;
    }
    @OnlyIn(Dist.CLIENT)
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 22) {
            this.upM = true;
            this.attackTimerM = 0.0F;
        } else if (id == 23) {
            this.upR = true;
            this.attackTimerR = 0.0F;
        } else if (id == 24) {
            this.canBack = true;
        } else if (id == 25) {
            this.canBack = false;
        } else {
            super.handleEntityEvent(id);
        }
    }
    @Override
    public boolean getFinished(byte attID) {
        if (attID == 1) {
            return this.skillThrow;
        }
        return super.getFinished(attID);
    }
    @Override
    public void setFinished(byte attID, boolean in) {
        if (attID == 1) {
            this.skillThrow = in;
            return;
        }
        super.setFinished(attID, in);
    }
    @Override
    public void doSpecialSkill(byte id) {
        if (id == 1) {
            this.throwBlock();
            return;
        }
        super.doSpecialSkill(id);
    }
    private void throwBlock() {
        LivingEntity entitylivingbase = this.getTarget();
        if (entitylivingbase == null) {
            this.skillThrow = true;
            this.setParasiteStatus(0);
            this.border = 0;
            this.limit = 0;
        } else {
            this.targetX = entitylivingbase.getX();
            this.targetZ = entitylivingbase.getZ();
            if (!(144.0D > this.distanceToSqr(entitylivingbase)) && !(this.getY() > entitylivingbase.getY()) && !(entitylivingbase.getY() > this.getY() + 3.0D)) {
                this.mottY = this.distanceToSqr(entitylivingbase);
                if (this.tickCount % 20 == 0) {
                    ++this.border;
                    BlockState b = this.blockNotAvailable();
                    if (b == null) {
                        ++this.limit;
                        if (this.limit >= 5) {
                            this.skillThrow = true;
                            this.setParasiteStatus(0);
                            this.border = 0;
                            this.limit = 0;
                        }
                    } else {
                        this.skillBreakBlocks();
                        this.setParasiteStatus(10);
                        this.getNavigation().moveTo(this.targetX, entitylivingbase.getY(), this.targetZ, 0.0D);
                        this.level.broadcastEntityEvent(this, (byte) 23);
                        Vector3d vec3d = this.getViewVector(1.0F);
                        FallingBlockEntity entityfallingblock = new FallingBlockEntity(this.level, this.getX() + vec3d.x, this.getY() + (double) this.getEyeHeight() - 0.7D, this.getZ() + vec3d.z, b);
                        entityfallingblock.time = -100;
                        this.targetX += Math.random() * 2.0D - 1.0D;
                        this.targetZ += Math.random() * 2.0D - 1.0D;
                        double d0 = this.targetX - this.getX();
                        double d1 = this.targetZ - this.getZ();
                        double f = (double) MathHelper.sqrt(d0 * d0 + d1 * d1);
                        double vy = this.mottY * 0.0D;
                        if (entitylivingbase.getY() >= this.getY() + 2.0D) {
                            vy += 0.5D;
                        }
                        if (this.getY() - 2.0D >= entitylivingbase.getY()) {
                            vy += -0.5D;
                        }
                        double mmx = d0 / f * this.mottY * 0.009D * 0.9D + entityfallingblock.getDeltaMovement().x * 0.3D;
                        double mmz = d1 / f * this.mottY * 0.009D * 0.9D + entityfallingblock.getDeltaMovement().z * 0.3D;
                        entityfallingblock.setDeltaMovement(entityfallingblock.getDeltaMovement().add(mmx, vy, mmz));
                        EntityDamage damage = new EntityDamage(this.level, entityfallingblock.getX(), entityfallingblock.getY(), entityfallingblock.getZ(), 0.0F, this, 10.0F + b.getDestroySpeed(this.level, this.blockPosition()), false, 0.0F);
                        damage.setFollower(entityfallingblock);
                        this.level.addFreshEntity(entityfallingblock);
                        this.level.addFreshEntity(damage);
                        if (this.limit >= 5 || this.border > 8) {
                            this.skillThrow = true;
                            this.setParasiteStatus(0);
                            this.border = 0;
                            this.limit = 0;
                        }
                    }
                }
            } else {
                this.skillThrow = true;
                this.setParasiteStatus(0);
                this.border = 0;
                this.limit = 0;
            }
        }
    }
    private BlockState blockNotAvailable() {
        BlockState b = null;
        int range = 2;
        int newX = this.random.nextInt(range) + 1;
        int newZ = this.random.nextInt(range) + 1;
        if (this.random.nextBoolean()) {
            newX *= -1;
        }
        if (this.random.nextBoolean()) {
            newZ *= -1;
        }
        BlockPos pos = ParasiteEventEntity.getFloor(this.level, new BlockPos(this.getX() + (double) newX, this.getY(), this.getZ() + (double) newZ), 4);
        if (pos != null) {
            pos = pos.below();
            BlockState state = this.level.getBlockState(pos);
            if (this.checkBlock(state.getBlock(), state, pos)) {
                return null;
            }
            b = state;
            this.level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
        return b;
    }
    private boolean checkBlock(Block in, BlockState state, BlockPos pos) {
        return in == Blocks.AIR || in instanceof FlowingFluidBlock || !state.isSolidRender(this.level, pos) || 0.0F >= state.getDestroySpeed(this.level, pos) || in.getRegistryName() == null || this.blockException(in.getRegistryName().toString());
    }
}