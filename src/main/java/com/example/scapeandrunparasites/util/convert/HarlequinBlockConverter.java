package com.example.scapeandrunparasites.util.convert;

import net.minecraft.state.Property;
import net.minecraft.state.properties.SlabType;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;

public final class HarlequinBlockConverter {
   public static Block convert(World world, BlockPos pos, BlockState state, boolean blotchHere, Random rand, Config cfg) {
      Block b = state.getBlock();
      Material mat = state.getMaterial();
      if (mat != Material.AIR && mat != Material.WATER && mat != Material.LAVA) {
         if (b instanceof LeavesBlock) {
            world.setBlock(pos, cfg.ALVEOLI.defaultBlockState(), 2);
            if (rand.nextInt(100) < 30) {
               BlockPos below = pos.below();
               if (world.isEmptyBlock(below)) {
                  BlockState growth = setFacingIfPresent(cfg.ALVEOLI_GROWTH.defaultBlockState(), Direction.DOWN);
                  world.setBlock(below, growth, 2);
               }
            }

            return cfg.ALVEOLI;
         } else if (b != Blocks.OAK_PLANKS && b != Blocks.COBBLESTONE && b != Blocks.MOSSY_COBBLESTONE) {
            if (b == Blocks.GRASS_BLOCK) {
               if (!blotchHere) {
                  world.setBlock(pos, cfg.HARLEQUINN_GRASS.defaultBlockState(), 2);
                  maybePlaceHair(world, pos, rand, cfg);
                  return cfg.HARLEQUINN_GRASS;
               } else {
                  world.setBlock(pos, cfg.HARLESKINN.defaultBlockState(), 2);
                  BlockPos up = pos.above();
                  Block above = world.getBlockState(up).getBlock();
                  if (above == cfg.TRESSES || above == cfg.HIRSUTE) {
                     world.removeBlock(up);
                  }

                  return cfg.HARLESKINN;
               }
            } else if (!isTopSunlit(world, pos) || !isAnySand(state) && !isAnySandstone(state) && b != Blocks.STONE) {
               if (!isAnySand(state) && !isAnySandstone(state) && b != Blocks.STONE) {
                  return null;
               } else {
                  world.setBlock(pos, cfg.HARLESKINN.defaultBlockState(), 2);
                  return cfg.HARLESKINN;
               }
            } else if (blotchHere) {
               world.setBlock(pos, cfg.HARLESKINN.defaultBlockState(), 2);
               return cfg.HARLESKINN;
            } else {
               world.setBlock(pos, cfg.HARLEQUINN_GRASS.defaultBlockState(), 2);
               maybePlaceHair(world, pos, rand, cfg);
               return cfg.HARLEQUINN_GRASS;
            }
         } else {
            world.setBlock(pos, cfg.HARLESKINN.defaultBlockState(), 2);
            return cfg.HARLESKINN;
         }
      } else {
         return null;
      }
   }

   private static void maybePlaceHair(World world, BlockPos pos, Random rand, Config cfg) {
      BlockPos up = pos.above();
      if (world.isEmptyBlock(up) && isTopSunlit(world, pos)) {
         int roll = rand.nextInt(100);
         boolean canTresses = canSustain(world, cfg.HARLEQUINN_GRASS.defaultBlockState(), pos, cfg.TRESSES);
         boolean canHirsute = canSustain(world, cfg.HARLEQUINN_GRASS.defaultBlockState(), pos, cfg.HIRSUTE);
         if (roll < 60 && canTresses && world.isEmptyBlock(up.above())) {
            placeDoublePlant(world, up, cfg.TRESSES);
         } else if (roll < 80 && canHirsute) {
            world.setBlock(up, cfg.HIRSUTE.defaultBlockState(), 2);
         }
      }

   }

   private static boolean isTopSunlit(World world, BlockPos pos) {
      return world.canSeeSky(pos.above());
   }

   private static boolean isAnySand(BlockState s) {
      return s.getBlock() instanceof FallingBlock;
   }

   private static boolean isAnySandstone(BlockState s) {
      return s.getBlock() instanceof BlockSandStone || s.getBlock() == Blocks.field_180395_cM;
   }

   private static boolean canSustain(World world, BlockState ground, BlockPos pos, Block plant) {
      if (!(plant instanceof IPlantable)) {
         return true;
      } else {
         try {
            return ground.getBlock().canSustainPlant(ground, world, pos, Direction.UP, (IPlantable)plant);
         } catch (Throwable var5) {
            return true;
         }
      }
   }

   private static BlockState setFacingIfPresent(BlockState state, Direction face) {
      for(Property<?> p : state.getProperties()) {
         if (p.func_177701_a().equalsIgnoreCase("facing") && p.func_177699_b() == Direction.class && p.func_177700_c().contains(face)) {
            return state.setValue(p, face);
         }
      }

      return state;
   }

   private static void placeDoublePlant(World world, BlockPos pos, Block plant) {
      try {
         if (plant instanceof BlockDoublePlant) {
            BlockDoublePlant bdp = (BlockDoublePlant)plant;
            world.setBlock(pos, bdp.defaultBlockState().setValue(BlockDoublePlant.field_176492_b, SlabType.LOWER), 2);
            world.setBlock(pos.above(), bdp.defaultBlockState().setValue(BlockDoublePlant.field_176492_b, SlabType.UPPER), 2);
         } else {
            world.setBlock(pos, plant.defaultBlockState(), 2);
         }
      } catch (Throwable var4) {
         world.setBlock(pos, plant.defaultBlockState(), 2);
      }

   }

   private HarlequinBlockConverter() {
   }

   public static final class Config {
      public final Block HARLESKINN;
      public final Block HARLEQUINN_GRASS;
      public final Block ALVEOLI;
      public final Block ALVEOLI_GROWTH;
      public final Block LIPOMA;
      public final Block TRESSES;
      public final Block HIRSUTE;

      public Config(Block harleskinn, Block harlequinnGrass, Block alveoli, Block alveoliGrowth, Block lipoma, Block tresses, Block hirsute) {
         this.HARLESKINN = harleskinn;
         this.HARLEQUINN_GRASS = harlequinnGrass;
         this.ALVEOLI = alveoli;
         this.ALVEOLI_GROWTH = alveoliGrowth;
         this.LIPOMA = lipoma;
         this.TRESSES = tresses;
         this.HIRSUTE = hirsute;
      }
   }
}
