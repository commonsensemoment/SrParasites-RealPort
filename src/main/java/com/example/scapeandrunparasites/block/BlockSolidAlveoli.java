package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPSoundTypes;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockSolidAlveoli extends BlockBase {
   public BlockSolidAlveoli() {
      super(Material.CLAY, "solid_alveoli_block", 1.0F, true, true);
      this.sound(SRPSoundTypes.FLESH);
   }

   public boolean getShape(BlockState s) {
      return false;
   }

   public boolean doesSideBlockRendering(BlockState s, IBlockReader w, BlockPos p, Direction f) {
      return false;
   }
}
