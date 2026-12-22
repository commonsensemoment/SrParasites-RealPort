package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPSounds;
import java.util.Random;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;

public class EntityAIEvadeTP extends Goal {
   private final EntityParasiteBase parent;
   private int eCooldown;
   private int cooldown;
   private int blockDistance;
   private int dash;
   private int currentDash;
   private int maxDis;
   private double targetIniDis;
   private double targetIniDisSegment;

   public EntityAIEvadeTP(EntityParasiteBase in, int cooldown, int distance) {
      this.parent = in;
      this.eCooldown = cooldown;
      this.cooldown = cooldown + 1;
      this.blockDistance = distance * distance;
      this.dash = 3;
      this.maxDis = 225;
   }

   public EntityAIEvadeTP(EntityParasiteBase in, int cooldown, int distance, int jumps, int maxD) {
      this(in, cooldown, distance);
      this.dash = jumps;
      this.maxDis = maxD * maxD;
   }

   public boolean canUse() {
      return this.parent.getTarget() != null && this.parent.getParasiteStatus() > 0 && this.parent.getParasiteStatus() < 3 && this.parent.onGround;
   }

   public void stop() {
      this.cooldown = 0;
      this.parent.xxa = 0.0F;
   }

   public void tick() {
      LivingEntity target = this.parent.getTarget();
      if (target != null) {
         if (this.parent.distanceToSqr(target) > (double)this.blockDistance && this.parent.canSee(target) && this.parent.distanceToSqr(target) < (double)this.maxDis && this.cooldown < this.eCooldown) {
            ++this.cooldown;
            if (this.cooldown >= this.eCooldown) {
               this.targetIniDis = this.parent.distanceToSqr(target);
               this.targetIniDisSegment = this.targetIniDis / (double)(this.dash + 1);
            }
         }

         if (this.cooldown >= this.eCooldown) {
            this.parent.particleStatus((byte)10);
            new Random();
            double x = target.getX();
            double y = target.getY();
            double z = target.getZ();
            this.parent.getNavigation().stop();
            this.stop();
         }
      }

   }

   protected boolean teleportRandomly() {
      double d0 = this.parent.getX() + (this.parent.level.random.nextDouble() - (double)0.5F) * (double)64.0F;
      double d1 = this.parent.getY() + (double)(this.parent.level.random.nextInt(64) - 32);
      double d2 = this.parent.getZ() + (this.parent.level.random.nextDouble() - (double)0.5F) * (double)64.0F;
      return this.parent.getTarget() != null && this.parent.getTarget().distanceToSqr(d0, d1, d2) < (double)10.0F ? false : this.teleportTo(d0, d1, d2);
   }

   private boolean teleportTo(double x, double y, double z) {
      boolean flag = this.parent.randomTeleport(x, y, z);
      if (flag) {
         this.parent.level.playSound((PlayerEntity)null, this.parent.xo, this.parent.yo, this.parent.zo, SRPSounds.INFECTEDENDERMAN_PORTAL.get(), this.parent.getSoundSource(), 1.0F, 1.0F);
         this.parent.playSound(SRPSounds.INFECTEDENDERMAN_PORTAL.get(), 1.0F, 1.0F);
      }

      return flag;
   }
}
