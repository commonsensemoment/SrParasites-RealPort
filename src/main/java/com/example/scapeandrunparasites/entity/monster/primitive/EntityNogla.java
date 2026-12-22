package com.example.scapeandrunparasites.entity.monster.primitive;

import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.EntityHitbox;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIDiveBomb;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.EntityAIWaterLeapAtTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPPrimitive;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityNoglaAdapted;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.Locale;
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
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityNogla extends EntityPPrimitive {
    private int attacking;
    private double targetX;
    private double targetY;
    private double targetZ;
    private boolean skillCharge;

   public EntityNogla(EntityType<? extends EntityNogla> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.skillCharge = false;
      this.head = new EntityHitbox(this, 1.6F, 0.9F, 2.2F, 0.7F, 0.8F, 1.25F);
      this.hitboxes = new EntityHitbox[]{this.head};
   }

    public EntityNogla(World worldIn) {
        this(SRPEntities.NOGLA.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 10;
    }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.095));
      this.goalSelector.addGoal(1, new EntityAIDiveBomb(this, 1200, 60, 3.8, 3.0F));
      this.goalSelector.addGoal(2, new EntityAIWaterLeapAtTargetStatus(this, 0.7F, (double)1.5F, 3, 20, 0));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)8.0F));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(2, new EntityAISkill(this, 40, 32, 8, true, 1));
      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 2, 16));
      this.goalSelector.addGoal(2, new EntityAIEvade(this, 55, 10, (double)4.0F));
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(RICARDO_BALD, false);
   }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.NOGLA_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.NOGLA_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.31234D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.NOGLA_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.NOGLA_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
    }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide && this.tickCount % 20 == 0 && this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
         ParasiteEventEntity.spawnNext(this, new EntityNoglaAdapted(this.level), true, true);
      }

      if (!this.level.isClientSide && this.isRicardoBald() && this.tickCount % 20 == 0) {
         this.applyPermanentRicardoRage();
      }

      if (this.level.isClientSide && this.isRicardoVariant() && (this.tickCount & 3) == 0) {
         for(int i = 0; i < 3; ++i) {
            double x = this.getX() + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight * 1.6;
            double y = this.getY() + this.random.nextDouble() * (double)this.height * 0.9;
            double z = this.getZ() + (this.random.nextDouble() - (double)0.5F) * (double)this.orbHeight * 1.6;
            float r = 1.0F;
            float g = 0.25F;
            float b = 0.75F;
            this.level.addParticle(ParticleTypes.SPELL_MOB_AMBIENT, x, y, z, (double)r, (double)g, (double)b, new int[0]);
         }
      }

   }

   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("RicardoBald", (Boolean)this.entityData.get(RICARDO_BALD));
   }

   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
      this.entityData.set(RICARDO_BALD, compound.getBoolean("RicardoBald"));
      if (!this.level.isClientSide && this.isRicardoBald()) {
         this.applyPermanentRicardoRage();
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
        return 2.4F;
    }

   public void die(DamageSource cause) {
      if (!this.level.isClientSide) {
         if (this.isRicardoVariant()) {
            this.func_70099_a(new ItemStack(SRPItems.bookofvengeance.get(), 1), 0.0F);
         }

         if (!SRPConfigWorld.coloniesActivated && !this.canChangeVariant) {
            super.die(cause);
         } else if (ParasiteEventWorld.numberofColonies(this.level) < 1 && !this.canChangeVariant) {
            super.die(cause);
         } else {
            ParasiteEventEntity.checkColony(this.level, cause, this);
            ParasiteEventEntity.spawnNext(this, new EntityLesh(this.level), true, false);
         }
      }

   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      boolean flag = super.doHurtTarget(entityIn);
      if (flag) {
         if (entityIn instanceof LivingEntity) {
            ((LivingEntity)entityIn).addEffect(new EffectInstance(Effects.POISON, 100));
            switch (this.getSkin()) {
               case 5:
                  SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), (LivingEntity)entityIn, 40, 0);
                  break;
               case 6:
                  SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), (LivingEntity)entityIn, 40, 0);
            }
         }

         if (!this.level.isClientSide && entityIn instanceof SlimeEntity && this.getRandom().nextFloat() < 0.1F) {
            double dx = entityIn.getX() - this.getX();
            double dz = entityIn.getZ() - this.getZ();
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len < 1.0E-4) {
               dx = this.getRandom().nextDouble() - (double)0.5F;
               dz = this.getRandom().nextDouble() - (double)0.5F;
               len = Math.sqrt(dx * dx + dz * dz);
            }

            dx /= len;
            dz /= len;
            double horizontal = (double)4.75F;
            double yBoost = 1.2;
            entityIn.push(dx * horizontal, yBoost, dz * horizontal);
            entityIn.hurtMarked = true;
         }

         if (this.isRicardoVariant() && !this.level.isClientSide) {
            this.level.func_72885_a(this, entityIn.getX(), entityIn.getY(), entityIn.getZ(), 1.8F, false, false);
         }
      }

      return flag;
   }

    @Override
    public void killed(ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
        this.particleStatus((byte) 5);
        if (!this.level.isClientSide && this.killcount > SRPConfig.adaptedKills && ParasiteEventEntity.canSpawnNext) {
            ParasiteEventEntity.spawnNext(this, new EntityNoglaAdapted(this.level), true, true);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.NOGLA_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return this.random.nextBoolean() && this.getHitStatus() > 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.NOGLA_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.NOGLA_DEATH.get();
    }

    @Override
    public boolean scaryOrbEffect(LivingEntity in, int mobs) {
        boolean flag = super.scaryOrbEffect(in, mobs);
        if (flag) {
            ParasiteEventEntity.orbApplyEffects(in, this, SRPConfigMobs.noglaOrbEffects, mobs);
        }
        return flag;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(SRPSounds.MONSTER_STEP.get(), 0.15F, 1.0F);
    }

    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
        if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant || this.canChangeVariant) {
            switch (this.random.nextInt(4)) {
                case 0:
                    this.setSkin(5);
                    break;
                case 1:
                    this.setSkin(6);
                    break;
                case 2:
                    this.setSkin(1);
                    ModifiableAttributeInstance hpAttr = this.getAttribute(Attributes.MAX_HEALTH);
                    ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
                    if (hpAttr != null) {
                        hpAttr.setBaseValue(SRPAttributes.NOGLA_HEALTH * 0.5D);
                        this.setHealth((float) hpAttr.getBaseValue());
                    }
                    if (dmgAttr != null) {
                        dmgAttr.setBaseValue(SRPAttributes.NOGLA_ATTACK_DAMAGE * 1.5D);
                    }
                    break;
                case 3:
                    this.setSkin(7);
                    break;
            }
        }
      if (!this.level.isClientSide) {
         this.updateRicardoAttributes();
      }
        return floo;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 100) {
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
            return this.skillCharge;
        }
        return super.getFinished(attID);
    }
    @Override
    public void setFinished(byte attID, boolean in) {
        if (attID == 1) {
            this.skillCharge = in;
            return;
        }
        super.setFinished(attID, in);
    }

   public boolean isRicardoVariant() {
      if (!SRPConfigMobs.noglaRicardoVariantEnabled) {
         return false;
      } else if (!this.hasCustomName()) {
         return false;
      } else {
         String raw = TextFormatting.stripFormatting(this.getCustomName());
         return raw == null ? false : raw.trim().toLowerCase(Locale.ROOT).equals("ricardo");
      }
   }

   public boolean isRicardoBald() {
      return this.isRicardoVariant() && (Boolean)this.entityData.get(RICARDO_BALD);
   }

   private void setRicardoBald(boolean bald) {
      this.entityData.set(RICARDO_BALD, bald);
   }

   public boolean mobInteract(PlayerEntity player, Hand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!this.level.isClientSide && this.isRicardoVariant() && !this.isRicardoBald() && !stack.isEmpty() && stack.getItem() == Items.field_151097_aZ) {
         this.setRicardoBald(true);
         this.applyPermanentRicardoRage();
         this.grantRicardoShearAdvancement(player);
         stack.hurtAndBreak(1, player);
         this.level.playSound((PlayerEntity)null, this.getX(), this.getY(), this.getZ(), SRPSounds.NOGLA_HURT.get(), SoundCategory.HOSTILE, 2.0F, 0.65F);
         this.level.playSound((PlayerEntity)null, this.getX(), this.getY(), this.getZ(), SRPSounds.NOGLA_GROWL.get(), SoundCategory.HOSTILE, 2.5F, 0.75F);
         ((ServerWorld)this.level).sendParticles(ParticleTypes.SPELL_MOB, this.getX(), this.getY() + 1.2, this.getZ(), 40, 0.6, 0.8, 0.6, 0.05, new int[0]);
         this.level.broadcastEntityEvent(this, (byte)77);
         return true;
      } else {
         return super.mobInteract(player, hand);
      }
   }

   private void grantRicardoShearAdvancement(PlayerEntity player) {
      if (!this.level.isClientSide && player instanceof ServerPlayerEntity) {
         ServerPlayerEntity playerMP = (ServerPlayerEntity)player;
         Advancement advancement = playerMP.func_71121_q().func_191952_z().getAdvancement(new ResourceLocation("srparasites", "tricked_me_did_you"));
         if (advancement != null) {
            AdvancementProgress progress = playerMP.getAdvancements().getOrStartProgress(advancement);
            if (!progress.func_192105_a()) {
               for(String criterion : progress.func_192107_d()) {
                  playerMP.getAdvancements().award(advancement, criterion);
               }
            }

         }
      }
   }

   private void applyPermanentRicardoRage() {
      if (this.isRicardoBald()) {
         this.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 1200, 0, false, true));
      }
   }

   private void captureRicardoBaselines() {
      if (!this.ricardoBaseCaptured) {
         this.ricardoBaseMaxHealth = this.getAttribute(Attributes.MAX_HEALTH).getBaseValue();
         this.ricardoBaseArmor = this.getAttribute(Attributes.ARMOR).getBaseValue();
         this.ricardoBaseToughness = this.getAttribute(Attributes.field_189429_h).getBaseValue();
         this.ricardoBaseCaptured = true;
      }
   }

   private void updateRicardoAttributes() {
      this.captureRicardoBaselines();
      double baseSpeed = this.isRicardoVariant() ? 0.45 : 0.3;
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(baseSpeed);
      if (this.isRicardoVariant()) {
         double MAX_HP = (double)3763.0F;
         double ARMOR_NORMAL = (double)32.0F;
         double ARMOR_ENRAGE = (double)40.0F;
         double SPEED_ENRAGE = 0.58;
         double ENRAGE_PCT = (double)0.25F;
         double BERSERK_PCT = 0.1;
         this.getAttribute(Attributes.MAX_HEALTH).setBaseValue((double)3763.0F);
         double cur = (double)this.getHealth();
         double max = this.getAttribute(Attributes.MAX_HEALTH).getBaseValue();
         if (max <= (double)0.0F) {
            max = (double)3763.0F;
         }

         double pct = max > (double)0.0F ? cur / max : (double)1.0F;
         boolean enrage = pct <= (double)0.25F;
         boolean berserk = pct <= 0.1;
         double armorNow = (double)32.0F;
         double speedNow = baseSpeed;
         if (enrage) {
            armorNow = (double)40.0F;
            speedNow = 0.58;
            this.addEffect(new EffectInstance(Effects.HUNGER, 60, 1, false, true));
            this.addEffect(new EffectInstance(Effects.DAMAGE_BOOST, 60, 0, false, true));
            if (!this.level.isClientSide && this.tickCount % 20 == 0) {
               ((ServerWorld)this.level).sendParticles(ParticleTypes.CRIT_MAGIC, this.getX(), this.getY() + 1.2, this.getZ(), 12, 0.35, 0.6, 0.35, 0.02, new int[0]);
            }
         }

         if (berserk) {
            armorNow = Math.max(armorNow, (double)44.0F);
            speedNow = Math.max(speedNow, 0.62);
            this.addEffect(new EffectInstance(Effects.DAMAGE_BOOST, 60, 1, false, true));
            this.addEffect(new EffectInstance(Effects.HUNGER, 60, 2, false, true));
         }

         this.getAttribute(Attributes.ARMOR).setBaseValue(armorNow);
         this.getAttribute(Attributes.field_189429_h).setBaseValue(this.ricardoBaseToughness);
         this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(speedNow);
         if (this.getHealth() > (float)max) {
            this.setHealth((float)max);
         } else if (this.getHealth() <= 0.0F) {
            this.setHealth((float)max);
         }
      } else {
         this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.ricardoBaseMaxHealth);
         this.getAttribute(Attributes.ARMOR).setBaseValue(this.ricardoBaseArmor);
         this.getAttribute(Attributes.field_189429_h).setBaseValue(this.ricardoBaseToughness);
         if (this.getHealth() > (float)this.ricardoBaseMaxHealth) {
            this.setHealth((float)this.ricardoBaseMaxHealth);
         }
      }

   }

   public void setCustomName(String name) {
      boolean wasRicardo = this.isRicardoVariant();
      super.setCustomName(name);
      System.out.println("[SRP] noglaRicardoVariantEnabled=" + SRPConfigMobs.noglaRicardoVariantEnabled + " name=" + this.getCustomName());
      if (!this.level.isClientSide) {
         if (!SRPConfigMobs.noglaRicardoVariantEnabled) {
            this.updateRicardoAttributes();
            return;
         }

         boolean isNowRicardo = this.isRicardoVariant();
         this.updateRicardoAttributes();
         if (isNowRicardo && !wasRicardo) {
            this.setHealth((float)this.getAttribute(Attributes.MAX_HEALTH).getBaseValue());
            this.level.playSound((PlayerEntity)null, this.getX(), this.getY(), this.getZ(), SoundEvents.field_187754_de, SoundCategory.HOSTILE, 8.0F, 1.0F);
            this.level.playSound((PlayerEntity)null, this.getX(), this.getY(), this.getZ(), SoundEvents.field_187752_dd, SoundCategory.HOSTILE, 4.0F, 1.0F);
            ((ServerWorld)this.level).sendParticles(ParticleTypes.CRIT_MAGIC, this.getX(), this.getY() + 1.2, this.getZ(), 40, 0.6, 0.8, 0.6, 0.1, new int[0]);
            this.level.broadcastEntityEvent(this, (byte)77);
         }
      }

   }
    @Override
    public void doSpecialSkill(byte id) {
        if (id == 1) {
            this.charge();
            return;
        }
        super.doSpecialSkill(id);
    }
    private void charge() {
        ++this.attacking;
        this.miniCapA = true;
        if (20 > this.attacking) {
            this.level.broadcastEntityEvent(this, (byte) 100);
            if (this.attacking == 2) {
                float v = (this.random.nextFloat() - this.random.nextFloat()) * 0.4F + 2.0F;
                this.playSound(this.getHurtSound(DamageSource.GENERIC), 4.0F, v);
            }
            LivingEntity entitylivingbase = this.getTarget();
            if (entitylivingbase == null || !this.onGround || this.isInWater() || (entitylivingbase.getY() > this.getY() && entitylivingbase.isOnGround()) || !entitylivingbase.isAlive()) {
                this.skillCharge = true;
                this.attacking = 0;
                this.miniCapA = false;
                this.setParasiteStatus(0);
                return;
            }
            if (19 >= this.attacking) {
                double dis = (double) this.distanceTo(entitylivingbase);
                this.setParasiteStatus(3);
                this.getNavigation().stop();
                this.targetX = this.getX() + 15.0D * (entitylivingbase.getX() - this.getX()) / dis;
                this.targetY = this.getY() + 15.0D * (entitylivingbase.getY() - this.getY()) / dis;
                this.targetZ = this.getZ() + 15.0D * (entitylivingbase.getZ() - this.getZ()) / dis;
            }
        }
        if (this.attacking == 20) {
            this.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, 2.5D);
        }
        if (this.attacking >= 20) {
            for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.0D, 0.0D, 2.0D))) {
                if (mob != this && !(mob instanceof EntityParasiteBase)) {
                    float f = (float) MathHelper.atan2(mob.getZ() - this.getZ(), mob.getX() - this.getX());
                    EntityDamage damage = new EntityDamage(this.level, mob.getX(), mob.getY(), mob.getZ(), f, this, 1.0F, false, 0.5F);
                    this.level.addFreshEntity(damage);
                }
            }
        }
        this.skillBreakBlocks();
        if (!this.onGround) {
            this.setDeltaMovement(this.getDeltaMovement().x * 0.7D, this.getDeltaMovement().y, this.getDeltaMovement().z * 0.7D);
        }
        if (this.attacking >= 60 && this.getX() == this.xo && this.getZ() == this.zo) {
            this.attacking = 0;
            this.miniCapA = false;
            this.skillCharge = true;
            this.setParasiteStatus(2);
        }
    }

   static {
      RICARDO_BALD = EntityDataManager.defineId(EntityNogla.class, DataSerializers.BOOLEAN);
   }
   private EntityHitbox head;
   private static final byte STATUS_RICARDO_BURST = 77;
   private boolean ricardoBaseCaptured = false;
   private double ricardoBaseMaxHealth;
   private double ricardoBaseArmor;
   private double ricardoBaseToughness;
   private static final DataParameter<Boolean> RICARDO_BALD;
}