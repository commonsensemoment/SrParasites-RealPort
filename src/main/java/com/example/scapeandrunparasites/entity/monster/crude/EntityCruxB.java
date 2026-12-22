package com.example.scapeandrunparasites.entity.monster.crude;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIAvoidEntityStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIAvoidOrAttack;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityCruxB extends EntityParasiteBase {
   private float tSize;
   private float aSize;
   private boolean st1;
   private float tSpeed;
   private int growing;
   private int currentgrow;
   private static final DataParameter<Float> SIZE;

   public EntityCruxB(EntityType<? extends EntityCruxB> type, World worldIn) {
      super(type, worldIn);
      this.goalSelector.removeGoal(this.folow);
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, false, false, (Predicate)null, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
      if (SRPConfig.mobattacking) {
         this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, false, false, new Predicate<MobEntity>() {
            public boolean apply(@Nullable MobEntity entity) {
               return !(entity instanceof WaterMobEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
            }
         }, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
      }

      int atm = SRPConfigMobs.cruxMaxGrowTime - SRPConfigMobs.cruxMinGrowTime + 1;
      if (atm <= 0 || SRPConfigMobs.cruxMaxGrowTime <= SRPConfigMobs.cruxMinGrowTime) {
         atm = SRPConfigMobs.cruxMinGrowTime;
      }

      this.growing = this.random.nextInt(atm) + SRPConfigMobs.cruxMinGrowTime;
      this.st1 = false;
      this.tSize = 1.0F;
      this.aSize = 1.0F;
      this.fuseTime = 70;
      this.killcount = (double)-10.0F;
      this.type = 5;
   }
   
   public EntityCruxB(World worldIn) {
      this(SRPEntities.CRUXB.get(), worldIn);
   }

   public int getParasiteIDRegister() {
      return 320;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new SwimGoal(this));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, (double)1.0F, false, (double)-1.0F));
      this.goalSelector.addGoal(4, new EntityAIAvoidOrAttack(this, 0.0F, 10, 2));
      this.goalSelector.addGoal(5, new EntityAIAvoidEntityStatus(this, MobEntity.class, new Predicate<MobEntity>() {
         public boolean apply(@Nullable MobEntity entity) {
            return !(entity instanceof WaterMobEntity) && !(entity instanceof EntityParasiteBase) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity);
         }
      }, 8.0F, 1.3));
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SIZE, this.tSize);
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes();
   }

   public void aiStep() {
      super.aiStep();
      if (this.gettSize() > this.getaSize()) {
         this.setaSize(0.01F);
         this.refreshDimensions(0.7F + (this.getaSize() - 1.0F), 0.5F + (this.getaSize() - 1.0F));
      }

      ++this.currentgrow;
      if (this.currentgrow > this.growing * 20) {
         this.setSelfeState(1);
      }

      if (!this.level.isClientSide && !this.removed && this.getHealth() > 0.0F && this.getHealth() < this.getMaxHealth()) {
         this.setHealth(this.getHealth() + 0.007F);
      }

   }

   public void tick() {
      if (this.isAlive()) {
         this.lastActiveTime = this.timeSinceIgnited;
         this.dyingBurst(false, 2);
      }

      super.tick();
   }

   protected void dyingBurst(boolean fromDeath, int value) {
      int i = this.getSelfeState();
      if (i > 0 && this.timeSinceIgnited == 0) {
         this.playSound(SRPSounds.FLESH_GROW.get(), 10.0F, 1.0F);
      }

      this.timeSinceIgnited += i * value;
      if (this.timeSinceIgnited < 0) {
         this.timeSinceIgnited = 0;
      }

      if (this.timeSinceIgnited >= this.fuseTime) {
         this.timeSinceIgnited = this.fuseTime;
         this.selfExplode();
      }

   }

   protected void selfExplode() {
      if (!this.level.isClientSide) {
         ParasiteEventEntity.spawnNext(this, new EntityCruxA(this.level), true, false);
         this.playSound(SRPSounds.FLESH_PRIMITIVE.get(), 1.0F, 1.0F);
      } else {
         this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
      }

   }

   public float getStandingEyeHeight() {
      return 0.3F;
   }

   public float gettSize() {
      return (Float)this.entityData.get(SIZE);
   }

   public void settSize(float in) {
      this.tSize += in;
      this.entityData.set(SIZE, this.tSize);
   }

   public void settSpeed(float in) {
      this.tSpeed = in;
   }

   public float getaSize() {
      return this.aSize;
   }

   public void setaSize(float in) {
      this.aSize += in;
   }

   protected SoundEvent getAmbientSound() {
      return SRPSounds.FLESH_GROWL.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SRPSounds.FLESH_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return SRPSounds.FLESH_DEATH.get();
   }

   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("leshtotalsize", this.tSize);
      compound.putFloat("leshactualsize", this.aSize);
      compound.putFloat("leshspeed", this.tSpeed);
      compound.putInt("growing", this.growing);
      compound.putInt("currentg", this.currentgrow);
   }

   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("leshtotalsize", 99)) {
         this.tSize = compound.getFloat("leshtotalsize");
         this.entityData.set(SIZE, compound.getFloat("leshtotalsize"));
      }

      if (compound.contains("leshspeed", 99)) {
         this.tSpeed = compound.getFloat("leshspeed");
      }

      if (compound.contains("growing", 99)) {
         this.growing = compound.getInt("growing");
      }

      if (compound.contains("currentg", 99)) {
         this.currentgrow = compound.getInt("currentg");
      }

   }

   @OnlyIn(Dist.CLIENT)
   public float getSelfeFlashIntensityS() {
      return this.aSize;
   }

   @OnlyIn(Dist.CLIENT)
   public void handleEntityEvent(byte id) {
      if (id == 4) {
         this.tSize += 0.3F;
      } else {
         super.handleEntityEvent(id);
      }

   }

   static {
      SIZE = EntityDataManager.defineId(EntityCruxB.class, DataSerializers.FLOAT);
   }
}
