package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.monster.primitive.EntityNogla;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;

public class EntityAIDiveBomb extends Goal {
   private final MobEntity host;
   private final int cooldownTicks;
   private final int hoverTicksMax;
   private final double diveSpeed;
   private final float explosionPower;
   private static final double ASCEND_HEIGHT = (double)20.0F;
   private static final double ASCEND_STEP_MAX = 0.6;
   private static final int MAX_ASCEND_TICKS = 120;
   private Phase phase;
   private long nextAllowedTick;
   private int hoverTicks;
   private int diveTicks;
   private int ascendTicks;
   private double ascendStartY;
   private double ascendTargetY;
   private double hoverY;
   private Vector3d lockedTargetPos;

   public EntityAIDiveBomb(MobEntity host, int cooldownTicks, int hoverTicks, double diveSpeed, float explosionPower) {
      this.phase = EntityAIDiveBomb.Phase.IDLE;
      this.nextAllowedTick = 0L;
      this.hoverTicks = 0;
      this.diveTicks = 0;
      this.ascendTicks = 0;
      this.ascendStartY = (double)0.0F;
      this.ascendTargetY = (double)0.0F;
      this.hoverY = (double)0.0F;
      this.lockedTargetPos = Vector3d.field_186680_a;
      this.host = host;
      this.cooldownTicks = cooldownTicks;
      this.hoverTicksMax = hoverTicks;
      this.diveSpeed = diveSpeed;
      this.explosionPower = explosionPower;
      this.setFlags(7);
   }

   public boolean canUse() {
      if (this.host.level.isClientSide) {
         return false;
      } else if (this.host.level.getGameTime() < this.nextAllowedTick) {
         return false;
      } else if (!(this.host instanceof EntityNogla)) {
         return false;
      } else if (!((EntityNogla)this.host).isRicardoVariant()) {
         return false;
      } else {
         LivingEntity tgt = this.host.getTarget();
         return tgt != null && tgt.isAlive();
      }
   }

   public boolean canContinueToUse() {
      if (!(this.host instanceof EntityNogla)) {
         return false;
      } else if (!((EntityNogla)this.host).isRicardoVariant()) {
         return false;
      } else {
         return this.phase != EntityAIDiveBomb.Phase.IDLE;
      }
   }

   public void start() {
      this.phase = EntityAIDiveBomb.Phase.ASCEND;
      this.hoverTicks = 0;
      this.diveTicks = 0;
      this.ascendTicks = 0;
      this.ascendStartY = this.host.getY();
      this.ascendTargetY = this.ascendStartY + (double)20.0F;
      this.host.getNavigation().stop();
      this.host.fallDistance = 0.0F;
      this.host.setNoGravity(true);
      this.host.xd = this.host.yd = this.host.zd = (double)0.0F;
   }

