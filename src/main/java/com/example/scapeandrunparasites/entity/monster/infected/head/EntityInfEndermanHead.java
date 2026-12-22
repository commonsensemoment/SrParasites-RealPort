package com.example.scapeandrunparasites.entity.monster.infected.head;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanMelt;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooM;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityMudo;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfEnderman;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IndirectEntityDamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EntityTeleportEvent;

public class EntityInfEndermanHead extends EntityPInfected {
   private static final DataParameter<Boolean> SCREAMING = EntityDataManager.defineId(EntityInfEndermanHead.class, DataSerializers.BOOLEAN);
   private static final UUID ATTACKING_SPEED_BOOST_ID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
   private static final AttributeModifier ATTACKING_SPEED_BOOST = new AttributeModifier(ATTACKING_SPEED_BOOST_ID, "Attacking speed boost", 0.15D, AttributeModifier.Operation.ADDITION);
   private int targetChangeTime;
   private double targetX;
   private double targetY;
   private double targetZ;
   private int ally;
   private EntityParasiteBase toTele;

   public EntityInfEndermanHead(EntityType<? extends EntityInfEndermanHead> type, World worldIn) {
      super(type, worldIn);
      this.killcount = (double)-10.0F;
      this.attackSpeedT = 15;
   }

   public EntityInfEndermanHead(World worldIn) {
      this(SRPEntities.INF_ENDERMAN_HEAD.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 69;
   }

   @Override
   public int canSpawnByIDData() {
      return SRPConfigMobs.infendermanCanSpawnAssimilatedNat;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new EntityAISkill(this, 40, 100, 3, true, 14));
      this.setskillLeapValues(0.7F, (double)2.5F, 0);
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, false, new Class[0]));
      this.goalSelector.addGoal(0, new SwimGoal(this));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.4F));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)-1.0F));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal(this, EntityInhooM.class, true));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.INFENDERMAN_HEADHEALTH)
              .add(Attributes.MOVEMENT_SPEED, 0.4D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.INFENDERMAN_HEADDAMAGE)
              .add(Attributes.FOLLOW_RANGE, 32.0D);
   }

   @Override
   public void setTarget(@Nullable LivingEntity entitylivingbaseIn) {
      super.setTarget(entitylivingbaseIn);
      ModifiableAttributeInstance iattributeinstance = this.getAttribute(Attributes.MOVEMENT_SPEED);
      if (entitylivingbaseIn == null) {
         this.targetChangeTime = 0;
         this.entityData.set(SCREAMING, false);
         if (iattributeinstance != null) {
            iattributeinstance.removeModifier(ATTACKING_SPEED_BOOST);
         }
      } else {
         this.targetChangeTime = this.tickCount;
         this.entityData.set(SCREAMING, true);
         if (iattributeinstance != null && !iattributeinstance.hasModifier(ATTACKING_SPEED_BOOST)) {
            iattributeinstance.addTransientModifier(ATTACKING_SPEED_BOOST);
         }
      }
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SCREAMING, false);
   }

   public void aiStep() {
      super.aiStep();
      if (this.level.isClientSide) {
         for(int i = 0; i < 2; ++i) {
            this.level.addParticle(ParticleTypes.PORTAL, this.getX() + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight, this.getY() + this.random.nextDouble() * (double)this.height - (double)0.25F, this.getZ() + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight, (this.random.nextDouble() - (double)0.5F) * (double)2.0F, -this.random.nextDouble(), (this.random.nextDouble() - (double)0.5F) * (double)2.0F, new int[0]);
         }
      } else {
         if (this.getTarget() != null && this.tickCount % 20 == 0 && this.distanceToSqr(this.getTarget()) > (double)4.0F && this.random.nextInt(SRPConfigMobs.infendermantelefreq * 2) == 0 && !this.teleportAllies()) {
            this.teleportRandomly();
         }

         if (SRPConfigSystems.disloGiveBodies && this.isAlive() && this.srpTicks == 10 && SRPSaveData.get(this.level).getCurrentCode(SRPSaveData.getDimId(this.level), 20) >= 1) {
            ParasiteEventEntity.spawnNext(this, new EntityInfEnderman(this.level), true, false);
            return;
         }
      }

      if (this.ally > 0 && !this.level.isClientSide) {
         ++this.ally;
         this.teleportAlly();
      }

      this.jumping = false;
   }

   protected boolean teleportAllies() {
      if (0 >= this.ally && SRPConfigMobs.infendermanteleally) {
         LivingEntity target = this.getTarget();
         if (target == null) {
            return false;
         } else {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(64.0D);
            List<EntityParasiteBase> moblist = this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb);

            for (EntityParasiteBase mob : moblist) {
               if (mob instanceof EntityMudo && mob.getTarget() == null && this.teleportToEntity(mob, 1.0D)) {
                  this.setCoordTarget(target.getX(), target.getY(), target.getZ());
                  this.toTele = mob;
                  this.setWorkTask(false);
                  this.ally = 1;
                  return true;
               }
            }

            for (EntityParasiteBase mob : moblist) {
               if (mob instanceof EntityPInfected && 0.7F >= mob.getBbWidth() && 0.9F >= mob.getBbHeight() && mob != this && mob.getTarget() == null && 15 >= mob.getParasiteType() && (!(mob instanceof EntityCanMelt) || !((EntityCanMelt) mob).isMelting()) && this.teleportToEntity(mob, 1.0D)) {
                  this.setCoordTarget(target.getX(), target.getY(), target.getZ());
                  this.toTele = mob;
                  this.setWorkTask(false);
                  this.ally = 1;
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private void teleportAlly() {
      if (this.ally >= 8) {
         if (this.toTele != null) {
            if (!this.toTele.isAlive()) {
               this.toTele = null;
               this.ally = 0;
               this.setWorkTask(true);
               boolean flag2 = false;
               for (int lag2 = 10; !flag2 && lag2 > 0; --lag2) {
                  flag2 = this.teleportToPos(this.targetX, this.targetY, this.targetZ, 8.0D);
               }
               return;
            }

            boolean flag1 = false;
            for (int lag1 = 10; !flag1 && lag1 > 0; --lag1) {
               flag1 = this.teleportToPos(this.targetX, this.targetY, this.targetZ, 8.0D);
               if (flag1) {
                  break;
               }
            }

            if (flag1) {
               this.toTele.copyPosition(this);
               if (this.toTele.getParasiteIDRegister() != 59 && this.toTele.getParasiteIDRegister() != 69) {
                  this.toTele.hurt(DamageSource.FALL, SRPConfigMobs.infendermanTeleDamage);
               }

               if (this.isOnFire() && this.random.nextBoolean()) {
                  this.toTele.setSecondsOnFire(8);
               }

               this.level.playSound((PlayerEntity) null, this.toTele.xo, this.toTele.yo, this.toTele.zo, SRPSounds.INFECTEDENDERMAN_PORTAL.get(), this.getSoundSource(), 1.0F, 1.0F);
               LivingEntity target = this.getTarget();
               if (target != null && target.isAlive()) {
                  this.toTele.setTarget(target);
               }
            }
         } else {
            boolean flag2 = false;
            for (int lag2 = 10; !flag2 && lag2 > 0; --lag2) {
               flag2 = this.teleportToPos(this.targetX, this.targetY, this.targetZ, 8.0D);
            }
         }
         this.setWorkTask(true);
         this.ally = 0;
         this.toTele = null;
      }
   }
   protected boolean teleportRandomly() {
      double d0 = this.getX() + (this.random.nextDouble() - 0.5D) * 64.0D;
      double d1 = this.getY() + (double) (this.random.nextInt(64) - 32);
      double d2 = this.getZ() + (this.random.nextDouble() - 0.5D) * 64.0D;
      return this.teleport(d0, d1, d2);
   }
   protected boolean teleportToEntity(Entity in, double dis) {
      double d1 = in.getX() + (this.random.nextDouble() - 0.5D) * dis;
      double d2 = in.getY() + (double) (this.random.nextInt(16) - 8) * dis;
      double d3 = in.getZ() + (this.random.nextDouble() - 0.5D) * dis;
      return this.teleport(d1, d2, d3);
   }
   protected boolean teleportToPos(double x, double y, double z, double dis) {
      double d1 = x + (this.random.nextDouble() - 0.5D) * dis;
      double d2 = y + (double) (this.random.nextInt(16) - 8) * dis;
      double d3 = z + (this.random.nextDouble() - 0.5D) * dis;
      return this.teleport(d1, d2, d3);
   }
   private boolean teleport(double x, double y, double z) {
      EntityTeleportEvent.EnderEntity event = new EntityTeleportEvent.EnderEntity(this, x, y, z);
      if (MinecraftForge.EVENT_BUS.post(event)) {
         return false;
      } else {
         boolean flag = this.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), false);
         if (flag) {
            this.level.playSound((PlayerEntity) null, this.xo, this.yo, this.zo, SRPSounds.INFECTEDENDERMAN_PORTAL.get(), this.getSoundSource(), 1.0F, 1.0F);
            this.playSound(SRPSounds.INFECTEDENDERMAN_PORTAL.get(), 1.0F, 1.0F);
         }
         return flag;
      }
   }
   @Override
   public boolean randomTeleport(double x, double y, double z, boolean showParticles) {
      double d0 = this.getX();
      double d1 = this.getY();
      double d2 = this.getZ();
      double targetY = y;
      boolean flag = false;
      BlockPos blockpos = new BlockPos(x, y, z);
      World world = this.level;
      Random random = this.getRandom();
      if (world.hasChunkAt(blockpos)) {
         boolean flag1 = false;
         while (!flag1 && blockpos.getY() > 0) {
            BlockPos blockpos1 = blockpos.below();
            BlockState iblockstate = world.getBlockState(blockpos1);
            if (!iblockstate.getMaterial().blocksMotion() && !(iblockstate.getBlock() instanceof FlowingFluidBlock)) {
               --targetY;
               blockpos = blockpos1;
            } else {
               flag1 = true;
            }
         }
         if (flag1) {
            this.teleport(x, targetY, z);
            if (world.noCollision(this, this.getBoundingBox()) && !world.containsAnyLiquid(this.getBoundingBox())) {
               flag = true;
            }
         }
      }
      if (!flag) {
         this.teleport(d0, d1, d2);
         return false;
      } else {
         for (int j = 0; 128 > j; ++j) {
            double d6 = (double) j / 127.0D;
            float f = (random.nextFloat() - 0.5F) * 0.2F;
            float f1 = (random.nextFloat() - 0.5F) * 0.2F;
            float f2 = (random.nextFloat() - 0.5F) * 0.2F;
            double d3 = d0 + (this.getX() - d0) * d6 + (random.nextDouble() - 0.5D) * (double) this.getBbWidth() * 2.0D;
            double d4 = d1 + (this.getY() - d1) * d6 + random.nextDouble() * (double) this.getBbHeight();
            double d5 = d2 + (this.getZ() - d2) * d6 + (random.nextDouble() - 0.5D) * (double) this.getBbWidth() * 2.0D;
            world.addParticle(ParticleTypes.PORTAL, d3, d4, d5, (double) f, (double) f1, (double) f2);
         }
         this.getNavigation().stop();
         return true;
      }
   }
   private void setCoordTarget(double x, double y, double z) {
      this.targetX = x;
      this.targetY = y;
      this.targetZ = z;
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      if (this.isInvulnerableTo(source)) {
         return false;
      } else if (source instanceof IndirectEntityDamageSource) {
         for(int i = 0; i < 64; ++i) {
            if (this.teleportRandomly()) {
               return true;
            }
         }

         return false;
      } else {
         boolean flag = super.hurt(source, amount);
         if (source.isBypassArmor() && this.random.nextInt(SRPConfigMobs.infendermantelefreq * 2) == 0 && !this.teleportAllies()) {
            this.teleportRandomly();
         }

         return flag;
      }
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      if (entityIn instanceof EntityInhooM && entityIn.isAlive() && this.isAlive()) {
         ParasiteEventEntity.spawnNext(this, new EntityInfEnderman(this.level), true, false);
         ((EntityParasiteBase)entityIn).particleStatus((byte)7);
         entityIn.remove();
         return true;
      } else {
         boolean flag = super.doHurtTarget(entityIn);
         if (flag) {
            if (this.random.nextDouble() < (double)SRPConfig.infectedBleedingChance && entityIn instanceof LivingEntity) {
               SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity)entityIn, 100, 0);
            }

            if (this.random.nextInt(SRPConfigMobs.infendermantelefreq * 2) == 0 && !this.teleportAllies()) {
               this.teleportRandomly();
            }
         }

         return flag;
      }
   }
   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 0.8F;
   }
   @Override
   public boolean canAttackType(EntityType<?> cls) {
      if (cls != EntityType.PLAYER) {
         ResourceLocation loc = cls.getRegistryName();
         if (loc == null) {
            return true;
         }
         String name = loc.toString();
         if (name.contains("srparasites") && cls != SRPEntities.INHOO_M.get()) {
            return false;
         } else {
            return !SRPConfig.mobAttackingFull || !ParasiteEventEntity.checkName(name, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
         }
      } else {
         return true;
      }
   }
   public boolean isScreaming() {
      return this.entityData.get(SCREAMING);
   }
   @Override
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return super.causeFallDamage(distance, damageMultiplier * 0.3F);
   }
   @Override
   protected void playStepSound(BlockPos pos, BlockState blockIn) {
      this.playSound(this.getStepSound(), this.getSoundVolume(), this.getVoicePitch());
   }
   protected SoundEvent getStepSound() {
      return SRPSounds.SMALL_STEPS.get();
   }
}