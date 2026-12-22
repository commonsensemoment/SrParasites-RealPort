package com.example.scapeandrunparasites.util.convert;

import net.minecraft.state.Property;
import net.minecraftforge.registries.ForgeRegistries;
import com.example.scapeandrunparasites.block.BlockBase;
import com.example.scapeandrunparasites.block.BlockInfestedBush;
import com.example.scapeandrunparasites.block.BlockParasiteSpreading;
import com.example.scapeandrunparasites.block.IMetaName;
import com.example.scapeandrunparasites.block.IStagedBlock;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPBeckon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrol;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteBush;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BeckonBlockInfestation {
   private static final Logger INFEST_LOG = LogManager.getLogger("SRP-Infest");
   private static final boolean DEBUG = false;
   public static int blockInfestedCount;
   private static final HashMap<Material, BlockState> conversionCache = new HashMap();
   private static final HashMap<BlockMetaKey, BlockState> customConvertCache;
   private static int customConvertHash;

   public static void beckonInfestation(World worldIn, BlockPos pos, Random rand, int stage, boolean fromVenkrol) {
      if (blockInfestedCount <= SRPConfig.BlockInfestedLimit) {
         if (worldIn.getDifficulty() != Difficulty.PEACEFUL) {
            int pivot = 0;
            int range;
            int rangeY;
            switch (stage) {
               case 1:
                  range = SRPConfigMobs.venkrolRange - 1;
                  rangeY = SRPConfigMobs.venkrolRangeY;
                  break;
               case 2:
                  range = SRPConfigMobs.venkrolsiiRange - 1;
                  rangeY = SRPConfigMobs.venkrolsiiRangeY;
                  break;
               case 3:
               default:
                  range = SRPConfigMobs.venkrolsiiiRange - 1;
                  rangeY = SRPConfigMobs.venkrolsiiiRangeY;
            }

            AxisAlignedBB axisalignedbb = (new AxisAlignedBB((double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), (double)(pos.getX() + 1), (double)(pos.getY() + 1), (double)(pos.getZ() + 1))).inflate((double)range, (double)rangeY, (double)range);
            List<EntityParasiteBase> moblist = worldIn.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb);
            if (fromVenkrol) {
               if (moblist.isEmpty() && stage < 4) {
                  spawnBeckonFromInfestation(worldIn, pos, stage);
                  return;
               }

               if (!moblist.isEmpty() && stage < 4) {
                  int flagV = 0;

                  for(EntityParasiteBase mob : moblist) {
                     if (flagV == 2) {
                        break;
                     }

                     if (mob.hasEffect(SRPPotions.PIVOT_E.get())) {
                        pivot = Math.max(mob.getEffect(SRPPotions.PIVOT_E.get()).getAmplifier() + 1, pivot);
                     }

                     flagV = 0;
                     BlockPos venPos = mob.blockPosition();
                     if (worldIn.getMaxLocalRawBrightness(venPos.above()) < (float)SRPConfigSystems.rsBlockLight / 15.0F) {
                        ++flagV;
                     }

                     if (worldIn.getBrightness(LightType.BLOCK, venPos.above()) < SRPConfigSystems.rsBlockLight) {
                        ++flagV;
                     }
                  }

                  if (flagV < 2) {
                     return;
                  }
               }
            }

            int covertedBlocks = blockConversions(worldIn, pos, rand, stage);
            if (stage >= 4) {
               if (worldIn.getBlockState(pos).getBlock() == SRPBlocks.InfestedStain.get()) {
                  worldIn.setBlock(pos, SRPBlocks.optionalDirt.get());
               } else if (worldIn.getBlockState(pos).getBlock() == SRPBlocks.InfestedRubble.get()) {
                  worldIn.setBlock(pos, SRPBlocks.optionalRub.get());
               }

               if (worldIn.getBlockState(pos.above()).getBlock() == Blocks.AIR || worldIn.getBlockState(pos.above()).getBlock() == SRPBlocks.ParasiteBush.get()) {
                  worldIn.setBlock(pos.above(), SRPBlocks.InfestRemain.get().defaultBlockState());
               }
            } else if (covertedBlocks != 0) {
               blockInfestedCount += covertedBlocks;
               if (SRPConfigSystems.useEvolution) {
                  if (pivot != 0) {
                     SRPSaveData.get(worldIn).setTotalKills(SRPSaveData.getDimId(worldIn), SRPConfigSystems.valueBlock * covertedBlocks * SRPConfigSystems.pivotPointMultiplier * pivot, true, worldIn, true, 53);
                  } else {
                     SRPSaveData.get(worldIn).setTotalKills(SRPSaveData.getDimId(worldIn), SRPConfigSystems.valueBlock * covertedBlocks, true, worldIn, true, 54);
                  }
               }
            }

         }
      }
   }

   private static void generateInfestationFeatures(World worldIn, BlockPos pos, Random rand) {
      spawnGenFeatureInfested(worldIn, pos.above(), rand);
      spawnGenRoofInfested(worldIn, pos.below(), rand);
   }

   public static void spawnGenFeatureInfested(World worldIn, BlockPos pos, Random rand) {
      double bonus = (double)0.0F;
      if (worldIn.getBlockState(pos).getBlock() != Blocks.AIR && worldIn.getBlockState(pos).getMaterial() == Material.WATER) {
         pos = ParasiteEventEntity.getFloor(worldIn, pos, 10);
         bonus = 3.0E-5;
         if (pos == null) {
            return;
         }
      }

      if (rand.nextInt(20) == 0) {
         WorldGenParasiteBush gen = new WorldGenParasiteBush(false, BlockInfestedBush.EnumType.SPINE, 4);
         gen.generate(worldIn, rand, pos);
      }

      if (rand.nextInt(20) == 0) {
         if (rand.nextInt(2) == 0) {
            WorldGenParasiteBush gen = new WorldGenParasiteBush(false, BlockInfestedBush.EnumType.ARC, 2);
            gen.generate(worldIn, rand, pos);
         } else {
            WorldGenParasiteBush gen = new WorldGenParasiteBush(false, BlockInfestedBush.EnumType.GRASS1, 1);
            gen.generate(worldIn, rand, pos);
         }
      }

   }

   public static void spawnGenRoofInfested(World worldIn, BlockPos pos, Random rand) {
      if (worldIn.getBlockState(pos).getBlock() == Blocks.AIR) {
         if (rand.nextInt(5) == 0) {
            worldIn.setBlock(pos, SRPBlocks.InfestedBush.get().defaultBlockState().setValue(BlockInfestedBush.VARIANT, BlockInfestedBush.EnumType.VINE));
            pos = pos.below();
            if (rand.nextInt(4) == 0) {
               if (worldIn.getBlockState(pos).getBlock() != Blocks.AIR) {
                  return;
               }

               worldIn.setBlock(pos, SRPBlocks.InfestedBush.get().defaultBlockState().setValue(BlockInfestedBush.VARIANT, BlockInfestedBush.EnumType.VINE));
               pos = pos.below();
               if (rand.nextInt(3) == 0) {
                  if (worldIn.getBlockState(pos).getBlock() != Blocks.AIR) {
                     return;
                  }

                  worldIn.setBlock(pos, SRPBlocks.InfestedBush.get().defaultBlockState().setValue(BlockInfestedBush.VARIANT, BlockInfestedBush.EnumType.VINE));
               }
            }
         }

      }
   }

   private static void rebuildCustomConvertCacheIfNeeded() {
      String[] list = SRPConfigWorld.infestationConvertBlocks;
      int h = 1;
      if (list != null) {
         for(String s : list) {
            if (s != null) {
               h = 31 * h + s.hashCode();
            }
         }
      }

      if (h != customConvertHash) {
         customConvertHash = h;
         customConvertCache.clear();
         if (list != null) {
            for(String entry : list) {
               if (entry != null) {
                  entry = entry.trim();
                  if (!entry.isEmpty()) {
                     String[] parts = entry.split(";", 2);
                     if (parts.length == 2) {
                        String left = parts[0].trim();
                        String right = parts[1].trim();
                        ParsedState src = parseStateToken(left);
                        ParsedState dst = parseStateToken(right);
                        if (src != null && dst != null && (dst.block != Blocks.AIR || "minecraft:air".equals(right))) {
                           customConvertCache.put(new BlockMetaKey(src.block, src.meta), dst.state);
                        }
                     }
                  }
               }
            }

         }
      }
   }

   private static ParsedState parseStateToken(String token) {
      if (token != null && !token.isEmpty()) {
         String id = token.trim();
         int meta = -1;
         String[] split = id.split(":");
         if (split.length == 3) {
            id = split[0] + ":" + split[1];

            try {
               meta = Integer.parseInt(split[2]);
            } catch (Exception var8) {
               meta = -1;
            }
         }

         ResourceLocation rl;
         try {
            rl = new ResourceLocation(id);
         } catch (Exception var7) {
            return null;
         }

         if (!ForgeRegistries.BLOCKS.containsKey(rl)) {
            return null;
         } else {
            Block b = (Block)ForgeRegistries.BLOCKS.getValue(rl);
            if (b == null) {
               return null;
            } else if (b == Blocks.AIR && !"minecraft:air".equals(id)) {
               return null;
            } else {
               if (meta < 0 && b instanceof FlowingFluidBlock) {
                  meta = 0;
               }

               BlockState st = meta >= 0 ? b.func_176203_a(meta) : b.defaultBlockState();
               return new ParsedState(b, meta, st);
            }
         }
      } else {
         return null;
      }
   }

   private static BlockState getCustomConvertedState(Block lookingBlock, BlockState lookingState, int stage) {
      if (stage >= 4) {
         return null;
      } else {
         rebuildCustomConvertCacheIfNeeded();
         int meta = lookingBlock.getValue(lookingState);
         BlockState dst = (BlockState)customConvertCache.get(new BlockMetaKey(lookingBlock, meta));
         if (dst == null) {
            dst = (BlockState)customConvertCache.get(new BlockMetaKey(lookingBlock, -1));
         }

         return dst == null ? null : createStagedState(dst, stage);
      }
   }

   private static BlockState createStagedState(BlockState baseState, int stage) {
      if (stage < 0) {
         stage = 0;
      }

      if (stage > 5) {
         stage = 5;
      }

      return baseState.getBlock() instanceof IStagedBlock ? ((IStagedBlock)baseState.getBlock()).withStage(baseState, stage) : baseState;
   }

   private static int blockConversions(World worldIn, BlockPos pos, Random rand, int stage) {
      int convertedBlocks = 0;
      if (stage < 0) {
         stage = 0;
      }

      if (stage > 5) {
         stage = 5;
      }

      for(int dir = 0; dir <= 5; ++dir) {
         BlockPos helper = BlockParasiteSpreading.directionToSpread(pos, dir);
         BlockState lookingState = worldIn.getBlockState(helper);
         Block lookingBlock = lookingState.getBlock();
         Material mat = lookingState.getMaterial();
         if (!(lookingBlock instanceof IMetaName) && !isSrpInfestedBlock(lookingBlock)) {
            if (stage < 4 && !isSrpBlock(lookingBlock)) {
               BlockState custom = getCustomConvertedState(lookingBlock, lookingState, stage);
               if (custom != null) {
                  worldIn.setBlock(helper, custom, 3);
                  ++convertedBlocks;
                  generateInfestationFeatures(worldIn, helper, rand);
                  continue;
               }
            }

            if (stage <= 3) {
               if (isCobbleBlock(lookingBlock, lookingState)) {
                  ++convertedBlocks;
                  worldIn.setBlock(helper, createStagedState(SRPBlocks.InfestedCobblestone.get().defaultBlockState(), stage), 3);
                  continue;
               }

               if (isPathBlock(lookingBlock)) {
                  ++convertedBlocks;
                  worldIn.setBlock(helper, createStagedState(SRPBlocks.InfestedSand.get().defaultBlockState(), stage), 3);
                  continue;
               }

               if (isFenceBlock(lookingBlock)) {
                  ++convertedBlocks;
                  worldIn.setBlock(helper, createStagedState(SRPBlocks.InfestedFence.get().defaultBlockState(), stage), 3);
                  continue;
               }

               if (isAnyPlanks(lookingBlock, lookingState)) {
                  ++convertedBlocks;
                  worldIn.setBlock(helper, createStagedState(SRPBlocks.InfestedPlanks.get().defaultBlockState(), stage), 3);
                  continue;
               }

               if (isGlassBlock(lookingBlock, lookingState)) {
                  ++convertedBlocks;
                  worldIn.setBlock(helper, createStagedState(SRPBlocks.InfestedGlass.get().defaultBlockState(), stage), 3);
                  continue;
               }

               if (isGlassPaneBlock(lookingBlock)) {
                  ++convertedBlocks;
                  worldIn.setBlock(helper, createStagedState(SRPBlocks.INFESTED_GLASS_PANE.get().defaultBlockState(), stage), 3);
                  continue;
               }

               if (isFurnaceBlock(lookingBlock)) {
                  ++convertedBlocks;
                  worldIn.setBlock(helper, createStagedState(SRPBlocks.INFESTED_FURNACE.get().defaultBlockState(), stage), 3);
                  continue;
               }

               if (isStoneStairs(lookingBlock, lookingState)) {
                  BlockState dst = createStagedState(SRPBlocks.InfestedStoneStairs.get().defaultBlockState(), stage);
                  BlockState copy = copyCommonProps(lookingState, dst);
                  ++convertedBlocks;
                  worldIn.setBlock(helper, copy, 3);
                  continue;
               }

               if (isWoodStairs(lookingBlock, lookingState)) {
                  BlockState dst = createStagedState(SRPBlocks.InfestedPlanksStairs.get().defaultBlockState(), stage);
                  BlockState copy = copyCommonProps(lookingState, dst);
                  ++convertedBlocks;
                  worldIn.setBlock(helper, copy, 3);
                  continue;
               }

               if (lookingBlock.isWood(worldIn, helper)) {
                  ++convertedBlocks;
                  worldIn.setBlock(helper, createStagedState(SRPBlocks.InfestedTrunk.get().defaultBlockState(), stage), 3);
                  continue;
               }
            }

            if (!ParasiteEventWorld.blockException(worldIn, helper, lookingBlock, lookingState, SRPConfigSystems.blockBList, SRPConfigSystems.blockBListWhite, SRPConfigSystems.rsBlockIMaxH) || stage > 3) {
               if (lookingBlock instanceof BlockBase) {
                  if (lookingBlock != SRPBlocks.BiomeHeart.get() && lookingBlock != SRPBlocks.ColonyHeart.get() && !isSrpInfestedBlock(lookingBlock)) {
                     int lookM = lookingBlock.getValue(lookingState);
                     if (conversionCache.containsKey(mat)) {
                        BlockState newState = createStagedState((BlockState)conversionCache.get(mat), stage);
                        if (stage < 4 || lookM > 1 && stage != 5) {
                           if (lookM < stage && stage < 4) {
                              worldIn.setBlock(helper, newState, 3);
                              ++convertedBlocks;
                              generateInfestationFeatures(worldIn, helper, rand);
                           }
                        } else {
                           worldIn.setBlock(helper, newState, 3);
                           worldIn.func_175654_a(helper, newState.getBlock(), 40, 5);
                        }
                     }
                  }
               } else if (stage < 4 && conversionCache.containsKey(mat) && !isSrpBlock(lookingBlock)) {
                  BlockState infestedState = createStagedState((BlockState)conversionCache.get(mat), stage);
                  worldIn.setBlock(helper, infestedState, 3);
                  ++convertedBlocks;
                  generateInfestationFeatures(worldIn, helper, rand);
               }
            }
         }
      }

      return convertedBlocks;
   }

   private static void spawnBeckonFromInfestation(World worldIn, BlockPos pos, int stage) {
      if (worldIn.random.nextDouble() < SRPConfigSystems.rsVenkrolEmpty && stage != 1 && (worldIn.getBlockState(pos.above()).getBlock() == Blocks.AIR || worldIn.getBlockState(pos.above()).getBlock() instanceof BushBlock)) {
         if (worldIn.getMaxLocalRawBrightness(pos.above()) > 0.46666667F || worldIn.getBrightness(LightType.BLOCK, pos.above()) > 7) {
            return;
         }

         List<Entity> serverList = worldIn.field_72996_f;
         int count = 0;

         for(Entity entity : serverList) {
            if (entity instanceof EntityPBeckon) {
               ++count;
               if (count > SRPConfig.nexusVenkrolCap || getDistanceSq(pos, entity) < (double)(SRPConfig.nexusVenkrolDis * SRPConfig.nexusVenkrolDis)) {
                  return;
               }
            }
         }

         EntityVenkrol out = new EntityVenkrol(worldIn);
         out.moveTo((double)pos.getX() + (double)0.5F, (double)(pos.getY() + 1), (double)pos.getZ() + (double)0.5F, 0.0F, 0.0F);
         worldIn.addFreshEntity(out);
         out.cannotDespawn(true);
      }

   }

   private static double getDistanceSq(BlockPos pos, Entity entityIn) {
      double d0 = (double)pos.getX() - entityIn.getX();
      double d1 = (double)pos.getY() - entityIn.getY();
      double d2 = (double)pos.getZ() - entityIn.getZ();
      return d0 * d0 + d1 * d1 + d2 * d2;
   }

   private static boolean isSrpInfestedBlock(Block b) {
      ResourceLocation rl = b.getRegistryName();
      if (rl == null) {
         return false;
      } else if (!"srparasites".equals(rl.getNamespace())) {
         return false;
      } else {
         String path = rl.getPath().toLowerCase(Locale.ROOT);
         return path.contains("infest");
      }
   }

   private static boolean isSrpBlock(Block b) {
      ResourceLocation rl = b.getRegistryName();
      return rl != null && "srparasites".equals(rl.getNamespace());
   }

   private static boolean isPathBlock(Block b) {
      if (b != Blocks.field_185774_da && !(b instanceof BlockGrassPath)) {
         ResourceLocation rl = b.getRegistryName();
         if (rl == null) {
            return false;
         } else {
            String path = rl.getPath().toLowerCase(Locale.ROOT);
            return path.contains("path");
         }
      } else {
         return true;
      }
   }

   private static boolean isFenceBlock(Block b) {
      if (b instanceof FenceBlock) {
         return true;
      } else if (b instanceof BlockFenceGate) {
         return false;
      } else {
         ResourceLocation rl = b.getRegistryName();
         if (rl == null) {
            return false;
         } else {
            String path = rl.getPath().toLowerCase(Locale.ROOT);
            return path.contains("fence") && !path.contains("gate");
         }
      }
   }

   private static boolean isAnyPlanks(Block b, BlockState s) {
      if (b instanceof BlockPlanks) {
         return true;
      } else {
         ResourceLocation rl = b.getRegistryName();
         if (rl == null) {
            return false;
         } else {
            String path = rl.getPath().toLowerCase(Locale.ROOT);
            return path.contains("planks") || path.endsWith("_plank") || path.contains("wood_plank");
         }
      }
   }

   private static boolean isGlassBlock(Block b, BlockState s) {
      if (b instanceof GlassBlock) {
         return true;
      } else if (s.getMaterial() == Material.GLASS && !(b instanceof PaneBlock)) {
         return true;
      } else {
         ResourceLocation rl = b.getRegistryName();
         if (rl == null) {
            return false;
         } else {
            String path = rl.getPath().toLowerCase(Locale.ROOT);
            return path.contains("glass") && !path.contains("pane");
         }
      }
   }

   private static boolean isGlassPaneBlock(Block b) {
      if (b instanceof PaneBlock) {
         return true;
      } else {
         ResourceLocation rl = b.getRegistryName();
         if (rl == null) {
            return false;
         } else {
            String path = rl.getPath().toLowerCase(Locale.ROOT);
            return path.contains("pane");
         }
      }
   }

   private static boolean isFurnaceBlock(Block b) {
      return b == Blocks.FURNACE || b == Blocks.field_150470_am || b instanceof BlockFurnace;
   }

   private static boolean isStoneStairs(Block b, BlockState s) {
      if (b instanceof StairsBlock && s.getMaterial() == Material.STONE) {
         return true;
      } else {
         ResourceLocation rl = b.getRegistryName();
         if (rl == null) {
            return false;
         } else {
            String path = rl.getPath().toLowerCase(Locale.ROOT);
            return path.contains("stairs") && (path.contains("stone") || path.contains("brick") || path.contains("sandstone"));
         }
      }
   }

   private static boolean isWoodStairs(Block b, BlockState s) {
      if (b instanceof StairsBlock && s.getMaterial() == Material.WOOD) {
         return true;
      } else {
         ResourceLocation rl = b.getRegistryName();
         if (rl == null) {
            return false;
         } else {
            String path = rl.getPath().toLowerCase(Locale.ROOT);
            return path.contains("stairs") && (path.contains("oak") || path.contains("spruce") || path.contains("birch") || path.contains("jungle") || path.contains("acacia") || path.contains("dark_oak") || path.contains("wood"));
         }
      }
   }

   private static BlockState copyCommonProps(BlockState from, BlockState to) {
      BlockState out = to;

      for(Property<?> propTo : to.getProperties()) {
         if (from.getProperties().contains(propTo)) {
            try {
               Object val = from.getValue(propTo);
               if (val != null && propTo.func_177700_c().contains(val)) {
                  out = out.setValue(propTo, (Comparable)val);
               }
            } catch (Exception var7) {
            }
         }
      }

      return out;
   }

   private static boolean isCobbleBlock(Block b, BlockState s) {
      if (b == Blocks.COBBLESTONE) {
         return true;
      } else {
         try {
            if (b == Blocks.MOSSY_COBBLESTONE) {
               return true;
            }
         } catch (NoSuchFieldError var4) {
         }

         ResourceLocation rl = b.getRegistryName();
         if (rl == null) {
            return false;
         } else {
            String path = rl.getPath().toLowerCase(Locale.ROOT);
            return path.contains("cobblestone") && !path.contains("wall") && !path.contains("stairs");
         }
      }
   }

   static {
      conversionCache.put(Material.DIRT, SRPBlocks.InfestedStain.get().defaultBlockState());
      conversionCache.put(Material.GRASS, SRPBlocks.InfestedStain.get().defaultBlockState());
      conversionCache.put(Material.SAND, SRPBlocks.InfestedSand.get().defaultBlockState());
      conversionCache.put(Material.STONE, SRPBlocks.InfestedRubble.get().defaultBlockState());
      customConvertCache = new HashMap();
      customConvertHash = 0;
   }

   private static class BlockMetaKey {
      private final Block block;
      private final int meta;

      private BlockMetaKey(Block block, int meta) {
         this.block = block;
         this.meta = meta;
      }

      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else if (!(obj instanceof BlockMetaKey)) {
            return false;
         } else {
            BlockMetaKey other = (BlockMetaKey)obj;
            return this.block == other.block && this.meta == other.meta;
         }
      }

      public int hashCode() {
         return System.identityHashCode(this.block) * 31 + this.meta;
      }
   }

   private static class ParsedState {
      private final Block block;
      private final int meta;
      private final BlockState state;

      private ParsedState(Block block, int meta, BlockState state) {
         this.block = block;
         this.meta = meta;
         this.state = state;
      }
   }
}
