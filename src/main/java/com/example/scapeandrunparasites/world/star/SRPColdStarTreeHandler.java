package com.example.scapeandrunparasites.world.star;

import net.minecraft.block.DoublePlantBlock;
import net.minecraft.state.properties.SlabType;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenDeadheadTreeStructure;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SRPColdStarTreeHandler {
   private static final float NORMAL_TREE_DENSITY = 0.5F;
   private static final int TREE_SNOW_RADIUS = 7;
   private static final int TREE_SNOW_VERTICAL_SEARCH = 8;
   private final WorldGenDeadheadTreeStructure normalTree = new WorldGenDeadheadTreeStructure(true, false, true);
   private final WorldGenDeadheadTreeStructure mushroomTree = new WorldGenDeadheadTreeStructure(true, true, false);

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public void onDecorateTree(DecorateBiomeEvent.Decorate event) {
      if (event.getType() == EventType.TREE) {
         World world = event.getWorld();
         if (world != null && !world.isClientSide && world.field_73011_w != null && SRPSaveData.getDimId(world) == 0) {
            SRPStarWorldData data = SRPStarWorldData.get(world);
            if (data != null && data.getStarType() == 1) {
               event.setResult(Result.DENY);
               Random rand = event.getRand();
               ChunkPos chunk = event.getChunkPos();
               BlockPos chunkOrigin = new BlockPos(chunk.x * 16, 0, chunk.z * 16);
               Biome biome = world.getBiome(chunkOrigin.offset(8, 0, 8));
               int treeCount = biome.field_76760_I.field_76832_z;
               if (rand.nextFloat() < biome.field_76760_I.field_189870_A) {
                  ++treeCount;
               }

               boolean mushroomTrees = data.isMushroomTreesEnabled();
               if (!mushroomTrees) {
                  treeCount = this.reduceNormalTreeDensity(treeCount, rand);
               }

               for(int i = 0; i < treeCount; ++i) {
                  int x = rand.nextInt(16) + 8;
                  int z = rand.nextInt(16) + 8;
                  BlockPos column = chunkOrigin.offset(x, 0, z);
                  if (mushroomTrees) {
                     BlockPos treePos = world.getHeightmapPos(column);
                     BlockPos generationPos = treePos.below();
                     if (this.mushroomTree.generate(world, rand, generationPos)) {
                        this.addSnowUnderTree(world, generationPos);
                     }
                  } else {
                     BlockPos treePos = this.findNormalTreePosition(world, column);
                     if (treePos != null) {
                        int sinkDepth = 1 + rand.nextInt(3);
                        BlockPos generationPos = treePos.below(sinkDepth);
                        if (this.normalTree.generate(world, rand, generationPos)) {
                           this.addSnowUnderTree(world, treePos);
                        }
                     }
                  }
               }

            }
         }
      }
   }

   private int reduceNormalTreeDensity(int originalCount, Random rand) {
      if (originalCount <= 0) {
         return 0;
      } else {
         float scaled = (float)originalCount * 0.5F;
         int whole = (int)scaled;
         float remainder = scaled - (float)whole;
         if (rand.nextFloat() < remainder) {
            ++whole;
         }

         return whole;
      }
   }

   private void addSnowUnderTree(World world, BlockPos treeSurfacePos) {
      int centerX = treeSurfacePos.getX();
      int centerZ = treeSurfacePos.getZ();
      int expectedGroundY = treeSurfacePos.getY() - 1;

      for(int dx = -7; dx <= 7; ++dx) {
         for(int dz = -7; dz <= 7; ++dz) {
            if (dx * dx + dz * dz <= 49) {
               BlockPos ground = this.findGroundForSnow(world, centerX + dx, centerZ + dz, expectedGroundY);
               if (ground != null) {
                  BlockPos snowPos = ground.above();
                  if (!this.replaceVegetationWithSnowGrass(world, snowPos)) {
                     BlockState at = world.getBlockState(snowPos);
                     if (at.getBlock() == Blocks.SNOW) {
                        this.repairOrphanedDoublePlant(world, snowPos);
                     } else if ((world.isEmptyBlock(snowPos) || at.getBlock().canSurvive(world, snowPos)) && Blocks.SNOW.checkBush(world, snowPos)) {
                        world.setBlock(snowPos, Blocks.SNOW.defaultBlockState(), 2);
                     }
                  }
               }
            }
         }
      }

   }

   private boolean replaceVegetationWithSnowGrass(World world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      Block block = state.getBlock();
      if (block == Blocks.TALL_GRASS) {
         BlockPos lowerPos;
         BlockPos upperPos;
         if (state.getValue(DoublePlantBlock.HALF) == net.minecraft.state.properties.DoubleBlockHalf.UPPER) {
            upperPos = pos;
            lowerPos = pos.below();
         } else {
            lowerPos = pos;
            upperPos = pos.above();
         }

         BlockState lowerState = world.getBlockState(lowerPos);
         BlockState upperState = world.getBlockState(upperPos);
         if (lowerState.getBlock() == Blocks.TALL_GRASS || upperState.getBlock() == Blocks.TALL_GRASS) {
            world.setBlock(upperPos, Blocks.AIR.defaultBlockState(), 2);
            world.setBlock(lowerPos, SRPBlocks.SnowTallGrass.get().defaultBlockState(), 2);
            this.ensureSnowCoveredGround(world, lowerPos.below());
            return true;
         }
      }

      if (block == Blocks.GRASS) {
         TallGrassBlock.EnumType type = (TallGrassBlock.EnumType)state.getValue(TallGrassBlock.field_176497_a);
         if (type == EnumType.GRASS || type == EnumType.FERN) {
            world.setBlock(pos, SRPBlocks.SnowShortGrass.get().defaultBlockState(), 2);
            this.ensureSnowCoveredGround(world, pos.below());
            return true;
         }
      }

      if (block != Blocks.field_150327_N && block != Blocks.field_150328_O) {
         return false;
      } else {
         world.setBlock(pos, SRPBlocks.SnowShortGrass.get().defaultBlockState(), 2);
         this.ensureSnowCoveredGround(world, pos.below());
         return true;
      }
   }

   private void repairOrphanedDoublePlant(World world, BlockPos snowPos) {
      BlockPos upperPos = snowPos.above();
      BlockState upperState = world.getBlockState(upperPos);
      if (upperState.getBlock() == Blocks.TALL_GRASS) {
         if (upperState.getValue(DoublePlantBlock.HALF) == net.minecraft.state.properties.DoubleBlockHalf.UPPER) {
            world.setBlock(upperPos, Blocks.AIR.defaultBlockState(), 2);
            world.setBlock(snowPos, SRPBlocks.SnowTallGrass.get().defaultBlockState(), 2);
            this.ensureSnowCoveredGround(world, snowPos.below());
         }
      }
   }

   private void ensureSnowCoveredGround(World world, BlockPos groundPos) {
      BlockState ground = world.getBlockState(groundPos);
      if (ground.getBlock() == Blocks.GRASS_BLOCK) {
         world.setBlock(groundPos, SRPBlocks.SnowCoveredGrass.get().defaultBlockState(), 2);
      }

   }

   private BlockPos findGroundForSnow(World world, int x, int z, int expectedGroundY) {
      int maxY = Math.min(world.getHeight() - 2, expectedGroundY + 8);
      int minY = Math.max(1, expectedGroundY - 8);

      for(int y = maxY; y >= minY; --y) {
         BlockPos pos = new BlockPos(x, y, z);
         BlockState state = world.getBlockState(pos);
         if (!world.isEmptyBlock(pos) && !state.getBlock().canSurvive(world, pos) && !this.isTreeOrLeaves(state, world, pos)) {
            if (this.isForbiddenSurface(state)) {
               return null;
            }

            if (state.getMaterial().isSolid()) {
               return pos;
            }

            return null;
         }
      }

      return null;
   }

   private BlockPos findNormalTreePosition(World world, BlockPos column) {
      BlockPos top = world.getHeightmapPos(column);
      if (top.getY() <= 1) {
         return null;
      } else {
         BlockPos cursor = top.below();
         BlockState state = world.getBlockState(cursor);
         if (this.isTreeOrLeaves(state, world, cursor)) {
            return null;
         } else if (this.isForbiddenSurface(state)) {
            return null;
         } else {
            for(int guard = 0; guard < 8 && cursor.getY() > 1 && this.isSurfaceDecoration(world, cursor, state); ++guard) {
               cursor = cursor.below();
               state = world.getBlockState(cursor);
            }

            if (this.isTreeOrLeaves(state, world, cursor)) {
               return null;
            } else if (!this.isValidNormalGround(state)) {
               return null;
            } else {
               BlockPos treePos = cursor.above();
               BlockState atTreePos = world.getBlockState(treePos);
               return !world.isEmptyBlock(treePos) && !atTreePos.getBlock().canSurvive(world, treePos) ? null : treePos;
            }
         }
      }
   }

   private boolean isSurfaceDecoration(World world, BlockPos pos, BlockState state) {
      Block block = state.getBlock();
      if (block == Blocks.SNOW) {
         return true;
      } else {
         return state.getMaterial().isLiquid() ? false : block.canSurvive(world, pos);
      }
   }

   private boolean isTreeOrLeaves(BlockState state, World world, BlockPos pos) {
      Block block = state.getBlock();
      return block == Blocks.OAK_LOG || block == Blocks.ACACIA_LOG || block == SRPBlocks.ParasiteTrunk.get() || block.isLeaves(state, world, pos);
   }

   private boolean isForbiddenSurface(BlockState state) {
      Block block = state.getBlock();
      return block == Blocks.ICE || block == Blocks.PACKED_ICE || block == Blocks.field_185778_de || state.getMaterial().isLiquid();
   }

   private boolean isValidNormalGround(BlockState state) {
      Block block = state.getBlock();
      return block == Blocks.GRASS_BLOCK || block == Blocks.DIRT || block == Blocks.field_150458_ak || block == SRPBlocks.SnowCoveredGrass.get();
   }
}
