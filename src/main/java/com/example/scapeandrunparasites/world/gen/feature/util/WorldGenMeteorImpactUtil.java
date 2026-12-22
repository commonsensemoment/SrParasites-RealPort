package com.example.scapeandrunparasites.world.gen.feature.util;

import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.gen.WorldGenCustomStructures;
import com.example.scapeandrunparasites.world.gen.structure.WorldGenStructure;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class WorldGenMeteorImpactUtil {
   private static final int MIN_CARVE_Y = 5;
   private static final Map<Integer, List<PendingStructure>> PENDING = new HashMap();
   private static final Map<Integer, Set<Long>> MAIN_METEOR_CENTERS = new HashMap();

   private WorldGenMeteorImpactUtil() {
   }

   public static void tickPendingStructures(World world) {
      int dim = SRPSaveData.getDimId(world);
      List<PendingStructure> list = (List)PENDING.get(dim);
      if (list != null && !list.isEmpty()) {
         long now = world.getGameTime();
         Iterator<PendingStructure> it = list.iterator();

         while(it.hasNext()) {
            PendingStructure p = (PendingStructure)it.next();
            if (now >= p.executeAt) {
               Random r = new Random(p.seed);
               WorldGenCustomStructures.generateInPosition(new WorldGenStructure(p.name), r, world, p.origin, p.offX, p.offY, p.offZ);
               it.remove();
            }
         }

         if (list.isEmpty()) {
            PENDING.remove(dim);
         }

      }
   }

   public static void scheduleDelayedStructure(World world, Random rand, String name, BlockPos origin, int offX, int offY, int offZ, int delayTicks) {
      int dim = SRPSaveData.getDimId(world);
      List<PendingStructure> list = (List)PENDING.get(dim);
      if (list == null) {
         list = new ArrayList();
         PENDING.put(dim, list);
      }

      long at = world.getGameTime() + (long)Math.max(1, delayTicks);
      list.add(new PendingStructure(name, origin, offX, offY, offZ, at, rand.nextLong()));
   }

   public static void markMainMeteor(World world, BlockPos center) {
      int dim = SRPSaveData.getDimId(world);
      synchronized(MAIN_METEOR_CENTERS) {
         Set<Long> set = (Set)MAIN_METEOR_CENTERS.get(dim);
         if (set == null) {
            set = new HashSet();
            MAIN_METEOR_CENTERS.put(dim, set);
         }

         set.add(center.asLong());
         if (set.size() > 512) {
            set.clear();
         }

      }
   }

   public static boolean isNearMainMeteor(World world, BlockPos pos, int minDist) {
      int dim = SRPSaveData.getDimId(world);
      Set<Long> set;
      synchronized(MAIN_METEOR_CENTERS) {
         set = (Set)MAIN_METEOR_CENTERS.get(dim);
      }

      if (set != null && !set.isEmpty()) {
         int minDistSq = minDist * minDist;

         for(Long l : set) {
            BlockPos c = BlockPos.func_177969_a(l);
            int dx = c.getX() - pos.getX();
            int dz = c.getZ() - pos.getZ();
            if (dx * dx + dz * dz <= minDistSq) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static void carveCraterBowl(World world, Random rand, BlockPos surface, int radius, int depth, float steepness, BlockState rim, BlockState stain, BlockState cooked) {
      int cx = surface.getX();
      int cz = surface.getZ();
      int coreR = Math.max(2, (int)((float)radius * 0.28F));
      int coreRR = coreR * coreR;

      for(int x = -radius; x <= radius; ++x) {
         for(int z = -radius; z <= radius; ++z) {
            int d2 = x * x + z * z;
            if (d2 <= radius * radius) {
               BlockPos colTop = world.getHeightmapPos(new BlockPos(cx + x, surface.getY(), cz + z));
               int topY = colTop.getY();
               double dist = Math.sqrt((double)d2);
               double t = dist / (double)radius;
               double bowl = (double)1.0F - t;
               double curve = bowl * bowl;
               int cut = topY - (int)Math.round((double)depth * curve);

               for(int y = topY; y > cut && y > 5; --y) {
                  BlockPos p = new BlockPos(cx + x, y, cz + z);
                  if (!world.hasChunkAt(p)) {
                     break;
                  }

                  BlockState s = world.getBlockState(p);
                  Material m = s.getMaterial();
                  if (m != Material.AIR && p.getY() > 5) {
                     world.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                  }
               }

               BlockPos top = world.getHeightmapPos(new BlockPos(cx + x, surface.getY(), cz + z)).below();
               if (world.hasChunkAt(top)) {
                  if (d2 <= coreRR) {
                     if (rand.nextInt(3) == 0) {
                        world.setBlock(top, stain, 2);
                     } else {
                        world.setBlock(top, cooked, 2);
                     }
                  } else if (dist >= (double)radius - (double)1.5F) {
                     world.setBlock(top, rim, 2);
                  } else if (dist >= (double)radius * 0.55 && rand.nextInt(4) == 0) {
                     world.setBlock(top, stain, 2);
                  }
               }
            }
         }
      }

   }

   public static void scorchRings(World world, Random rand, BlockPos surface, int radius, BlockState stain) {
      int cx = surface.getX();
      int cz = surface.getZ();
      int ring1 = (int)((float)radius * 1.15F);
      int ring2 = (int)((float)radius * 1.45F);

      for(int x = -ring2; x <= ring2; ++x) {
         for(int z = -ring2; z <= ring2; ++z) {
            int d2 = x * x + z * z;
            if (d2 >= ring1 * ring1 && d2 <= ring2 * ring2 && rand.nextInt(3) == 0) {
               BlockPos top = world.getHeightmapPos(new BlockPos(cx + x, surface.getY(), cz + z)).below();
               if (world.hasChunkAt(top)) {
                  world.setBlock(top, stain, 2);
               }
            }
         }
      }

   }

   public static void spawnEjecta(World world, Random rand, BlockPos surface, int radius, double dirX, double dirZ, BlockState rubble, BlockState stain) {
      int cx = surface.getX();
      int cz = surface.getZ();
      int max = (int)((float)radius * 3.2F);
      int min = (int)((float)radius * 1.1F);

      for(int i = 0; i < radius * 30; ++i) {
         double dist = (double)(min + rand.nextInt(Math.max(1, max - min)));
         double spread = (rand.nextDouble() - (double)0.5F) * (double)1.25F;
         double px = dirX * dist + -dirZ * dist * spread;
         double pz = dirZ * dist + dirX * dist * spread;
         int x = cx + (int)Math.round(px);
         int z = cz + (int)Math.round(pz);
         BlockPos top = world.getHeightmapPos(new BlockPos(x, surface.getY(), z)).below();
         if (world.hasChunkAt(top)) {
            if (rand.nextInt(5) == 0) {
               world.setBlock(top, stain, 2);
            } else {
               world.setBlock(top, rubble, 2);
            }
         }
      }

   }

   public static void microCraters(World world, Random rand, BlockPos surface, int radius, double dirX, double dirZ, BlockState stain) {
      int cx = surface.getX();
      int cz = surface.getZ();
      int count = Math.max(3, radius / 3);

      for(int i = 0; i < count; ++i) {
         double dist = (double)radius * (1.2 + rand.nextDouble() * (double)2.0F);
         double spread = (rand.nextDouble() - (double)0.5F) * 1.6;
         double px = dirX * dist + -dirZ * dist * spread;
         double pz = dirZ * dist + dirX * dist * spread;
         int x0 = cx + (int)Math.round(px);
         int z0 = cz + (int)Math.round(pz);
         int r = 2 + rand.nextInt(3);
         int rr = r * r;

         for(int x = -r; x <= r; ++x) {
            for(int z = -r; z <= r; ++z) {
               int d2 = x * x + z * z;
               if (d2 <= rr) {
                  BlockPos top = world.getHeightmapPos(new BlockPos(x0 + x, surface.getY(), z0 + z)).below();
                  if (world.hasChunkAt(top) && rand.nextInt(3) == 0) {
                     world.setBlock(top, stain, 2);
                  }
               }
            }
         }
      }

   }

   public static TunnelResult carveAngledTunnel(World world, BlockPos center, int radius, int length, double dirX, double dirY, double dirZ) {
      double mag = Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
      if (mag < 1.0E-6) {
         return new TunnelResult(false, 0, 0, 0, 0);
      } else {
         dirX /= mag;
         dirY /= mag;
         dirZ /= mag;
         int cx = center.getX();
         int cy = center.getY();
         int cz = center.getZ();
         boolean any = false;
         int firstY = 0;
         int lastY = 0;
         int low = Integer.MAX_VALUE;
         int high = Integer.MIN_VALUE;

         for(int t = 0; t <= length; ++t) {
            int px = cx + (int)Math.round(dirX * (double)t);
            int py = cy + (int)Math.round(dirY * (double)t);
            int pz = cz + (int)Math.round(dirZ * (double)t);
            TunnelResultSlice slice = carveSphereCount(world, new BlockPos(px, py, pz), radius);
            if (slice.brokeAny) {
               if (!any) {
                  any = true;
                  firstY = slice.firstBrokenY;
               }

               lastY = slice.lastBrokenY;
               if (slice.lowestY < low) {
                  low = slice.lowestY;
               }

               if (slice.highestY > high) {
                  high = slice.highestY;
               }
            }
         }

         if (!any) {
            return new TunnelResult(false, 0, 0, 0, 0);
         } else {
            return new TunnelResult(true, firstY, lastY, low, high);
         }
      }
   }

   public static void clearVegetationInArea(World world, BlockPos center, int radius, int yMin, int yMax) {
      int cx = center.getX();
      int cz = center.getZ();
      int rr = radius * radius;

      for(int x = -radius; x <= radius; ++x) {
         for(int z = -radius; z <= radius; ++z) {
            int d2 = x * x + z * z;
            if (d2 <= rr) {
               int ax = cx + x;
               int az = cz + z;

               for(int y = yMin; y <= yMax; ++y) {
                  BlockPos p = new BlockPos(ax, y, az);
                  if (world.hasChunkAt(p)) {
                     BlockState s = world.getBlockState(p);
                     if (s.getMaterial() != Material.AIR && isVegetation(s) && p.getY() > 5) {
                        world.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                     }
                  }
               }
            }
         }
      }

   }

   private static TunnelResultSlice carveSphereCount(World world, BlockPos center, int radius) {
      int cx = center.getX();
      int cy = center.getY();
      int cz = center.getZ();
      int rr = radius * radius;
      boolean any = false;
      int firstY = 0;
      int lastY = 0;
      int low = Integer.MAX_VALUE;
      int high = Integer.MIN_VALUE;

      for(int x = -radius; x <= radius; ++x) {
         for(int y = -radius; y <= radius; ++y) {
            for(int z = -radius; z <= radius; ++z) {
               int d2 = x * x + y * y + z * z;
               if (d2 <= rr) {
                  BlockPos p = new BlockPos(cx + x, cy + y, cz + z);
                  if (world.hasChunkAt(p)) {
                     BlockState s = world.getBlockState(p);
                     if (s.getMaterial() != Material.AIR && p.getY() > 5) {
                        world.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                        if (!any) {
                           any = true;
                           firstY = p.getY();
                        }

                        lastY = p.getY();
                        if (p.getY() < low) {
                           low = p.getY();
                        }

                        if (p.getY() > high) {
                           high = p.getY();
                        }
                     }
                  }
               }
            }
         }
      }

      if (!any) {
         return new TunnelResultSlice(false, 0, 0, 0, 0);
      } else {
         return new TunnelResultSlice(true, firstY, lastY, low, high);
      }
   }

   private static boolean isVegetation(BlockState s) {
      Block b = s.getBlock();
      Material m = s.getMaterial();
      if (m != Material.LEAVES && m != Material.WOOD && m != Material.REPLACEABLE_PLANT) {
         if (b != Blocks.OAK_LEAVES && b != Blocks.ACACIA_LEAVES && b != Blocks.OAK_LOG && b != Blocks.ACACIA_LOG && b != Blocks.VINE && b != Blocks.TORCH && b != Blocks.field_150429_aA && b != Blocks.field_150437_az && b != Blocks.SNOW && b != Blocks.ICE && b != Blocks.PACKED_ICE && b != Blocks.field_185778_de && b != Blocks.FIRE && b != Blocks.GRASS && b != Blocks.DEAD_BUSH && b != Blocks.field_150327_N && b != Blocks.field_150328_O && b != Blocks.field_150338_P && b != Blocks.field_150337_Q && b != Blocks.TALL_GRASS) {
            if (!(b instanceof BlockOldLeaf) && !(b instanceof BlockNewLeaf)) {
               if (!(b instanceof BlockOldLog) && !(b instanceof BlockNewLog)) {
                  if (b instanceof RotatedPillarBlock) {
                     return true;
                  } else {
                     return b instanceof VineBlock;
                  }
               } else {
                  return true;
               }
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   public static void updateWaterAfterImpact(World world, BlockPos surface, int radius, int depth) {
      int cx = surface.getX();
      int cy = surface.getY();
      int cz = surface.getZ();
      int r = Math.max(8, (int)((float)radius * 1.8F) + 12);
      int yMin = cy - depth - 6;
      if (yMin < 1) {
         yMin = 1;
      }

      int yMax = cy + 24;
      if (yMax > 255) {
         yMax = 255;
      }

      Block still = Blocks.WATER;
      Block flowing = Blocks.WATER;

      for(int x = -r; x <= r; ++x) {
         for(int z = -r; z <= r; ++z) {
            for(int y = yMin; y <= yMax; ++y) {
               BlockPos p = new BlockPos(cx + x, y, cz + z);
               if (world.hasChunkAt(p)) {
                  BlockState s = world.getBlockState(p);
                  Block b = s.getBlock();
                  if (b != still && b != flowing) {
                     if (s.getMaterial() == Material.AIR) {
                        BlockPos p2 = p.above();
                        BlockState s2 = world.getBlockState(p2);
                        Block b2 = s2.getBlock();
                        if (b2 == still || b2 == flowing) {
                           world.getBlockTicks().scheduleTick(p2, b2, 1);
                           world.updateNeighborsAt(p2, b2, true);
                        }

                        p2 = p.below();
                        s2 = world.getBlockState(p2);
                        b2 = s2.getBlock();
                        if (b2 == still || b2 == flowing) {
                           world.getBlockTicks().scheduleTick(p2, b2, 1);
                           world.updateNeighborsAt(p2, b2, true);
                        }

                        p2 = p.north();
                        s2 = world.getBlockState(p2);
                        b2 = s2.getBlock();
                        if (b2 == still || b2 == flowing) {
                           world.getBlockTicks().scheduleTick(p2, b2, 1);
                           world.updateNeighborsAt(p2, b2, true);
                        }

                        p2 = p.south();
                        s2 = world.getBlockState(p2);
                        b2 = s2.getBlock();
                        if (b2 == still || b2 == flowing) {
                           world.getBlockTicks().scheduleTick(p2, b2, 1);
                           world.updateNeighborsAt(p2, b2, true);
                        }

                        p2 = p.west();
                        s2 = world.getBlockState(p2);
                        b2 = s2.getBlock();
                        if (b2 == still || b2 == flowing) {
                           world.getBlockTicks().scheduleTick(p2, b2, 1);
                           world.updateNeighborsAt(p2, b2, true);
                        }

                        p2 = p.east();
                        s2 = world.getBlockState(p2);
                        b2 = s2.getBlock();
                        if (b2 == still || b2 == flowing) {
                           world.getBlockTicks().scheduleTick(p2, b2, 1);
                           world.updateNeighborsAt(p2, b2, true);
                        }
                     }
                  } else {
                     world.getBlockTicks().scheduleTick(p, b, 1);
                     world.updateNeighborsAt(p, b, true);
                  }
               }
            }
         }
      }

   }

   private static final class PendingStructure {
      final String name;
      final BlockPos origin;
      final int offX;
      final int offY;
      final int offZ;
      final long executeAt;
      final long seed;

      PendingStructure(String name, BlockPos origin, int offX, int offY, int offZ, long executeAt, long seed) {
         this.name = name;
         this.origin = origin;
         this.offX = offX;
         this.offY = offY;
         this.offZ = offZ;
         this.executeAt = executeAt;
         this.seed = seed;
      }
   }

   public static final class TunnelResult {
      public final boolean anyBroken;
      public final int firstBrokenY;
      public final int lastBrokenY;
      public final int lowestY;
      public final int highestY;

      public TunnelResult(boolean anyBroken, int firstBrokenY, int lastBrokenY, int lowestY, int highestY) {
         this.anyBroken = anyBroken;
         this.firstBrokenY = firstBrokenY;
         this.lastBrokenY = lastBrokenY;
         this.lowestY = lowestY;
         this.highestY = highestY;
      }
   }

   private static final class TunnelResultSlice {
      final boolean brokeAny;
      final int firstBrokenY;
      final int lastBrokenY;
      final int lowestY;
      final int highestY;

      TunnelResultSlice(boolean brokeAny, int firstBrokenY, int lastBrokenY, int lowestY, int highestY) {
         this.brokeAny = brokeAny;
         this.firstBrokenY = firstBrokenY;
         this.lastBrokenY = lastBrokenY;
         this.lowestY = lowestY;
         this.highestY = highestY;
      }
   }
}
