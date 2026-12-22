package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import net.minecraft.entity.ai.goal.Goal;

public class EntityAINexusNest extends Goal {
   private final EntityPStationaryArchitect parent;
   private double tickss;

   public EntityAINexusNest(EntityPStationaryArchitect venkrol) {
      this.parent = venkrol;
      this.tickss = (double)20.0F;
   }

   public boolean canUse() {
      return true;
   }

   public void tick() {
   }
}