   public void tick() {
      if (!this.host.level.isClientSide) {
         switch (this.phase) {
            case ASCEND:
               this.host.setNoGravity(true);
               ++this.ascendTicks;
               double remaining = this.ascendTargetY - this.host.getY();
               if (!(remaining <= 0.05) && this.ascendTicks < 120) {
                  double step = Math.min(0.6, remaining);
                  Vector3d start = new Vector3d(this.host.getX(), this.host.getY(), this.host.getZ());
                  Vector3d end = new Vector3d(this.host.getX(), this.host.getY() + step, this.host.getZ());
                  RayTraceResult up = this.host.level.func_147447_a(start, end, false, true, false);
                  if (up != null && up.getType() == Type.BLOCK) {
                     double yAtHit = up.field_72307_f.y - 0.05;
                     this.host.setPos(this.host.getX(), yAtHit, this.host.getZ());
                     this.hoverY = this.host.getY();
                     this.enterHover();
                  } else {
                     this.host.setPos(this.host.getX(), this.host.getY() + step, this.host.getZ());
                     this.host.xd = this.host.yd = this.host.zd = (double)0.0F;
                     this.host.fallDistance = 0.0F;
                     LivingEntity tA = this.host.getTarget();
                     if (tA != null) {
                        this.faceTowards(tA.getX(), tA.getY() + (double)tA.getStandingEyeHeight() * (double)0.5F, tA.getZ());
                     }
                  }
               } else {
                  this.hoverY = this.host.getY();
                  this.enterHover();
               }
               break;
            case HOVER:
               this.host.setNoGravity(true);
               double dy = this.hoverY - this.host.getY();
               if (Math.abs(dy) > 0.05) {
                  double nudge = Math.copySign(Math.min(0.2, Math.abs(dy)), dy);
                  this.host.setPos(this.host.getX(), this.host.getY() + nudge, this.host.getZ());
               }

               this.host.xd = this.host.yd = this.host.zd = (double)0.0F;
               this.host.fallDistance = 0.0F;
               LivingEntity tH = this.host.getTarget();
               if (tH == null || !tH.isAlive()) {
                  this.finish(false);
                  return;
               }

               this.faceTowards(tH.getX(), tH.getY() + (double)tH.getStandingEyeHeight() * (double)0.5F, tH.getZ());
               ++this.hoverTicks;
               int need = 20;
               if (this.hoverTicks >= need) {
                  this.lockedTargetPos = new Vector3d(tH.getX(), tH.getY() + (double)tH.getStandingEyeHeight() * (double)0.5F, tH.getZ());
                  this.phase = EntityAIDiveBomb.Phase.DIVE;
                  this.host.setNoGravity(true);
                  this.diveTicks = 0;
                  this.applyDiveVector(this.lockedTargetPos, 1.6);
               }
               break;
            case DIVE:
               this.host.getNavigation().stop();
               this.host.setNoGravity(true);
               this.host.fallDistance = 0.0F;
               ++this.diveTicks;
               Vector3d start = new Vector3d(this.host.getX(), this.host.getY(), this.host.getZ());
               Vector3d next = new Vector3d(this.host.getX() + this.host.xd, this.host.getY() + this.host.yd, this.host.getZ() + this.host.zd);
               RayTraceResult r = this.host.level.func_147447_a(start, next, false, true, false);
               if (r != null && r.getType() == Type.BLOCK) {
                  this.explodeAndFinish();
                  return;
               }

               LivingEntity tD = this.host.getTarget();
               if (tD != null && tD.isAlive()) {
                  if (this.host.getBoundingBox().intersects(tD.getBoundingBox())) {
                     this.explodeAndFinish();
                     return;
                  }

                  if (this.host.distanceToSqr(tD) < (double)2.25F) {
                     this.explodeAndFinish();
                     return;
                  }

                  Vector3d aim = new Vector3d(tD.getX(), tD.getY() + (double)tD.getStandingEyeHeight() * (double)0.5F, tD.getZ());
                  double spd = this.computeDiveSpeed();
                  this.applyDiveVector(aim, spd);
               } else {
                  double spd = this.computeDiveSpeed();
                  this.applyDiveVector(this.lockedTargetPos, spd);
               }

               if (this.diveTicks > 80) {
                  this.explodeAndFinish();
               }
         }

      }
   }

   private void enterHover() {
      this.phase = EntityAIDiveBomb.Phase.HOVER;
      this.hoverTicks = 0;
      this.host.xd = this.host.yd = this.host.zd = (double)0.0F;
      this.host.hurtMarked = true;
      this.host.fallDistance = 0.0F;
   }

   private double computeDiveSpeed() {
      double base = this.diveSpeed <= (double)0.0F ? 2.8 : this.diveSpeed;
      double accel = 0.35 * (double)this.diveTicks;
      double cap = Math.max(base, (double)4.5F);
      return Math.min(base + accel, cap);
   }

   private void applyDiveVector(Vector3d target, double speed) {
      Vector3d from = new Vector3d(this.host.getX(), this.host.getY(), this.host.getZ());
      Vector3d dir = target.subtract(from).normalize();
      this.host.xd = dir.x * speed;
      this.host.yd = dir.y * speed;
      this.host.zd = dir.z * speed;
      this.host.hurtMarked = true;
      this.faceTowards(this.host.getX() + this.host.xd, this.host.getY() + this.host.yd, this.host.getZ() + this.host.zd);
   }

   private void explodeAndFinish() {
      this.host.level.func_72885_a(this.host, this.host.getX(), this.host.getY(), this.host.getZ(), this.explosionPower, false, false);
      this.finish(true);
   }

   private void finish(boolean setCd) {
      this.host.setNoGravity(false);
      this.host.xd = this.host.yd = this.host.zd = (double)0.0F;
      this.host.hurtMarked = true;
      this.host.fallDistance = 0.0F;
      this.phase = EntityAIDiveBomb.Phase.IDLE;
      if (setCd) {
         this.nextAllowedTick = this.host.level.getGameTime() + (long)this.cooldownTicks;
      }

   }

   public void stop() {
      this.finish(true);
   }

   private void faceTowards(double x, double y, double z) {
      double dx = x - this.host.getX();
      double dz = z - this.host.getZ();
      float yaw = (float)(MathHelper.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
      this.host.yRot = yaw;
      this.host.yHeadRot = yaw;
      this.host.yBodyRot = yaw;
   }

   private static enum Phase {
      IDLE,
      ASCEND,
      HOVER,
      DIVE;
   }
}
