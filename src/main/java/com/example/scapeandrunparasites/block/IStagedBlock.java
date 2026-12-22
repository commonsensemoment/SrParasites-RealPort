package com.example.scapeandrunparasites.block;

import net.minecraft.block.BlockState;
import net.minecraft.state.IntegerProperty;

public interface IStagedBlock {
   IntegerProperty getStageProperty();

   default BlockState withStage(BlockState base, int stage) {
      IntegerProperty prop = this.getStageProperty();
      return prop != null && base.getProperties().contains(prop) ? base.setValue(prop, stage) : base;
   }
}
