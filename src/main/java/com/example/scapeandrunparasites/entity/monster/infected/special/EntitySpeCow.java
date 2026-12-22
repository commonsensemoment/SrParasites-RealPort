package com.example.scapeandrunparasites.entity.monster.infected.special;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeRangeSwitch;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackRangedStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPAssimara;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import net.minecraft.block.Block;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntitySpeCow extends EntityPAssimara implements IRangedAttackMob {
   int vomit;
   private int lastSkin = -1;

   public EntitySpeCow(EntityType<? extends EntitySpeCow> type, World worldIn) {
      super(type, worldIn);
      this.canModRender = 1;
      this.type = 11;
      this.fuseTime = 40;
   }
   
   public EntitySpeCow(World worldIn) {
      this(SRPEntities.SPECOW.get(), worldIn);
   }

   public int getIDSpawn() {
      return 13;
   }

   public int getParasiteIDRegister() {
      return 322;
   }

   public int canSpawnByIDData() {
      return SRPConfigMobs.infcowCanSpawnAssimilatedNat;
   }

   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 1, 16));
      this.goalSelector.addGoal(6, new EntityAIAttackMeleeRangeSwitch(this, 3.0F));
      this.goalSelector.addGoal(2, new EntityAIAttackMeleeStatus(this, (double)1.5F, false, (double)0.0F));
      this.goalSelector.addGoal(4, new EntityAIAttackRangedStatus(this, (double)1.0F, 200, 7.0F, false));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes();
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         int skin = this.getSkin();
         if (skin != this.lastSkin) {
            if (skin == 1) {
               this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(SRPAttributes.MARCOW_HEALTH * (double)0.75F);
               this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.26000000298023224);
               this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(SRPAttributes.MARCOW_ATTACK_DAMAGE * (double)1.25F);
               if (this.getHealth() > this.getMaxHealth()) {
                  this.setHealth(this.getMaxHealth());
               }
            } else {
               this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(SRPAttributes.MARCOW_HEALTH);
               this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue((double)0.2F);
               this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(SRPAttributes.MARCOW_ATTACK_DAMAGE);
               if (this.hasEffect(SRPPotions.RAGE_E.get())) {
                  this.removeEffect(SRPPotions.RAGE_E.get());
               }
            }

            this.lastSkin = skin;
         }

         if (skin == 1 && (!this.hasEffect(SRPPotions.RAGE_E.get()) || this.getEffect(SRPPotions.RAGE_E.get()).getDuration() < 40)) {
            this.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 400, 0, false, false));
         }
      }

      if (this.level.isClientSide && this.vomit > 0) {
         --this.vomit;

         for(int i = 0; i < 6; ++i) {
            Vector3d vec3d = this.getViewVector(1.0F);
            double bon = 1.2;
            double offsetX = this.getX() + vec3d.x * bon;
            double offsetY = this.getY() + (double)this.getStandingEyeHeight() - 0.2;
            double offsetZ = this.getZ() + vec3d.z * bon;
            double motionX = (double)(-MathHelper.sin(this.yRot * (float)Math.PI / 180.0F)) * 0.2;
            double motionZ = (double)MathHelper.cos(this.yRot * (float)Math.PI / 180.0F) * 0.2;
            double motionY = 0.01 + this.random.nextDouble() * 0.1;
            double spreadFactor = (double)0.25F;
            motionX += (this.random.nextDouble() - (double)0.5F) * spreadFactor;
            motionZ += (this.random.nextDouble() - (double)0.5F) * spreadFactor;
            this.spawnParticles(SRPEnumParticle.GCLOUD, 123, 0, 196, offsetX, offsetY, offsetZ, motionX, motionY, motionZ);
         }
      }

   }

   public ILivingEntityData finalizeSpawn(DifficultyInstance difficulty, ILivingEntityData livingdata) {
      livingdata = super.finalizeSpawn(difficulty, livingdata);
      if (!this.level.isClientSide) {
         Biome biome = this.level.getBiome(this.blockPosition());
         boolean desert = biome == Biomes.field_76769_d || biome == Biomes.field_76786_s || biome == Biomes.field_185442_R;
         double chance = desert ? 0.8 : 0.01;
         this.canChangeVariant = true;
         if (this.random.nextDouble() < chance) {
            this.setSkin(1);
         } else {
            this.setSkin(0);
         }

         this.canChangeVariant = false;
      }

      return livingdata;
   }

   public int getMaxManualVariants() {
      return 2;
   }

   protected void selfExplode() {
      super.selfExplode();
      ParasiteSummon.spawnM(this, new String[]{SRPConfigMobs.infcowmob}, 0, false, this.getCustomName());
   }

   public float getStandingEyeHeight() {
      return 1.3F;
   }

   protected SoundEvent getAmbientSound() {
      return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INFECTEDCOW_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.INFECTEDCOW_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.INFECTEDCOW_DEATH.get();
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(SoundEvents.COW_STEP, 0.15F, 1.0F);
   }

   public void performRangedAttack(LivingEntity target, float distanceFactor) {
      this.level.broadcastEntityEvent(this, (byte)100);
      Vector3d vec3d = this.getViewVector(1.0F);
      double bon = (double)4.5F;
      AreaEffectCloudEntity entityareaeffectcloud = new AreaEffectCloudEntity(this.level, this.getX() + vec3d.x * bon, this.getY(), this.getZ() + vec3d.z * bon);
      entityareaeffectcloud.setRadius(3.0F);
      entityareaeffectcloud.setDuration(100);
      entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float)entityareaeffectcloud.getDuration());
      entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.VOMIT_E, 300, 0, false, true));
      entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.VIRA_E.get(), 300, 20, false, true));
      entityareaeffectcloud.addEffect(new EffectInstance(Effects.WEAKNESS, 300, 20, false, true));
      entityareaeffectcloud.addEffect(new EffectInstance(Effects.REGENERATION, 300, 20, false, true));
      entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.CORRO_E.get(), 300, 20, false, true));
      this.level.addFreshEntity(entityareaeffectcloud);
      this.lookAt(target);
      this.setWait(60);
   }

   public void addAdditionalSaveData(boolean swingingArms) {
   }

   @OnlyIn(Dist.CLIENT)
   public void handleEntityEvent(byte id) {
      if (id == 100) {
         this.vomit = 40;
      } else {
         super.handleEntityEvent(id);
      }

   }
}
