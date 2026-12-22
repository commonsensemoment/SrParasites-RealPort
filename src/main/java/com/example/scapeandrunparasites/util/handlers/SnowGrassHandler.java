package com.example.scapeandrunparasites.util.handlers;

import net.minecraft.block.DoublePlantBlock;
import net.minecraft.state.properties.SlabType;
import com.example.scapeandrunparasites.init.SRPBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public class SnowGrassHandler {
   private static final int NATURAL_CHECK_RADIUS = 32;
   private static final int NATURAL_CHECKS_PER_PLAYER = 96;

   @SubscribeEvent
   public static void onSnowPlaced(BlockEvent.PlaceEvent event) {
      World world = event.getWorld();
      if (!world.isClientSide) {
         if (event.getPlacedBlock().getBlock() == Blocks.SNOW) {
            BlockPos pos = event.getPos();
            BlockState replaced = event.getBlockSnapshot().getReplacedBlock();
            if (isShortGrass(replaced)) {
               world.setBlock(pos, SRPBlocks.SnowShortGrass.get().defaultBlockState(), 3);
            } else {
               if (isTallGrass(replaced)) {
                  convertTallGrass(world, pos, replaced);
               }

            }
         }
      }
   }

   @SubscribeEvent
   public static void onWorldTick(TickEvent.WorldTickEvent event) {
      if (event.phase == Phase.END) {
         World world = event.world;
         if (!world.isClientSide) {
            if (world.func_72896_J()) {
               if (world.getGameTime() % 10L == 0L) {
                  for(PlayerEntity player : world.players) {
                     checkNaturalSnowAroundPlayer(world, player);
                  }

               }
            }
         }
      }
   }

   private static void checkNaturalSnowAroundPlayer(World world, PlayerEntity player) {
      int centerX = (int)Math.floor(player.getX());
      int centerZ = (int)Math.floor(player.getZ());

      for(int i = 0; i < 96; ++i) {
         int x = centerX + world.random.nextInt(65) - 32;
         int z = centerZ + world.random.nextInt(65) - 32;
         BlockPos column = new BlockPos(x, 0, z);
         if (world.hasChunkAt(column)) {
            BlockPos pos = world.getHeightmapPos(column);
            if (world.hasChunkAt(pos)) {
               BlockState state = world.getBlockState(pos);
               if ((isShortGrass(state) || isTallGrass(state)) && canSnowHere(world, pos)) {
                  if (isShortGrass(state)) {
                     world.setBlock(pos, SRPBlocks.SnowShortGrass.get().defaultBlockState(), 3);
                  } else {
                     convertTallGrass(world, pos, state);
                  }
               }
            }
         }
      }

   }

   private static boolean canSnowHere(World world, BlockPos pos) {
      if (!world.canSeeSky(pos.above())) {
         return false;
      } else if (world.getBiome(pos).getTemperature(pos) > 0.15F) {
         return false;
      } else {
         return world.getBrightness(LightType.BLOCK, pos) >= 10 ? false : world.field_73011_w.canDoRainSnowIce(world.registryAccess(pos));
      }
   }

   private static boolean isShortGrass(BlockState state) {
      return state.getBlock() == Blocks.GRASS && state.getValue(TallGrassBlock.field_176497_a) == EnumType.GRASS;
   }

   private static boolean isTallGrass(BlockState state) {
      if (state.getBlock() != Blocks.TALL_GRASS) {
         return false;
      } else if (state.getValue(DoublePlantBlock.HALF) == net.minecraft.state.properties.DoubleBlockHalf.UPPER) {
         return true;
      } else {
         return state.getValue(BlockDoublePlant.field_176493_a) == EnumPlantType.GRASS;
      }
   }

   private static void convertTallGrass(World world, BlockPos pos, BlockState state) {
      BlockPos lowerPos = pos;
      BlockState lowerState = state;
      if (state.getValue(DoublePlantBlock.HALF) == net.minecraft.state.properties.DoubleBlockHalf.UPPER) {
         lowerPos = pos.below();
         lowerState = world.getBlockState(lowerPos);
      }

      if (lowerState.getBlock() == Blocks.TALL_GRASS) {
         if (lowerState.getValue(DoublePlantBlock.HALF) == net.minecraft.state.properties.DoubleBlockHalf.LOWER) {
            if (lowerState.getValue(BlockDoublePlant.field_176493_a) == EnumPlantType.GRASS) {
               world.removeBlock(lowerPos.above());
               world.setBlock(lowerPos, SRPBlocks.SnowTallGrass.get().defaultBlockState(), 3);
            }
         }
      }
   }
}
