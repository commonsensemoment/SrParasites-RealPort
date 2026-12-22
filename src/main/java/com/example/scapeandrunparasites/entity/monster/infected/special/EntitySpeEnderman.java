package com.example.scapeandrunparasites.entity.monster.infected.special;

import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAssimara;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import java.util.Random;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IndirectEntityDamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

public class EntitySpeEnderman extends EntityPAssimara {
   private static final UUID ATTACKING_SPEED_BOOST_ID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
   private static final AttributeModifier ATTACKING_SPEED_BOOST;
   private static final DataParameter<Boolean> SCREAMING;
   private int lastCreepySound;
   private int targetChangeTime;
   private int toTeleCool;
   private int spotCool;
   private String tpPlayerName;
   private static final DataParameter<Integer> TARGET_ENTITY;
   private LivingEntity targetedEntity;
   private int pulling;
   private boolean canPull;

   public EntitySpeEnderman(EntityType<? extends EntitySpeEnderman> type, World worldIn) {
      super(type, worldIn);
      this.canModRender = 0;
      this.type = 14;
      this.goalSelector.removeGoal(this.folow);
      this.killcount = (double)-10.0F;
      this.maxUpStep = 1.0F;
      this.tpPlayerName = null;
      this.noCulling = true;
      this.canPull = true;
   }
   
   public EntitySpeEnderman(World worldIn) {
      this(SRPEntities.SPEENDERMAN.get(), worldIn);
   }

   public int getIDSpawn() {
      return 59;
   }

   public int getParasiteIDRegister() {
      return 321;
   }

