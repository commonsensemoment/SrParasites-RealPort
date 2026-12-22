package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.TargetGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.EntityPredicates;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.common.ForgeHooks;

public class EntityAINearestAttackableTargetStatus<T extends LivingEntity> extends TargetGoal {
   protected Class<T> targetClass;
   protected final EntityParasiteBase taskOwner;
   private int targetChance;
   protected Sorter sorter;
   protected Predicate<? super T> targetEntitySelector;
    protected final EntityPredicate targetConditions;
    protected T targetEntity;
    protected double sneakPPP;
    protected float inviPPP;
   private int targetUnseenTicks;
   private boolean nearbyOnly;
   private int targetSearchStatus;
   private int targetSearchDelay;
   protected int unseenMemoryTicks;
   protected boolean shouldCheckSight;

    public EntityAINearestAttackableTargetStatus(EntityParasiteBase creature, Class<T> classTarget, boolean checkSight) {
        this(creature, classTarget, checkSight, false);
    }

    public EntityAINearestAttackableTargetStatus(EntityParasiteBase creature, Class<T> classTarget, boolean checkSight, boolean onlyNearby) {
        this(creature, classTarget, 10, checkSight, onlyNearby, (Predicate<? super T>) null, 0.8D, 0.7F);
    }

    public EntityAINearestAttackableTargetStatus(EntityParasiteBase creature, Class<T> classTarget, int chance, boolean checkSight, boolean onlyNearby, @Nullable final Predicate<? super T> targetSelector, double sneakP, float inviP) {
      this.unseenMemoryTicks = 60;
      this.taskOwner = creature;
      this.shouldCheckSight = checkSight;
      this.nearbyOnly = onlyNearby;
        this.targetClass = classTarget;
        this.targetChance = chance;
      this.sorter = new Sorter(creature);
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
        this.targetConditions = (new EntityPredicate()).range(this.getFollowDistance()).selector(new Predicate<LivingEntity>() {
            @Override
            public boolean test(@Nullable LivingEntity entity) {
                if (entity == null || !classTarget.isInstance(entity)) {
                    return false;
                }
                T cast = classTarget.cast(entity);
                if (targetSelector != null && !targetSelector.test(cast)) {
                    return false;
                }
                return EntityPredicates.NO_CREATIVE_OR_SPECTATOR.test(entity);
            }
        });
        this.targetEntitySelector = new Predicate<T>() {
            @Override
            public boolean test(@Nullable T p_apply_1_) {
                if (p_apply_1_ == null) {
                    return false;
                } else if (targetSelector != null && !targetSelector.test(p_apply_1_)) {
                    return false;
                } else {
               return !EntityPredicates.NO_CREATIVE_OR_SPECTATOR.apply(p_apply_1_) ? false : EntityAINearestAttackableTargetStatus.this.isSuitableTarget(p_apply_1_, true);
                }
            }
        };
        this.sneakPPP = sneakP;
        this.inviPPP = inviP;
    }

