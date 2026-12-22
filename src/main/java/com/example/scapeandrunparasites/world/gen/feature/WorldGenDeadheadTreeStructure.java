package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockParasiteTrunk;
import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Direction;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.world.gen.feature.template.TemplateManager;
import net.minecraft.world.server.ServerWorld;

public class WorldGenDeadheadTreeStructure extends WorldGenerator {
   private static final int SOURCE_SEARCH_RADIUS = 6;
   private static final int LOWER_TRUNK_SEARCH_RADIUS = 5;
   private static final int LOWER_TRUNK_SEARCH_DEPTH = 96;
   private static final int ROOT_MAX_DEPTH = 48;
   private static final int ROOT_LEAF_START_DEPTH = 5;
   private static final float ROOT_WANDER_CHANCE = 0.22F;
   private static final float ROOT_LEAF_CHANCE = 0.28F;
   private static final Direction[] ROOT_DIRECTIONS;
   private final boolean mushroomMode;
   private final boolean rootMode;
   private static final TreeTemplate[] TREES;

   public WorldGenDeadheadTreeStructure(boolean notify) {
      this(notify, false, false);
   }

   public WorldGenDeadheadTreeStructure(boolean notify, boolean mushroomMode) {
      this(notify, mushroomMode, false);
   }

   public WorldGenDeadheadTreeStructure(boolean notify, boolean mushroomMode, boolean rootMode) {
      super(notify);
      this.mushroomMode = mushroomMode;
      this.rootMode = rootMode;
   }

   public boolean generate(World worldIn, Random rand, BlockPos position) {
      if (!(worldIn instanceof ServerWorld)) {
         return false;
      } else {
         ServerWorld worldServer = (ServerWorld)worldIn;
         MinecraftServer server = worldServer.getServer();
         if (server == null) {
            return false;
         } else {
            boolean stackingOnDeadheadLeaves = this.mushroomMode && this.isDeadheadLeaves(worldIn.getBlockState(position));
            TreeTemplate selected = TREES[rand.nextInt(TREES.length)];
            Rotation rotation = Rotation.values()[rand.nextInt(Rotation.values().length)];
            TemplateManager templateManager = worldServer.getStructureManager();
            Template template = templateManager.func_186237_a(server, new ResourceLocation("srparasites", selected.name));
            if (template == null) {
               return false;
            } else {
               PlacementSettings settings = (new PlacementSettings()).func_186214_a(Mirror.NONE).setRotation(rotation).setIgnoreEntities(true).func_186226_b(true);
               BlockPos transformedAnchor = Template.func_186266_a(settings, selected.saplingAnchor);
               BlockPos origin = position.func_177973_b(transformedAnchor);
               BlockPos[] bounds = this.getTransformedBounds(template, settings, origin);
               BlockPos min = bounds[0];
               BlockPos max = bounds[1];
               if (min.getY() >= 0 && max.getY() < worldIn.getMaxBuildHeight()) {
                  if (!worldIn.func_175707_a(min, max)) {
                     return false;
                  } else {
                     List<PreservedBlock> preservedIce = this.capturePreservedIce(worldIn, min, max);
                     template.func_189962_a(worldIn, origin, settings, 3);
                     this.restorePreservedIce(worldIn, preservedIce);
                     if (this.rootMode && !this.mushroomMode) {
                        this.growFloatingRoots(worldIn, rand, min, max);
                     }

                     if (stackingOnDeadheadLeaves) {
                        this.connectStackedTree(worldIn, position, min, max);
                     }

                     return true;
                  }
               } else {
                  return false;
               }
            }
         }
      }
   }

   private List<PreservedBlock> capturePreservedIce(World world, BlockPos min, BlockPos max) {
      List<PreservedBlock> preserved = new ArrayList();

      for(int x = min.getX(); x <= max.getX(); ++x) {
         for(int y = min.getY(); y <= max.getY(); ++y) {
            for(int z = min.getZ(); z <= max.getZ(); ++z) {
               BlockPos pos = new BlockPos(x, y, z);
               BlockState state = world.getBlockState(pos);
               if (this.isPreservedIce(state)) {
                  preserved.add(new PreservedBlock(pos, state));
               }
            }
         }
      }

      return preserved;
   }

   private void restorePreservedIce(World world, List<PreservedBlock> preserved) {
      for(PreservedBlock entry : preserved) {
         world.setBlock(entry.pos, entry.state, 2);
      }

   }

