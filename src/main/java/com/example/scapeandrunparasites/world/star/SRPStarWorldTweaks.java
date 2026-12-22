package com.example.scapeandrunparasites.world.star;

import net.minecraft.block.DoublePlantBlock;
import net.minecraft.state.properties.SlabType;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SRPStarWorldTweaks {
   private static final int VANILLA_SEA_LEVEL = 63;
   private static final int WARM_STAR_SEA_LEVEL = 48;

   @SubscribeEvent
   public void onPopulatePost(PopulateChunkEvent.Post event) {
      World world = event.getWorld();
      if (world != null && world.field_73011_w != null && SRPSaveData.getDimId(world) == 0) {
         int starType = SRPStarWorldData.get(world).getStarType();
         if (starType == 2) {
            this.dryWarmStarChunk(world, event.getChunkX(), event.getChunkZ());
         }

      }
   }

   @SubscribeEvent
   public void onDecoratePost(DecorateBiomeEvent.Post event) {
      World world = event.getWorld();
      if (world != null && world.field_73011_w != null && SRPSaveData.getDimId(world) == 0) {
         int starType = SRPStarWorldData.get(world).getStarType();
         if (starType == 1) {
            int chunkX = event.getChunkPos().x;
            int chunkZ = event.getChunkPos().z;
            this.snowColdStarGrass(world, chunkX, chunkZ);
         }
      }
   }

   private void dryWarmStarChunk(World world, int chunkX, int chunkZ) {
      int startX = chunkX << 4;
      int startZ = chunkZ << 4;
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

      for(int x = 0; x < 16; ++x) {
         for(int z = 0; z < 16; ++z) {
            for(int y = 63; y > 48; --y) {
               pos.set(startX + x, y, startZ + z);
               BlockState state = world.getBlockState(pos);
               if (state.getMaterial() == Material.WATER || state.getBlock() == Blocks.ICE) {
                  world.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
               }
            }
         }
      }

   }

   private void snowColdStarGrass(World world, int chunkX, int chunkZ) {
      int startX = (chunkX << 4) + 8;
      int startZ = (chunkZ << 4) + 8;

      for(int x = 0; x < 16; ++x) {
         for(int z = 0; z < 16; ++z) {
            int worldX = startX + x;
            int worldZ = startZ + z;
            this.findAndConvertExposedGrass(world, worldX, worldZ);
         }
      }

   }

   private void findAndConvertExposedGrass(World world, int x, int z) {
      for(int y = world.getHeight() - 1; y > 0; --y) {
         BlockPos pos = new BlockPos(x, y, z);
         BlockState state = world.getBlockState(pos);
         if (state.getBlock() != Blocks.AIR) {
            if (this.isShortVegetation(state)) {
               this.convertShortGrass(world, pos);
               return;
            }

            if (this.isTallGrassUpper(state)) {
               this.convertTallGrassFromUpper(world, pos);
               return;
            }

            if (this.isTallGrassLower(state)) {
               this.convertTallGrassFromLower(world, pos);
               return;
            }

            return;
         }
      }

   }

   private void convertShortGrass(World world, BlockPos pos) {
      if (this.canBecomeSnowyGrass(world, pos, false)) {
         BlockState below = world.getBlockState(pos.below());
         if (below.getBlock() == Blocks.GRASS_BLOCK || below.getBlock() == Blocks.DIRT || below.getBlock() == SRPBlocks.SnowCoveredGrass.get()) {
            world.setBlock(pos, SRPBlocks.SnowShortGrass.get().defaultBlockState(), 2);
            this.ensureSnowCoveredGround(world, pos.below());
         }
      }
   }

   private void convertTallGrassFromUpper(World world, BlockPos upperPos) {
      BlockPos lowerPos = upperPos.below();
      BlockState lowerState = world.getBlockState(lowerPos);
      if (this.isTallGrassLower(lowerState)) {
         this.convertTallGrass(world, lowerPos, upperPos);
      }
   }

   private void convertTallGrassFromLower(World world, BlockPos lowerPos) {
      BlockPos upperPos = lowerPos.above();
      BlockState upperState = world.getBlockState(upperPos);
      if (upperState.getBlock() == Blocks.TALL_GRASS) {
         if (upperState.getValue(DoublePlantBlock.HALF) == net.minecraft.state.properties.DoubleBlockHalf.UPPER) {
            this.convertTallGrass(world, lowerPos, upperPos);
         }
      }
   }

   private void convertTallGrass(World world, BlockPos lowerPos, BlockPos upperPos) {
      if (this.canBecomeSnowyGrass(world, lowerPos, true)) {
         BlockState ground = world.getBlockState(lowerPos.below());
         if (ground.getBlock() == Blocks.GRASS_BLOCK || ground.getBlock() == Blocks.DIRT || ground.getBlock() == SRPBlocks.SnowCoveredGrass.get()) {
            world.setBlock(upperPos, Blocks.AIR.defaultBlockState(), 2);
            world.setBlock(lowerPos, SRPBlocks.SnowTallGrass.get().defaultBlockState(), 2);
            this.ensureSnowCoveredGround(world, lowerPos.below());
         }
      }
   }

   private void ensureSnowCoveredGround(World world, BlockPos groundPos) {
      BlockState ground = world.getBlockState(groundPos);
      if (ground.getBlock() == Blocks.GRASS_BLOCK) {
         world.setBlock(groundPos, SRPBlocks.SnowCoveredGrass.get().defaultBlockState(), 2);
      }

   }

   private boolean canBecomeSnowyGrass(World world, BlockPos pos, boolean tall) {
      BlockPos skyPos = tall ? pos.above(2) : pos.above();
      if (!world.canSeeSky(skyPos)) {
         return false;
      } else {
         return world.getBiome(pos).getTemperature(pos) <= 0.15F;
      }
   }

   private boolean isShortVegetation(BlockState state) {
      if (state.getBlock() != Blocks.field_150327_N && state.getBlock() != Blocks.field_150328_O) {
         if (state.getBlock() != Blocks.GRASS) {
            return false;
         } else {
            TallGrassBlock.EnumType type = (TallGrassBlock.EnumType)state.getValue(TallGrassBlock.field_176497_a);
            return type == EnumType.GRASS || type == EnumType.FERN;
         }
      } else {
         return true;
      }
   }

   private boolean isTallGrassUpper(BlockState state) {
      return state.getBlock() == Blocks.TALL_GRASS && state.getValue(DoublePlantBlock.HALF) == net.minecraft.state.properties.DoubleBlockHalf.UPPER;
   }

   private boolean isTallGrassLower(BlockState state) {
      if (state.getBlock() != Blocks.TALL_GRASS) {
         return false;
      } else {
         return state.getValue(DoublePlantBlock.HALF) == net.minecraft.state.properties.DoubleBlockHalf.LOWER;
      }
   }
}