   public boolean canUse() {
      if ((this.targetChance <= 0 || this.taskOwner.getRandom().nextInt(this.targetChance) == 0) && this.taskOwner.getParasiteStatus() == 0) {
         if (this.targetClass != PlayerEntity.class && this.targetClass != ServerPlayerEntity.class) {
            List<T> list = this.taskOwner.level.getEntitiesOfClass(this.targetClass, this.getTargetableArea(this.getTargetDistance()), this.targetEntitySelector);
            if (list.isEmpty()) {
               return false;
            } else {
               Collections.sort(list, this.sorter);
               this.targetEntity = (T)(list.get(0));
               LivingEntity entitylivingbase = this.taskOwner.getTarget();
               if (entitylivingbase == null) {
                  return true;
               } else {
                  return !entitylivingbase.isAlive();
               }
            }
         } else {
            this.targetEntity = (T)this.getNearest(this.taskOwner.getX(), this.taskOwner.getY() + (double)this.taskOwner.getStandingEyeHeight(), this.taskOwner.getZ(), this.getTargetDistance(), this.getTargetDistance(), this.targetEntitySelector);
            return this.targetEntity != null;
         }
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      LivingEntity entitylivingbase = this.taskOwner.getTarget();
      if (entitylivingbase == null) {
         return false;
      } else if (!entitylivingbase.isAlive()) {
         return false;
      } else {
         Team team = this.taskOwner.func_96124_cp();
         Team team1 = entitylivingbase.func_96124_cp();
         if (team != null && team1 == team) {
            return false;
         } else {
            double d0 = this.getTargetDistance();
            if (this.taskOwner.distanceToSqr(entitylivingbase) > d0 * d0) {
               return false;
            } else {
               if (this.shouldCheckSight || !this.taskOwner.getGeneMod(2)) {
                  if (this.taskOwner.getSensing().canSee(entitylivingbase)) {
                     this.targetUnseenTicks = 0;
                  } else if (++this.targetUnseenTicks > this.unseenMemoryTicks) {
                     return false;
                  }
               }

               if (entitylivingbase instanceof PlayerEntity && ((PlayerEntity)entitylivingbase).abilities.invulnerable) {
                  return false;
               } else {
                  this.taskOwner.setTarget(entitylivingbase);
                  return true;
               }
            }
         }
      }
   }

    @Nullable
    private PlayerEntity getNearest(double posX, double posY, double posZ, double maxXZDistance, double maxYDistance, @Nullable Predicate<PlayerEntity> predicate) {
        double d0 = -1.0D;
        PlayerEntity entityplayer = null;
        List<? extends PlayerEntity> players = this.mob.level.players();

      for(int j2 = 0; j2 < this.taskOwner.level.players.size(); ++j2) {
         PlayerEntity entityplayer1 = (PlayerEntity)this.taskOwner.level.players.get(j2);
            if (!entityplayer1.abilities.invulnerable && entityplayer1.isAlive() && !entityplayer1.isSpectator() && (predicate == null || predicate.test(entityplayer1))) {
                double d1 = entityplayer1.distanceToSqr(posX, entityplayer1.getY(), posZ);
                double d2 = maxXZDistance;
                if (entityplayer1.isShiftKeyDown()) {
                    d2 = maxXZDistance * this.sneakPPP;
                }

                if (entityplayer1.isInvisible()) {
                    float f = entityplayer1.getArmorCoverPercentage();
                    if (0.1F > f && this.inviPPP != 1.0F) {
                        f = 0.1F;
                    }
                    d2 *= (double) (this.inviPPP * f);
                }

                d2 = ForgeHooks.getPlayerVisibilityDistance(entityplayer1, d2, maxYDistance);
                if ((0.0D > maxYDistance || maxYDistance * maxYDistance > Math.abs(entityplayer1.getY() - posY)) && (0.0D > maxXZDistance || d2 * d2 > d1) && (d0 == -1.0D || d0 > d1)) {
                    d0 = d1;
                    entityplayer = entityplayer1;
                }
            }
        }

        return entityplayer;
    }

   protected AxisAlignedBB getTargetableArea(double targetDistance) {
      return this.taskOwner.getBoundingBox().inflate(targetDistance, (double)4.0F, targetDistance);
   }

   public void start() {
      double d0 = this.getTargetDistance();
      if (this.taskOwner.distanceToSqr(this.targetEntity) > d0 * d0) {
         this.targetEntity = null;
      }

      this.taskOwner.setTarget(this.targetEntity);
      this.targetSearchStatus = 0;
      this.targetSearchDelay = 0;
      this.targetUnseenTicks = 0;
   }

   protected boolean isSuitableTarget(@Nullable LivingEntity target, boolean includeInvincibles) {
      if (!isSuitableTarget(this.taskOwner, target, includeInvincibles, this.shouldCheckSight || !this.taskOwner.getGeneMod(2))) {
         return false;
      } else if (!this.taskOwner.func_180485_d(new BlockPos(target))) {
         return false;
      } else {
         if (this.nearbyOnly) {
            if (--this.targetSearchDelay <= 0) {
               this.targetSearchStatus = 0;
            }

            if (this.targetSearchStatus == 0) {
               this.targetSearchStatus = this.canEasilyReach(target) ? 1 : 2;
            }

            if (this.targetSearchStatus == 2) {
               return false;
            }
         }

         return true;
      }
   }

   protected double getTargetDistance() {
      ModifiableAttributeInstance iattributeinstance = this.taskOwner.getAttribute(Attributes.FOLLOW_RANGE);
      return iattributeinstance == null ? (double)16.0F : iattributeinstance.getValue();
   }

   public static boolean isSuitableTarget(MobEntity attacker, @Nullable LivingEntity target, boolean includeInvincibles, boolean checkSight) {
      if (target == null) {
         return false;
      } else if (target == attacker) {
         return false;
      } else if (!target.isAlive()) {
         return false;
      } else if (!attacker.canAttackType(target.getClass())) {
         return false;
      } else if (attacker.isAlliedTo(target)) {
         return false;
      } else {
         if (attacker instanceof IEntityOwnable && ((IEntityOwnable)attacker).func_184753_b() != null) {
            if (target instanceof IEntityOwnable && ((IEntityOwnable)attacker).func_184753_b().equals(((IEntityOwnable)target).func_184753_b())) {
               return false;
            }

            if (target == ((IEntityOwnable)attacker).func_70902_q()) {
               return false;
            }
         } else if (target instanceof PlayerEntity && !includeInvincibles && ((PlayerEntity)target).abilities.invulnerable) {
            return false;
         }

         return !checkSight || attacker.getSensing().canSee(target);
      }
   }

   private boolean canEasilyReach(LivingEntity target) {
      this.targetSearchDelay = 10 + this.taskOwner.getRandom().nextInt(5);
      Path path = this.taskOwner.getNavigation().createPath(target);
      if (path == null) {
         return false;
      } else {
         PathPoint pathpoint = path.getEndNode();
         if (pathpoint == null) {
            return false;
         } else {
            int i = pathpoint.x - MathHelper.floor(target.getX());
            int j = pathpoint.z - MathHelper.floor(target.getZ());
            return (double)(i * i + j * j) <= (double)2.25F;
         }
      }
   }

    public static class Sorter implements Comparator<Entity> {
        private final Entity entity;

        public Sorter(Entity entityIn) {
            this.entity = entityIn;
        }

        @Override
        public int compare(Entity p_compare_1_, Entity p_compare_2_) {
            double d0 = this.entity.distanceToSqr(p_compare_1_);
            double d1 = this.entity.distanceToSqr(p_compare_2_);
            if (d1 > d0) {
                return -1;
            } else {
                return d0 > d1 ? 1 : 0;
            }
        }
    }
}
