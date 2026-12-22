package com.example.scapeandrunparasites.world.star;

import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class SRPColdVillageWallGenerator {
   private SRPColdVillageWallGenerator() {
   }

   public static void generate(World world, Random rand, BlockPos center, int buildingCount) {
      generate(world, rand, center, buildingCount, Collections.emptyList());
   }

   public static void generate(World world, Random rand, BlockPos center, int buildingCount, List<WallExclusion> exclusions) {
      if (world != null && !world.isClientSide && center != null) {
         if (exclusions == null) {
            exclusions = Collections.emptyList();
         }

         Bounds villageBounds = computeVillageBounds(center, exclusions, buildingCount);
         int centerX = (villageBounds.minX + villageBounds.maxX) / 2;
         int centerZ = (villageBounds.minZ + villageBounds.maxZ) / 2;
         int halfX = clamp((villageBounds.maxX - villageBounds.minX) / 2 + 10 + rand.nextInt(4), 22, 54);
         int halfZ = clamp((villageBounds.maxZ - villageBounds.minZ) / 2 + 10 + rand.nextInt(4), 22, 52);
         int baseHeight = buildingCount >= 6 ? 3 : 2;
         int wallThickness = buildingCount >= 8 ? 2 : 1;
         int sampleCount = 176;
         double squareness = 2.45 + rand.nextDouble() * 0.55;
         double wobblePhaseA = rand.nextDouble() * Math.PI * (double)2.0F;
         double wobblePhaseB = rand.nextDouble() * Math.PI * (double)2.0F;
         double heightPhaseA = rand.nextDouble() * Math.PI * (double)2.0F;
         Gate[] gates = createGates(rand, pickEntranceCount(rand), sampleCount);
         BlockPos layoutCenter = new BlockPos(centerX, center.getY(), centerZ);
         BlockPos firstPlaced = null;
         BlockPos previousPlaced = null;

         for(int i = 0; i < sampleCount; ++i) {
            double t = (Math.PI * 2D) * (double)i / (double)sampleCount;
            double cos = Math.cos(t);
            double sin = Math.sin(t);
            double shapeX = copySign(Math.pow(Math.abs(cos), (double)2.0F / squareness), cos);
            double shapeZ = copySign(Math.pow(Math.abs(sin), (double)2.0F / squareness), sin);
            double radialScale = (double)1.0F + Math.sin(t * (double)2.0F + wobblePhaseA) * 0.045 + Math.sin(t * (double)5.0F + wobblePhaseB) * 0.018;
            int x = centerX + (int)Math.round(shapeX * (double)halfX * radialScale);
            int z = centerZ + (int)Math.round(shapeZ * (double)halfZ * radialScale);
            BlockPos rawPoint = new BlockPos(x, 0, z);
            if (isGate(gates, i, sampleCount)) {
               if (i % 3 == 0) {
                  placeGateShoulders(world, rand, rawPoint, layoutCenter, baseHeight, wallThickness, exclusions);
               }

               previousPlaced = null;
            } else {
               int localHeight = computeSmoothWallHeight(baseHeight, t, heightPhaseA);
               BlockPos placed = placeWallColumn(world, rawPoint, localHeight, wallThickness, exclusions);
               if (placed == null) {
                  previousPlaced = null;
               } else {
                  if (firstPlaced == null) {
                     firstPlaced = placed;
                  }

                  if (previousPlaced != null) {
                     drawWallLine(world, previousPlaced, placed, localHeight, wallThickness, exclusions);
                  }

                  previousPlaced = placed;
               }
            }
         }

         if (previousPlaced != null && firstPlaced != null) {
            drawWallLine(world, previousPlaced, firstPlaced, baseHeight, wallThickness, exclusions);
         }

      }
   }

   private static Bounds computeVillageBounds(BlockPos center, List<WallExclusion> exclusions, int buildingCount) {
      if (exclusions != null && !exclusions.isEmpty()) {
         int minX = Integer.MAX_VALUE;
         int maxX = Integer.MIN_VALUE;
         int minZ = Integer.MAX_VALUE;
         int maxZ = Integer.MIN_VALUE;

         for(WallExclusion exclusion : exclusions) {
            if (exclusion != null) {
               minX = Math.min(minX, exclusion.minX);
               maxX = Math.max(maxX, exclusion.maxX);
               minZ = Math.min(minZ, exclusion.minZ);
               maxZ = Math.max(maxZ, exclusion.maxZ);
            }
         }

         if (minX == Integer.MAX_VALUE) {
            int size = 20 + buildingCount * 3;
            return new Bounds(center.getX() - size, center.getX() + size, center.getZ() - size, center.getZ() + size);
         } else {
            return new Bounds(minX, maxX, minZ, maxZ);
         }
      } else {
         int size = 20 + buildingCount * 3;
         return new Bounds(center.getX() - size, center.getX() + size, center.getZ() - size, center.getZ() + size);
      }
   }

   private static int pickEntranceCount(Random rand) {
      int roll = rand.nextInt(10);
      if (roll == 0) {
         return 1;
      } else {
         return roll >= 8 ? 3 : 2;
      }
   }

   private static Gate[] createGates(Random rand, int entranceCount, int sampleCount) {
      Gate[] gates = new Gate[entranceCount];
      boolean[] usedQuadrants = new boolean[4];
      int quadrantSize = sampleCount / 4;

      for(int i = 0; i < entranceCount; ++i) {
         int quadrant = rand.nextInt(4);

         for(int tries = 0; tries < 8 && usedQuadrants[quadrant]; ++tries) {
            quadrant = rand.nextInt(4);
         }

         usedQuadrants[quadrant] = true;

         int centerIndex;
         for(centerIndex = quadrant * quadrantSize + quadrantSize / 2 + rand.nextInt(11) - 5; centerIndex < 0; centerIndex += sampleCount) {
         }

         while(centerIndex >= sampleCount) {
            centerIndex -= sampleCount;
         }

         gates[i] = new Gate(centerIndex, 5 + rand.nextInt(2));
      }

      return gates;
   }

   private static boolean isGate(Gate[] gates, int index, int sampleCount) {
      for(Gate gate : gates) {
         if (gate != null && gate.contains(index, sampleCount)) {
            return true;
         }
      }

      return false;
   }

   private static int computeSmoothWallHeight(int baseHeight, double t, double phaseA) {
      double wave = Math.sin(t * (double)3.0F + phaseA) * 0.35;
      return clamp((int)Math.round((double)baseHeight + wave), 2, 3);
   }

   private static void drawWallLine(World world, BlockPos a, BlockPos b, int wallHeight, int wallThickness, List<WallExclusion> exclusions) {
      int dx = b.getX() - a.getX();
      int dz = b.getZ() - a.getZ();
      int steps = Math.max(Math.abs(dx), Math.abs(dz));
      if (steps > 1 && steps <= 8) {
         for(int i = 1; i < steps; ++i) {
            double lerp = (double)i / (double)steps;
            int x = a.getX() + (int)Math.round((double)dx * lerp);
            int z = a.getZ() + (int)Math.round((double)dz * lerp);
            placeWallColumn(world, new BlockPos(x, 0, z), wallHeight, wallThickness, exclusions);
         }

      }
   }

   private static void placeGateShoulders(World world, Random rand, BlockPos gatePos, BlockPos layoutCenter, int baseHeight, int wallThickness, List<WallExclusion> exclusions) {
      boolean eastWest = Math.abs(gatePos.getX() - layoutCenter.getX()) > Math.abs(gatePos.getZ() - layoutCenter.getZ());
      int shoulderHeight = Math.min(4, baseHeight + 1);
      if (eastWest) {
         placeWallColumn(world, gatePos.offset(0, 0, -3 - wallThickness), shoulderHeight, wallThickness, exclusions);
         placeWallColumn(world, gatePos.offset(0, 0, 3 + wallThickness), shoulderHeight, wallThickness, exclusions);
      } else {
         placeWallColumn(world, gatePos.offset(-3 - wallThickness, 0, 0), shoulderHeight, wallThickness, exclusions);
         placeWallColumn(world, gatePos.offset(3 + wallThickness, 0, 0), shoulderHeight, wallThickness, exclusions);
      }

   }

   private static BlockPos placeWallColumn(World world, BlockPos columnPos, int wallHeight, int wallThickness, List<WallExclusion> exclusions) {
      BlockPos surface = findTerrainSurface(world, columnPos);
      if (surface != null && surface.getY() > 1) {
         if (!isExcluded(surface.getX(), surface.getZ(), exclusions) && !isBadWallArea(world, surface)) {
            int localThickness = clamp(wallThickness, 1, 2);
            boolean placedAny = false;

            for(int ox = -localThickness / 2; ox <= localThickness / 2; ++ox) {
               for(int oz = -localThickness / 2; oz <= localThickness / 2; ++oz) {
                  BlockPos base = findTerrainSurface(world, surface.offset(ox, 0, oz));
                  if (base != null && !isExcluded(base.getX(), base.getZ(), exclusions) && !isBadWallArea(world, base)) {
                     placeFoundation(world, base.below(), 3 + wallHeight);

                     for(int y = 0; y < wallHeight; ++y) {
                        BlockPos p = base.above(y);
                        if (canReplaceWallBlock(world, p)) {
                           BlockState state = y == wallHeight - 1 ? SRPBlocks.ParasiteRubble.get().func_176203_a(9) : SRPBlocks.ParasiteRubble.get().func_176203_a(13);
                           world.setBlock(p, state, 2);
                           placedAny = true;
                        }
                     }
                  }
               }
            }

            return placedAny ? surface : null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static boolean isExcluded(int x, int z, List<WallExclusion> exclusions) {
      for(WallExclusion exclusion : exclusions) {
         if (exclusion != null && exclusion.contains(x, z)) {
            return true;
         }
      }

      return false;
   }

   private static BlockPos findTerrainSurface(World world, BlockPos pos) {
      BlockPos p = world.getHeightmapPos(new BlockPos(pos.getX(), 0, pos.getZ())).below();

      while(p.getY() > 1) {
         BlockState state = world.getBlockState(p);
         if (!isSurfaceJunk(state)) {
            if (state.getBlock().isAir(state, world, p)) {
               p = p.below();
               continue;
            }

            if (state.isSideSolid(world, p, Direction.UP)) {
               return p.above();
            }
         }

         p = p.below();
      }

      return null;
   }

   private static boolean isBadWallArea(World world, BlockPos surface) {
      if (surface != null && !isBadWallSurface(world, surface.below())) {
         int baseY = surface.getY();
         int bad = 0;
         int checked = 0;

         for(int ox = -2; ox <= 2; ox += 2) {
            for(int oz = -2; oz <= 2; oz += 2) {
               BlockPos nearby = findTerrainSurface(world, surface.offset(ox, 0, oz));
               ++checked;
               if (nearby == null || Math.abs(nearby.getY() - baseY) > 3 || isBadWallSurface(world, nearby.below())) {
                  ++bad;
               }
            }
         }

         return checked > 0 && bad > 0;
      } else {
         return true;
      }
   }

   private static boolean isSurfaceJunk(BlockState state) {
      Block block = state.getBlock();
      Material material = state.getMaterial();
      return block == Blocks.AIR || block == Blocks.SNOW || block == Blocks.OAK_LEAVES || block == Blocks.ACACIA_LEAVES || block == Blocks.OAK_LOG || block == Blocks.ACACIA_LOG || block == Blocks.GRASS || block == Blocks.DEAD_BUSH || block == SRPBlocks.ParasiteRubble.get() || material == Material.PLANT || material == Material.REPLACEABLE_PLANT || material == Material.LEAVES || material == Material.TOP_SNOW;
   }

   private static void placeFoundation(World world, BlockPos start, int maxDepth) {
      BlockState support = SRPBlocks.ParasiteRubble.get().func_176203_a(9);
      BlockPos p = start;

      for(int depth = 0; p.getY() > 1 && depth < maxDepth && shouldFillSupport(world, p); ++depth) {
         world.setBlock(p, support, 2);
         p = p.below();
      }

   }

   private static boolean isBadWallSurface(World world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      Block block = state.getBlock();
      Material material = state.getMaterial();
      return block == Blocks.ICE || block == Blocks.PACKED_ICE || block == Blocks.field_185778_de || block == Blocks.WATER || block == Blocks.WATER || material == Material.WATER;
   }

   private static boolean canReplaceWallBlock(World world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      Block block = state.getBlock();
      Material material = state.getMaterial();
      return block == Blocks.AIR || block == Blocks.SNOW || block == Blocks.GRASS || block == Blocks.DEAD_BUSH || block == Blocks.OAK_LEAVES || block == Blocks.ACACIA_LEAVES || block == Blocks.OAK_LOG || block == Blocks.ACACIA_LOG || material == Material.PLANT || material == Material.REPLACEABLE_PLANT || material == Material.LEAVES || material == Material.TOP_SNOW || state.getBlock().canSurvive(world, pos);
   }

   private static boolean shouldFillSupport(World world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      Block block = state.getBlock();
      Material material = state.getMaterial();
      return block == Blocks.AIR || block == Blocks.SNOW || block == Blocks.OAK_LEAVES || block == Blocks.ACACIA_LEAVES || block == Blocks.OAK_LOG || block == Blocks.ACACIA_LOG || material == Material.PLANT || material == Material.REPLACEABLE_PLANT || material == Material.LEAVES || material == Material.TOP_SNOW;
   }

   private static double copySign(double value, double sign) {
      return sign >= (double)0.0F ? value : -value;
   }

   private static int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(max, value));
   }

   public static final class WallExclusion {
      public final int minX;
      public final int maxX;
      public final int minZ;
      public final int maxZ;

      public WallExclusion(int minX, int maxX, int minZ, int maxZ, int padding) {
         this.minX = Math.min(minX, maxX) - padding;
         this.maxX = Math.max(minX, maxX) + padding;
         this.minZ = Math.min(minZ, maxZ) - padding;
         this.maxZ = Math.max(minZ, maxZ) + padding;
      }

      public boolean contains(int x, int z) {
         return x >= this.minX && x <= this.maxX && z >= this.minZ && z <= this.maxZ;
      }
   }

   private static final class Gate {
      final int centerIndex;
      final int halfWidth;

      Gate(int centerIndex, int halfWidth) {
         this.centerIndex = centerIndex;
         this.halfWidth = halfWidth;
      }

      boolean contains(int index, int sampleCount) {
         int diff = Math.abs(index - this.centerIndex);
         diff = Math.min(diff, sampleCount - diff);
         return diff <= this.halfWidth;
      }
   }

   private static final class Bounds {
      int minX;
      int maxX;
      int minZ;
      int maxZ;

      Bounds(int minX, int maxX, int minZ, int maxZ) {
         this.minX = minX;
         this.maxX = maxX;
         this.minZ = minZ;
         this.maxZ = maxZ;
      }
   }
}