   private boolean isPreservedIce(BlockState state) {
      return state.getBlock() == Blocks.ICE || state.getBlock() == Blocks.PACKED_ICE || state.getBlock() == Blocks.field_185778_de;
   }

   private void growFloatingRoots(World world, Random rand, BlockPos min, BlockPos max) {
      for(BlockPos start : this.findLowestTrunkLayer(world, min, max)) {
         this.growSingleRoot(world, rand, start);
      }

   }

   private List<BlockPos> findLowestTrunkLayer(World world, BlockPos min, BlockPos max) {
      List<BlockPos> result = new ArrayList();

      for(int y = min.getY(); y <= max.getY(); ++y) {
         result.clear();

         for(int x = min.getX(); x <= max.getX(); ++x) {
            for(int z = min.getZ(); z <= max.getZ(); ++z) {
               BlockPos pos = new BlockPos(x, y, z);
               if (this.isDeadheadTrunk(world.getBlockState(pos))) {
                  result.add(pos);
               }
            }
         }

         if (!result.isEmpty()) {
            return new ArrayList(result);
         }
      }

      return result;
   }

   private void growSingleRoot(World world, Random rand, BlockPos start) {
      BlockPos cursor = start;
      List<BlockPos> rootBlocks = new ArrayList();
      int verticalDepth = 0;

      for(int i = 0; i < 48; ++i) {
         BlockPos below = cursor.below();
         if (this.isRootGround(world, below) || !this.canRootReplace(world, below)) {
            break;
         }

         this.placeRootTrunk(world, below);
         rootBlocks.add(below);
         cursor = below;
         ++verticalDepth;
         if (rand.nextFloat() < 0.22F) {
            Direction direction = ROOT_DIRECTIONS[rand.nextInt(ROOT_DIRECTIONS.length)];
            BlockPos side = below.getCollisionShape(direction);
            if (this.canRootReplace(world, side) && !this.isRootGround(world, side.below())) {
               this.placeRootTrunk(world, side);
               rootBlocks.add(side);
               cursor = side;
            }
         }
      }

      if (verticalDepth > 5) {
         this.addRootLeaves(world, rand, rootBlocks);
      }

   }

   private void addRootLeaves(World world, Random rand, List<BlockPos> rootBlocks) {
      if (rootBlocks.size() > 5) {
         BlockState leaves = SRPBlocks.DeadheadLeaves.get().defaultBlockState();

         for(int i = 5; i < rootBlocks.size(); ++i) {
            if (!(rand.nextFloat() >= 0.28F)) {
               BlockPos rootPos = (BlockPos)rootBlocks.get(i);
               int attempts = 1 + rand.nextInt(2);

               for(int j = 0; j < attempts; ++j) {
                  Direction direction = ROOT_DIRECTIONS[rand.nextInt(ROOT_DIRECTIONS.length)];
                  BlockPos leafPos = rootPos.getCollisionShape(direction);
                  if (this.canPlaceRootLeaf(world, leafPos)) {
                     world.setBlock(leafPos, leaves, 2);
                  }
               }
            }
         }

      }
   }

   private boolean canPlaceRootLeaf(World world, BlockPos pos) {
      if (pos.getY() > 0 && pos.getY() < world.getMaxBuildHeight()) {
         BlockState state = world.getBlockState(pos);
         if (this.isDeadheadTrunk(state)) {
            return false;
         } else if (state.getBlock().isLeaves(state, world, pos)) {
            return false;
         } else {
            return world.isEmptyBlock(pos) || state.getBlock().canSurvive(world, pos);
         }
      } else {
         return false;
      }
   }

   private boolean isRootGround(World world, BlockPos pos) {
      if (pos.getY() <= 0) {
         return true;
      } else {
         BlockState state = world.getBlockState(pos);
         if (this.isDeadheadTrunk(state)) {
            return true;
         } else if (state.getBlock().isLeaves(state, world, pos)) {
            return false;
         } else if (!world.isEmptyBlock(pos) && !state.getBlock().canSurvive(world, pos)) {
            return state.getMaterial().isSolid() || state.getMaterial().isLiquid();
         } else {
            return false;
         }
      }
   }

   private boolean canRootReplace(World world, BlockPos pos) {
      if (pos.getY() > 0 && pos.getY() < world.getMaxBuildHeight()) {
         BlockState state = world.getBlockState(pos);
         if (world.isEmptyBlock(pos)) {
            return true;
         } else {
            return state.getBlock().isLeaves(state, world, pos) ? true : state.getBlock().canSurvive(world, pos);
         }
      } else {
         return false;
      }
   }

