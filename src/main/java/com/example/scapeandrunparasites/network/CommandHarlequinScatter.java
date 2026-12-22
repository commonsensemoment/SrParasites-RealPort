package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.init.SRPBiomes;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.world.gen.feature.template.TemplateManager;
import net.minecraft.world.server.ServerWorld;

public class CommandHarlequinScatter extends CommandBase {
   private static final String[] ROCKS = new String[]{"harlequin_rock_01", "harlequin_rock_02", "harlequin_rock_03", "harlequin_rock_04", "harlequin_rock_05", "harlequin_rock_06", "harlequin_rock_07"};
   private static final String[] BUSHES = new String[]{"harlequin_bush_00", "harlequin_bush_01", "harlequin_bush_02"};
   private static final String[] TREES = new String[]{"harlequin_tree_01", "harlequin_tree_02", "harlequin_tree_03", "harlequin_tree_04", "harlequin_tree_05", "harlequin_tree_06", "harlequin_tree_07"};
   private static final String[] RUINS = new String[]{"harlequin_ruin_01", "harlequin_ruin_02", "harlequin_ruin_03"};

   private static boolean isGoodGround(ServerWorld w, BlockPos pos) {
      Block b = w.getBlockState(pos).getBlock();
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

   private static boolean isBadTop(ServerWorld w, BlockPos pos) {
      BlockState s = w.getBlockState(pos);
      Block b = s.getBlock();
      return b != Blocks.WATER && b != Blocks.WATER && b != Blocks.LAVA && b != Blocks.LAVA ? b.isLeaves(s, w, pos) : true;
   }

   private static boolean flatEnough(ServerWorld w, BlockPos center, int radius, int maxDelta) {
      int min = Integer.MAX_VALUE;
      int max = Integer.MIN_VALUE;

      for(int dx = -radius; dx <= radius; dx += radius) {
         for(int dz = -radius; dz <= radius; dz += radius) {
            int y = w.getHeightmapPos(center.offset(dx, 0, dz)).getY();
            min = Math.min(min, y);
            max = Math.max(max, y);
         }
      }

      return max - min <= maxDelta;
   }

   private static BlockPos surfaceAt(ServerWorld w, BlockPos xz) {
      int y = w.getHeightmapPos(xz).getY();
      return new BlockPos(xz.getX(), y, xz.getZ());
   }

   public String getName() {
      return "harlequin_scatter";
   }

   public String getUsage(ICommandSender s) {
      return "/harlequin_scatter <rock|bush|tree|ruin|both|all> [tries=32] [radius=32]";
   }

   public int func_82362_a() {
      return 2;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
      if (args.length < 1) {
         throw new WrongUsageException(this.getUsage(sender), new Object[0]);
      } else {
         String type = args[0].toLowerCase();
         int tries = args.length >= 2 ? net.minecraft.util.math.MathHelper.clamp(Integer.parseInt(args[1]), 1, 4096) : 32;
         int radius = args.length >= 3 ? net.minecraft.util.math.MathHelper.clamp(Integer.parseInt(args[2]), 8, 512) : 32;
         ServerPlayerEntity p = func_71521_c(sender);
         ServerWorld w = p.func_71121_q();
         Random rand = w.random;
         int placed = 0;

         for(int i = 0; i < tries; ++i) {
            int dx = rand.nextInt(radius * 2 + 1) - radius;
            int dz = rand.nextInt(radius * 2 + 1) - radius;
            BlockPos xz = new BlockPos(p.getX() + (double)dx, (double)0.0F, p.getZ() + (double)dz);
            BlockPos surf = surfaceAt(w, xz);
            Biome b = w.getBiome(surf);
            if (b == SRPBiomes.biomeHarlequin && isGoodGround(w, surf.below()) && !isBadTop(w, surf)) {
               switch (type) {
                  case "rock":
                     if (flatEnough(w, surf, 5, 3) && this.placeTemplate(w, surf.below(rand.nextInt(2)), pick(ROCKS, rand), rand)) {
                        ++placed;
                     }
                     break;
                  case "bush":
                     int c = 1 + rand.nextInt(3);

                     for(int k = 0; k < c; ++k) {
                        BlockPos around = surf.offset(rand.nextInt(7) - 3, 0, rand.nextInt(7) - 3);
                        BlockPos s2 = surfaceAt(w, around);
                        if (w.getBiome(s2) == SRPBiomes.biomeHarlequin && isGoodGround(w, s2.below()) && !isBadTop(w, s2) && flatEnough(w, s2, 3, 3) && this.placeTemplate(w, s2, pick(BUSHES, rand), rand)) {
                           ++placed;
                        }
                     }
                     break;
                  case "tree":
                     if (flatEnough(w, surf, 6, 3) && this.placeTemplate(w, surf, pick(TREES, rand), rand)) {
                        ++placed;
                     }
                     break;
                  case "ruin":
                     if (flatEnough(w, surf, 10, 4) && this.placeTemplate(w, surf.below(rand.nextBoolean() ? 1 : 0), pick(RUINS, rand), rand)) {
                        ++placed;
                     }
                     break;
                  case "both":
                     if (flatEnough(w, surf, 5, 3)) {
                        if (this.placeTemplate(w, surf.below(rand.nextInt(2)), pick(ROCKS, rand), rand)) {
                           ++placed;
                        }

                        int bc = 1 + rand.nextInt(2);

                        for(int k2 = 0; k2 < bc; ++k2) {
                           BlockPos around2 = surf.offset(rand.nextInt(7) - 3, 0, rand.nextInt(7) - 3);
                           BlockPos s3 = surfaceAt(w, around2);
                           if (w.getBiome(s3) == SRPBiomes.biomeHarlequin && isGoodGround(w, s3.below()) && !isBadTop(w, s3) && flatEnough(w, s3, 3, 3) && this.placeTemplate(w, s3, pick(BUSHES, rand), rand)) {
                              ++placed;
                           }
                        }
                     }
                     break;
                  case "all":
                     if (flatEnough(w, surf, 5, 3) && this.placeTemplate(w, surf.below(rand.nextInt(2)), pick(ROCKS, rand), rand)) {
                        ++placed;
                     }

                     BlockPos tpos = surfaceAt(w, surf.offset(rand.nextInt(9) - 4, 0, rand.nextInt(9) - 4));
                     if (w.getBiome(tpos) == SRPBiomes.biomeHarlequin && isGoodGround(w, tpos.below()) && !isBadTop(w, tpos) && flatEnough(w, tpos, 6, 3) && this.placeTemplate(w, tpos, pick(TREES, rand), rand)) {
                        ++placed;
                     }

                     BlockPos rpos = surfaceAt(w, surf.offset(rand.nextInt(17) - 8, 0, rand.nextInt(17) - 8));
                     if (w.getBiome(rpos) == SRPBiomes.biomeHarlequin && isGoodGround(w, rpos.below()) && !isBadTop(w, rpos) && flatEnough(w, rpos, 10, 4) && this.placeTemplate(w, rpos.below(rand.nextBoolean() ? 1 : 0), pick(RUINS, rand), rand)) {
                        ++placed;
                     }

                     int bc2 = 2 + rand.nextInt(3);

                     for(int k3 = 0; k3 < bc2; ++k3) {
                        BlockPos bpos = surfaceAt(w, surf.offset(rand.nextInt(9) - 4, 0, rand.nextInt(9) - 4));
                        if (w.getBiome(bpos) == SRPBiomes.biomeHarlequin && isGoodGround(w, bpos.below()) && !isBadTop(w, bpos) && flatEnough(w, bpos, 3, 3) && this.placeTemplate(w, bpos, pick(BUSHES, rand), rand)) {
                           ++placed;
                        }
                     }
                     break;
                  default:
                     throw new WrongUsageException(this.getUsage(sender), new Object[0]);
               }
            }
         }

         sender.sendFailure(new StringTextComponent("Harlequin scatter: placed ~" + placed + " (type=" + type + ", tries=" + tries + ", radius=" + radius + ")"));
      }
   }

   private boolean placeTemplate(ServerWorld w, BlockPos at, String name, Random rand) {
      TemplateManager mgr = w.func_72860_G().func_186340_h();
      Template tpl = mgr.func_186237_a(w.getServer(), new ResourceLocation("srparasites", name));
      if (tpl == null) {
         return false;
      } else {
         Rotation rot = Rotation.values()[rand.nextInt(Rotation.values().length)];
         Mirror mir = rand.nextBoolean() ? Mirror.NONE : Mirror.FRONT_BACK;
         PlacementSettings settings = (new PlacementSettings()).setRotation(rot).func_186214_a(mir).setIgnoreEntities(true).func_186226_b(true);
         tpl.func_186253_b(w, at, settings);
         return true;
      }
   }

   private static String pick(String[] arr, Random r) {
      return arr[r.nextInt(arr.length)];
   }
}
