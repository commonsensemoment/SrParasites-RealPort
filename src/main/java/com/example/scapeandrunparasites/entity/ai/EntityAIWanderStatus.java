package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import java.util.EnumSet;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.vector.Vector3d;

public class EntityAIWanderStatus extends Goal {
    protected final EntityParasiteBase entity;
    protected double x;
    protected double y;
    protected double z;
    protected final double speed;
    protected int executionChance;
    protected boolean mustUpdate;
   protected float probability;
    protected boolean avoidW;

    public EntityAIWanderStatus(EntityParasiteBase creatureIn, double speedIn, float prob, boolean avoidWater) {
        this(creatureIn, speedIn, 120, prob, avoidWater);
    }

    public EntityAIWanderStatus(EntityParasiteBase creatureIn, double speedIn, int chance, float prob, boolean aW) {
        this.entity = creatureIn;
        this.speed = speedIn;
        this.executionChance = chance;
        this.probability = prob;
        this.avoidW = aW;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

   public boolean canUse() {
      if (this.entity.getParasiteStatus() != 0) {
         return false;
      } else {
         if (!this.mustUpdate && this.executionChance > 0) {
            if (this.entity.getNoActionTime() >= 100) {
               return false;
            }

            if (this.entity.getRandom().nextInt(this.executionChance) != 0) {
               return false;
            }
         }

         Vector3d vec3d = this.getPosition();
         if (vec3d == null) {
            return false;
         } else {
            this.x = vec3d.x;
            this.y = vec3d.y;
            this.z = vec3d.z;
            this.mustUpdate = false;
            if (!this.entity.checkPositionWander(this.x, this.y, this.y)) {
               return false;
            } else {
               return this.entity.getNavigation().getPath() == null || this.executionChance == 0;
            }
         }
      }
   }

    @Nullable
    protected Vector3d getPosition() {
        if (this.avoidW) {
            if (this.entity.isInWater()) {
                Vector3d vec3d = RandomPositionGenerator.getLandPos(this.entity, 15, 7);
                return vec3d == null ? RandomPositionGenerator.getPos(this.entity, 10, 7) : vec3d;
            } else if (this.entity.getParasiteFollowing() == null) {
                return this.entity.getRandom().nextFloat() >= this.probability ? RandomPositionGenerator.getLandPos(this.entity, 10, 7) : RandomPositionGenerator.getPos(this.entity, 10, 7);
            } else {
                Random ran = new Random();
                if (ran.nextInt(3) == 0) {
                    return this.entity.getRandom().nextFloat() >= this.probability ? RandomPositionGenerator.getLandPos(this.entity, 3, 2) : RandomPositionGenerator.getPos(this.entity, 3, 2);
                } else {
                    return null;
                }
            }
        } else if (this.entity.getParasiteFollowing() == null) {
            return RandomPositionGenerator.getPos(this.entity, 10, 7);
        } else {
            Random ran = new Random();
            return ran.nextInt(3) == 0 ? RandomPositionGenerator.getPos(this.entity, 0, 0) : null;
        }
    }

    @Override
    public boolean canContinueToUse() {
        return !this.entity.getNavigation().isDone() && this.entity.getParasiteStatus() == 0;
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveTo(this.x, this.y, this.z, this.speed);
    }

    public void makeUpdate() {
        this.mustUpdate = true;
    }

   public void setExecutionValues(int newProb, float newChance) {
      this.executionChance = newProb;
      this.probability = newChance;
   }
}
