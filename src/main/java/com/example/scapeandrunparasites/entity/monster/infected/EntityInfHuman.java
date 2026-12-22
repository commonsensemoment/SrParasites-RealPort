package com.example.scapeandrunparasites.entity.monster.infected;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityAICircleGroup;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanMelt;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPFeral;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.crude.EntityHost;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerHuman;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfHumanHead;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.GroundPathNavigator;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityInfHuman extends EntityPInfected implements EntityCanMelt {
    private static final DataParameter<Float> HEIGH = EntityDataManager.defineId(EntityInfHuman.class, DataSerializers.FLOAT);
    private static final DataParameter<Boolean> MELTING = EntityDataManager.defineId(EntityInfHuman.class, DataSerializers.BOOLEAN);
    private float aSize;
    private int sound;
    private int host;
   private BlockPos barrierGoal = null;
   private int barrierRetryTicks = 0;
   private double _lastX = (double)0.0F;
   private double _lastZ = (double)0.0F;
   private int _stuckTicks = 0;
   private int _shoveTicks = 0;
   private BlockPos lastHeardSoundPos;
   private int soundMemoryTicks;
   private static final UUID SHOVE_SPEED_UUID;
   private static final AttributeModifier SHOVE_SPEED_MOD;

   public EntityInfHuman(EntityType<? extends EntityInfHuman> type, World worldIn) {
      super(type, worldIn);
      this.aSize = 1.0F;
      this.sound = 0;
      this.canModRender = 1;
      this.type = 11;
      this.thisMelting = true;
      if (this.getNavigation() instanceof GroundPathNavigator) {
         GroundPathNavigator nav = (GroundPathNavigator)this.getNavigation();
         nav.func_179691_c(true);
         if (nav.func_189566_q() instanceof WalkNodeProcessor) {
            WalkNodeProcessor proc = (WalkNodeProcessor)nav.func_189566_q();
            proc.func_186317_a(true);
         }
      }

      this.setPathfindingMalus(PathNodeType.DOOR_WOOD_CLOSED, 0.0F);
      this.setPathfindingMalus(PathNodeType.DOOR_OPEN, 0.0F);
      this.setPathfindingMalus(PathNodeType.DOOR_IRON_CLOSED, -1.0F);
   }

    public EntityInfHuman(World worldIn) {
        this(SRPEntities.INF_HUMAN.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 6;
    }

    @Override
    public int canSpawnByIDData() {
        return SRPConfigMobs.infhumanCanSpawnAssimilatedNat;
    }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08));
      this.goalSelector.addGoal(1, new EntityAIOpenDoor(this, true));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, (double)1.5F, 3, 20, 0));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, (double)1.5F, false, (double)0.0F));
      this.goalSelector.addGoal(4, new EntityAICircleGroup(this, 1.15, 8, (double)4.0F, (double)10.0F, 16, (e) -> e instanceof EntityInfHuman));
      this.goalSelector.addGoal(5, new EntityAIGetFollowers(this, 1, 16));
      this.goalSelector.addGoal(6, new LookRandomlyGoal(this));
   }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.INFHUMAN_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.INFHUMAN_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.230000004172325D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.INFHUMAN_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.INFHUMAN_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.infectedFollow);
    }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(HEIGH, 0.0F);
      this.entityData.define(MELTING, Boolean.FALSE);
   }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        float h = this.isMelting() && this.getTHeigh() > 0.0F ? this.getTHeigh() : 1.95F;
        return EntitySize.scalable(0.6F, h);
    }

   public void aiStep() {
      super.aiStep();
      this.melting();
      if (this.getNavigation() instanceof GroundPathNavigator) {
         ((GroundPathNavigator)this.getNavigation()).func_179691_c(true);
      }

      if (this.getSkin() == 111) {
         this.tickSoundMemory();
         if (this.getHeardSoundPos() == null) {
            AxisAlignedBB scanBox = this.getBoundingBox().inflate((double)16.0F, (double)4.0F, (double)16.0F);
            List<PlayerEntity> nearby = this.level.getEntitiesOfClass(PlayerEntity.class, scanBox, (px) -> !px.isSpectator() && !px.abilities.instabuild && px.isAlive());
            PlayerEntity loudest = null;
            double loudestSpeedSq = (double)0.0F;

            for(PlayerEntity p : nearby) {
               float walkedThisTick = p.field_70140_Q - p.field_70141_P;
               boolean moving = walkedThisTick > 0.01F || p.isSprinting();
               if (moving) {
                  double loudness = (double)walkedThisTick;
                  if (p.isSprinting()) {
                     loudness *= (double)3.0F;
                  }

                  if (loudness > loudestSpeedSq) {
                     loudestSpeedSq = loudness;
                     loudest = p;
                  }
               }
            }

            if (loudest != null) {
               BlockPos soundPos = new BlockPos(loudest.getX(), loudest.getY(), loudest.getZ());
               this.notifyHeardSound(soundPos, 60);
               this.setTarget(loudest);
            }
         }

         if (this.getHeardSoundPos() == null && this.func_70643_av() == null && this.getTarget() != null) {
            this.setTarget((LivingEntity)null);
         }
      } else {
         this.clearHeardSound();
      }

      double dx = this.getX() - this._lastX;
      double dz = this.getZ() - this._lastZ;
      if (dx * dx + dz * dz < 0.0025) {
         ++this._stuckTicks;
      } else {
         this._stuckTicks = 0;
      }

      this._lastX = this.getX();
      this._lastZ = this.getZ();
      if (this.getTarget() != null) {
         if (!this.getNavigation().isDone() && this._stuckTicks <= 20) {
            if (this.barrierRetryTicks > 0) {
               --this.barrierRetryTicks;
            }
         } else if (this.barrierRetryTicks <= 0 && this.retargetToNearestEntrance(12)) {
            this.barrierRetryTicks = 40;
         }

         if (this.barrierGoal != null) {
            double d2 = this.func_174818_b(this.barrierGoal);
            if (d2 <= (double)4.0F) {
               BlockState st = this.level.getBlockState(this.barrierGoal);
               this.openBarrierAt(this.barrierGoal, st);
               this.barrierGoal = null;
               this.getNavigation().stop();
               this.getNavigation().moveTo(this.getTarget(), (double)1.5F);
            }
         }

         if (!this.getNavigation().isDone()) {
            this.tryOpenNextPathBarrier();
         }

         this.tryOpenNearbyBarriers();
         if (this._shoveTicks == 0 && this._stuckTicks >= 15 && this.nearOpenBarrier((double)1.5F)) {
            this._shoveTicks = 8;
            this._stuckTicks = 0;
         }

         if (this._shoveTicks > 0) {
            ModifiableAttributeInstance speedAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (!speedAttr.hasModifier(SHOVE_SPEED_MOD)) {
               speedAttr.addTransientModifier(SHOVE_SPEED_MOD);
            }

            Vector3d look = this.func_70040_Z();
            this.push(look.x * 0.15, (double)0.0F, look.z * 0.15);
            if (this.onGround && this._shoveTicks == 8) {
               this.yd += 0.05;
            }

            for(LivingEntity e : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.6, 0.2, 0.6), (ex) -> ex != this)) {
               double ex = e.getX() - this.getX();
               double ez = e.getZ() - this.getZ();
               double dSq = ex * ex + ez * ez + 1.0E-4;
               e.push(ex / dSq * 0.08, (double)0.0F, ez / dSq * 0.08);
            }

            --this._shoveTicks;
            if (this._shoveTicks == 0 && speedAttr.hasModifier(SHOVE_SPEED_MOD)) {
               speedAttr.removeModifier(SHOVE_SPEED_MOD);
            }
         }
      }

   }

   public void setTarget(@Nullable LivingEntity entitylivingbaseIn) {
      if (entitylivingbaseIn instanceof PlayerEntity) {
         PlayerEntity player = (PlayerEntity)entitylivingbaseIn;
         if (player.isSpectator() || player.abilities.instabuild) {
            super.setTarget((LivingEntity)null);
            return;
         }
      }

      super.setTarget(entitylivingbaseIn);
   }

   private boolean nearOpenBarrier(double radius) {
      BlockPos base = new BlockPos(this);
      int r = (int)Math.ceil(radius);

      for(int y = 0; y <= 1; ++y) {
         for(int dx = -r; dx <= r; ++dx) {
            for(int dz = -r; dz <= r; ++dz) {
               BlockPos p = base.offset(dx, y, dz);
               BlockState st = this.level.getBlockState(p);
               if (st.getBlock() instanceof DoorBlock) {
                  DoorBlock d = (DoorBlock)st.getBlock();
                  if (d.func_149688_o(st) == Material.WOOD) {
                     if (st.getValue(DoorBlock.field_176523_O) == EnumDoorHalf.UPPER) {
                        p = p.below();
                        st = this.level.getBlockState(p);
                        if (!(st.getBlock() instanceof DoorBlock)) {
                           continue;
                        }
                     }

                     if ((Boolean)st.getValue(DoorBlock.field_176519_b)) {
                        return true;
                     }
                  }
               } else if (st.getBlock() instanceof BlockFenceGate && st.getMaterial() == Material.WOOD && (Boolean)st.getValue(BlockFenceGate.field_176466_a)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private boolean retargetToNearestEntrance(int radius) {
      BlockPos me = new BlockPos(this);
      BlockPos bestBarrier = null;
      double bestDist2 = Double.MAX_VALUE;

      for(int dy = 0; dy <= 1; ++dy) {
         for(int dx = -radius; dx <= radius; ++dx) {
            for(int dz = -radius; dz <= radius; ++dz) {
               BlockPos p = me.offset(dx, dy, dz);
               BlockState st = this.level.getBlockState(p);
               if (isWoodDoor(st) || isWoodGate(st)) {
                  if (isWoodDoor(st)) {
                     p = this.normalizeDoorPos(p, st);
                  }

                  double d2 = p.func_177951_i(me);
                  if (d2 < bestDist2) {
                     bestDist2 = d2;
                     bestBarrier = p;
                  }
               }
            }
         }
      }

      if (bestBarrier == null) {
         return false;
      } else {
         List<BlockPos> around = Arrays.asList(bestBarrier.north(), bestBarrier.south(), bestBarrier.east(), bestBarrier.west());
         around.sort(Comparator.comparingDouble((pos) -> pos.distSqr(this.getX(), this.getY(), this.getZ())));

         for(BlockPos ap : around) {
            if (this.level.getBlockState(ap).getMaterial().func_76222_j()) {
               boolean ok = this.getNavigation().moveTo((double)ap.getX() + (double)0.5F, (double)ap.getY() + (double)0.0F, (double)ap.getZ() + (double)0.5F, (double)1.5F);
               if (ok) {
                  this.barrierGoal = bestBarrier;
                  return true;
               }
            }
         }

         return false;
      }
   }

   private static boolean isWoodDoor(BlockState s) {
      if (!(s.getBlock() instanceof DoorBlock)) {
         return false;
      } else {
         DoorBlock d = (DoorBlock)s.getBlock();
         return d.func_149688_o(s) == Material.WOOD;
      }
   }

   private static boolean isWoodGate(BlockState s) {
      if (!(s.getBlock() instanceof BlockFenceGate)) {
         return false;
      } else {
         return s.getMaterial() == Material.WOOD;
      }
   }

   private BlockPos normalizeDoorPos(BlockPos pos, BlockState state) {
      return state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.field_176523_O) == EnumDoorHalf.UPPER ? pos.below() : pos;
   }

   private void openBarrierAt(BlockPos pos, BlockState state) {
      if (isWoodDoor(state)) {
         pos = this.normalizeDoorPos(pos, state);
         state = this.level.getBlockState(pos);
         if (!(Boolean)state.getValue(DoorBlock.field_176519_b)) {
            ((DoorBlock)state.getBlock()).func_176512_a(this.level, pos, true);
         }
      } else {
         if (isWoodGate(state)) {
            if ((Boolean)state.getValue(BlockFenceGate.field_176466_a)) {
               return;
            }

            this.level.setBlock(pos, state.setValue(BlockFenceGate.field_176466_a, true), 10);
         }

      }
   }

   private void tryOpenNextPathBarrier() {
      Path path = this.getNavigation().getPath();
      if (path != null) {
         int i = path.func_75873_e();
         if (i < path.func_75874_d()) {
            PathPoint next = path.func_75877_a(i);
            if (next != null) {
               BlockPos pos = new BlockPos(next.x, next.y, next.z);
               this.openBarrierAt(pos, this.level.getBlockState(pos));
            }
         }
      }
   }

   private void tryOpenNearbyBarriers() {
      BlockPos base = new BlockPos(this);
      Direction face = this.getDirection();
      BlockPos[] spots = new BlockPos[]{base, base.above(), base.getCollisionShape(face), base.getCollisionShape(face).above(), base.getCollisionShape(face.func_176746_e()), base.getCollisionShape(face.func_176746_e()).above(), base.getCollisionShape(face.func_176735_f()), base.getCollisionShape(face.func_176735_f()).above()};

      for(BlockPos p : spots) {
         BlockState st = this.level.getBlockState(p);
         if (isWoodDoor(st) || isWoodGate(st)) {
            this.openBarrierAt(p, st);
         }
      }

   }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (1.57F > this.getTHeigh() && !this.level.isClientSide) {
            this.setTHeigh(0.13F);
        }

        if (this.deathTime == 20 && !this.level.isClientSide && SRPAttributes.INFHUMAN_HEADCHANCE >= this.random.nextDouble()) {
            EntityInfHumanHead out = new EntityInfHumanHead(this.level);
            out.copyPosition(this);
            if (this.level instanceof IServerWorld) {
                out.finalizeSpawn((IServerWorld) this.level, this.level.getCurrentDifficultyAt(this.blockPosition()), SpawnReason.CONVERSION, (ILivingEntityData) null, (CompoundNBT) null);
            }
            out.setSkin(this.getSkin());
            out.cannotDespawn(false);
            this.level.addFreshEntity(out);
        }
    }

   public void notifyHeardSound(BlockPos pos, int lifeTicks) {
      if (this.getSkin() == 111) {
         this.lastHeardSoundPos = pos;
         this.soundMemoryTicks = lifeTicks;
      }
   }

   public BlockPos getHeardSoundPos() {
      return this.lastHeardSoundPos;
   }

   public void tickSoundMemory() {
      if (this.soundMemoryTicks > 0) {
         --this.soundMemoryTicks;
         if (this.soundMemoryTicks <= 0) {
            this.lastHeardSoundPos = null;
         }
      }

   }

   public void clearHeardSound() {
      this.lastHeardSoundPos = null;
      this.soundMemoryTicks = 0;
   }

    @Override
    public void killed(ServerWorld world, LivingEntity entityLivingIn) {
        if (!this.level.isClientSide) {
            if (SRPConfigMobs.hostEnabled && entityLivingIn instanceof AbstractSkeletonEntity) {
                ++this.host;
                if (this.host >= SRPConfigMobs.hostSkele) {
                    this.particleStatus((byte) 7);
                    EntityHost host = new EntityHost(this.level);
                    host.copyPosition(this);
                    if (this.level instanceof IServerWorld) {
                        host.finalizeSpawn((IServerWorld) this.level, this.level.getCurrentDifficultyAt(this.blockPosition()), SpawnReason.CONVERSION, (ILivingEntityData) null, (CompoundNBT) null);
                    }
                    this.level.addFreshEntity(host);
                    host.particleStatus((byte) 7);
                    this.remove();
                }
            } else {
                super.killed(world, entityLivingIn);
            }
        }
    }

    @Override
   public boolean doHurtTarget(@Nonnull Entity entityIn) {
        boolean flag = super.doHurtTarget(entityIn);
        if (flag && (double) SRPConfig.infectedBleedingChance > this.random.nextDouble() && entityIn instanceof LivingEntity) {
            SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity) entityIn, 100, 0);
        }
        return flag;
    }

   public void melt() {
      this.setWait(1000);
      this.entityData.set(HEIGH, 1.95F);
      this.entityData.set(MELTING, Boolean.TRUE);
   }

    @Override
    public void melting() {
        if (this.isMelting()) {
            if (this.sound % 20 == 0) {
                this.playSound(SRPSounds.INFECTED_MELT.get(), 1.0F, 1.0F);
            }

            ++this.sound;
            if ((double) this.getTHeigh() > 0.7D) {
                this.setaSize(-0.005F);
                this.setTHeigh(-0.01F);
                this.refreshDimensions();
            }

            if (!this.level.isClientSide) {
                if (0.7D >= (double) this.getTHeigh() || this.sound >= 127) {
                    EntityLesh out = new EntityLesh(this.level);
                    out.moveTo(this.getX(), this.getY(), this.getZ(), this.yRot, this.xRot);
                    if (this.hasCustomName()) {
                        out.setCustomName(this.getCustomName());
                    }

                    this.remove();
                    this.level.addFreshEntity(out);
                    out.setLegs(SRPAttributes.INFHUMAN_V, false);
                }
            } else {
                this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 106, 0);
                this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
            }
        }
    }

   public boolean canSee(Entity entityIn) {
      if (this.getSkin() == 111) {
         double dSq = this.distanceToSqr(entityIn);
         return dSq <= (double)4.0F;
      } else {
         return super.canSee(entityIn);
      }
   }

    @Override
    public boolean isMelting() {
        return this.entityData.get(MELTING);
    }

    @Override
    public float getTHeigh() {
        return this.entityData.get(HEIGH);
    }

    @Override
    public void setTHeigh(float in) {
        in += this.getTHeigh();
        this.entityData.set(HEIGH, in);
    }

    @Override
    public float getaSize() {
        return this.aSize;
    }

    @Override
    public void setaSize(float in) {
        this.aSize += in;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public float getSelfeFlashIntensity2() {
        return this.aSize;
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 1.73F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INFECTEDHUMAN_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.INFECTEDHUMAN_HURT.get();
    }
    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.INFECTEDHUMAN_DEATH.get();
    }
    protected SoundEvent getStepSound() {
        return SoundEvents.ZOMBIE_VILLAGER_STEP;
    }

   public EntityPFeral getFeral(World in) {
      return new EntityFerHuman(in);
   }
    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
    }
    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("parasitehost", this.host);
    }
    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("parasitehost", 99)) {
            this.host = compound.getInt("parasitehost");
        }
    }
    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
      ILivingEntityData data = super.finalizeSpawn(difficulty, livingdata);
      if (!(this.random.nextDouble() < SRPConfig.variantChance) && this.phaseCreated < SRPConfigSystems.evolutionParasiteAlwaysVariant) {
         this.setSkin(0);
      } else {
            this.setSkin(this.level.random.nextInt(3) + 1);
         if (this.random.nextDouble() < (double)0.01F) {
            this.setSkin(111);
            if (this.getAttribute(Attributes.FOLLOW_RANGE) != null) {
               this.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue((double)12.0F);
        }
            ModifiableAttributeInstance moveAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (moveAttr != null) {
               moveAttr.setBaseValue(0.32);
    }
         }
      }

      return data;
   }

   static {
      HEIGH = EntityDataManager.defineId(EntityInfHuman.class, DataSerializers.FLOAT);
      MELTING = EntityDataManager.defineId(EntityInfHuman.class, DataSerializers.BOOLEAN);
      SHOVE_SPEED_UUID = UUID.fromString("8f5b3f68-7aa5-4c2c-8d9e-2e4a5f5583c3");
      SHOVE_SPEED_MOD = new AttributeModifier(SHOVE_SPEED_UUID, "gate_shove_boost", 0.6, 2);
   }
}