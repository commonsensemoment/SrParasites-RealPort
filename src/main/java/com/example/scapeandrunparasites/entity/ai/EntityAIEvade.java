package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.MathHelper;

public class EntityAIEvade extends Goal {
    private final EntityParasiteBase parent;
    private int eCooldown;
    private int cooldown;
    private int eDuration;
    private int tracker;
    private boolean inC;
   private double blockDistance;
   private boolean useDis;
   private int disValue;
   private boolean ignoreGene;

   public EntityAIEvade(EntityParasiteBase in, int cooldown, int duration, double distance) {
      this.parent = in;
      this.tracker = 0;
      this.eCooldown = cooldown;
      this.cooldown = cooldown + 1;
      this.eDuration = duration;
      this.blockDistance = distance * distance;
      this.inC = false;
   }

   public EntityAIEvade(EntityParasiteBase in, int cooldown, int duration, double distance, boolean use, int diss, boolean ignoreGen) {
      this(in, cooldown, duration, distance);
      this.useDis = use;
      this.disValue = diss;
      this.ignoreGene = ignoreGen;
   }

   public boolean canUse() {
      if (this.ignoreGene) {
         return (this.parent.getTarget() != null || this.inC) && this.parent.getParasiteStatus() > 0 && this.parent.getParasiteStatus() < 3 && this.parent.onGround || this.inC;
      } else {
         return this.parent.getTarget() != null && this.parent.getParasiteStatus() > 0 && this.parent.getParasiteStatus() < 3 && this.parent.onGround && this.parent.getGeneMod(5) || this.inC;
      }
   }

    @Override
    public void stop() {
        this.cooldown = 0;
        this.tracker = 0;
        this.inC = false;
        this.parent.xxa = 0.0F;
    }

    @Override
    public void tick() {
        LivingEntity target = this.parent.getTarget();
        if ((target != null || this.inC) && !this.parent.hasEffect(Effects.MOVEMENT_SLOWDOWN)) {
         if (this.inC && !this.useDis) {
                ++this.tracker;
                if (this.tracker >= this.eDuration) {
                    this.parent.xxa = 0.0F;
                    this.tracker = 0;
                    this.cooldown = 0;
                    this.inC = false;
                }
            } else if (target != null) {
            boolean flag = this.useDis ? this.parent.distanceToSqr(target) > (double)(this.disValue * this.disValue) : this.parent.distanceToSqr(target) < (double)225.0F;
            if (this.parent.distanceToSqr(target) > this.blockDistance && this.parent.canSee(target) && flag) {
                    ++this.cooldown;
                }

            if (this.cooldown >= this.eCooldown) {
               this.parent.lookAt(target);
               if (this.useDis) {
                  this.jumpTowardsTarget(target);
                  this.parent.getNavigation().stop();
                  return;
               }

               if (this.parent.xxa == 0.0F) {
                    int i = this.parent.getRandom().nextInt(2) == 0 ? 1 : -1;
                    this.parent.xxa = (float) i;
                    this.inC = true;
                    double dd0 = target.getX() - this.parent.getX();
                    double dd1 = target.getZ() - this.parent.getZ();
                    float f = MathHelper.sqrt(dd0 * dd0 + dd1 * dd1);
                    this.parent.setDeltaMovement(
                            this.parent.getDeltaMovement().x + dd0 / (double) f * 1.77D * 0.8D + this.parent.getDeltaMovement().x * 0.2D,
                            0.2D + (double) this.parent.getBbHeight() * 0.1D,
                            this.parent.getDeltaMovement().z + dd1 / (double) f * 1.77D * 0.8D + this.parent.getDeltaMovement().z * 0.2D
                    );
                    this.parent.getNavigation().stop();
                }
            }
        }
    }
   }

   private void jumpTowardsTarget(Entity target) {
      double dx = target.getX() - this.parent.getX();
      double dz = target.getZ() - this.parent.getZ();
      double distance = Math.sqrt(dx * dx + dz * dz);
      if (!(distance < (double)this.eDuration)) {
         double angle = Math.toRadians((double)45.0F);
         double gravity = 0.8;
         double velocity = Math.sqrt(distance * gravity / Math.sin((double)2.0F * angle));
         velocity = Math.min(velocity, this.blockDistance);
         double horizontalVelocity = velocity * 1.9 * Math.cos(angle);
         double verticalVelocity = velocity * 0.6 * Math.sin(angle);
         this.parent.xd = horizontalVelocity * (dx / distance);
         this.parent.zd = horizontalVelocity * (dz / distance);
         this.parent.yd = verticalVelocity;
      }
   }
}