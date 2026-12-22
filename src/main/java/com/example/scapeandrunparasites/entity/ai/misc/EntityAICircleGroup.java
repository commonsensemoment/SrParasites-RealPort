package com.example.scapeandrunparasites.entity.ai.misc;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EntityAICircleGroup extends Goal {
   private final CreatureEntity mob;
   private final double speed;
   private final int minGroup;
   private final double minRadius;
   private final double maxRadius;
   private final int scanRadius;
   private final Predicate<? super Entity> sameGroup;
   private float speedMul = 1.0F;
   private double effSpeed = (double)1.0F;
   private float lapTicksBase = 100.0F;
   private double smCenterX;
   private double smCenterZ;
   private double smRadius;
   private double smTargetX;
   private double smTargetY;
   private double smTargetZ;
   private float smYaw;
   private int tickAge = 0;
   private float seedF;
   private float wobbleA = 0.8F;
   private float wobbleF = 0.06F;
   private float wanderA = 0.6F;
   private float wanderF = 0.09F;
   private float angJitterAmp = (float)Math.toRadians(0.6);
   private float angJitterFreq = 0.07F;
   private double centerX;
   private double centerZ;
   private double radius;
   private int dirSign = 0;
   private static final String NBT_RING_DIR = "SRP_RingDir";
   private float myAngle;
   private float angularVel;
   private int recalcCenterTicker = 0;
   private static final int RECALC_CENTER_EVERY = 10;
   private int recalcWaypointTicker = 0;
   private static final int RECALC_WAYPOINT_EVERY = 8;
   private final List<CreatureEntity> groupSnapshot = new ArrayList();

   public EntityAICircleGroup(CreatureEntity mob, double speed, int minGroup, double minRadius, double maxRadius, int scanRadius, Predicate<? super Entity> sameGroup) {
      this.mob = mob;
      this.speed = speed;
      this.minGroup = minGroup;
      this.minRadius = minRadius;
      this.maxRadius = maxRadius;
      this.scanRadius = scanRadius;
      this.sameGroup = sameGroup == null ? Predicates.alwaysTrue() : sameGroup;
      this.setFlags(3);
   }

   public boolean canUse() {
      if (!this.mob.isPassenger() && this.mob.getTarget() == null && !this.mob.isInWater()) {
         this.snapshotGroup();
         if (this.groupSnapshot.size() < this.minGroup) {
            return false;
         } else {
            this.estimateCenterAndRadius();
            this.assignInitialAngle();
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      if (this.mob.removed) {
         return false;
      } else if (this.mob.getTarget() != null) {
         return false;
      } else {
         this.snapshotGroup();
         int n = this.groupSnapshot.size();
         return n >= Math.max(2, this.minGroup - 2);
      }
   }

   public void start() {
      this.tickAge = 0;
      this.seedF = (float)(this.mob.getId() % 997) * 0.73F;
      int s = this.mob.getId() * 1103515245 + 12345;
      float u01 = (float)((s ^ s >>> 16) & Integer.MAX_VALUE) / (float)Integer.MAX_VALUE;
      this.speedMul = 0.65F + 0.35F * u01;
      this.effSpeed = this.speed * (double)this.speedMul;
      this.smCenterX = this.centerX;
      this.smCenterZ = this.centerZ;
      this.smRadius = this.radius;
      this.smTargetX = this.mob.getX();
      this.smTargetY = this.mob.getY();
      this.smTargetZ = this.mob.getZ();
      this.smYaw = this.mob.yRot;
      this.recalcCenterTicker = 0;
      this.recalcWaypointTicker = 0;
   }

   public void stop() {
      this.mob.getNavigation().stop();
   }

   public void tick() {
      ++this.tickAge;
      if (++this.recalcCenterTicker >= 10) {
         this.recalcCenterTicker = 0;
         this.snapshotGroup();
         this.estimateCenterAndRadius();
      }

      this.smCenterX += (this.centerX - this.smCenterX) * 0.15;
      this.smCenterZ += (this.centerZ - this.smCenterZ) * 0.15;
      this.smRadius += (this.radius - this.smRadius) * 0.2;
      this.dirSign = this.getGroupDirSign();
      float wMax = (float)((Math.PI * 2D) / (double)this.lapTicksBase);
      this.angularVel = (float)this.dirSign * wMax * this.speedMul;
      float jitter = this.angJitterAmp * (0.5F * MathHelper.sin(((float)this.tickAge + this.seedF) * this.angJitterFreq) + 0.5F * MathHelper.cos(((float)this.tickAge * 0.73F + this.seedF) * this.angJitterFreq * 0.7F));
      this.myAngle = this.normalizeAngle(this.myAngle + this.angularVel + jitter);
      double rEff = this.smRadius + (double)(this.wobbleA * MathHelper.sin(((float)this.tickAge + this.seedF) * this.wobbleF));
      double nx = (double)MathHelper.cos(this.myAngle);
      double nz = (double)MathHelper.sin(this.myAngle);
      double tnx = (double)(-MathHelper.sin(this.myAngle) * (float)this.dirSign);
      double tnz = (double)(MathHelper.cos(this.myAngle) * (float)this.dirSign);
      double side = (double)(this.wanderA * MathHelper.sin(((float)this.tickAge + this.seedF * 3.0F) * this.wanderF));
      double rawX = this.smCenterX + nx * rEff + tnx * side;
      double rawZ = this.smCenterZ + nz * rEff + tnz * side;
      double rawY = this.findGroundY(this.mob.level, rawX, rawZ, this.mob.getY());
      this.smTargetX += (rawX - this.smTargetX) * 0.35;
      this.smTargetZ += (rawZ - this.smTargetZ) * 0.35;
      double dy = rawY - this.smTargetY;
      if (dy > 0.4) {
         dy = 0.4;
      }

      if (dy < -0.4) {
         dy = -0.4;
      }

      this.smTargetY += dy;
      double dx = this.smTargetX - this.mob.getX();
      double dz = this.smTargetZ - this.mob.getZ();
      double distSq = dx * dx + dz * dz;
      if (distSq > (double)4.0F || ++this.recalcWaypointTicker >= 8) {
         this.recalcWaypointTicker = 0;
         this.mob.getNavigation().moveTo(this.smTargetX, this.smTargetY, this.smTargetZ, this.effSpeed);
      }

      float targetYaw = (float)(MathHelper.atan2(tnz, tnx) * (180D / Math.PI)) - 90.0F;
      this.smYaw = this.approachAngle(this.smYaw, targetYaw, 20.0F);
      this.mob.yRot = this.smYaw;
      this.mob.yHeadRot = this.smYaw;
      this.mob.yBodyRot = this.smYaw;
      this.mob.getMoveControl().setWantedPosition(this.smTargetX, this.smTargetY, this.smTargetZ, this.effSpeed);
      double tangentPush = 0.03;
      CreatureEntity var10000 = this.mob;
      var10000.xd += tnx * 0.03;
      var10000 = this.mob;
      var10000.zd += tnz * 0.03;
      this.mob.getLookControl().setLookAt(this.smTargetX, this.smTargetY + (double)this.mob.getStandingEyeHeight(), this.smTargetZ, 30.0F, 30.0F);
      this.pushApartSlightly(tnx, tnz);
   }

   private void snapshotGroup() {
      this.groupSnapshot.clear();
      AxisAlignedBB box = new AxisAlignedBB(this.mob.getX() - (double)this.scanRadius, this.mob.getY() - (double)8.0F, this.mob.getZ() - (double)this.scanRadius, this.mob.getX() + (double)this.scanRadius, this.mob.getY() + (double)8.0F, this.mob.getZ() + (double)this.scanRadius);
      this.groupSnapshot.add(this.mob);

      for(Entity e : this.mob.level.getEntities(this.mob, box)) {
         if (e instanceof CreatureEntity && this.sameGroup.apply(e)) {
            this.groupSnapshot.add((CreatureEntity)e);
         }
      }

      this.groupSnapshot.sort(Comparator.comparingInt(Entity::getId));
   }

   private void estimateCenterAndRadius() {
      if (this.groupSnapshot.isEmpty()) {
         this.centerX = this.mob.getX();
         this.centerZ = this.mob.getZ();
         this.radius = MathHelper.clamp((double)3.0F, this.minRadius, this.maxRadius);
      } else {
         double sx = (double)0.0F;
         double sz = (double)0.0F;

         for(CreatureEntity e : this.groupSnapshot) {
            sx += e.getX();
            sz += e.getZ();
         }

         this.centerX = sx / (double)this.groupSnapshot.size();
         this.centerZ = sz / (double)this.groupSnapshot.size();
         double r = (double)0.0F;

         for(CreatureEntity e : this.groupSnapshot) {
            double dx = e.getX() - this.centerX;
            double dz = e.getZ() - this.centerZ;
            r += Math.sqrt(dx * dx + dz * dz);
         }

         r /= (double)this.groupSnapshot.size();
         if (r < this.minRadius * 0.6) {
            r = Math.max(this.minRadius, Math.min(this.maxRadius, 1.2 * Math.sqrt((double)this.groupSnapshot.size())));
         }

         this.radius = MathHelper.clamp(r, this.minRadius, this.maxRadius);
      }
   }

   private void assignInitialAngle() {
      int idx = 0;
      int n = this.groupSnapshot.size();

      for(int i = 0; i < n; ++i) {
         if (this.groupSnapshot.get(i) == this.mob) {
            idx = i;
            break;
         }
      }

      float baseAngle = (float)((double)idx * ((Math.PI * 2D) / (double)Math.max(1, n)));
      this.myAngle = this.normalizeAngle(baseAngle);
   }

   private int getGroupDirSign() {
      return (this.mob.getId() & 1) == 0 ? 1 : -1;
   }

   private float normalizeAngle(float a) {
      while((double)a < -Math.PI) {
         a = (float)((double)a + (Math.PI * 2D));
      }

      while((double)a > Math.PI) {
         a = (float)((double)a - (Math.PI * 2D));
      }

      return a;
   }

   private float approachAngle(float current, float target, float maxStep) {
      float delta;
      for(delta = target - current; delta < -180.0F; delta += 360.0F) {
      }

      while(delta > 180.0F) {
         delta -= 360.0F;
      }

      if (delta > maxStep) {
         delta = maxStep;
      }

      if (delta < -maxStep) {
         delta = -maxStep;
      }

      return current + delta;
   }

   private double findGroundY(World world, double x, double z, double fallbackY) {
      BlockPos top = world.getHeightmapPos(new BlockPos(MathHelper.floor(x), 0, MathHelper.floor(z)));
      int y = top.getY();
      return Math.abs((double)y - fallbackY) > (double)6.0F ? fallbackY : (double)y + 0.2;
   }

   private void pushApartSlightly(double tnx, double tnz) {
      AxisAlignedBB bb = this.mob.getBoundingBox().inflate(0.6, 0.2, 0.6);

      for(Entity e : this.mob.level.getEntities(this.mob, bb)) {
         if (e instanceof LivingEntity) {
            double dx = this.mob.getX() - e.getX();
            double dz = this.mob.getZ() - e.getZ();
            double d2 = dx * dx + dz * dz + 0.001;
            double strength = Math.min(0.035, 0.02 / d2);
            double px = (dx * (double)0.5F + tnx * (double)0.5F) * strength;
            double pz = (dz * (double)0.5F + tnz * (double)0.5F) * strength;
            CreatureEntity var10000 = this.mob;
            var10000.xd += px;
            var10000 = this.mob;
            var10000.zd += pz;
         }
      }

   }
}
