package com.example.scapeandrunparasites.world.star;

import com.example.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SRPFracturedTerrainHandler {
   private static final int PLATE_SIZE = 96;
   private static final int PLATE_JITTER = 28;
   private static final double CRACK_WIDTH = (double)2.25F;
   private static final double COLLISION_WIDTH = (double)4.75F;
   private static final int MIN_RAVINE_DEPTH = 20;
   private static final int MAX_RAVINE_DEPTH = 52;
   private static final int MIN_COLLISION_RISE = 7;
   private static final int MAX_COLLISION_RISE = 19;
   private static final int MIN_PLATE_OFFSET = -12;
   private static final int MAX_PLATE_OFFSET = 16;

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public void onPopulatePre(PopulateChunkEvent.Pre event) {
      World world = event.getWorld();
      if (world != null && !world.isClientSide && world.field_73011_w != null && SRPSaveData.getDimId(world) == 0) {
         SRPStarWorldData data = SRPStarWorldData.get(world);
         if (data != null && data.getStarType() == 1 && data.isFracturedTerrainEnabled()) {
            this.fractureChunk(world, event.getChunkX(), event.getChunkZ());
         }
      }
   }

   private void fractureChunk(World world, int chunkX, int chunkZ) {
      Chunk chunk = world.getChunk(chunkX, chunkZ);
      long seed = world.func_72905_C();

      for(int localX = 0; localX < 16; ++localX) {
         for(int localZ = 0; localZ < 16; ++localZ) {
            int worldX = (chunkX << 4) + localX;
            int worldZ = (chunkZ << 4) + localZ;
            PlateSample sample = this.samplePlate(seed, worldX, worldZ);
            int topY = this.findSurfaceY(chunk, localX, localZ);
            if (topY > 4) {
               BlockState originalSurface = chunk.func_186032_a(localX, topY, localZ);
               int plateOffset = this.getPlateOffset(sample.primaryHash);
               int roughness = this.getSurfaceRoughness(seed, worldX, worldZ);
               int targetY = this.clamp(topY + plateOffset + roughness, 4, 238);
               boolean onBoundary = sample.boundaryGap <= (double)4.75F;
               if (!onBoundary) {
                  this.reshapePlateSurface(chunk, worldX, worldZ, topY, targetY, originalSurface);
               } else {
                  long boundaryHash = this.mix64(sample.primaryHash ^ Long.rotateLeft(sample.secondaryHash, 21) ^ 9172280023384029625L);
                  boolean collisionRidge = this.value(boundaryHash, 100) < 36;
                  if (collisionRidge) {
                     int rise = 7 + this.value(boundaryHash >>> 11, 13);
                     double closeness = (double)1.0F - Math.min((double)1.0F, sample.boundaryGap / (double)4.75F);
                     int collisionY = this.clamp(targetY + (int)Math.round((double)rise * closeness), 4, 244);
                     this.reshapePlateSurface(chunk, worldX, worldZ, topY, collisionY, originalSurface);
                     this.addCollisionTeeth(chunk, seed, worldX, worldZ, localX, localZ, collisionY, boundaryHash);
                  } else {
                     this.reshapePlateSurface(chunk, worldX, worldZ, topY, targetY, originalSurface);
                     this.carvePlateCrack(chunk, seed, worldX, worldZ, localX, localZ, targetY, sample, boundaryHash);
                  }
               }
            }
         }
      }

      chunk.func_76603_b();
      chunk.func_177427_f(true);
   }

   private PlateSample samplePlate(long seed, int worldX, int worldZ) {
      int cellX = Math.floorDiv(worldX, 96);
      int cellZ = Math.floorDiv(worldZ, 96);
      double nearest = Double.MAX_VALUE;
      double second = Double.MAX_VALUE;
      long primaryHash = 0L;
      long secondaryHash = 0L;

      for(int gx = cellX - 1; gx <= cellX + 1; ++gx) {
         for(int gz = cellZ - 1; gz <= cellZ + 1; ++gz) {
            long plateHash = this.hashCell(seed, gx, gz);
            int jitterX = this.value(plateHash, 57) - 28;
            int jitterZ = this.value(plateHash >>> 17, 57) - 28;
            double centerX = (double)gx * (double)96.0F + (double)48.0F + (double)jitterX;
            double centerZ = (double)gz * (double)96.0F + (double)48.0F + (double)jitterZ;
            double dx = (double)worldX - centerX;
            double dz = (double)worldZ - centerZ;
            double distance = dx * dx + dz * dz;
            if (distance < nearest) {
               second = nearest;
               secondaryHash = primaryHash;
               nearest = distance;
               primaryHash = plateHash;
            } else if (distance < second) {
               second = distance;
               secondaryHash = plateHash;
            }
         }
      }

      double nearestDistance = Math.sqrt(nearest);
      double secondDistance = Math.sqrt(second);
      return new PlateSample(primaryHash, secondaryHash, Math.max((double)0.0F, secondDistance - nearestDistance));
   }

   private int getPlateOffset(long plateHash) {
      int offset = -12 + this.value(plateHash >>> 7, 29);
      if (this.value(plateHash >>> 31, 100) < 16) {
         int extra = 6 + this.value(plateHash >>> 39, 9);
         offset += (plateHash & 1L) == 0L ? extra : -extra;
      }

      return this.clamp(offset, -20, 24);
   }

   private int getSurfaceRoughness(long seed, int worldX, int worldZ) {
      double broad = this.coherentNoise(seed, worldX, worldZ, 32, -3335678366873096957L);
      double detail = this.coherentNoise(seed, worldX, worldZ, 14, -7723592293110705685L);
      return (int)Math.round(broad * (double)1.25F + detail * 0.45);
   }

   private void reshapePlateSurface(Chunk chunk, int worldX, int worldZ, int originalTopY, int targetY, BlockState originalSurface) {
      if (this.isTerrainSurface(originalSurface)) {
         if (targetY != originalTopY) {
            SurfaceProfile profile = this.getProfile(originalSurface);
            if (targetY > originalTopY) {
               for(int y = originalTopY + 1; y <= targetY; ++y) {
                  BlockState state;
                  if (y == targetY) {
                     state = profile.surface;
                  } else if (y >= targetY - 3) {
                     state = profile.filler;
                  } else {
                     state = profile.core;
                  }

                  this.setBlock(chunk, worldX, y, worldZ, state);
               }
            } else {
               for(int y = originalTopY; y > targetY; --y) {
                  BlockState existing = this.getBlock(chunk, worldX, y, worldZ);
                  if (!this.canCarveTerrain(existing)) {
                     break;
                  }

                  this.setBlock(chunk, worldX, y, worldZ, Blocks.AIR.defaultBlockState());
               }

               BlockState target = this.getBlock(chunk, worldX, targetY, worldZ);
               if (this.canReplaceTerrainTop(target)) {
                  this.setBlock(chunk, worldX, targetY, worldZ, profile.surface);

                  for(int depth = 1; depth <= 3 && targetY - depth > 1; ++depth) {
                     BlockState below = this.getBlock(chunk, worldX, targetY - depth, worldZ);
                     if (!this.canReplaceTerrainTop(below)) {
                        break;
                     }

                     this.setBlock(chunk, worldX, targetY - depth, worldZ, profile.filler);
                  }
               }
            }

         }
      }
   }

   private void carvePlateCrack(Chunk chunk, long seed, int worldX, int worldZ, int localX, int localZ, int surfaceY, PlateSample sample, long boundaryHash) {
      double width = (double)2.25F + (double)this.value(boundaryHash >>> 8, 100) / (double)100.0F * (double)1.75F;
      if (!(sample.boundaryGap > width)) {
         double edgeWarp = this.coherentNoise(seed, worldX, worldZ, 13, -7723592293110705685L) * 1.15;
         if (!(sample.boundaryGap + edgeWarp > width)) {
            int depth = 20 + this.value(boundaryHash >>> 19, 33);
            int bottomY = Math.max(4, surfaceY - depth);

            for(int y = surfaceY; y >= bottomY; --y) {
               BlockState state = chunk.func_186032_a(localX, y, localZ);
               if (!this.canCarveTerrain(state)) {
                  if (state.getMaterial().isLiquid()) {
                     break;
                  }
               } else {
                  this.setBlock(chunk, worldX, y, worldZ, Blocks.AIR.defaultBlockState());
               }
            }

            if (this.value(boundaryHash >>> 43, 100) < 38) {
               this.addCrackShelf(chunk, worldX, worldZ, surfaceY, bottomY, boundaryHash);
            }

         }
      }
   }

   private void addCrackShelf(Chunk chunk, int worldX, int worldZ, int surfaceY, int bottomY, long hash) {
      int shelfY = bottomY + Math.max(3, (surfaceY - bottomY) / 2);
      if (shelfY < surfaceY - 2) {
         BlockState state = this.getBlock(chunk, worldX, shelfY, worldZ);
         if (state.getBlock() == Blocks.AIR) {
            this.setBlock(chunk, worldX, shelfY, worldZ, this.value(hash >>> 51, 2) == 0 ? Blocks.STONE.defaultBlockState() : Blocks.GRAVEL.defaultBlockState());
         }

      }
   }

   private void addCollisionTeeth(Chunk chunk, long seed, int worldX, int worldZ, int localX, int localZ, int surfaceY, long boundaryHash) {
      double ridgeNoise = this.coherentNoise(seed, worldX, worldZ, 11, boundaryHash ^ -2643881736870682267L);
      if (!(ridgeNoise < 0.28)) {
         int extra = 2 + (int)Math.round(Math.min((double)1.0F, (ridgeNoise - 0.28) / 0.72) * (double)6.0F);

         for(int i = 1; i <= extra && surfaceY + i < 250; ++i) {
            this.setBlock(chunk, worldX, surfaceY + i, worldZ, Blocks.STONE.defaultBlockState());
         }

      }
   }

   private int findSurfaceY(Chunk chunk, int localX, int localZ) {
      int height = Math.min(255, Math.max(1, chunk.func_76611_b(localX, localZ) - 1));

      for(int y = height; y > 1; --y) {
         BlockState state = chunk.func_186032_a(localX, y, localZ);
         if (state.getBlock() != Blocks.AIR && state.getBlock() != Blocks.SNOW) {
            return y;
         }
      }

      return 1;
   }

   private SurfaceProfile getProfile(BlockState surface) {
      Block block = surface.getBlock();
      if (block == Blocks.GRASS_BLOCK) {
         return new SurfaceProfile(Blocks.GRASS_BLOCK.defaultBlockState(), Blocks.DIRT.defaultBlockState(), Blocks.STONE.defaultBlockState());
      } else if (block == Blocks.DIRT) {
         return new SurfaceProfile(surface, Blocks.DIRT.defaultBlockState(), Blocks.STONE.defaultBlockState());
      } else if (block == Blocks.SAND) {
         return new SurfaceProfile(surface, surface, Blocks.SANDSTONE.defaultBlockState());
      } else if (block == Blocks.GRAVEL) {
         return new SurfaceProfile(surface, surface, Blocks.STONE.defaultBlockState());
      } else if (block != Blocks.ICE && block != Blocks.PACKED_ICE) {
         return block == Blocks.SNOW_BLOCK ? new SurfaceProfile(surface, Blocks.SNOW_BLOCK.defaultBlockState(), Blocks.STONE.defaultBlockState()) : new SurfaceProfile(surface, Blocks.STONE.defaultBlockState(), Blocks.STONE.defaultBlockState());
      } else {
         return new SurfaceProfile(surface, Blocks.PACKED_ICE.defaultBlockState(), Blocks.STONE.defaultBlockState());
      }
   }

   private boolean isTerrainSurface(BlockState state) {
      Block block = state.getBlock();
      if (block != Blocks.BEDROCK && !state.getMaterial().isLiquid()) {
         Material material = state.getMaterial();
         return material == Material.STONE || material == Material.DIRT || material == Material.GRASS || material == Material.SAND || material == Material.TOP_SNOW || material == Material.SNOW || material == Material.ICE || material == Material.field_151598_x;
      } else {
         return false;
      }
   }

   private boolean canCarveTerrain(BlockState state) {
      Block block = state.getBlock();
      if (block != Blocks.BEDROCK && !state.getMaterial().isLiquid() && !block.hasTileEntity(state)) {
         Material material = state.getMaterial();
         return material == Material.STONE || material == Material.DIRT || material == Material.GRASS || material == Material.SAND || material == Material.TOP_SNOW || material == Material.SNOW || material == Material.ICE || material == Material.field_151598_x;
      } else {
         return false;
      }
   }

   private boolean canReplaceTerrainTop(BlockState state) {
      if (state.getBlock().hasTileEntity(state)) {
         return false;
      } else {
         return this.canCarveTerrain(state) || state.getBlock() == Blocks.AIR;
      }
   }

   private BlockState getBlock(Chunk chunk, int worldX, int y, int worldZ) {
      return chunk.func_186032_a(worldX & 15, y, worldZ & 15);
   }

   private void setBlock(Chunk chunk, int worldX, int y, int worldZ, BlockState state) {
      chunk.func_177436_a(new BlockPos(worldX, y, worldZ), state);
   }

   private double coherentNoise(long seed, int worldX, int worldZ, int scale, long salt) {
      int cellX = Math.floorDiv(worldX, scale);
      int cellZ = Math.floorDiv(worldZ, scale);
      int localX = Math.floorMod(worldX, scale);
      int localZ = Math.floorMod(worldZ, scale);
      double tx = (double)localX / (double)scale;
      double tz = (double)localZ / (double)scale;
      tx = this.smoothStep(tx);
      tz = this.smoothStep(tz);
      double v00 = this.latticeNoise(seed, cellX, cellZ, salt);
      double v10 = this.latticeNoise(seed, cellX + 1, cellZ, salt);
      double v01 = this.latticeNoise(seed, cellX, cellZ + 1, salt);
      double v11 = this.latticeNoise(seed, cellX + 1, cellZ + 1, salt);
      double top = this.lerp(v00, v10, tx);
      double bottom = this.lerp(v01, v11, tx);
      return this.lerp(top, bottom, tz);
   }

   private double latticeNoise(long seed, int cellX, int cellZ, long salt) {
      long hash = this.mix64(seed ^ salt ^ (long)cellX * 341873128712L ^ (long)cellZ * 132897987541L);
      long positive = hash & Long.MAX_VALUE;
      double unit = (double)(positive % 1000000L) / (double)999999.0F;
      return unit * (double)2.0F - (double)1.0F;
   }

   private double smoothStep(double value) {
      return value * value * ((double)3.0F - (double)2.0F * value);
   }

   private double lerp(double a, double b, double t) {
      return a + (b - a) * t;
   }

   private long hashCell(long seed, int cellX, int cellZ) {
      return this.mix64(seed ^ (long)cellX * 341873128712L ^ (long)cellZ * 132897987541L ^ -7046029254386353131L);
   }

   private long hashPosition(long seed, int x, int z, long salt) {
      return this.mix64(seed ^ salt ^ (long)x * 341873128712L ^ (long)z * 132897987541L);
   }

   private long mix64(long value) {
      value ^= value >>> 30;
      value *= -4658895280553007687L;
      value ^= value >>> 27;
      value *= -7723592293110705685L;
      value ^= value >>> 31;
      return value;
   }

   private int value(long hash, int bound) {
      if (bound <= 1) {
         return 0;
      } else {
         int mixed = (int)(hash ^ hash >>> 32);
         return Math.floorMod(mixed, bound);
      }
   }

   private int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(max, value));
   }

   private static class PlateSample {
      private final long primaryHash;
      private final long secondaryHash;
      private final double boundaryGap;

      private PlateSample(long primaryHash, long secondaryHash, double boundaryGap) {
         this.primaryHash = primaryHash;
         this.secondaryHash = secondaryHash;
         this.boundaryGap = boundaryGap;
      }
   }

   private static class SurfaceProfile {
      private final BlockState surface;
      private final BlockState filler;
      private final BlockState core;

      private SurfaceProfile(BlockState surface, BlockState filler, BlockState core) {
         this.surface = surface;
         this.filler = filler;
         this.core = core;
      }
   }
}
