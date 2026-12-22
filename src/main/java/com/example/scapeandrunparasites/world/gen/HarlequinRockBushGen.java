package com.example.scapeandrunparasites.world.gen;

import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.world.gen.feature.template.TemplateManager;
import net.minecraft.world.server.ServerWorld;

public class HarlequinRockBushGen implements IWorldGenerator {
   private static final String[] ROCKS = new String[]{"harlequin_rock_01", "harlequin_rock_02", "harlequin_rock_03", "harlequin_rock_04", "harlequin_rock_05", "harlequin_rock_06", "harlequin_rock_07"};
   private static final String[] BUSHES = new String[]{"harlequin_bush_00", "harlequin_bush_01", "harlequin_bush_02"};
   private static final int ROCKS_CHANCE_PER_CHUNK = 10;
   private static final int BUSH_CLUSTER_CHANCE = 8;
   private static final int BUSH_CLUSTER_MIN = 3;
   private static final int BUSH_CLUSTER_MAX = 6;
   private static final int BUSH_CLUSTER_RADIUS = 7;
   private static final int MAX_SLOPE = 3;

   public void generate(Random rand, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
      if (!world.isClientSide) {
         ServerWorld ws = (ServerWorld)world;
         if (SRPSaveData.getDimId(ws) == 0) {
            int bx = (chunkX << 4) + 8 + rand.nextInt(6) - 3;
            int bz = (chunkZ << 4) + 8 + rand.nextInt(6) - 3;
            BlockPos base = new BlockPos(bx, ws.getHeightmapPos(new BlockPos(bx, 0, bz)).getY(), bz);
            if (ws.getBiome(base) == SRPBiomes.biomeHarlequin) {
               if (rand.nextInt(10) == 0) {
                  this.tryPlaceTemplateSurface(ws, base, ROCKS[rand.nextInt(ROCKS.length)], rand);
               }

               if (rand.nextInt(8) == 0) {
                  int count = 3 + rand.nextInt(4);
                  BlockPos anchor = this.findSurface(ws, base);
                  if (anchor != null) {
                     for(int i = 0; i < count; ++i) {
                        BlockPos around = anchor.offset(rand.nextInt(15) - 7, 0, rand.nextInt(15) - 7);
                        this.tryPlaceTemplateSurface(ws, around, BUSHES[rand.nextInt(BUSHES.length)], rand);
                     }
                  }
               }

            }
         }
      }
   }

   private void tryPlaceTemplateSurface(ServerWorld ws, BlockPos near, String name, Random rand) {
      BlockPos surface = this.findSurface(ws, near);
      if (surface != null) {
         if (this.flatEnough(ws, surface, 7, 3)) {
            int sink = name.startsWith("harlequin_rock_") ? rand.nextInt(2) : 0;
            BlockPos placeAt = surface.below(sink);
            Rotation rot = Rotation.values()[rand.nextInt(Rotation.values().length)];
            Mirror mir = rand.nextBoolean() ? Mirror.NONE : Mirror.FRONT_BACK;
            Template tpl = this.getTemplate(ws, new ResourceLocation("srparasites", name));
            if (tpl != null) {
               PlacementSettings settings = (new PlacementSettings()).setRotation(rot).func_186214_a(mir).setIgnoreEntities(true).func_186226_b(true);
               tpl.func_186253_b(ws, placeAt, settings);
            }
         }
      }
   }

   private BlockPos findSurface(ServerWorld ws, BlockPos xz) {
      int y = ws.getHeightmapPos(xz).getY();
      BlockPos pos = new BlockPos(xz.getX(), y, xz.getZ());
      Block below = ws.getBlockState(pos.below()).getBlock();
      if (!this.isGoodGround(below)) {
         return null;
      } else {
         return this.isBadTop(ws, pos) ? null : pos;
      }
   }

   private boolean isGoodGround(Block b) {
      if (b != Blocks.SAND && b != Blocks.SANDSTONE && b != Blocks.field_180395_cM && b != Blocks.GRASS_BLOCK && b != Blocks.DIRT) {
         if (b.getRegistryName() != null) {
            String id = b.getRegistryName().toString();
            if (id.equals("srparasites:harlequinn_grass") || id.equals("srparasites:harleskinn_block")) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private boolean isBadTop(ServerWorld ws, BlockPos pos) {
      BlockState state = ws.getBlockState(pos);
      Block block = state.getBlock();
      return block != Blocks.WATER && block != Blocks.WATER && block != Blocks.LAVA && block != Blocks.LAVA ? block.isLeaves(state, ws, pos) : true;
   }

   private boolean flatEnough(ServerWorld ws, BlockPos center, int radius, int maxDelta) {
      int min = Integer.MAX_VALUE;
      int max = Integer.MIN_VALUE;

      for(int dx = -radius; dx <= radius; dx += radius) {
         for(int dz = -radius; dz <= radius; dz += radius) {
            int y = ws.getHeightmapPos(center.offset(dx, 0, dz)).getY();
            min = Math.min(min, y);
            max = Math.max(max, y);
         }
      }

      return max - min <= maxDelta;
   }

   private Template getTemplate(ServerWorld ws, ResourceLocation rl) {
      TemplateManager mgr = ws.func_72860_G().func_186340_h();
      return mgr.func_186237_a(ws.getServer(), rl);
   }
}
