package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.world.SRPWorldData;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CompassColony extends ItemCompass {
   public static BlockPos orig;

   public CompassColony(String name) {
      super(name, 2);
   }

   public BlockPos getOrigin(Entity entityIn, World worldIn) {
      SRPWorldData aaa = SRPWorldData.get(worldIn);
      return aaa.nearestColonyPosition(entityIn.blockPosition(), true);
   }

   public BlockPos getOri() {
      return orig;
   }
}
