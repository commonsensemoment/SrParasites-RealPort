package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.convert.HarlequinBlockConverter;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.material.Material;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;

public class CommandHarlequinConvert extends CommandBase {
   public String getName() {
      return "harlequin_convert";
   }

   public String getUsage(ICommandSender sender) {
      return "/harlequin_convert [radius] [sampleChance] [depth] [blotchChance] [blotchMinDiam] [blotchMaxDiam]";
   }

   public int func_82362_a() {
      return 2;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
      World world = sender.getLevel();
      if (world.isClientSide) {
         sender.sendFailure(new StringTextComponent("[HarlequinConvert] (client) – no changes made"));
      } else {
         int radius = args.length >= 1 ? net.minecraft.util.math.MathHelper.clamp(Integer.parseInt(args[0]), 1, 256) : 16;
         int sampleChance = args.length >= 2 ? net.minecraft.util.math.MathHelper.clamp(Integer.parseInt(args[1]), 1, 128) : 1;
         int depth = args.length >= 3 ? net.minecraft.util.math.MathHelper.clamp(Integer.parseInt(args[2]), 1, 256) : 32;
         int blotchChance = args.length >= 4 ? net.minecraft.util.math.MathHelper.clamp(Integer.parseInt(args[3]), 1, 256) : 18;
         int blotchMinDiam = args.length >= 5 ? net.minecraft.util.math.MathHelper.clamp(Integer.parseInt(args[4]), 1, 64) : 3;
         int blotchMaxDiam = args.length >= 6 ? net.minecraft.util.math.MathHelper.clamp(Integer.parseInt(args[5]), 1, 64) : 5;
         BlockPos center = sender.blockPosition();
         Random rand = world.random;
         BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(center);
         HarlequinBlockConverter.Config cfg = new HarlequinBlockConverter.Config(SRPBlocks.HarleskinnBlock.get(), SRPBlocks.HarlequinnGrass.get(), SRPBlocks.Alveoli.get(), SRPBlocks.AlveoliGrowth.get(), SRPBlocks.LipomaMass.get(), SRPBlocks.TressesHair.get(), SRPBlocks.HirsuteHair.get());
         int changed = 0;
         Set<Long> blotchXZ = new HashSet();
         int blotchesSeeded = 0;
         int blotchCellsMarked = 0;
         int blotchCellsConverted = 0;

         for(int dx = -radius; dx <= radius; ++dx) {
            for(int dz = -radius; dz <= radius; ++dz) {
               int x = center.getX() + dx;
               int z = center.getZ() + dz;
               boolean seedThisColumn = blotchChance <= 1 || rand.nextInt(Math.max(2, blotchChance)) == 0;
               if (seedThisColumn) {
                  int minD = Math.min(blotchMinDiam, blotchMaxDiam);
                  int maxD = Math.max(blotchMinDiam, blotchMaxDiam);
                  int diameter = minD + rand.nextInt(maxD - minD + 1);
                  int r = diameter / 2;
                  boolean anyMarked = false;

                  for(int ox = -r; ox <= r; ++ox) {
                     for(int oz = -r; oz <= r; ++oz) {
                        if (ox * ox + oz * oz <= r * r) {
                           int sx = x + ox;
                           int sz = z + oz;
                           int ySurf = world.getHeightmapPos(new BlockPos(sx, 0, sz)).getY() - 1;
                           if (ySurf >= 0) {
                              BlockPos top = new BlockPos(sx, ySurf, sz);
                              BlockState sTop = world.getBlockState(top);
                              Block topB = sTop.getBlock();
                              boolean wouldBecomeHarlequinn = world.canSeeSky(top.above()) && (sTop.getBlock() instanceof FallingBlock || sTop.getBlock() instanceof BlockSandStone || topB == Blocks.field_180395_cM || topB == Blocks.STONE);
                              if ((topB == Blocks.GRASS_BLOCK || wouldBecomeHarlequinn) && blotchXZ.add(keyXZ(sx, sz))) {
                                 ++blotchCellsMarked;
                                 anyMarked = true;
                              }
                           }
                        }
                     }
                  }

                  if (anyMarked) {
                     ++blotchesSeeded;
                  }
               }
            }
         }

         for(int dx = -radius; dx <= radius; ++dx) {
            for(int dz = -radius; dz <= radius; ++dz) {
               int x = center.getX() + dx;
               int z = center.getZ() + dz;
               int yTop = world.getHeightmapPos(new BlockPos(x, 0, z)).getY() - 1;
               if (yTop >= 0) {
                  for(int y = yTop; y >= Math.max(5, yTop - depth); --y) {
                     pos.set(x, y, z);
                     BlockState state = world.getBlockState(pos);
                     Block b = state.getBlock();
                     boolean blotchHere = blotchXZ.contains(keyXZ(x, z));
                     if (blotchHere || b instanceof LeavesBlock || rand.nextInt(Math.max(1, sampleChance)) == 0) {
                        Material mat = state.getMaterial();
                        if (mat != Material.AIR && mat != Material.WATER && mat != Material.LAVA) {
                           Block replacedWith = HarlequinBlockConverter.convert(world, pos, state, blotchHere, rand, cfg);
                           if (replacedWith != null) {
                              if (replacedWith != cfg.ALVEOLI && rand.nextInt(100) < 30) {
                                 BlockPos below = pos.below();
                                 if (world.isEmptyBlock(below)) {
                                    world.setBlock(below, cfg.LIPOMA.defaultBlockState(), 2);
                                 }
                              }

                              ++changed;
                              if (blotchHere && state.getBlock() == Blocks.GRASS_BLOCK && replacedWith == cfg.HARLESKINN) {
                                 ++blotchCellsConverted;
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         sender.sendFailure(new StringTextComponent("Harlequin convert: changed ~" + changed + " | blotches: " + blotchesSeeded + " | cells marked: " + blotchCellsMarked + " | cells converted: " + blotchCellsConverted + " | radius " + radius + " | 1-in-" + sampleChance + " | depth " + depth + " | blotchChance 1-in-" + Math.max(1, blotchChance) + " | blotchDiam " + Math.min(blotchMinDiam, blotchMaxDiam) + ".." + Math.max(blotchMinDiam, blotchMaxDiam)));
      }
   }

   private static long keyXZ(int x, int z) {
      return (long)x << 32 ^ (long)z & 4294967295L;
   }
}