   private void placeRootTrunk(World world, BlockPos pos) {
      world.setBlock(pos, this.getDeadheadTrunkState(), 2);
   }

   private void connectStackedTree(World world, BlockPos anchor, BlockPos min, BlockPos max) {
      BlockPos upperTrunk = this.findLowestUpperTrunk(world, anchor, min, max);
      if (upperTrunk != null) {
         BlockPos lowerTrunk = this.findHighestLowerTrunk(world, upperTrunk);
         if (lowerTrunk != null) {
            List<BlockPos> path = this.buildDownwardPath(upperTrunk, lowerTrunk);
            if (this.canCarveConnection(world, path, lowerTrunk)) {
               BlockState trunkState = this.getDeadheadTrunkState();

               for(BlockPos pos : path) {
                  if (!this.isDeadheadTrunk(world.getBlockState(pos))) {
                     world.setBlock(pos, trunkState, 2);
                  }
               }

            }
         }
      }
   }

   private BlockPos findLowestUpperTrunk(World world, BlockPos anchor, BlockPos min, BlockPos max) {
      int minX = Math.max(min.getX(), anchor.getX() - 6);
      int maxX = Math.min(max.getX(), anchor.getX() + 6);
      int minZ = Math.max(min.getZ(), anchor.getZ() - 6);
      int maxZ = Math.min(max.getZ(), anchor.getZ() + 6);
      int minY = Math.max(min.getY(), anchor.getY());
      int maxY = max.getY();
      BlockPos best = null;
      long bestHorizontalDistance = Long.MAX_VALUE;

      for(int y = minY; y <= maxY; ++y) {
         BlockPos bestAtY = null;
         long bestAtYDistance = Long.MAX_VALUE;

         for(int x = minX; x <= maxX; ++x) {
            for(int z = minZ; z <= maxZ; ++z) {
               BlockPos pos = new BlockPos(x, y, z);
               BlockState state = world.getBlockState(pos);
               if (this.isDeadheadTrunk(state)) {
                  long dx = (long)(x - anchor.getX());
                  long dz = (long)(z - anchor.getZ());
                  long distance = dx * dx + dz * dz;
                  if (distance < bestAtYDistance) {
                     bestAtYDistance = distance;
                     bestAtY = pos;
                  }
               }
            }
         }

         if (bestAtY != null) {
            best = bestAtY;
            break;
         }
      }

      return best;
   }

   private BlockPos findHighestLowerTrunk(World world, BlockPos upperTrunk) {
      int minY = Math.max(1, upperTrunk.getY() - 96);

      for(int y = upperTrunk.getY() - 1; y >= minY; --y) {
         BlockPos bestAtY = null;
         long bestDistance = Long.MAX_VALUE;

         for(int x = upperTrunk.getX() - 5; x <= upperTrunk.getX() + 5; ++x) {
            for(int z = upperTrunk.getZ() - 5; z <= upperTrunk.getZ() + 5; ++z) {
               BlockPos pos = new BlockPos(x, y, z);
               BlockState state = world.getBlockState(pos);
               if (this.isDeadheadTrunk(state)) {
                  long dx = (long)(x - upperTrunk.getX());
                  long dz = (long)(z - upperTrunk.getZ());
                  long distance = dx * dx + dz * dz;
                  if (distance < bestDistance) {
                     bestDistance = distance;
                     bestAtY = pos;
                  }
               }
            }
         }

         if (bestAtY != null) {
            return bestAtY;
         }
      }

      return null;
   }

   private List<BlockPos> buildDownwardPath(BlockPos upper, BlockPos lower) {
      List<BlockPos> path = new ArrayList();
      BlockPos cursor = upper;
      int totalDrop = Math.max(1, upper.getY() - lower.getY());

      for(int step = 1; cursor.getY() > lower.getY(); ++step) {
         cursor = cursor.below();
         this.addUnique(path, cursor);
         double progress = Math.min((double)1.0F, (double)step / (double)totalDrop);
         int desiredX = (int)Math.round((double)upper.getX() + (double)(lower.getX() - upper.getX()) * progress);
         int desiredZ = (int)Math.round((double)upper.getZ() + (double)(lower.getZ() - upper.getZ()) * progress);

         while(cursor.getX() != desiredX) {
            cursor = cursor.offset(Integer.compare(desiredX, cursor.getX()), 0, 0);
            this.addUnique(path, cursor);
         }

         while(cursor.getZ() != desiredZ) {
            cursor = cursor.offset(0, 0, Integer.compare(desiredZ, cursor.getZ()));
            this.addUnique(path, cursor);
         }
      }

      while(cursor.getX() != lower.getX()) {
         cursor = cursor.offset(Integer.compare(lower.getX(), cursor.getX()), 0, 0);
         this.addUnique(path, cursor);
      }

      while(cursor.getZ() != lower.getZ()) {
         cursor = cursor.offset(0, 0, Integer.compare(lower.getZ(), cursor.getZ()));
         this.addUnique(path, cursor);
      }

      return path;
   }

