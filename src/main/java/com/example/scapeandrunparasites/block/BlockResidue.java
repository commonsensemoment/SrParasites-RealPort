package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockResidue extends BlockBase {
   public BlockResidue(String name) {
      super(Material.STONE, name, 1.5F, true, true, 10.0F);
      this.sound(SRPSoundTypes.VOMIT);
   }

   public boolean getShape(BlockState state) {
      return true;
   }

   @OnlyIn(Dist.CLIENT)
   public boolean canRenderInLayer(BlockState state, BlockRenderLayer layer) {
      return layer == BlockRenderLayer.SOLID;
   }

   private boolean tooManyNeighborPlants(World world, BlockPos pos) {
      int count = 0;

      for(Direction f : Direction.values()) {
         if (world.getBlockState(pos.getCollisionShape(f)).getBlock() == SRPBlocks.ResiduePlants.get()) {
            ++count;
            if (count >= 2) {
               return true;
            }
         }
      }

      return false;
   }

   public void randomTick(World world, BlockPos pos, BlockState state, Random rand) {
      if (!world.isClientSide) {
         if (rand.nextInt(16) == 0) {
            for(int tries = 0; tries < 3; ++tries) {
               Direction face = Direction.values()[rand.nextInt(6)];
               BlockPos plantPos = pos.getCollisionShape(face);
               if (world.isEmptyBlock(plantPos) && !this.tooManyNeighborPlants(world, plantPos) && SRPBlocks.ResiduePlants.get().func_176198_a(world, plantPos, face)) {
                  BlockState plantState = SRPBlocks.ResiduePlants.get().defaultBlockState().setValue(BlockResiduePlants.FACING, face);
                  world.setBlock(plantPos, plantState, 2);
                  break;
               }
            }

         }
      }
   }

   public void stepOn(World world, BlockPos pos, Entity entity) {
      if (entity instanceof PlayerEntity && entity.onGround) {
         entity.xd *= (double)0.5F;
         entity.zd *= (double)0.5F;
      }

      super.stepOn(world, pos, entity);
   }
}
