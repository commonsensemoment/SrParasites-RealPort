package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import java.util.Objects;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockLipomaMass extends BushBlock {
   public BlockLipomaMass(String name) {
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.sound(SRPSoundTypes.FLESH);
      this.strength(0.0F);
      SRPBlocks.SRP_BLOCKS.get().add(this);
      SRPItems.SRP_ITEMS.get().add((new BlockItem(this)).setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   private boolean isSRPBlock(Block b) {
      ResourceLocation rl = b.getRegistryName();
      return rl != null && rl.getNamespace().equals("srparasites");
   }

   public boolean checkBush(World w, BlockPos pos) {
      BlockPos up = pos.above();
      BlockState above = w.getBlockState(up);
      return this.isSRPBlock(above.getBlock()) && w.isSideSolid(up, Direction.DOWN, true);
   }

   public void createBlockStateDefinition(BlockState state, World w, BlockPos pos, Block blockIn, BlockPos fromPos) {
      if (!this.canSurvive(w, pos, state)) {
         w.destroyBlock(pos, true);
      }

   }

   public boolean canSurvive(World w, BlockPos pos, BlockState state) {
      BlockPos up = pos.above();
      BlockState above = w.getBlockState(up);
      return this.isSRPBlock(above.getBlock()) && w.isSideSolid(up, Direction.DOWN, true);
   }

   public boolean getShape(BlockState s) {
      return false;
   }
}