   private boolean canCarveConnection(World world, List<BlockPos> path, BlockPos targetTrunk) {
      for(BlockPos pos : path) {
         BlockState state = world.getBlockState(pos);
         if (!pos.equals(targetTrunk) && !this.isDeadheadTrunk(state) && !world.isEmptyBlock(pos) && !state.getBlock().isLeaves(state, world, pos) && !state.getBlock().canSurvive(world, pos)) {
            return false;
         }
      }

      return true;
   }

   private void addUnique(List<BlockPos> path, BlockPos pos) {
      if (path.isEmpty() || !((BlockPos)path.get(path.size() - 1)).equals(pos)) {
         path.add(pos);
      }

   }

   private boolean isDeadheadLeaves(BlockState state) {
      return state.getBlock() == SRPBlocks.DeadheadLeaves.get();
   }

   private boolean isDeadheadTrunk(BlockState state) {
      return state.getBlock() == SRPBlocks.ParasiteTrunk.get() && state.getValue(BlockParasiteTrunk.VARIANT) == BlockParasiteTrunk.EnumType.DEADHEAD;
   }

   private BlockState getDeadheadTrunkState() {
      return SRPBlocks.ParasiteTrunk.get().defaultBlockState().setValue(BlockParasiteTrunk.VARIANT, BlockParasiteTrunk.EnumType.DEADHEAD).setValue(BlockParasiteTrunk.AXIS, Axis.Y);
   }

   private BlockPos[] getTransformedBounds(Template template, PlacementSettings settings, BlockPos origin) {
      BlockPos size = template.func_186259_a();
      int x1 = Math.max(0, size.getX() - 1);
      int y1 = Math.max(0, size.getY() - 1);
      int z1 = Math.max(0, size.getZ() - 1);
      BlockPos[] corners = new BlockPos[]{new BlockPos(0, 0, 0), new BlockPos(x1, 0, 0), new BlockPos(0, y1, 0), new BlockPos(0, 0, z1), new BlockPos(x1, y1, 0), new BlockPos(x1, 0, z1), new BlockPos(0, y1, z1), new BlockPos(x1, y1, z1)};
      int minX = Integer.MAX_VALUE;
      int minY = Integer.MAX_VALUE;
      int minZ = Integer.MAX_VALUE;
      int maxX = Integer.MIN_VALUE;
      int maxY = Integer.MIN_VALUE;
      int maxZ = Integer.MIN_VALUE;

      for(BlockPos corner : corners) {
         BlockPos transformed = Template.func_186266_a(settings, corner).func_177971_a(origin);
         minX = Math.min(minX, transformed.getX());
         minY = Math.min(minY, transformed.getY());
         minZ = Math.min(minZ, transformed.getZ());
         maxX = Math.max(maxX, transformed.getX());
         maxY = Math.max(maxY, transformed.getY());
         maxZ = Math.max(maxZ, transformed.getZ());
      }

      return new BlockPos[]{new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ)};
   }

   static {
      ROOT_DIRECTIONS = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
      TREES = new TreeTemplate[]{new TreeTemplate("deadhead_tree_large_1", new BlockPos(4, 0, 5)), new TreeTemplate("deadhead_tree_large_2", new BlockPos(5, 0, 5)), new TreeTemplate("deadhead_tree_large_3", new BlockPos(4, 0, 5)), new TreeTemplate("deadhead_tree_large_4", new BlockPos(6, 0, 6))};
   }

   private static class PreservedBlock {
      private final BlockPos pos;
      private final BlockState state;

      private PreservedBlock(BlockPos pos, BlockState state) {
         this.pos = pos;
         this.state = state;
      }
   }

   private static class TreeTemplate {
      private final String name;
      private final BlockPos saplingAnchor;

      private TreeTemplate(String name, BlockPos saplingAnchor) {
         this.name = name;
         this.saplingAnchor = saplingAnchor;
      }
   }
}
