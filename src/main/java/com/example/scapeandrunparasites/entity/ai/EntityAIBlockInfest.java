package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.block.BlockParasiteSpreading;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.world.World;

public class EntityAIBlockInfest extends Goal {
    private final EntityParasiteBase parentEntity;
    private int ticks = 0;
    private int stage;

    public EntityAIBlockInfest(EntityParasiteBase ghast, int stage) {
        this.parentEntity = ghast;
        this.stage = stage;
    }

    @Override
    public boolean canUse() {
        return true;
    }

    @Override
    public void start() {
    }

    @Override
    public void stop() {
    }

   public void tick() {
      ++this.ticks;
      if (this.ticks > 200) {
         this.ticks = 0;
         World world = this.parentEntity.level;
         Block block = world.getBlockState(this.parentEntity.blockPosition()).getBlock();
         BlockParasiteSpreading.canInfestBlock(world, this.parentEntity.blockPosition(), new Random(), this.stage, true);
      }

   }
}

