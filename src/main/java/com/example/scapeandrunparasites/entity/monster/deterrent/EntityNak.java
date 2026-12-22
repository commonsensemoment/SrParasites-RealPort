package com.example.scapeandrunparasites.entity.monster.deterrent;

import com.example.scapeandrunparasites.entity.ai.misc.EntityPDispatcher;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntitySRPProjectile;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.network.MsgQlipShake;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityNak extends EntityPStationary {
   private float attackTimer;
   private boolean up2;
   private EntityPDispatcher father;
   private static final DataParameter<Integer> TARGET_ENTITY = EntityDataManager.defineId(EntityNak.class, DataSerializers.INT);
   private LivingEntity targetedEntity;
   private int tak;

   public EntityNak(EntityType<? extends EntityNak> type, World worldIn) {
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

   public EntityNak(World worldIn) {
      this(SRPEntities.NAK.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 72;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(TARGET_ENTITY, 0);
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.NAK_HEALTH)
              .add(Attributes.ARMOR, SRPAttributes.NAK_ARMOR)
              .add(Attributes.MOVEMENT_SPEED, 0.0D)
              .add(Attributes.ATTACK_DAMAGE, SRPAttributes.NAK_ATTACK_DAMAGE)
              .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
              .add(Attributes.FOLLOW_RANGE, 6.0D);
   }

   public void aiStep() {
      super.aiStep();
      if (!this.isNoAi()) {
         if (this.up2) {
            this.attackTimer += 0.15F;
            if (this.attackTimer > 1.0F) {
               this.up = false;
            }
         } else {
            this.attackTimer -= 0.2F;
         }

         if (!this.up && !this.buried()) {
            if (!this.level.isClientSide) {
               if (this.getTarget() != null) {
                  if (this.getTarget() instanceof PlayerEntity) {
                     PlayerEntity pa = (PlayerEntity)this.getTarget();
                     if (pa.abilities.instabuild || pa.abilities.invulnerable) {
                        this.setTarget((LivingEntity)null);
                        this.setTargetedEntity(0);
                        this.setParasiteStatus(0);
                        return;
                     }
                  }

                  if (!this.getTarget().isAlive()) {
                     this.setTarget((LivingEntity)null);
                     this.setTargetedEntity(0);
                     this.setParasiteStatus(0);
                  } else {
                     this.tak = 0;
                     if (this.canSee(this.getTarget()) && this.distanceToSqr(this.getTarget()) < (double)25.0F) {
                        this.setParasiteStatus(3);
                        this.getTarget().addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 80, 2, false, false));
                        this.setTargetedEntity(this.getTarget().getId());
                        this.getNavigation().moveTo(this.getTarget(), (double)0.0F);
                        this.lookAt(this.getTarget());
                        if (this.srpTicks == 10 && this.getTarget() instanceof ServerPlayerEntity) {
                           SRPNetwork.CHANNEL.sendTo(new MsgQlipShake(250, 0, true, false, 4.0F), (ServerPlayerEntity)this.getTarget());
                        }
                     } else {
                        this.setParasiteStatus(2);
                        this.setTargetedEntity(0);
                     }
                  }
               } else {
                  ++this.tak;
                  if (this.tak >= 60) {
                     this.level.broadcastEntityEvent(this, (byte)51);
                     this.up = true;
                  }

                  this.setParasiteStatus(0);
                  this.setTargetedEntity(0);
               }
            }

            if (this.getTargetedEntity() != null) {
               double dis = this.distanceToSqr(this.getTargetedEntity());
               if (dis < (double)25.0F && dis > (double)1.0F) {
                  LivingEntity target = this.getTargetedEntity();
                  target.stopRiding();
                  double str = (double)0.5F;
                  target.xd += (Math.signum(this.getX() - target.getX()) * str - target.xd) * str;
                  target.zd += (Math.signum(this.getZ() - target.getZ()) * str - target.zd) * str;
                  if (!this.level.isClientSide) {
                     target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 20, 2, false, false));
                  }
               }
            }

         }
      }
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      if (source.getEntity() instanceof EntitySRPProjectile) {
         LivingEntity target = this.getTargetedEntity();
         if (target != null) {
            target.hurt(source, amount * 2.0F);
         }

         return false;
      } else {
         return super.hurt(source, amount);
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

   private void setTargetedEntity(int entityId) {
      this.entityData.set(TARGET_ENTITY, entityId);
   }

   public boolean hasTargetedEntity() {
      return this.entityData.get(TARGET_ENTITY) != 0;
   }

   public EntityPDispatcher getFather() {
      return this.father;
   }

   public void setFather(EntityPDispatcher in) {
      this.father = in;
   }

   @Nullable
   public LivingEntity getTargetedEntity() {
      if (!this.hasTargetedEntity()) {
         return null;
      } else if (this.level.isClientSide) {
         if (this.targetedEntity != null) {
            return this.targetedEntity;
         } else {
            Entity entity = this.level.getEntity(this.entityData.get(TARGET_ENTITY));
            if (entity instanceof LivingEntity) {
               this.targetedEntity = (LivingEntity) entity;
               return this.targetedEntity;
            } else {
               return null;
            }
         }
      } else {
         return this.getTarget();
      }
   }

   @Override
   public void onSyncedDataUpdated(DataParameter<?> key) {
      super.onSyncedDataUpdated(key);
      if (TARGET_ENTITY.equals(key)) {
         this.targetedEntity = null;
      }
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 1.8F;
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
      } else {
         super.handleEntityEvent(id);
      }
   }
}
