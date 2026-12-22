package com.example.scapeandrunparasites.world.star;

import com.example.scapeandrunparasites.block.BlockParasiteTrunk;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldEntitySpawner;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootContext;
import net.minecraft.util.Direction;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.world.gen.feature.template.TemplateManager;
import net.minecraft.world.server.ServerWorld;

public class SRPColdVillageGenerator implements IWorldGenerator {
   private static final int VILLAGE_DISTANCE = 20;
   private static final int VILLAGE_SEPARATION = 5;
   private static final int VILLAGE_SALT = 10387312;
   private static final ResourceLocation WELL = new ResourceLocation("srparasites", "dh_village_well");
   private static final ResourceLocation BLACKSMITH = new ResourceLocation("srparasites", "dh_village_blacksmith");
   private static final ResourceLocation CHURCH = new ResourceLocation("srparasites", "dh_village_church");
   private static final ResourceLocation FARM = new ResourceLocation("srparasites", "dh_village_farm");
   private static final ResourceLocation MEDIUM_HOUSE = new ResourceLocation("srparasites", "dh_village_medium_house");
   private static final ResourceLocation MEDIUM_HOUSE_1 = new ResourceLocation("srparasites", "dh_village_medium_house_1");
   private static final ResourceLocation SMALL_1 = new ResourceLocation("srparasites", "dh_village_small1");
   private static final ResourceLocation SMALL_2 = new ResourceLocation("srparasites", "dh_village_small2");

