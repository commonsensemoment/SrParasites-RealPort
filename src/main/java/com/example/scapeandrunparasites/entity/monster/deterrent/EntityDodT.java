package com.example.scapeandrunparasites.entity.monster.deterrent;

import com.example.scapeandrunparasites.entity.ai.misc.EntityPDispatcher;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.registries.ForgeRegistries;

public class EntityDodT extends EntityPStationary {
   private String paraToRelo;
   private EntityPDispatcher father;
   private EntityParasiteBase tele;
   private int stage;

   public EntityDodT(EntityType<? extends EntityDodT> type, World worldIn) {
      super(type, worldIn);
      this.xpReward = 0;
      this.type = 40;
      this.buriedT = 4.0D;
      this.damageCap = SRPConfig.turretCap;
      this.pointCap = SRPConfig.turretPointCap;
      this.pointReduction = SRPConfig.turretPointRed;
      this.chanceLearn = SRPConfig.turretChanceLe;
      this.chanceLearnFire = SRPConfig.turretChanceLeFire;
      this.DamageTypeCap = SRPConfig.turretPointDamCap;
      this.MiniDamage = SRPConfig.turretMinDamage;
      this.regen = SRPConfig.turretRegen;
      this.valueEvDeath = 0;
   }

   public EntityDodT(World worldIn) {
      this(SRPEntities.DODT.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 74;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, 10.0D)
              .add(Attributes.ARMOR, 10.0D)
              .add(Attributes.MOVEMENT_SPEED, 0.0D)
              .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
              .add(Attributes.FOLLOW_RANGE, 16.0D);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         if (this.getTarget() != null && this.getTarget().distanceToSqr(this) > 256.0D) {
            this.level.broadcastEntityEvent(this, (byte) 51);
            this.up = true;
         }

         if (this.tickCount > 120 && this.paraToRelo == null && this.tele == null) {
            this.level.broadcastEntityEvent(this, (byte) 51);
            this.up = true;
         }

         if (this.srpTicks == 10 && this.father != null && this.father.getTarget() != null) {
            this.lookAt(this.father.getTarget());
         }

         if (!this.up && this.tickCount > 60 && !this.buried()) {
            if (this.paraToRelo != null) {
               EntityType<?> entityType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(this.paraToRelo));
               if (entityType != null) {
                  Entity rawEntity = entityType.create(this.level);
                  if (rawEntity instanceof EntityParasiteBase) {
                     EntityParasiteBase entityout = (EntityParasiteBase) rawEntity;
                     entityout.copyPosition(this);
                     if (this.level instanceof IServerWorld) {
                        entityout.finalizeSpawn((IServerWorld) this.level, this.level.getCurrentDifficultyAt(entityout.blockPosition()), SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
                     }
                     this.level.addFreshEntity(entityout);
                     this.applyEffectsDod(entityout);
                     this.paraToRelo = null;
                     entityout.particleStatus((byte) 8);
                     entityout.particleStatus((byte) 8);
                     if (this.isOnFire()) {
                        entityout.setHealth(entityout.getMaxHealth() * 0.5F);
                        entityout.setSecondsOnFire(8);
                     }

                     if (this.father != null && this.father.isAlive()) {
                        entityout.setDodFatherID(this.father.getId());
                     }

                     this.particleStatus((byte) 8);
                     this.particleStatus((byte) 8);
                     this.particleStatus((byte) 8);
                  }
               }
            } else if (this.tele != null) {
               this.tele.copyPosition(this);
               this.tele.particleStatus((byte) 7);
               this.particleStatus((byte) 7);
               this.tele = null;
            }
         }
      }
   }

   @Override
   protected void retreat(boolean dead) {
      if (this.up) {
         this.buried += 0.08D;
         if (this.buried > this.buriedT && !this.level.isClientSide) {
            this.remove();
         }
      }
   }

   @Override
   public void die(DamageSource cause) {
      super.die(cause);
      if (this.father != null && this.father.isAlive()) {
         this.father.addParaBack(this.paraToRelo);
      }
   }

   @Override
   protected ActionResultType mobInteract(PlayerEntity player, Hand hand) {
      if (this.level.isClientSide) {
         return ActionResultType.SUCCESS;
      } else {
         Item wea = player.getItemBySlot(EquipmentSlotType.MAINHAND).getItem();
         if (wea != SRPItems.itembase.get()) {
         }

         if (this.father != null) {
            this.father.addEffect(new EffectInstance(Effects.GLOWING, 100, 1, false, false));
         }

         return super.mobInteract(player, hand);
      }
   }

   public void setTele(String in, int s) {
      this.paraToRelo = in;
      this.stage = s;
   }

   public void setTele(EntityParasiteBase in) {
      this.tele = in;
   }

   public String getTele() {
      return this.paraToRelo;
   }

   protected void applyEffectsDod(EntityParasiteBase in) {
      String[] pots = SRPConfigMobs.dodsiEffects;
      switch (this.stage) {
         case 2:
            pots = SRPConfigMobs.dodsiiEffects;
            break;
         case 3:
            pots = SRPConfigMobs.dodsiiiEffects;
            break;
         case 4:
            pots = SRPConfigMobs.dodsivEffects;
            break;
      }

      if (pots.length != 0) {
         String[] here = new String[3];

         for (String i : pots) {
            here = i.split(";");
            int ticks = Integer.parseInt(here[0]);
            int amp = Integer.parseInt(here[2]);
            Effect potion = ForgeRegistries.POTIONS.getValue(new ResourceLocation(here[1]));
            if (potion != null) {
               in.addEffect(new EffectInstance(potion, ticks, amp));
            }
         }
      }
   }

   public EntityPDispatcher getFather() {
      return this.father;
   }

   public void setFather(EntityPDispatcher in) {
      this.father = in;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.8F;
   }
}
