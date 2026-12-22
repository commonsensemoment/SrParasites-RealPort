package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.AxisAlignedBB;

public class EntityAIAvoidOrAttack extends Goal {
    private final EntityParasiteBase parent;
    private int tickss;
    private float light;
   private int rangexz;
   private int rangey;

   public EntityAIAvoidOrAttack(EntityParasiteBase in, float lightR, int xz, int y) {
      this.parent = in;
      this.tickss = 20;
      this.light = lightR;
      this.rangexz = xz;
      this.rangey = y;
      this.parent.setWorkTask(false);
   }

    @Override
    public boolean canUse() {
        --this.tickss;
        if (0 > this.tickss) {
            this.tickss = 20;
            return this.parent.getParasiteFollowing() == null;
        } else {
            return false;
        }
    }

   public void tick() {
      if (this.parent.hasEffect(SRPPotions.RAGE_E.get())) {
         this.parent.setWorkTask(true);
      } else {
         if (this.parent.getBrightness() >= this.light) {
            boolean flag = true;
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.parent.getX(), this.parent.getY(), this.parent.getZ(), this.parent.getX() + (double)1.0F, this.parent.getY() + (double)1.0F, this.parent.getZ() + (double)1.0F)).inflate((double)this.rangexz, (double)this.rangey, (double)this.rangexz);

            for(EntityParasiteBase mob : this.parent.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
               if (mob != this.parent && this.parent.canSee(mob) && mob.isAlive()) {
                  if (flag) {
                     flag = false;
                     this.parent.setWorkTask(true);
                  }

                  if (this.parent.getParasiteFollowing() == null) {
                     if (mob.getParasiteFollowing() == null) {
                        this.parent.setParasiteToFollow(mob);
                     } else if (mob.getParasiteFollowing().getParasiteType() >= 11) {
                        this.parent.setParasiteToFollow(mob.getParasiteFollowing());
                     }
                  }

                  mob.setWorkTask(true);
               }
            }

            if (flag) {
               this.parent.setWorkTask(false);
            }
         } else {
            this.parent.setWorkTask(true);
         }

      }
   }
}