   public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
      if (world != null && world.field_73011_w != null && SRPSaveData.getDimId(world) == 0) {
         if (SRPWorldEntitySpawner.starType == 1) {
            if (this.isVillageChunk(world, chunkX, chunkZ)) {
               int centerX = (chunkX << 4) + 8;
               int centerZ = (chunkZ << 4) + 8;
               BlockPos center = this.findTerrainSurface(world, new BlockPos(centerX, 0, centerZ));
               if (center != null) {
                  if (this.isValidColdVillageBiome(world, center)) {
                     if (!this.isBadBuildArea(world, center, 12)) {
                        this.generateVillage(world, random, center);
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isVillageChunk(World world, int chunkX, int chunkZ) {
      int regionX = chunkX;
      int regionZ = chunkZ;
      if (chunkX < 0) {
         regionX = chunkX - 19;
      }

      if (chunkZ < 0) {
         regionZ = chunkZ - 19;
      }

      int gridX = regionX / 20;
      int gridZ = regionZ / 20;
      Random rand = world.func_72843_D(gridX, gridZ, 10387312);
      gridX *= 20;
      gridZ *= 20;
      gridX += rand.nextInt(15);
      gridZ += rand.nextInt(15);
      return chunkX == gridX && chunkZ == gridZ;
   }

   private boolean isValidColdVillageBiome(World world, BlockPos center) {
      int radius = 20;
      int checked = 0;
      int valid = 0;

      for(int x = -radius; x <= radius; x += 8) {
         for(int z = -radius; z <= radius; z += 8) {
            ++checked;
            if (this.isColdVillageBiome(world.getBiome(center.offset(x, 0, z)))) {
               ++valid;
            }
         }
      }

      return checked > 0 && valid >= Math.max(1, checked * 2 / 3);
   }

   private boolean isColdVillageBiome(Biome biome) {
      return biome == Biomes.field_76774_n || biome == Biomes.field_150584_S || biome == Biomes.field_150579_T || biome == Biomes.field_150577_O || biome == Biomes.field_76777_m;
   }

   private void generateVillage(World world, Random random, BlockPos center) {
      Rotation rotation = Rotation.values()[random.nextInt(Rotation.values().length)];
      VillageStyle style = this.pickVillageStyle(random);
      List<SRPColdVillageWallGenerator.WallExclusion> wallExclusions = new ArrayList();
      int buildingCount = 0;
      BlockPos wellPos = center.below(7);
      if (this.placeAnchored(world, WELL, wellPos, rotation, false)) {
         this.addWallExclusion(world, wallExclusions, WELL, wellPos, rotation, 7);
         ++buildingCount;
      }

      buildingCount += this.placePatternBuildings(world, random, center, rotation, style, wallExclusions);
      if (buildingCount >= 2) {
         SRPColdVillageWallGenerator.generate(world, random, center, buildingCount, wallExclusions);
         this.scatterLogPiles(world, random, center, wallExclusions, buildingCount, style);
      }

      this.spawnVillagers(world, random, center, Math.max(2, buildingCount + style.extraVillagers));
   }

   private VillageStyle pickVillageStyle(Random random) {
      int roll = random.nextInt(100);
      if (roll < 28) {
         return new VillageStyle(86, -15, 0, 0);
      } else {
         return roll < 74 ? new VillageStyle(100, 0, 1, 1) : new VillageStyle(116, 15, 2, 2);
      }
   }

   private int placePatternBuildings(World world, Random random, BlockPos center, Rotation rotation, VillageStyle style, List<SRPColdVillageWallGenerator.WallExclusion> wallExclusions) {
      int count = 0;
      if (this.placeAnchoredScaled(world, wallExclusions, SMALL_1, center, this.scaleOffset(-16, style.spreadPercent), 0, rotation, false)) {
         ++count;
      }

      if (this.placeAnchoredScaled(world, wallExclusions, SMALL_2, center, this.scaleOffset(16, style.spreadPercent), 0, rotation, false)) {
         ++count;
      }

      if (this.placeAnchoredScaled(world, wallExclusions, MEDIUM_HOUSE, center, this.scaleOffset(-8, style.spreadPercent), this.scaleOffset(-18, style.spreadPercent), rotation, false)) {
         ++count;
      }

      if (this.shouldPlaceOptional(random, 70 + style.optionalBias) && this.placeAnchoredScaled(world, wallExclusions, MEDIUM_HOUSE_1, center, this.scaleOffset(8, style.spreadPercent), this.scaleOffset(18, style.spreadPercent), rotation, false)) {
         ++count;
      }

      if (this.shouldPlaceOptional(random, 58 + style.optionalBias) && this.placeAnchoredScaled(world, wallExclusions, BLACKSMITH, center, this.scaleOffset(22, style.spreadPercent), this.scaleOffset(-12, style.spreadPercent), rotation, true)) {
         ++count;
      }

      if (this.shouldPlaceOptional(random, 48 + style.optionalBias) && this.placeAnchoredScaled(world, wallExclusions, CHURCH, center, this.scaleOffset(-22, style.spreadPercent), this.scaleOffset(14, style.spreadPercent), rotation, false)) {
         ++count;
      }

      if (this.shouldPlaceOptional(random, 66 + style.optionalBias) && this.placeAnchoredScaled(world, wallExclusions, FARM, center, this.scaleOffset(22, style.spreadPercent), this.scaleOffset(18, style.spreadPercent), rotation, false)) {
         ++count;
      }

      if (style.spreadPercent >= 110 && this.shouldPlaceOptional(random, 45) && this.placeAnchoredScaled(world, wallExclusions, random.nextBoolean() ? SMALL_1 : SMALL_2, center, this.scaleOffset(-24, style.spreadPercent), this.scaleOffset(18, style.spreadPercent), rotation, false)) {
         ++count;
      }

      return count;
   }

   private boolean shouldPlaceOptional(Random random, int percent) {
      percent = Math.max(0, Math.min(100, percent));
      return random.nextInt(100) < percent;
   }

   private int scaleOffset(int value, int percent) {
      return (int)Math.round((double)value * ((double)percent / (double)100.0F));
   }

   private boolean placeAnchoredScaled(World world, List<SRPColdVillageWallGenerator.WallExclusion> wallExclusions, ResourceLocation structure, BlockPos center, int offsetX, int offsetZ, Rotation rotation, boolean blacksmith) {
      BlockPos offset = this.rotateOffset(offsetX, offsetZ, rotation);
      BlockPos doorPos = center.offset(offset.getX(), 0, offset.getZ());
      if (this.isBadBuildArea(world, doorPos, 8)) {
         return false;
      } else if (this.isIceLakeArea(world, doorPos, 7)) {
         return false;
      } else {
         BlockPos surfaceDoorPos = this.findTerrainSurface(world, doorPos);
         if (surfaceDoorPos == null) {
            return false;
         } else if (this.placeAnchored(world, structure, surfaceDoorPos, rotation, blacksmith)) {
            this.addWallExclusion(world, wallExclusions, structure, surfaceDoorPos, rotation, 6);
            return true;
         } else {
            return false;
         }
      }
   }

   private void addWallExclusion(World world, List<SRPColdVillageWallGenerator.WallExclusion> wallExclusions, ResourceLocation structure, BlockPos origin, Rotation rotation, int padding) {
      if (world.getServer() != null && wallExclusions != null) {
         TemplateManager manager = world.func_72860_G().func_186340_h();
         Template template = manager.func_186237_a(world.getServer(), structure);
         if (template != null) {
            BlockPos size = template.func_186259_a();
            int maxLocalX = Math.max(0, size.getX() - 1);
            int maxLocalZ = Math.max(0, size.getZ() - 1);
            BlockPos a = this.transformLocal(origin, 0, 0, 0, size, rotation);
            BlockPos b = this.transformLocal(origin, maxLocalX, 0, 0, size, rotation);
            BlockPos c = this.transformLocal(origin, 0, 0, maxLocalZ, size, rotation);
            BlockPos d = this.transformLocal(origin, maxLocalX, 0, maxLocalZ, size, rotation);
            int minX = Math.min(Math.min(a.getX(), b.getX()), Math.min(c.getX(), d.getX()));
            int maxX = Math.max(Math.max(a.getX(), b.getX()), Math.max(c.getX(), d.getX()));
            int minZ = Math.min(Math.min(a.getZ(), b.getZ()), Math.min(c.getZ(), d.getZ()));
            int maxZ = Math.max(Math.max(a.getZ(), b.getZ()), Math.max(c.getZ(), d.getZ()));
            wallExclusions.add(new SRPColdVillageWallGenerator.WallExclusion(minX, maxX, minZ, maxZ, padding));
         }
      }
   }

   private BlockPos rotateOffset(int x, int z, Rotation rotation) {
      switch (rotation) {
         case CLOCKWISE_90:
            return new BlockPos(-z, 0, x);
         case CLOCKWISE_180:
            return new BlockPos(-x, 0, -z);
         case COUNTERCLOCKWISE_90:
            return new BlockPos(z, 0, -x);
         case NONE:
         default:
            return new BlockPos(x, 0, z);
      }
   }

   private boolean placeAnchored(World world, ResourceLocation structure, BlockPos entrancePos, Rotation rotation, boolean blacksmith) {
      if (world.getServer() == null) {
         return false;
      } else {
         TemplateManager manager = world.func_72860_G().func_186340_h();
         Template template = manager.func_186237_a(world.getServer(), structure);
         if (template == null) {
            return false;
         } else if (this.isBadBuildArea(world, entrancePos, 6)) {
            return false;
         } else {
            this.clearTreeBlocksForTemplate(world, template, entrancePos, rotation);
            PlacementSettings settings = (new PlacementSettings()).func_186214_a(Mirror.NONE).setRotation(rotation).setIgnoreEntities(false).setChunkPos((ChunkPos)null).func_186225_a((Block)null).func_186226_b(false);
            template.func_186253_b(world, entrancePos, settings);
            this.buildRubbleSupports(world, template, entrancePos, rotation);
            if (blacksmith) {
               this.fillBlacksmithChests(world, entrancePos, template, rotation);
            }

            return true;
         }
      }
   }

   private boolean isIceLakeArea(World world, BlockPos center, int radius) {
      int bad = 0;
      int checked = 0;

      for(int x = -radius; x <= radius; x += 4) {
         for(int z = -radius; z <= radius; z += 4) {
            BlockPos surface = this.findTerrainSurface(world, center.offset(x, 0, z));
            ++checked;
            if (surface == null || this.isBadVillageSurface(world.getBlockState(surface.below()))) {
               ++bad;
            }
         }
      }

      return checked > 0 && bad > Math.max(4, checked / 2);
   }

   private boolean isBadBuildArea(World world, BlockPos center, int radius) {
      radius = Math.max(3, Math.min(radius, 12));
      int bad = 0;
      int checked = 0;
      int minY = 255;
      int maxY = 0;

      for(int x = -radius; x <= radius; x += 4) {
         for(int z = -radius; z <= radius; z += 4) {
            BlockPos surface = this.findTerrainSurface(world, center.offset(x, 0, z));
            ++checked;
            if (surface != null && !this.isBadVillageSurface(world.getBlockState(surface.below()))) {
               minY = Math.min(minY, surface.getY());
               maxY = Math.max(maxY, surface.getY());
            } else {
               ++bad;
            }
         }
      }

      if (checked <= 0) {
         return true;
      } else if (bad > Math.max(2, checked / 3)) {
         return true;
      } else {
         return maxY - minY > 8;
      }
   }

   private boolean isBadVillageSurface(BlockState state) {
      Block block = state.getBlock();
      Material material = state.getMaterial();
      return block == Blocks.WATER || block == Blocks.WATER || block == Blocks.ICE || block == Blocks.PACKED_ICE || block == Blocks.field_185778_de || material == Material.WATER;
   }

   private BlockPos findTerrainSurface(World world, BlockPos pos) {
      BlockPos p = world.getHeightmapPos(new BlockPos(pos.getX(), 0, pos.getZ())).below();

      while(p.getY() > 1) {
         BlockState state = world.getBlockState(p);
         if (!this.isSurfaceJunk(state)) {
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

   private boolean isSurfaceJunk(BlockState state) {
      Block block = state.getBlock();
      Material material = state.getMaterial();
      return block == Blocks.AIR || block == Blocks.SNOW || block == Blocks.OAK_LEAVES || block == Blocks.ACACIA_LEAVES || block == Blocks.OAK_LOG || block == Blocks.ACACIA_LOG || block == Blocks.GRASS || block == Blocks.DEAD_BUSH || material == Material.PLANT || material == Material.REPLACEABLE_PLANT || material == Material.LEAVES || material == Material.TOP_SNOW;
   }

   private void clearTreeBlocksForTemplate(World world, Template template, BlockPos origin, Rotation rotation) {
      BlockPos size = template.func_186259_a();
      int sizeX = size.getX();
      int sizeY = Math.min(size.getY() + 3, 18);
      int sizeZ = size.getZ();

      for(int localX = -1; localX <= sizeX; ++localX) {
         for(int localZ = -1; localZ <= sizeZ; ++localZ) {
            for(int localY = 0; localY <= sizeY; ++localY) {
               BlockPos p = this.transformLocal(origin, localX, localY, localZ, size, rotation);
               BlockState state = world.getBlockState(p);
               if (this.isTreeBlock(state)) {
                  world.removeBlock(p);
               }
            }
         }
      }

   }

   private boolean isTreeBlock(BlockState state) {
      Block block = state.getBlock();
      Material material = state.getMaterial();
      return block == Blocks.OAK_LEAVES || block == Blocks.ACACIA_LEAVES || block == Blocks.OAK_LOG || block == Blocks.ACACIA_LOG || material == Material.LEAVES;
   }

   private void buildRubbleSupports(World world, Template template, BlockPos origin, Rotation rotation) {
      List<Template.BlockInfo> blocks = this.getTemplateBlocks(template);
      if (blocks != null && !blocks.isEmpty()) {
         BlockPos size = template.func_186259_a();
         int foundationY = this.findTemplateFoundationLayer(blocks);
         if (foundationY >= 0) {
            BlockState averageSupportState = this.findAverageSupportState(world, blocks, origin, size, rotation, foundationY);

            for(Template.BlockInfo info : blocks) {
               if (info != null && info.field_186242_a != null && info.field_186243_b != null && info.field_186242_a.getY() == foundationY && this.isValidFoundationSource(info.field_186243_b)) {
                  BlockPos sourcePos = this.transformLocal(origin, info.field_186242_a.getX(), info.field_186242_a.getY(), info.field_186242_a.getZ(), size, rotation);
                  BlockState sourceState = world.getBlockState(sourcePos);
                  if (this.isValidFoundationSource(sourceState)) {
                     BlockState supportState = this.isGoodSupportCube(sourceState) ? sourceState : averageSupportState;
                     this.duplicateFoundationDown(world, sourcePos, supportState);
                  }
               }
            }

         }
      }
   }

   private BlockState findAverageSupportState(World world, List<Template.BlockInfo> blocks, BlockPos origin, BlockPos size, Rotation rotation, int foundationY) {
      Map<BlockState, Integer> counts = new HashMap();
      BlockState bestState = Blocks.DIRT.defaultBlockState();
      int bestCount = 0;

      for(Template.BlockInfo info : blocks) {
         if (info != null && info.field_186242_a != null && info.field_186243_b != null && info.field_186242_a.getY() == foundationY && this.isValidFoundationSource(info.field_186243_b)) {
            BlockPos worldPos = this.transformLocal(origin, info.field_186242_a.getX(), info.field_186242_a.getY(), info.field_186242_a.getZ(), size, rotation);
            BlockState worldState = world.getBlockState(worldPos);
            if (this.isValidFoundationSource(worldState) && this.isGoodSupportCube(worldState)) {
               Integer count = (Integer)counts.get(worldState);
               int newCount = count == null ? 1 : count + 1;
               counts.put(worldState, newCount);
               if (newCount > bestCount) {
                  bestCount = newCount;
                  bestState = worldState;
               }
            }
         }
      }

      return bestState;
   }

   private boolean isGoodSupportCube(BlockState state) {
      if (state == null) {
         return false;
      } else {
         Block block = state.getBlock();
         Material material = state.getMaterial();
         if (block != Blocks.AIR && block != Blocks.field_189881_dj) {
            return material != Material.AIR && material != Material.PLANT && material != Material.REPLACEABLE_PLANT && material != Material.LEAVES && material != Material.TOP_SNOW && material != Material.WATER && material != Material.LAVA ? state.isSolidRender() : false;
         } else {
            return false;
         }
      }
   }

   private int findTemplateFoundationLayer(List<Template.BlockInfo> blocks) {
      int[] counts = new int[256];
      int maxCount = 0;

      for(Template.BlockInfo info : blocks) {
         if (info != null && info.field_186242_a != null && info.field_186243_b != null && this.isValidFoundationSource(info.field_186243_b)) {
            int y = info.field_186242_a.getY();
            if (y >= 0 && y < counts.length) {
               int var10002 = counts[y]++;
               maxCount = Math.max(maxCount, counts[y]);
            }
         }
      }

      if (maxCount <= 0) {
         return -1;
      } else {
         int minimumUsefulCount = Math.max(6, maxCount / 3);

         for(int y = 0; y < counts.length; ++y) {
            if (counts[y] >= minimumUsefulCount) {
               return y;
            }
         }

         for(int y = 0; y < counts.length; ++y) {
            if (counts[y] > 0) {
               return y;
            }
         }

         return -1;
      }
   }

   private List<Template.BlockInfo> getTemplateBlocks(Template template) {
      try {
         Field field = ReflectionHelper.findField(Template.class, "blocks", "field_186270_a");
         field.setAccessible(true);
         return (List)field.get(template);
      } catch (Throwable var3) {
         return Collections.emptyList();
      }
   }

   private void duplicateFoundationDown(World world, BlockPos sourcePos, BlockState sourceState) {
      BlockPos pos = sourcePos.below();
      int placed = 0;

      while(pos.getY() > 1 && placed < 32) {
         BlockState state = world.getBlockState(pos);
         Block block = state.getBlock();
         Material material = state.getMaterial();
         if (block != Blocks.SNOW && material != Material.TOP_SNOW) {
            if (!this.shouldFillSupport(world, pos)) {
               break;
            }

            world.setBlock(pos, sourceState, 2);
            pos = pos.below();
            ++placed;
         } else {
            world.setBlock(pos, sourceState, 2);
            pos = pos.below();
            ++placed;
         }
      }

   }

   private boolean isValidFoundationSource(BlockState state) {
      if (state == null) {
         return false;
      } else {
         Block block = state.getBlock();
         Material material = state.getMaterial();
         return block != Blocks.AIR && block != Blocks.field_189881_dj && block != Blocks.SNOW && block != Blocks.GRASS && block != Blocks.DEAD_BUSH && block != Blocks.OAK_LEAVES && block != Blocks.ACACIA_LEAVES && block != Blocks.OAK_LOG && block != Blocks.ACACIA_LOG && material != Material.AIR && material != Material.PLANT && material != Material.REPLACEABLE_PLANT && material != Material.LEAVES && material != Material.TOP_SNOW && material != Material.WATER && material != Material.LAVA;
      }
   }

   private boolean shouldFillSupport(World world, BlockPos pos) {
      BlockState state = world.getBlockState(pos);
      Block block = state.getBlock();
      Material material = state.getMaterial();
      return block == Blocks.AIR || block == Blocks.SNOW || block == Blocks.GRASS || block == Blocks.DEAD_BUSH || block == Blocks.OAK_LEAVES || block == Blocks.ACACIA_LEAVES || block == Blocks.OAK_LOG || block == Blocks.ACACIA_LOG || block == Blocks.WATER || block == Blocks.WATER || block == Blocks.ICE || block == Blocks.PACKED_ICE || block == Blocks.field_185778_de || material == Material.PLANT || material == Material.REPLACEABLE_PLANT || material == Material.LEAVES || material == Material.TOP_SNOW || material == Material.WATER;
   }

   private BlockPos transformLocal(BlockPos origin, int localX, int localY, int localZ, BlockPos size, Rotation rotation) {
      switch (rotation) {
         case CLOCKWISE_90:
            return origin.offset(size.getZ() - 1 - localZ, localY, localX);
         case CLOCKWISE_180:
            return origin.offset(size.getX() - 1 - localX, localY, size.getZ() - 1 - localZ);
         case COUNTERCLOCKWISE_90:
            return origin.offset(localZ, localY, size.getX() - 1 - localX);
         case NONE:
         default:
            return origin.offset(localX, localY, localZ);
      }
   }

   private void scatterLogPiles(World world, Random random, BlockPos center, List<SRPColdVillageWallGenerator.WallExclusion> wallExclusions, int buildingCount, VillageStyle style) {
      if (world != null && wallExclusions != null && !wallExclusions.isEmpty()) {
         Bounds bounds = this.computeExclusionBounds(wallExclusions, center);
         bounds.minX -= 10;
         bounds.maxX += 10;
         bounds.minZ -= 10;
         bounds.maxZ += 10;
         int pileCount = 1 + random.nextInt(2 + Math.max(0, style.logPileBias));
         if (buildingCount >= 6 && random.nextBoolean()) {
            ++pileCount;
         }

         for(int i = 0; i < pileCount; ++i) {
            for(int tries = 0; tries < 64; ++tries) {
               int x = this.randomBetween(random, bounds.minX + 8, bounds.maxX - 8);
               int z = this.randomBetween(random, bounds.minZ + 8, bounds.maxZ - 8);
               if (!this.isInsideExclusionWithPadding(x, z, wallExclusions, 8)) {
                  BlockPos surface = this.findTerrainSurface(world, new BlockPos(x, 0, z));
                  if (surface != null && !this.isBadVillageSurface(world.getBlockState(surface.below())) && this.placeLogPile(world, random, surface)) {
                     break;
                  }
               }
            }
         }

      }
   }

   private Bounds computeExclusionBounds(List<SRPColdVillageWallGenerator.WallExclusion> exclusions, BlockPos fallbackCenter) {
      Bounds bounds = new Bounds();
      bounds.minX = Integer.MAX_VALUE;
      bounds.maxX = Integer.MIN_VALUE;
      bounds.minZ = Integer.MAX_VALUE;
      bounds.maxZ = Integer.MIN_VALUE;

      for(SRPColdVillageWallGenerator.WallExclusion exclusion : exclusions) {
         if (exclusion != null) {
            bounds.minX = Math.min(bounds.minX, exclusion.minX);
            bounds.maxX = Math.max(bounds.maxX, exclusion.maxX);
            bounds.minZ = Math.min(bounds.minZ, exclusion.minZ);
            bounds.maxZ = Math.max(bounds.maxZ, exclusion.maxZ);
         }
      }

      if (bounds.minX == Integer.MAX_VALUE) {
         bounds.minX = fallbackCenter.getX() - 16;
         bounds.maxX = fallbackCenter.getX() + 16;
         bounds.minZ = fallbackCenter.getZ() - 16;
         bounds.maxZ = fallbackCenter.getZ() + 16;
      }

      return bounds;
   }

   private boolean isInsideExclusionWithPadding(int x, int z, List<SRPColdVillageWallGenerator.WallExclusion> exclusions, int extraPadding) {
      for(SRPColdVillageWallGenerator.WallExclusion exclusion : exclusions) {
         if (exclusion != null && x >= exclusion.minX - extraPadding && x <= exclusion.maxX + extraPadding && z >= exclusion.minZ - extraPadding && z <= exclusion.maxZ + extraPadding) {
            return true;
         }
      }

      return false;
   }

   private int randomBetween(Random random, int min, int max) {
      return max <= min ? min : min + random.nextInt(max - min + 1);
   }

   private boolean placeLogPile(World world, Random random, BlockPos surface) {
      boolean axisX = random.nextBoolean();
      int length = 2 + random.nextInt(3);
      int dir = random.nextBoolean() ? 1 : -1;
      BlockState logState = SRPBlocks.ParasiteTrunk.get().defaultBlockState().setValue(BlockParasiteTrunk.VARIANT, BlockParasiteTrunk.EnumType.DEADHEAD).setValue(RotatedPillarBlock.AXIS, axisX ? Axis.X : Axis.Z);

      for(int i = 0; i < length; ++i) {
         BlockPos target = axisX ? surface.offset(i * dir, 0, 0) : surface.offset(0, 0, i * dir);
         BlockPos base = this.findTerrainSurface(world, target);
         if (base == null || !this.canPlaceLogPileAt(world, base)) {
            return false;
         }
      }

      for(int i = 0; i < length; ++i) {
         BlockPos target = axisX ? surface.offset(i * dir, 0, 0) : surface.offset(0, 0, i * dir);
         BlockPos base = this.findTerrainSurface(world, target);
         if (base != null) {
            world.setBlock(base, logState, 2);
         }
      }

      if (length >= 3 && random.nextBoolean()) {
         BlockPos topTarget = axisX ? surface.offset(dir, 1, 0) : surface.offset(0, 1, dir);
         if (world.isEmptyBlock(topTarget)) {
            world.setBlock(topTarget, logState, 2);
         }
      }

      return true;
   }

   private boolean canPlaceLogPileAt(World world, BlockPos pos) {
      if (pos != null && pos.getY() > 1) {
         BlockState below = world.getBlockState(pos.below());
         if (this.isBadVillageSurface(below)) {
            return false;
         } else {
            BlockState state = world.getBlockState(pos);
            Block block = state.getBlock();
            Material material = state.getMaterial();
            return block == Blocks.AIR || block == Blocks.SNOW || block == Blocks.GRASS || block == Blocks.DEAD_BUSH || material == Material.PLANT || material == Material.REPLACEABLE_PLANT || material == Material.TOP_SNOW || state.getBlock().canSurvive(world, pos);
         }
      } else {
         return false;
      }
   }

   private void spawnVillagers(World world, Random random, BlockPos center, int count) {
      if (!world.isClientSide) {
         for(int i = 0; i < count; ++i) {
            BlockPos pos = this.findVillagerSpawnPos(world, random, center);
            if (pos != null) {
               VillagerEntity villager = new VillagerEntity(world);
               villager.setPos((double)pos.getX() + (double)0.5F, (double)pos.getY(), (double)pos.getZ() + (double)0.5F);
               villager.finalizeSpawn(world.finalizeSpawn(pos), (ILivingEntityData)null);
               world.addFreshEntity(villager);
            }
         }

      }
   }

   private BlockPos findVillagerSpawnPos(World world, Random random, BlockPos center) {
      for(int tries = 0; tries < 32; ++tries) {
         int x = center.getX() + random.nextInt(45) - 22;
         int z = center.getZ() + random.nextInt(45) - 22;
         BlockPos pos = this.findTerrainSurface(world, new BlockPos(x, 0, z));
         if (pos != null && world.isEmptyBlock(pos) && world.isEmptyBlock(pos.above()) && world.getBlockState(pos.below()).isSideSolid(world, pos.below(), Direction.UP)) {
            return pos;
         }
      }

      return null;
   }

   private void fillBlacksmithChests(World world, BlockPos origin, Template template, Rotation rotation) {
      if (!world.isClientSide && world instanceof ServerWorld) {
         BlockPos size = template.func_186259_a();
         int maxX = Math.max(size.getX(), size.getZ()) + 4;
         int maxY = size.getY() + 4;
         int maxZ = Math.max(size.getX(), size.getZ()) + 4;

         for(int x = -2; x <= maxX; ++x) {
            for(int y = -2; y <= maxY; ++y) {
               for(int z = -2; z <= maxZ; ++z) {
                  BlockPos pos = origin.offset(x, y, z);
                  TileEntity te = world.getBlockEntity(pos);
                  if (te instanceof ChestTileEntity) {
                     this.fillChest((ServerWorld)world, (ChestTileEntity)te, world.random);
                  }
               }
            }
         }

      }
   }

   private void fillChest(ServerWorld world, ChestTileEntity chest, Random random) {
      for(int i = 0; i < chest.getContainerSize(); ++i) {
         chest.setItem(i, ItemStack.EMPTY);
      }

      LootTable table = world.func_184146_ak().func_186521_a(LootTableList.field_186423_e);
      LootContext context = (new LootContext.Builder(world)).func_186471_a();
      List<ItemStack> loot = table.func_186462_a(random, context);
      Collections.shuffle(loot, random);

      for(ItemStack stack : loot) {
         this.addRandomStack(chest, stack, random);
      }

      int berries = 2 + random.nextInt(4);
      this.addRandomStack(chest, new ItemStack(SRPItems.itemThornshadeBerry.get(), berries), random);
   }

   private void addRandomStack(IInventory inventory, ItemStack stack, Random random) {
      if (stack != null && !stack.isEmpty()) {
         for(int tries = 0; tries < 80; ++tries) {
            int slot = random.nextInt(inventory.getContainerSize());
            if (inventory.getItem(slot).isEmpty()) {
               inventory.setItem(slot, stack.copy());
               return;
            }
         }

      }
   }

   private static final class VillageStyle {
      final int spreadPercent;
      final int optionalBias;
      final int extraVillagers;
      final int logPileBias;

      VillageStyle(int spreadPercent, int optionalBias, int extraVillagers, int logPileBias) {
         this.spreadPercent = spreadPercent;
         this.optionalBias = optionalBias;
         this.extraVillagers = extraVillagers;
         this.logPileBias = logPileBias;
      }
   }

   private static final class Bounds {
      int minX;
      int maxX;
      int minZ;
      int maxZ;

      private Bounds() {
      }
   }
}
