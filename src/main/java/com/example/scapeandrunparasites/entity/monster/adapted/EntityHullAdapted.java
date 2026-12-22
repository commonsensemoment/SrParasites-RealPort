package com.example.scapeandrunparasites.entity.monster.adapted;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIBlockResidue;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAdapted;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityTendril;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityHull;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.SRPPacketEntityBodyDead;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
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
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityHullAdapted extends EntityPAdapted implements EntityBodyParts {
   private int timer = 0;
   private static final DataParameter<Boolean> CAM = EntityDataManager.defineId(EntityHullAdapted.class, DataSerializers.BOOLEAN);
   private static final DataParameter<Integer> TARGET_ENTITY;
   private LivingEntity targetedEntity;
   private int pulling;
   private boolean canPull;
   private static final int CLOAK_WARMUP_TICKS = 40;
   private static final int DECLOAK_WARMUP_TICKS = 40;
   private static final float VIB_FREQ_MIN_HZ = 12.0F;
   private static final float VIB_FREQ_MAX_HZ = 108.0F;
   private static final float VIB_MAX_AMP_BLOCKS = 0.09F;
   private static final float VIB_JITTER_FRAC = 0.35F;
   private static final float VIB_MAX_RADIUS = 0.12F;
   private static final float VIB_AXIS_DRIFT_DEG = 3000.0F;
   private static final float VIB_PHASE_JUMP_PROB = 3000.12F;
   private static final float VIB_BURST_PROB = 3000.12F;
   private static final float VIB_STUTTER_PROB = 3000.1F;
   private CloakPhase cloakPhase;
   private int cloakPhaseTicks;
   private double vibAxisX;
   private double vibAxisZ;
   private double vibLastX;
   private double vibLastZ;
   private double vibPhase;
   private int vibStutterTicks;
   private double vibHoldX;
   private double vibHoldZ;
   private static final boolean HULL_SOUND_DEBUG = false;
   private boolean hullDumpedSounds;

   public EntityHullAdapted(EntityType<? extends EntityHullAdapted> type, World worldIn) {
      super(type, worldIn);
      this.cloakPhase = EntityHullAdapted.CloakPhase.IDLE;
      this.cloakPhaseTicks = 0;
      this.vibAxisX = (double)0.0F;
      this.vibAxisZ = (double)0.0F;
      this.vibLastX = (double)0.0F;
      this.vibLastZ = (double)0.0F;
      this.vibPhase = (double)0.0F;
      this.vibStutterTicks = 0;
      this.vibHoldX = (double)0.0F;
      this.vibHoldZ = (double)0.0F;
      this.hullDumpedSounds = false;
      this.maxUpStep = 1.0F;
      this.adaptationCap = 0.95F;
      this.attackSpeedT = 4;
      this.leftTendril = new EntityBody(this, 0.6F, 1.1F, 1.0F, 0.9F, 2.1F, 1, 1, true);
      this.rightTendril = new EntityBody(this, 0.6F, 1.1F, 1.0F, 0.9F, 2.1F, -1, 2, true);
      this.leftTendrilHealth = (float)((double)this.getMaxHealth() * SRPConfig.tendrilHealth);
      this.rightTendrilHealth = (float)((double)this.getMaxHealth() * SRPConfig.tendrilHealth);
   }

   public EntityHullAdapted(World worldIn) {
      this(SRPEntities.HULL_ADAPTED.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 52;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(CAM, false);
      this.entityData.define(TARGET_ENTITY, 0);
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.11));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, (double)1.5F, 3, 20, 0));
      this.goalSelector.addGoal(2, new EntityAIEvade(this, 25, 10, (double)4.0F));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)8.0F));
      if (SRPConfig.parasiteGenResidue) {
         this.goalSelector.addGoal(9, new EntityAIBlockResidue(this, 2));
      }

   }

   private void hullBroadcast(String msg) {
   }

   public void setInvisible(boolean invisible) {
      if (!this.level.isClientSide) {
         boolean currentlyInvisible = super.isInvisible();
         if (invisible && !currentlyInvisible) {
            if (this.cloakPhase != EntityHullAdapted.CloakPhase.PRE_CLOAK && this.cloakPhase != EntityHullAdapted.CloakPhase.CLOAKED) {
               this.startPreCloak();
               return;
            }
         } else if (!invisible && currentlyInvisible && this.cloakPhase != EntityHullAdapted.CloakPhase.PRE_DECLOAK && this.cloakPhase != EntityHullAdapted.CloakPhase.IDLE) {
            this.startPreDecloak();
            return;
         }
      }

      super.setInvisible(invisible);
   }

   private void startPreCloak() {
      this.cloakPhase = EntityHullAdapted.CloakPhase.PRE_CLOAK;
      this.cloakPhaseTicks = 0;
      this.pickVibeAxis();
      this.vibLastX = this.vibLastZ = (double)0.0F;
      this.vibPhase = (double)0.0F;
   }

   private void startPreDecloak() {
      this.cloakPhase = EntityHullAdapted.CloakPhase.PRE_DECLOAK;
      this.cloakPhaseTicks = 0;
      this.pickVibeAxis();
      this.vibLastX = this.vibLastZ = (double)0.0F;
      this.vibPhase = (double)0.0F;
   }

   private void pickVibeAxis() {
      double ang = this.random.nextDouble() * Math.PI * (double)2.0F;
      this.vibAxisX = Math.cos(ang);
      this.vibAxisZ = Math.sin(ang);
   }

   private void tickCloakVibration() {
      if (this.cloakPhase != EntityHullAdapted.CloakPhase.PRE_CLOAK && this.cloakPhase != EntityHullAdapted.CloakPhase.PRE_DECLOAK) {
         this.cloakPhase = super.isInvisible() ? EntityHullAdapted.CloakPhase.CLOAKED : EntityHullAdapted.CloakPhase.IDLE;
      } else {
         if (this.vibLastX != (double)0.0F || this.vibLastZ != (double)0.0F) {
            this.setPos(this.getX() - this.vibLastX, this.getY(), this.getZ() - this.vibLastZ);
            this.vibLastX = this.vibLastZ = (double)0.0F;
         }

         int duration = this.cloakPhase == EntityHullAdapted.CloakPhase.PRE_CLOAK ? 40 : 40;
         float tRaw = (float)this.cloakPhaseTicks / (float)duration;
         float ramp = tRaw * tRaw * (3.0F - 2.0F * tRaw);
         float fRamp = 1.0F - (float)Math.pow((double)(1.0F - ramp), (double)3.0F);
         float freqHz = 12.0F + fRamp * 96.0F;
         double dPhase = (Math.PI * 2D) * (double)freqHz / (double)20.0F;
         this.vibPhase += dPhase;
         if (this.vibStutterTicks > 0) {
            --this.vibStutterTicks;
            this.vibLastX = this.vibHoldX;
            this.vibLastZ = this.vibHoldZ;
            this.setPos(this.getX() + this.vibLastX, this.getY(), this.getZ() + this.vibLastZ);
            ++this.cloakPhaseTicks;
            if (this.cloakPhaseTicks >= duration) {
               this.setPos(this.getX() - this.vibLastX, this.getY(), this.getZ() - this.vibLastZ);
               this.vibLastX = this.vibLastZ = (double)0.0F;
               if (this.cloakPhase == EntityHullAdapted.CloakPhase.PRE_CLOAK) {
                  super.setInvisible(true);
                  this.cloakPhase = EntityHullAdapted.CloakPhase.CLOAKED;
               } else {
                  super.setInvisible(false);
                  this.cloakPhase = EntityHullAdapted.CloakPhase.IDLE;
               }
            }

         } else {
            if (this.random.nextFloat() < 3000.12F * ramp) {
               double jump = Math.PI * (0.7 + this.random.nextDouble() * 0.6);
               if (this.random.nextBoolean()) {
                  jump = -jump;
               }

               this.vibPhase += jump;
            }

            if (ramp > 0.0F) {
               double dAng = Math.toRadians((double)3000.0F) * (double)ramp * (this.random.nextDouble() * (double)2.0F - (double)1.0F);
               double cos = Math.cos(dAng);
               double sin = Math.sin(dAng);
               double nx = this.vibAxisX * cos - this.vibAxisZ * sin;
               double nz = this.vibAxisX * sin + this.vibAxisZ * cos;
               double nLen = Math.sqrt(nx * nx + nz * nz);
               if (nLen > 1.0E-6) {
                  this.vibAxisX = nx / nLen;
                  this.vibAxisZ = nz / nLen;
               }
            }

            double baseMag = (double)(0.09F * ramp) * Math.sin(this.vibPhase);
            double jitterAmp = (double)(0.0315F * ramp);
            double j1 = (this.random.nextDouble() - (double)0.5F) * (double)2.0F * jitterAmp;
            double j2 = (this.random.nextDouble() - (double)0.5F) * (double)2.0F * jitterAmp;
            double axX = this.vibAxisX;
            double axZ = this.vibAxisZ;
            double pxX = -this.vibAxisZ;
            double pxZ = this.vibAxisX;
            double offX = axX * (baseMag + j1) + pxX * j2;
            double offZ = axZ * (baseMag + j1) + pxZ * j2;
            if (this.random.nextFloat() < 3000.12F * ramp) {
               double mult = 1.4 + this.random.nextDouble() * 0.8;
               offX *= mult;
               offZ *= mult;
            }

            double maxR = (double)(0.12F * ramp);
            double r2 = offX * offX + offZ * offZ;
            if (r2 > maxR * maxR && r2 > (double)0.0F) {
               double s = maxR / Math.sqrt(r2);
               offX *= s;
               offZ *= s;
            }

            this.vibLastX = offX;
            this.vibLastZ = offZ;
            this.setPos(this.getX() + this.vibLastX, this.getY(), this.getZ() + this.vibLastZ);
            if (this.random.nextFloat() < 3000.1F * ramp) {
               this.vibStutterTicks = 1;
               this.vibHoldX = this.vibLastX;
               this.vibHoldZ = this.vibLastZ;
            }

            ++this.cloakPhaseTicks;
            if (this.cloakPhaseTicks >= duration) {
               if (this.vibLastX != (double)0.0F || this.vibLastZ != (double)0.0F) {
                  this.setPos(this.getX() - this.vibLastX, this.getY(), this.getZ() - this.vibLastZ);
                  this.vibLastX = this.vibLastZ = (double)0.0F;
               }

               if (this.cloakPhase == EntityHullAdapted.CloakPhase.PRE_CLOAK) {
                  super.setInvisible(true);
                  this.cloakPhase = EntityHullAdapted.CloakPhase.CLOAKED;
               } else {
                  super.setInvisible(false);
                  this.cloakPhase = EntityHullAdapted.CloakPhase.IDLE;
               }
            }

         }
      }
   }

   private void hullDebugTo(PlayerEntity player, String msg) {
   }

   private boolean hullPlayFakeSoundNearPlayer(PlayerEntity player) {
      if (player == null) {
         return false;
      } else {
         double angle = this.random.nextDouble() * Math.PI * (double)2.0F;
         double dist = (double)22.0F + this.random.nextDouble() * (double)24.0F;
         double fx = player.getX() + Math.cos(angle) * dist;
         double fz = player.getZ() + Math.sin(angle) * dist;
         double fy = player.getY() + (double)(this.random.nextInt(3) - 1);
         BlockPos pos = new BlockPos(fx, fy, fz);
         if (!this.level.hasChunkAt(pos)) {
            fx = (fx + player.getX()) * (double)0.5F;
            fz = (fz + player.getZ()) * (double)0.5F;
            pos = new BlockPos(fx, fy, fz);
            if (!this.level.hasChunkAt(pos)) {
               return false;
            }
         }

         SoundEvent chosen = HULL_FAKE_SOUNDS[this.random.nextInt(HULL_FAKE_SOUNDS.length)];
         float pitch = 1.0F + (this.random.nextFloat() - 0.5F) * 0.2F;
         if (this.level instanceof ServerWorld) {
            ((ServerWorld)this.level).playSound((PlayerEntity)null, fx, fy, fz, chosen, SoundCategory.HOSTILE, 1.0F, pitch);
            ((ServerWorld)this.level).sendParticles(ParticleTypes.SMOKE_LARGE, fx, fy + 0.2, fz, 10, 0.1, 0.1, 0.1, 0.01, new int[0]);
         }

         if (player instanceof ServerPlayerEntity) {
            SPacketSoundEffect pkt = new SPacketSoundEffect(chosen, SoundCategory.HOSTILE, fx, fy, fz, 1.0F, pitch);
            ((ServerPlayerEntity)player).connection.send(pkt);
         }

         return true;
      }
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
            .add(Attributes.MAX_HEALTH, SRPAttributes.HULL_HEALTH + SRPAttributes.HULL_A_HEALTH)
            .add(Attributes.ARMOR, SRPAttributes.HULL_ARMOR + SRPAttributes.HULL_A_ARMOR)
            .add(Attributes.MOVEMENT_SPEED, 0.35)
            .add(Attributes.ATTACK_DAMAGE, SRPAttributes.HULL_ATTACK_DAMAGE + SRPAttributes.HULL_A_ATTACK_DAMAGE)
            .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.HULL_KD_RESISTANCE + SRPAttributes.HULL_A_KD_RESISTANCE)
            .add(Attributes.FOLLOW_RANGE, SRPConfig.adaptedFollow);
   }

   private void hullDbg(String msg) {
   }

   public void aiStep() {
      super.aiStep();
      if (this.leftTendrilHealth > 0.0F) {
         this.leftTendril.tick();
      }

      if (this.rightTendrilHealth > 0.0F) {
         this.rightTendril.tick();
      }

      if (!this.level.isClientSide) {
         if (this.srpTicks == 10) {
            float currentH = this.getHealth() / this.getMaxHealth();
            if (this.getSSS()) {
               this.addEffect(new EffectInstance(Effects.INVISIBILITY, 25, 1, false, false));
               this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 25, 2, false, false));
               if (this.tickCount % 2 == 0) {
                  this.playSound(SRPSounds.HULL_C.get(), 0.2F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
               }

               if ((double)currentH < SRPConfigMobs.hulladaptedneededhealth) {
                  this.setSSS(false);
               }
            } else if ((double)currentH >= SRPConfigMobs.hulladaptedneededhealth) {
               ++this.timer;
               if ((float)this.timer > SRPConfigMobs.hulladaptedneededtime) {
                  this.setSSS(true);
                  this.particleStatus((byte)6);
                  this.timer = 0;
               }
            }
         }

         if (!this.canPull) {
            --this.pulling;
            if (this.pulling == 0) {
               this.canPull = true;
            }
         }

         if (this.getTarget() != null) {
            if (!this.getTarget().isAlive()) {
               this.setTarget((LivingEntity)null);
               this.setTargetedEntity(0);
            } else if (this.canSee(this.getTarget()) && this.distanceToSqr(this.getTarget()) > (double)0.0F && this.canPull && this.getTargetedEntity() != null) {
               this.getTarget().addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 20, 1, false, false));
               this.getTarget().addEffect(new EffectInstance(Effects.DIG_SLOWDOWN, 20, 1, false, false));
               this.lookAt(this.getTargetedEntity());
               this.attackEntityAsMobMinimum(this.getTarget(), 0.02F);
               this.setParasiteStatus(3);
               ++this.pulling;
               if (this.pulling > 200 || this.distanceToSqr(this.getTarget()) > (double)9.0F) {
                  this.setTargetedEntity(0);
                  this.canPull = false;
               }
            } else {
               this.setTargetedEntity(0);
            }
         } else {
            this.setTargetedEntity(0);
         }
      }

      if (this.getTargetedEntity() != null && this.distanceToSqr(this.getTargetedEntity()) > (double)0.0F) {
         LivingEntity target = this.getTargetedEntity();
         target.stopRiding();
         double str = 0.3;
         double deltaX = this.getX() - target.getX();
         double deltaY = this.getY() - target.getY();
         double deltaZ = this.getZ() - target.getZ();
         str = 0.13;
         double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
         if (distance == (double)0.0F) {
            return;
         }

         deltaX /= distance;
         deltaY /= distance;
         deltaZ /= distance;
         target.xd += deltaX * str;
         target.yd += deltaY * str;
         target.zd += deltaZ * str;
      }

      if (!this.level.isClientSide) {
         this.tickCloakVibration();
      }

      if (!this.level.isClientSide) {
         PlayerEntity target = this.level.getNearestPlayer(this, (double)48.0F);
         boolean invisibleEnough = true;
         if (this.hullFakeCooldown > 0) {
            --this.hullFakeCooldown;
         } else if (target != null && invisibleEnough) {
            IllusionType type = this.pickIllusionType();
            boolean ok = this.hullPlayTypedIllusion_STRONG(target, type);
            this.hullDbg("Attempt type=" + type + " -> " + (ok ? "OK" : "FAILED"));
            this.hullFakeCooldown = 400 + this.random.nextInt(201);
         } else {
            this.hullFakeCooldown = 400 + this.random.nextInt(201);
         }
      }

   }

   private boolean hullPlayTypedIllusion_STRONG(PlayerEntity player, IllusionType type) {
      if (player == null) {
         return false;
      } else {
         IllusionProfile prof = this.profileFor(type);
         Vector3d pos = this.pickOffset(player, prof.minDist, prof.maxDist);
         BlockPos bp = new BlockPos(pos.x, pos.y, pos.z);
         if (!this.level.hasChunkAt(bp)) {
            pos = new Vector3d((pos.x + player.getX()) * (double)0.5F, pos.y, (pos.z + player.getZ()) * (double)0.5F);
            bp = new BlockPos(pos.x, pos.y, pos.z);
            if (!this.level.hasChunkAt(bp)) {
               this.hullDbg("Chunk not loaded even after nudge; abort.");
               return false;
            }
         }

         List<SoundEvent> pool = this.hullBuildSoundPool(type);
         if (pool.isEmpty()) {
            SoundEvent amb = this.getAmbientSound();
            pool = Collections.singletonList(amb != null ? amb : SoundEvents.field_187532_aV);
            this.hullDbg("SRPSounds pool empty for " + type + " — using fallback.");
         }

         SoundEvent chosen = (SoundEvent)pool.get(this.random.nextInt(pool.size()));
         float pitch = prof.basePitch + (this.random.nextFloat() - 0.5F) * prof.pitchJitter * 2.0F;
         IllusionLoudness loud = this.loudnessFor(type);
         float volume = clampf(loud.base + (this.random.nextFloat() - 0.5F) * loud.jitter * 2.0F, 0.01F, 1.0F);
         if (this.level instanceof ServerWorld) {
            this.level.playSound((PlayerEntity)null, pos.x, pos.y, pos.z, chosen, SoundCategory.HOSTILE, volume, pitch);
            ((ServerWorld)this.level).sendParticles(ParticleTypes.SMOKE_LARGE, pos.x, pos.y + 0.2, pos.z, 8, 0.08, 0.08, 0.08, 0.01, new int[0]);
         }

         if (player instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity)player).connection.send(new SPacketSoundEffect(chosen, SoundCategory.HOSTILE, pos.x, pos.y, pos.z, volume, pitch));
         }

         return true;
      }
   }

   protected void handleParasiteStatus() {
      int k = this.getParasiteStatus();
      if (this.getAttackCooldownAni() != 0 || k == 1 || k == 2 || k == 3) {
         if (this.getAttackCooldownAni() != 0) {
            int i = this.getAttackCooldownAni() - 1;
            this.setAttackCooldownAni(i);
         }

         if (k == 1 || k == 2 || k == 3) {
            if (this.getTarget() != null) {
               if (!this.getTarget().isAlive()) {
                  this.setTarget((LivingEntity)null);
                  this.setParasiteStatus(0);
               } else if (!this.canPull) {
                  this.setParasiteStatus(Math.min(k, 2));
               }
            } else {
               this.setParasiteStatus(0);
               this.setTarget((LivingEntity)null);
            }
         }
      }

   }

   public void setTargetedEntity(int entityId) {
      if (this.canPull || entityId == 0) {
         this.pulling = 0;
         this.canPull = true;
         this.entityData.set(TARGET_ENTITY, entityId);
      }
   }

   public boolean hasTargetedEntity() {
      if (!this.canPull) {
         return false;
      } else {
         return (Integer)this.entityData.get(TARGET_ENTITY) != 0;
      }
   }

   public LivingEntity getTargetedEntity() {
      if (!this.hasTargetedEntity()) {
         return null;
      } else if (this.level.isClientSide) {
         if (this.targetedEntity != null) {
            return this.targetedEntity;
         } else {
            Entity entity = this.level.getEntity((Integer)this.entityData.get(TARGET_ENTITY));
            if (entity instanceof LivingEntity) {
               this.targetedEntity = (LivingEntity)entity;
               return this.targetedEntity;
            } else {
               return null;
            }
         }
      } else {
         return this.getTarget();
      }
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      this.setSSS(false);
      this.timer = 0;
      return super.hurt(source, amount);
   }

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
                  tendril.setSkin(3);
                  tendril.copyPosition(this.leftTendril);
                  this.level.addFreshEntity(tendril);
                  this.level.remove(this.leftTendril);
                  this.level.broadcastEntityEvent(this, (byte)11);
                  this.cutResistances(SRPConfig.adaptedPointDamCap / 2);
                  SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketEntityBodyDead(this.getId(), id));
               }
            } else if (this.rightTendril.getId() == id) {
               this.rightTendrilHealth -= amount;
               if (this.rightTendrilHealth <= 0.0F) {
                  EntityTendril tendril = new EntityTendril(this.level);
                  tendril.setSkin(3);
                  tendril.copyPosition(this.rightTendril);
                  this.level.addFreshEntity(tendril);
                  this.level.remove(this.rightTendril);
                  this.level.broadcastEntityEvent(this, (byte)22);
                  this.cutResistances(SRPConfig.adaptedPointDamCap / 2);
                  SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketEntityBodyDead(this.getId(), id));
               }
            }

            return flag;
         }
      }
   }

   private IllusionType pickIllusionType() {
      float r = this.random.nextFloat();
      return r < 0.55F ? EntityHullAdapted.IllusionType.FOOTSTEP : (r < 0.9F ? EntityHullAdapted.IllusionType.AMBIENT : EntityHullAdapted.IllusionType.GROWL);
   }

   private SoundEvent srpSound(String fieldName) {
      try {
         Field f = SRPSounds.class.getField(fieldName);
         Object v = f.get((Object)null);
         if (v instanceof SoundEvent) {
            return (SoundEvent)v;
         }
      } catch (Throwable var4) {
      }

      return null;
   }

   private List<SoundEvent> srpFindMatchingSounds(String[] whoTokens, String[] whatTokens) {
      List<SoundEvent> out = new ArrayList();

      try {
         for(Field f : SRPSounds.class.getDeclaredFields()) {
            if (SoundEvent.class.isAssignableFrom(f.getType())) {
               f.setAccessible(true);
               Object v = f.get((Object)null);
               if (v instanceof SoundEvent) {
                  String name = f.getName().toUpperCase();
                  boolean whoOk = false;
                  boolean whatOk = false;

                  for(String w : whoTokens) {
                     if (name.contains(w)) {
                        whoOk = true;
                        break;
                     }
                  }

                  for(String w : whatTokens) {
                     if (name.contains(w)) {
                        whatOk = true;
                        break;
                     }
                  }

                  if (whoOk && whatOk) {
                     out.add((SoundEvent)v);
                  }
               }
            }
         }
      } catch (Throwable var16) {
      }

      if (out.isEmpty()) {
         SoundEvent amb = this.getAmbientSound();
         if (amb != null) {
            out.add(amb);
         } else {
            out.add(SoundEvents.field_187532_aV);
         }
      }

      return out;
   }

   private Vector3d pickOffset(PlayerEntity p, double minD, double maxD) {
      double dist = minD + this.random.nextDouble() * (maxD - minD);
      Vector3d look = p.func_70040_Z().normalize();
      Vector3d side = look.cross(new Vector3d((double)0.0F, (double)1.0F, (double)0.0F)).normalize();
      Vector3d dir;
      if (this.random.nextBoolean()) {
         dir = look.scale((double)-1.0F).add(side.scale((this.random.nextDouble() - (double)0.5F) * 0.6)).normalize();
      } else {
         dir = side.scale(this.random.nextBoolean() ? (double)1.0F : (double)-1.0F);
      }

      return new Vector3d(p.getX() + dir.x * dist, p.getY() + (double)(this.random.nextInt(3) - 1), p.getZ() + dir.z * dist);
   }

   private boolean hullPlayTypedIllusion(PlayerEntity player, IllusionType type) {
      if (player == null) {
         return false;
      } else {
         IllusionProfile prof = this.profileFor(type);
         Vector3d pos = this.pickOffset(player, prof.minDist, prof.maxDist);
         BlockPos bp = new BlockPos(pos.x, pos.y, pos.z);
         if (!this.level.hasChunkAt(bp)) {
            pos = new Vector3d((pos.x + player.getX()) * (double)0.5F, pos.y, (pos.z + player.getZ()) * (double)0.5F);
            bp = new BlockPos(pos.x, pos.y, pos.z);
            if (!this.level.hasChunkAt(bp)) {
               return false;
            }
         }

         List<SoundEvent> pool = this.hullBuildSoundPool(type);
         if (pool.isEmpty()) {
            return false;
         } else {
            SoundEvent chosen = (SoundEvent)pool.get(this.random.nextInt(pool.size()));
            float pitch = prof.basePitch + (this.random.nextFloat() - 0.5F) * prof.pitchJitter * 2.0F;
            if (this.level instanceof ServerWorld) {
               ((ServerWorld)this.level).playSound((PlayerEntity)null, pos.x, pos.y, pos.z, chosen, SoundCategory.HOSTILE, 1.0F, pitch);
            }

            if (player instanceof ServerPlayerEntity) {
               ((ServerPlayerEntity)player).connection.send(new SPacketSoundEffect(chosen, SoundCategory.HOSTILE, pos.x, pos.y, pos.z, 1.0F, pitch));
            }

            return true;
         }
      }
   }

   private IllusionProfile profileFor(IllusionType t) {
      switch (t) {
         case FOOTSTEP:
            return new IllusionProfile((double)8.0F, (double)14.0F, 1.0F, 0.1F);
         case AMBIENT:
            return new IllusionProfile((double)12.0F, (double)22.0F, 1.0F, 0.12F);
         case GROWL:
            return new IllusionProfile((double)16.0F, (double)28.0F, 0.98F, 0.14F);
         default:
            return new IllusionProfile((double)12.0F, (double)22.0F, 1.0F, 0.12F);
      }
   }

   private IllusionLoudness loudnessFor(IllusionType t) {
      switch (t) {
         case FOOTSTEP:
            return new IllusionLoudness(0.35F, 0.08F);
         case AMBIENT:
            return new IllusionLoudness(0.4F, 0.1F);
         case GROWL:
            return new IllusionLoudness(0.5F, 0.12F);
         default:
            return new IllusionLoudness(0.4F, 0.1F);
      }
   }

   private static float clampf(float v, float lo, float hi) {
      return v < lo ? lo : (v > hi ? hi : v);
   }

   public void setBodyPartDead(int id) {
      if (this.leftTendril.getId() == id) {
         this.level.remove(this.leftTendril);
      } else if (this.rightTendril.getId() == id) {
         this.level.remove(this.rightTendril);
      }

   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
         if (this.getSSS()) {
            float f = (float)this.getAttribute(Attributes.ATTACK_DAMAGE).getValue() * SRPConfigMobs.hulladaptedstealthdamage;
            if (entityIn instanceof LivingEntity) {
               f += EnchantmentHelper.getDamageBonus(this.getMainHandItem(), ((LivingEntity)entityIn).getMobType());
            }

            entityIn.hurt(DamageSource.mobAttack(this), f);
            this.setSSS(false);
            this.timer = 0;
         }

         if (!this.hasTargetedEntity()) {
            this.setTargetedEntity(entityIn.getId());
            ((LivingEntity)entityIn).addEffect(new EffectInstance(Effects.WEAKNESS, 60, 3, false, false));
         }
      }

      return flag;
   }

   public boolean attackEntityAsMobMinimum(LivingEntity entityIn, float damage) {
      boolean flag = super.attackEntityAsMobMinimum(entityIn, damage);
      if (flag && this.getSSS()) {
         this.setSSS(false);
         this.timer = 0;
      }

      return flag;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 2.0F;
   }

   @Override
   public void die(DamageSource cause) {
      if (!this.level.isClientSide) {
         if (!SRPConfigWorld.coloniesActivated && !this.canChangeVariant) {
            super.die(cause);
         } else if (ParasiteEventWorld.numberofColonies(this.level) < 1 && !this.canChangeVariant) {
            super.die(cause);
         } else {
            ParasiteEventEntity.checkColony(this.level, cause, this);
            ParasiteEventEntity.spawnNext(this, new EntityHull(this.level), true, false);
         }
      }
   }

   public void remove() {
      if (this.leftTendril != null) {
         this.level.remove(this.leftTendril);
      }

      if (this.rightTendril != null) {
         this.level.remove(this.rightTendril);
      }

      super.remove();
   }

   public boolean getSSS() {
      return (Boolean) this.entityData.get(CAM);
   }

   public void setSSS(boolean in) {
      this.entityData.set(CAM, in);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() == 0 && !this.hasEffect(Effects.INVISIBILITY) ? SRPSounds.AHULL_GROWL.get() : SRPSounds.MOBSILENCE.get();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.AHULL_HURT.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SRPSounds.AHULL_DEATH.get();
   }

   @Override
   public boolean scaryOrbEffect(LivingEntity in, int mobs) {
      boolean flag = super.scaryOrbEffect(in, mobs);
      if (flag) {
         ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.hulladaptedOrbEffects, mobs);
      }

      return flag;
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(SRPSounds.HEAVY_STEPS_TWO.get(), 0.15F, 1.0F);
   }

   public void onSyncedDataUpdated(DataParameter<?> key) {
      super.onSyncedDataUpdated(key);
      if (TARGET_ENTITY.equals(key)) {
         this.targetedEntity = null;
      }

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

   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("parasiteleftTendril", this.leftTendrilHealth);
      compound.putFloat("parasiterightTendril", this.rightTendrilHealth);
   }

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

   @OnlyIn(Dist.CLIENT)
   public float getLeft() {
      return this.leftTendrilHealth;
   }

   @OnlyIn(Dist.CLIENT)
   public float getRight() {
      return this.rightTendrilHealth;
   }

   @OnlyIn(Dist.CLIENT)
   public void handleEntityEvent(byte id) {
      if (id == 11) {
         this.leftTendrilHealth = 0.0F;
      } else if (id == 22) {
         this.rightTendrilHealth = 0.0F;
      } else {
         super.handleEntityEvent(id);
      }

   }

   private static boolean anyContains(String hay, String... needles) {
      for(String n : needles) {
         if (hay.contains(n)) {
            return true;
         }
      }

      return false;
   }

   private List<SoundEvent> hullBuildSoundPool(IllusionType type) {
      String[] who = new String[]{"HULL", "MANDUCATOR"};
      String[] what;
      switch (type) {
         case FOOTSTEP:
            what = new String[]{"STEP", "FOOT", "WALK", "MOVE"};
            break;
         case AMBIENT:
            what = new String[]{"AMBIENT", "IDLE", "BREATH"};
            break;
         case GROWL:
            what = new String[]{"GROWL", "ROAR", "ALERT", "SNARL", "SCREAM"};
            break;
         default:
            what = new String[]{"AMBIENT"};
      }

      List<SoundEvent> out = new ArrayList();

      try {
         for(Field f : SRPSounds.class.getDeclaredFields()) {
            if (SoundEvent.class.isAssignableFrom(f.getType())) {
               f.setAccessible(true);
               Object v = f.get((Object)null);
               if (v instanceof SoundEvent) {
                  SoundEvent s = (SoundEvent)v;
                  String fieldName = f.getName().toUpperCase();
                  String regName = String.valueOf(s.func_187503_a()).toUpperCase();
                  if (!regName.contains("SILENCE") && !fieldName.contains("SILENCE")) {
                     boolean whoOk = anyContains(fieldName, who) || anyContains(regName, who);
                     boolean whatOk = anyContains(fieldName, what) || anyContains(regName, what);
                     if (whoOk && whatOk) {
                        out.add(s);
                     }
                  }
               }
            }
         }
      } catch (Throwable var15) {
      }

      return out;
   }

   private void dumpSRPSoundsOnce() {
      if (!this.hullDumpedSounds && !this.level.isClientSide) {
         this.hullDumpedSounds = true;
         StringBuilder sb = new StringBuilder("[Hull] SRPSounds detected:");

         try {
            for(Field f : SRPSounds.class.getDeclaredFields()) {
               if (SoundEvent.class.isAssignableFrom(f.getType())) {
                  f.setAccessible(true);
                  Object v = f.get((Object)null);
                  if (v instanceof SoundEvent) {
                     SoundEvent s = (SoundEvent)v;
                     sb.append("\n - ").append(f.getName()).append(" -> ").append(s.func_187503_a());
                  }
               }
            }
         } catch (Throwable var8) {
         }

         System.out.println(sb.toString());
      }
   }

   static {
      HULL_FAKE_SOUNDS = new SoundEvent[]{SoundEvents.field_187532_aV, SoundEvents.field_187689_f, SoundEvents.field_187817_fK, SoundEvents.field_187579_bV};
      CAM = EntityDataManager.defineId(EntityHullAdapted.class, DataSerializers.BOOLEAN);
      TARGET_ENTITY = EntityDataManager.defineId(EntityHullAdapted.class, DataSerializers.INT);
   }

   private static enum CloakPhase {
      IDLE,
      PRE_CLOAK,
      CLOAKED,
      PRE_DECLOAK;
   }

   private static enum IllusionType {
      FOOTSTEP,
      AMBIENT,
      GROWL;
   }

   private static class IllusionProfile {
      final double minDist;
      final double maxDist;
      final float basePitch;
      final float pitchJitter;

      IllusionProfile(double minDist, double maxDist, float basePitch, float pitchJitter) {
         this.minDist = minDist;
         this.maxDist = maxDist;
         this.basePitch = basePitch;
         this.pitchJitter = pitchJitter;
      }
   }

   private static class IllusionLoudness {
      final float base;
      final float jitter;

      IllusionLoudness(float base, float jitter) {
         this.base = base;
         this.jitter = jitter;
      }
   }
   private static final double HULL_SEARCH_RADIUS = (double)48.0F;
   private static final int HULL_FAKE_COOLDOWN_MIN_T = 400;
   private static final int HULL_FAKE_COOLDOWN_MAX_T = 600;
   private static final boolean HULL_FAKE_DEBUG = false;
   private static final boolean HULL_FAKE_FORCE_ENABLE = true;
   private static final double HULL_FAKE_MIN_DIST = (double)22.0F;
   private static final double HULL_FAKE_MAX_DIST = (double)46.0F;
   private static final float HULL_FAKE_VOLUME = 1.0F;
   private static final float HULL_FAKE_PITCH_JIT = 0.1F;
   private static final SoundEvent[] HULL_FAKE_SOUNDS;
   private int hullFakeCooldown = 0;
   private EntityBody leftTendril;
   private EntityBody rightTendril;
   private float leftTendrilHealth;
   private float rightTendrilHealth;
}