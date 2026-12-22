package com.example.scapeandrunparasites.world.biome;

import net.minecraft.state.Property;
import com.example.scapeandrunparasites.block.BlockParasiteRubble;
import com.example.scapeandrunparasites.block.BlockParasiteStain;
import com.example.scapeandrunparasites.block.IMetaName;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public abstract class BiomeParasiteBase extends Biome {
   protected WorldGenAbstractTree tree;

   public BiomeParasiteBase(Biome.BiomeProperties properties) {
      super(properties);
   }

   public void setBlocks() {
      String[] blockList = this.getDirt().split(":");
      Block one = Block.byName(blockList[0] + ":" + blockList[1]);
      this.field_76752_A = one.func_176203_a(Integer.parseInt(blockList[2]));
      blockList = this.getStone().split(":");
      one = Block.byName(blockList[0] + ":" + blockList[1]);
      this.field_76753_B = one.func_176203_a(Integer.parseInt(blockList[2]));
      this.field_76760_I = new BiomeParasiteDecorator(this);
   }

   public void mobListClear() {
      this.field_76762_K.clear();
      this.field_76761_J.clear();
      this.field_76755_L.clear();
      this.field_82914_M.clear();
   }

   public abstract float getRedValue();

   public abstract float getGreenValue();

   public abstract float getBlueValue();

   public abstract String[] getBlockList();

   public abstract String getDirt();

   public abstract String getGravel();

   public abstract String getSand();

   public abstract String getLog();

   public abstract String getStone();

   public abstract String getCobblestone();

   public abstract String getSandstone();

   public abstract String getLeaves();

   public abstract String getLeavesG();

   public abstract String getPlank();

   public abstract String getBush();

   public abstract void spawnGenFeatureParasite(World var1, BlockPos var2, Random var3);

   public abstract void spawnGenRoofParasite(World var1, BlockPos var2, Random var3);

   public int convertBlock(BlockPos helper, World worldIn, Random rand) {
      BlockState lookingState = worldIn.getBlockState(helper);
      Material mat = lookingState.getMaterial();
      Block lookingBlock = lookingState.getBlock();
      if (lookingBlock instanceof IMetaName) {
         return 0;
      } else if (mat != Material.AIR && mat != Material.WATER && mat != Material.LAVA) {
         ResourceLocation rl = lookingBlock.getRegistryName();
         if (rl == null) {
            return 0;
         } else {
            String lookingName = rl.toString();
            int currentMeta = lookingBlock.getValue(lookingState);
            String[] blockList = this.getBlockList();
            if (transformBlockList(helper, worldIn, lookingName, currentMeta, blockList)) {
               return 1;
            } else if (ParasiteEventWorld.blockException(worldIn, helper, lookingBlock, lookingState, SRPConfigWorld.blockBBiomeList, SRPConfigWorld.blockBBiomeListWhite, SRPConfigWorld.biomeBlockIMaxH)) {
               return 0;
            } else if (transformBlockList(helper, worldIn, lookingName, currentMeta, blockList)) {
               return 1;
            } else if (!lookingBlock.isWood(worldIn, helper) && lookingBlock != SRPBlocks.InfestedTrunk.get()) {
               if (lookingBlock.isLeaves(lookingState, worldIn, helper)) {
                  blockList = this.getLeaves().split(":");
                  Block one = Block.byName(blockList[0] + ":" + blockList[1]);
                  worldIn.setBlock(helper, one.func_176203_a(Integer.parseInt(blockList[2])));
                  if (rand.nextInt(100) < 30) {
                     BlockPos below = helper.below();
                     if (worldIn.isEmptyBlock(below)) {
                        blockList = this.getLeavesG().split(":");
                        one = Block.byName(blockList[0] + ":" + blockList[1]);
                        BlockState growth = setFacingIfPresent(one.func_176203_a(Integer.parseInt(blockList[2])), Direction.DOWN);
                        worldIn.setBlock(below, growth, 2);
                     }
                  }

                  return 1;
               } else {
                  if (lookingBlock == SRPBlocks.InfestedStain.get()) {
                     blockList = this.getDirt().split(":");
                     Block one = Block.byName(blockList[0] + ":" + blockList[1]);
                     worldIn.setBlock(helper, one.func_176203_a(Integer.parseInt(blockList[2])));
                     this.spawnGenFeatureParasite(worldIn, helper.above(), rand);
                     this.spawnGenRoofParasite(worldIn, helper.below(), rand);
                  }

                  if (mat != Material.DIRT && mat != Material.GRASS) {
                     if (lookingBlock instanceof FallingBlock) {
                        blockList = this.getSand().split(":");
                        Block one = Block.byName(blockList[0] + ":" + blockList[1]);
                        worldIn.setBlock(helper, one.func_176203_a(Integer.parseInt(blockList[2])));
                        this.spawnGenFeatureParasite(worldIn, helper.above(), rand);
                        this.spawnGenRoofParasite(worldIn, helper.below(), rand);
                        return 1;
                     } else if (lookingBlock instanceof BlockSandStone) {
                        blockList = this.getSandstone().split(":");
                        Block one = Block.byName(blockList[0] + ":" + blockList[1]);
                        worldIn.setBlock(helper, one.func_176203_a(Integer.parseInt(blockList[2])));
                        this.spawnGenFeatureParasite(worldIn, helper.above(), rand);
                        this.spawnGenRoofParasite(worldIn, helper.below(), rand);
                        return 1;
                     } else if (lookingBlock != Blocks.GRAVEL && mat != Material.SAND) {
                        if (lookingBlock == Blocks.COBBLESTONE) {
                           blockList = this.getCobblestone().split(":");
                           Block one = Block.byName(blockList[0] + ":" + blockList[1]);
                           worldIn.setBlock(helper, one.func_176203_a(Integer.parseInt(blockList[2])));
                           this.spawnGenFeatureParasite(worldIn, helper.above(), rand);
                           this.spawnGenRoofParasite(worldIn, helper.below(), rand);
                           return 1;
                        } else if (mat == Material.STONE) {
                           if (lookingBlock != SRPBlocks.BiomeHeart.get() && lookingBlock != SRPBlocks.ColonyHeart.get()) {
                              if (lookingBlock == Blocks.OBSIDIAN) {
                                 worldIn.setBlock(helper, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.OBSIDIAN));
                              } else if (lookingBlock.getRegistryName().toString().contains("brick")) {
                                 worldIn.setBlock(helper, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BRICKS));
                              } else {
                                 blockList = this.getStone().split(":");
                                 Block one = Block.byName(blockList[0] + ":" + blockList[1]);
                                 worldIn.setBlock(helper, one.func_176203_a(Integer.parseInt(blockList[2])));
                              }

                              this.spawnGenFeatureParasite(worldIn, helper.above(), rand);
                              this.spawnGenRoofParasite(worldIn, helper.below(), rand);
                              return 1;
                           } else {
                              return 0;
                           }
                        } else if (mat == Material.PLANT) {
                           worldIn.setBlock(helper, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH));
                           return 1;
                        } else if (mat != Material.ICE && mat != Material.field_151598_x) {
                           if (mat == Material.METAL) {
                              worldIn.setBlock(helper, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.METAL));
                              return 1;
                           } else if (mat == Material.WOOD && lookingBlock != SRPBlocks.InfestedTrunk.get()) {
                              if (lookingBlock.getRegistryName().toString().contains("mushroom")) {
                                 worldIn.setBlock(helper, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.FUNGUS));
                              } else {
                                 worldIn.setBlock(helper, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.WOOD));
                              }

                              return 1;
                           } else {
                              return 0;
                           }
                        } else {
                           worldIn.setBlock(helper, SRPBlocks.BloodyIce.get().defaultBlockState());
                           return 1;
                        }
                     } else {
                        blockList = this.getGravel().split(":");
                        Block one = Block.byName(blockList[0] + ":" + blockList[1]);
                        worldIn.setBlock(helper, one.func_176203_a(Integer.parseInt(blockList[2])));
                        this.spawnGenFeatureParasite(worldIn, helper.above(), rand);
                        this.spawnGenRoofParasite(worldIn, helper.below(), rand);
                        return 1;
                     }
                  } else {
                     blockList = this.getDirt().split(":");
                     Block one = Block.byName(blockList[0] + ":" + blockList[1]);
                     worldIn.setBlock(helper, one.func_176203_a(Integer.parseInt(blockList[2])));
                     this.spawnGenFeatureParasite(worldIn, helper.above(), rand);
                     this.spawnGenRoofParasite(worldIn, helper.below(), rand);
                     return 1;
                  }
               }
            } else {
               blockList = this.getLog().split(":");
               Block one = Block.byName(blockList[0] + ":" + blockList[1]);
               worldIn.setBlock(helper, one.func_176203_a(Integer.parseInt(blockList[2])));
               return 1;
            }
         }
      } else {
         return 0;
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

   public static boolean transformBlockList(BlockPos helper, World worldIn, String name, int meta, String[] rules) {
      if (rules != null && rules.length != 0) {
         for(String rule : rules) {
            String[] parts = rule.split(";");
            if (parts.length == 2) {
               String[] src = parts[0].split(":");
               if (src.length == 3) {
                  String[] dst = parts[1].split(":");
                  if (dst.length == 3) {
                     String[] nm = name.split(":");
                     if (nm.length == 2) {
                        if ("minecraft:glass".equals(name)) {
                           System.out.println("[SRP] transformBlockList evaluating GLASS: rule=" + rule + " meta=" + meta);
                        }

                        if (nm[0].equals(src[0]) && nm[1].equals(src[1]) && meta == Integer.parseInt(src[2])) {
                           Block putting = Block.byName(dst[0] + ":" + dst[1]);
                           if (putting != null) {
                              int dstMeta = Integer.parseInt(dst[2]);
                              worldIn.setBlock(helper, putting.func_176203_a(dstMeta), 3);
                              return true;
                           }
                        }
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }
}