   public int canSpawnByIDData() {
      return SRPConfigMobs.infendermanCanSpawnAssimilatedNat;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.2, false, (double)0.0F));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(2, new EntityAIEvade(this, 20, 0, 1.35, true, 7, true));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes();
   }

   public void setTarget(@Nullable LivingEntity entitylivingbaseIn) {
      boolean flag = this.getTarget() == null;
      super.setTarget(entitylivingbaseIn);
      ModifiableAttributeInstance iattributeinstance = this.getAttribute(Attributes.MOVEMENT_SPEED);
      if (entitylivingbaseIn == null) {
         this.targetChangeTime = 0;
         this.entityData.set(SCREAMING, false);
         iattributeinstance.removeModifier(ATTACKING_SPEED_BOOST);
      } else {
         this.targetChangeTime = this.tickCount;
         this.entityData.set(SCREAMING, true);
         if (flag) {
            this.spotCool = SRPConfigMobs.infendermansaw;
            if (entitylivingbaseIn instanceof PlayerEntity) {
               if (this.tpPlayerName != null) {
                  if (!this.tpPlayerName.equals(((PlayerEntity)entitylivingbaseIn).getString())) {
                     this.tpPlayerName = ((PlayerEntity)entitylivingbaseIn).getString();
                     this.level.playSound((PlayerEntity)null, entitylivingbaseIn.xo, entitylivingbaseIn.yo, entitylivingbaseIn.zo, SRPSounds.ASSENDERMAN_PORTAL.get(), this.getSoundSource(), 0.3F, 1.0F);
                  }
               } else {
                  this.tpPlayerName = ((PlayerEntity)entitylivingbaseIn).getString();
                  this.level.playSound((PlayerEntity)null, entitylivingbaseIn.xo, entitylivingbaseIn.yo, entitylivingbaseIn.zo, SRPSounds.ASSENDERMAN_PORTAL.get(), this.getSoundSource(), 0.3F, 1.0F);
               }
            } else {
               this.tpPlayerName = null;
            }
         }

         if (!iattributeinstance.hasModifier(ATTACKING_SPEED_BOOST)) {
            iattributeinstance.addTransientModifier(ATTACKING_SPEED_BOOST);
         }
      }

   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SCREAMING, false);
      this.entityData.define(TARGET_ENTITY, 0);
   }

   public void causeFallDamage(float distance, float damageMultiplier) {
      if (distance >= 60.0F) {
         super.causeFallDamage(distance, damageMultiplier);
      }

   }

   public void playEndermanSound() {
      if (this.tickCount >= this.lastCreepySound + 400) {
         this.lastCreepySound = this.tickCount;
         if (!this.isSilent()) {
            this.level.playLocalSound(this.getX(), this.getY() + (double)this.getStandingEyeHeight(), this.getZ(), SoundEvents.ENDERMAN_STARE, this.getSoundSource(), 2.5F, 1.0F, false);
         }
      }

   }

   public void onSyncedDataUpdated(DataParameter<?> key) {
      super.onSyncedDataUpdated(key);
      if (TARGET_ENTITY.equals(key)) {
         this.targetedEntity = null;
      }

   }

   public void push(Entity entityIn) {
      if (this.getTargetedEntity() == null || this.getTargetedEntity() != entityIn) {
         super.push(entityIn);
      }
   }

   public void aiStep() {
      super.aiStep();
      if (this.level.isClientSide) {
         for(int i = 0; i < 2; ++i) {
            this.level.addParticle(ParticleTypes.PORTAL, this.getX() + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight, this.getY() + this.random.nextDouble() * (double)this.height - (double)0.25F, this.getZ() + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight, (this.random.nextDouble() - (double)0.5F) * (double)2.0F, -this.random.nextDouble(), (this.random.nextDouble() - (double)0.5F) * (double)2.0F, new int[0]);
         }
      } else {
         if (this.getTarget() != null && this.tickCount % 20 == 0 && this.distanceToSqr(this.getTarget()) > (double)4.0F && this.random.nextInt(SRPConfigMobs.infendermantelefreq) == 0) {
            this.teleportRandomly();
         }

         if (this.spotCool >= 0) {
            --this.spotCool;
         }

         if (this.toTeleCool >= 0) {
            --this.toTeleCool;
         }

         if (this.srpTicks == 10 && this.hasEffect(SRPPotions.RAGE_E.get())) {
            this.spotCool = 0;
            this.toTeleCool = 0;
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

      this.jumping = false;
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

   protected boolean teleportRandomly() {
      if (this.spotCool > 0) {
         return false;
      } else if (this.getTargetedEntity() != null) {
         return false;
      } else if (this.getTargetedEntity() != null) {
         return false;
      } else {
         double d0 = this.getX() + (this.random.nextDouble() - (double)0.5F) * (double)64.0F;
         double d1 = this.getY() + (double)(this.random.nextInt(64) - 32);
         double d2 = this.getZ() + (this.random.nextDouble() - (double)0.5F) * (double)64.0F;
         return this.getTarget() != null && this.getTarget().distanceToSqr(d0, d1, d2) < (double)10.0F ? false : this.teleportTo(d0, d1, d2);
      }
   }

   protected boolean teleportToEntity(Entity in, double dis) {
      double d1 = in.getX() + (this.random.nextDouble() - (double)0.5F) * dis;
      double d2 = in.getY() + (double)(this.random.nextInt(16) - 8) * dis;
      double d3 = in.getZ() + (this.random.nextDouble() - (double)0.5F) * dis;
      return this.teleportTo(d1, d2, d3);
   }

   protected boolean teleportToPos(double x, double y, double z, double dis) {
      double d1 = x + (this.random.nextDouble() - (double)0.5F) * dis;
      double d2 = y + (double)(this.random.nextInt(16) - 8) * dis;
      double d3 = z + (this.random.nextDouble() - (double)0.5F) * dis;
      return this.getTarget() != null && this.getTarget().distanceToSqr(d1, d2, d3) < (double)10.0F ? false : this.teleportTo(d1, d2, d3);
   }

   protected boolean teleportEntityTo(EntityParasiteBase in, double x, double y, double z, double dis) {
      double d1 = x + (this.random.nextDouble() - (double)0.5F) * dis;
      double d2 = y + (double)(this.random.nextInt(16) - 8) * dis;
      double d3 = z + (this.random.nextDouble() - (double)0.5F) * dis;
      return this.teleportTo(in, d1, d2, d3);
   }

   private boolean teleportTo(double x, double y, double z) {
      EnderTeleportEvent event = new EnderTeleportEvent(this, x, y, z, 0.0F);
      if (MinecraftForge.EVENT_BUS.post(event)) {
         return false;
      } else {
         boolean flag = this.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ());
         if (flag) {
            this.level.playSound((PlayerEntity)null, this.xo, this.yo, this.zo, SRPSounds.ASSENDERMAN_PORTAL.get(), this.getSoundSource(), 1.0F, 1.0F);
            this.playSound(SRPSounds.ASSENDERMAN_PORTAL.get(), 1.0F, 1.0F);
         }

         return flag;
      }
   }

   public boolean randomTeleport(double x, double y, double z) {
      double d0 = this.getX();
      double d1 = this.getY();
      double d2 = this.getZ();
      this.getX() = x;
      this.getY() = y;
      this.getZ() = z;
      boolean flag = false;
      BlockPos blockpos = new BlockPos(this);
      World world = this.level;
      Random random = this.getRandom();
      if (world.hasChunkAt(blockpos)) {
         boolean flag1 = false;

         while(!flag1 && blockpos.getY() > 0) {
            BlockPos blockpos1 = blockpos.below();
            BlockState iblockstate = world.getBlockState(blockpos1);
            if (!iblockstate.getMaterial().blocksMotion() && !(iblockstate.getBlock() instanceof FlowingFluidBlock)) {
               --this.getY();
               blockpos = blockpos1;
            } else {
               flag1 = true;
            }
         }

         if (flag1) {
            this.setPos(this.getX(), this.getY(), this.getZ());
            if (world.noCollision(this, this.getBoundingBox()).isEmpty() && !world.containsAnyLiquid(this.getBoundingBox())) {
               flag = true;
            }
         }
      }

      if (!flag) {
         this.setPos(d0, d1, d2);
         return false;
      } else {
         int i = 128;

         for(int j = 0; j < 128; ++j) {
            double d6 = (double)j / (double)127.0F;
            float f = (random.nextFloat() - 0.5F) * 0.2F;
            float f1 = (random.nextFloat() - 0.5F) * 0.2F;
            float f2 = (random.nextFloat() - 0.5F) * 0.2F;
            double d3 = d0 + (this.getX() - d0) * d6 + (random.nextDouble() - (double)0.5F) * (double)this.orbHeight * (double)2.0F;
            double d4 = d1 + (this.getY() - d1) * d6 + random.nextDouble() * (double)this.height;
            double d5 = d2 + (this.getZ() - d2) * d6 + (random.nextDouble() - (double)0.5F) * (double)this.orbHeight * (double)2.0F;
            world.addParticle(ParticleTypes.PORTAL, d3, d4, d5, (double)f, (double)f1, (double)f2, new int[0]);
         }

         if (this instanceof CreatureEntity) {
            ((CreatureEntity)this).getNavigation().stop();
         }

         return true;
      }
   }

   private boolean teleportTo(EntityParasiteBase in, double x, double y, double z) {
      EnderTeleportEvent event = new EnderTeleportEvent(this, x, y, z, 0.0F);
      if (MinecraftForge.EVENT_BUS.post(event)) {
         return false;
      } else {
         boolean flag = in.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ());
         if (flag) {
            in.level.playSound((PlayerEntity)null, in.xo, in.yo, in.zo, SoundEvents.ENDERMAN_TELEPORT, in.getSoundSource(), 1.0F, 1.0F);
            in.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
         }

         return flag;
      }
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      this.spotCool = 0;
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
         if (source.isBypassArmor() && this.random.nextInt(SRPConfigMobs.infendermantelefreq) == 0) {
            this.teleportRandomly();
         }

         return flag;
      }
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
         if (!this.hasTargetedEntity()) {
            this.setTargetedEntity(entityIn.getId());
            ((LivingEntity)entityIn).addEffect(new EffectInstance(Effects.WEAKNESS, 60, 3, false, false));
         }

         if (this.random.nextDouble() < (double)SRPConfig.infectedBleedingChance && entityIn instanceof LivingEntity) {
            SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity)entityIn, 100, 0);
         }

         if (this.random.nextInt(SRPConfigMobs.infendermantelefreq) == 0) {
            this.teleportRandomly();
         }
      }

      return flag;
   }

   public void killed(LivingEntity entityLivingIn) {
      super.killed(entityLivingIn);
      this.tpPlayerName = null;
   }

   public boolean isScreaming() {
      return (Boolean)this.entityData.get(SCREAMING);
   }

   public float getStandingEyeHeight() {
      return this.height * 0.88F;
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.ASSENDERMAN_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.ASSENDERMAN_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.ASSENDERMAN_DEATH.get();
   }

   protected SoundEvent getStepSound() {
      return SoundEvents.ZOMBIE_VILLAGER_STEP;
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(this.getStepSound(), 0.15F, 1.0F);
   }

   public ILivingEntityData finalizeSpawn(DifficultyInstance difficulty, ILivingEntityData livingdata) {
      ILivingEntityData floo = super.finalizeSpawn(difficulty, livingdata);
      return floo;
   }

   static {
      ATTACKING_SPEED_BOOST = (new AttributeModifier(ATTACKING_SPEED_BOOST_ID, "Attacking speed boost", (double)0.15F, 0)).func_111168_a(false);
      SCREAMING = EntityDataManager.defineId(EntitySpeEnderman.class, DataSerializers.BOOLEAN);
      TARGET_ENTITY = EntityDataManager.defineId(EntitySpeEnderman.class, DataSerializers.INT);
   }
}
