package com.example.scapeandrunparasites.item;

import net.minecraft.state.Property;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.block.BlockThornshade;
import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.IGrowable;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.registries.ForgeRegistries;

public class ItemInfestedBonemeal extends Item {
   private static final ResourceLocation RL_INFESTEDBUSH = new ResourceLocation("srparasites", "infestedbush");
   private static final ResourceLocation RL_PARASITEBUSH = new ResourceLocation("srparasites", "parasitebush");
   private static final ResourceLocation RL_TRESSES = new ResourceLocation("srparasites", "tresses_hair");
   private static final ResourceLocation RL_HIRSUTE = new ResourceLocation("srparasites", "hirsute_hair");
   private static final ResourceLocation RL_LIPOMA = new ResourceLocation("srparasites", "lipoma_mass");
   private static final ResourceLocation RL_INFESTED_STAIN = new ResourceLocation("srparasites", "infestedstain");
   private static final ResourceLocation RL_INFESTED_SAND = new ResourceLocation("srparasites", "infestedsand");
   private static final ResourceLocation RL_INFESTED_TRUNK = new ResourceLocation("srparasites", "infestedtrunk");
   private static final ResourceLocation RL_INFESTED_PLANKS = new ResourceLocation("srparasites", "infested_planks");
   private static final ResourceLocation RL_INFESTED_LEAVES = new ResourceLocation("srparasites", "infested_leaves");
   private static final ResourceLocation RL_INFESTED_STONEBRICK = new ResourceLocation("srparasites", "infested_stone_bricks");
   private static final ResourceLocation RL_INFESTED_WALL = new ResourceLocation("srparasites", "infestedrubble_wall");
   private static final ResourceLocation RL_INFESTED_FENCE = new ResourceLocation("srparasites", "infested_fence");
   private static final ResourceLocation RL_INFESTED_GLASS = new ResourceLocation("srparasites", "infested_glass");
   private static final ResourceLocation RL_INFESTED_GLASS_PANE = new ResourceLocation("srparasites", "infested_glass_pane");
   private static final ResourceLocation RL_INFESTED_RUBBLE = new ResourceLocation("srparasites", "infestedrubble");
   private static final ResourceLocation RL_INFESTED_COBBLE = new ResourceLocation("srparasites", "infested_cobblestone");
   private static final ResourceLocation RL_INFESTED_PLANKS_STAIRS = new ResourceLocation("srparasites", "infested_planks_stairs");
   private static final ResourceLocation RL_INFESTED_STONE_STAIRS = new ResourceLocation("srparasites", "infested_stone_stairs");
   private static final ResourceLocation RL_INFESTED_SANDSTONE_STAIRS = new ResourceLocation("srparasites", "infested_sandstone_stairs");
   private static final ResourceLocation RL_INFESTED_REMAIN = new ResourceLocation("srparasites", "infestedremain");
   private static final ResourceLocation RL_INF_SS = new ResourceLocation("srparasites", "inf_ss");
   private static final ResourceLocation RL_INF_SS_CHISELED = new ResourceLocation("srparasites", "inf_ss_chiseled");
   private static final ResourceLocation RL_PARASITE_RUBBLE = new ResourceLocation("srparasites", "parasiterubble");
   private static final ResourceLocation RL_INFESTED_ORE = new ResourceLocation("srparasites", "infestedore");
   private static final int RADIUS = 3;
   private static final int SAFE_SET_FLAGS = 18;

   public ItemInfestedBonemeal(String name) {
      this.setRegistryName("srparasites", name);
      this.stacksTo("srparasites." + name);
      this;
   }

   public static boolean boneMealEffect(World world, BlockPos pos, Direction facing) {
      boolean any = false;
      Random r = world.random;
      int r2 = 9;

      for(int dx = -3; dx <= 3; ++dx) {
         for(int dy = -3; dy <= 3; ++dy) {
            for(int dz = -3; dz <= 3; ++dz) {
               if (dx * dx + dy * dy + dz * dz <= r2) {
                  BlockPos p = pos.offset(dx, dy, dz);
                  if (world.getBlockEntity(p) == null && !isLiquid(world, p)) {
                     BlockState s = world.getBlockState(p);
                     Block b = s.getBlock();
                     if (!hasPendingTick(world, p, b) && b != Blocks.AIR) {
                        ResourceLocation key = (ResourceLocation)Block.field_149771_c.func_177774_c(b);
                        String domain = key.getNamespace();
                        String path = key.getPath();
                        boolean converted = false;
                        if (b == Blocks.field_150439_ay) {
                           world.setBlock(p, Blocks.field_150450_ax.defaultBlockState(), 18);
                           ((ServerWorld)world).enqueueWork(() -> setBlockMeta(world, p, RL_INFESTED_ORE, 6));
                           smoke(world, p);
                           any = true;
                        } else {
                           Integer oreMeta = oreMetaFor(b, path);
                           if (oreMeta != null) {
                              converted = setBlockMeta(world, p, RL_INFESTED_ORE, oreMeta);
                           }

                           if (!converted && (isFlower(b, path) || isVine(b, path) || isCrop(b, path))) {
                              converted = setAir(world, p);
                           }

                           if (!converted) {
                              if (isGrassPath(b, path)) {
                                 converted = setBlock(world, p, RL_INFESTED_SAND);
                              } else if (b != Blocks.COBBLESTONE && !path.contains("cobblestone")) {
                                 if (b != Blocks.field_150458_ak && !path.contains("farmland")) {
                                    if (isWool(b, path)) {
                                       converted = setBlockMeta(world, p, RL_PARASITE_RUBBLE, 8);
                                    } else if (b != Blocks.SANDSTONE && !path.contains("sandstone")) {
                                       if (isSandstoneStairs(b, path)) {
                                          converted = setStairs(world, p, s, RL_INFESTED_SANDSTONE_STAIRS);
                                       } else if (isWoodStairs(b, s, path)) {
                                          converted = setStairs(world, p, s, RL_INFESTED_PLANKS_STAIRS);
                                       } else if (isStoneStairs(b, s, path)) {
                                          converted = setStairs(world, p, s, RL_INFESTED_STONE_STAIRS);
                                       } else if (b != Blocks.STONE && !path.equals("stone")) {
                                          if (b != Blocks.DIRT && !path.contains("dirt")) {
                                             if (b == Blocks.GRASS_BLOCK) {
                                                converted = setBlock(world, p, RL_INFESTED_STAIN);
                                             } else if (b == Blocks.SAND) {
                                                converted = setBlock(world, p, RL_INFESTED_SAND);
                                             } else if (isAnyLog(b, path)) {
                                                converted = setBlock(world, p, RL_INFESTED_TRUNK);
                                             } else if (isAnyPlanks(b, path)) {
                                                converted = setBlock(world, p, RL_INFESTED_PLANKS);
                                             } else if (isAnyLeaves(b, path)) {
                                                converted = setBlock(world, p, RL_INFESTED_LEAVES);
                                             } else if (isAnyStoneBrick(b, path)) {
                                                converted = setBlock(world, p, RL_INFESTED_STONEBRICK);
                                             } else if (isAnyWall(b, path)) {
                                                converted = setBlock(world, p, RL_INFESTED_WALL);
                                             } else if (isAnyFence(b, path)) {
                                                converted = setBlock(world, p, RL_INFESTED_FENCE);
                                             } else if (isAnyGlassPane(b, path)) {
                                                converted = setBlock(world, p, RL_INFESTED_GLASS_PANE);
                                             } else if (isAnyGlassBlock(b, path)) {
                                                converted = setBlock(world, p, RL_INFESTED_GLASS);
                                             } else if (!(b instanceof BlockCarpet) && !path.contains("carpet")) {
                                                if (b == Blocks.CLAY || path.contains("clay")) {
                                                   converted = setBlock(world, p, RL_INFESTED_SAND);
                                                }
                                             } else {
                                                converted = setBlock(world, p, RL_INFESTED_REMAIN);
                                             }
                                          } else {
                                             converted = setBlock(world, p, RL_INFESTED_STAIN);
                                          }
                                       } else {
                                          converted = setBlock(world, p, RL_INFESTED_RUBBLE);
                                       }
                                    } else if (isChiseledSandstone(s, b, path)) {
                                       converted = setBlock(world, p, RL_INF_SS_CHISELED);
                                    } else {
                                       converted = setBlock(world, p, RL_INF_SS);
                                    }
                                 } else {
                                    converted = setBlock(world, p, RL_INFESTED_SAND);
                                 }
                              } else {
                                 converted = setBlock(world, p, RL_INFESTED_COBBLE);
                              }
                           }

                           if (converted) {
                              smoke(world, p);
                              any = true;
                           }

                           s = world.getBlockState(p);
                           b = s.getBlock();
                           key = (ResourceLocation)Block.field_149771_c.func_177774_c(b);
                           domain = key.getNamespace();
                           path = key.getPath();
                           if ("srparasites".equals(domain)) {
                              if (path.startsWith("infested") && !path.equals("infestedsand")) {
                                 BlockPos up = p.above();
                                 BlockState grow = pickInfestedPlant(r);
                                 if (grow != null && canPlaceClean(world, up, grow) && world.setBlock(up, grow, 18)) {
                                    smoke(world, up);
                                    any = true;
                                 }
                              }

                              if (path.startsWith("harleskinn") || path.startsWith("poland_skin_block")) {
                                 if (facing == Direction.DOWN) {
                                    BlockPos under = p.below();
                                    BlockState lip = stateOf(RL_LIPOMA, 0);
                                    if (lip != null && canPlaceClean(world, under, lip) && world.setBlock(under, lip, 18)) {
                                       smoke(world, under);
                                       any = true;
                                    }
                                 } else {
                                    BlockPos up = p.above();
                                    BlockState hair = r.nextBoolean() ? stateOf(RL_TRESSES, 0) : stateOf(RL_HIRSUTE, 0);
                                    if (hair != null && canPlaceClean(world, up, hair) && world.setBlock(up, hair, 18)) {
                                       smoke(world, up);
                                       any = true;
                                    }
                                 }
                              }
                           }

                           if (!any) {
                              BlockState above = world.getBlockState(p.above());
                              Block ab = above.getBlock();
                              ResourceLocation ak = (ResourceLocation)Block.field_149771_c.func_177774_c(ab);
                              String ad = ak == null ? "" : ak.getNamespace();
                              String ap = ak == null ? "" : ak.getPath();
                              if ("srparasites".equals(ad) && (ap.startsWith("harleskinn") || ap.startsWith("poland_skin_block"))) {
                                 BlockState lip = stateOf(RL_LIPOMA, 0);
                                 if (lip != null && canPlaceClean(world, p, lip) && world.setBlock(p, lip, 18)) {
                                    smoke(world, p);
                                    any = true;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return any;
   }

   public ActionResultType useOn(PlayerEntity player, World world, BlockPos pos, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      ItemStack stack = player.getItemInHand(hand);
      if (world.isClientSide) {
         return ActionResultType.SUCCESS;
      } else {
         BlockState clickedState = world.getBlockState(pos);
         Block clickedBlock = clickedState.getBlock();
         if (clickedBlock instanceof BlockThornshade) {
            BlockThornshade thorn = (BlockThornshade)clickedBlock;
            int hook = ForgeEventFactory.onApplyBonemeal(player, world, pos, clickedState, stack, hand);
            if (hook > 0) {
               spawnSaplingUseParticles(world, pos, world.random);
               if (!player.abilities.instabuild) {
                  stack.shrink(1);
               }

               return ActionResultType.SUCCESS;
            } else if (hook < 0) {
               return ActionResultType.PASS;
            } else if (thorn.func_176473_a(world, pos, clickedState, false)) {
               thorn.performBonemeal(world, world.random, pos, clickedState);
               spawnSaplingUseParticles(world, pos, world.random);
               if (!player.abilities.instabuild) {
                  stack.shrink(1);
               }

               return ActionResultType.SUCCESS;
            } else {
               return ActionResultType.PASS;
            }
         } else if (clickedBlock == SRPBlocks.ParasiteSapling.get()) {
            int hook = ForgeEventFactory.onApplyBonemeal(player, world, pos, clickedState, stack, hand);
            if (hook > 0) {
               spawnSaplingUseParticles(world, pos, world.random);
               if (!player.abilities.instabuild) {
                  stack.shrink(1);
               }

               return ActionResultType.SUCCESS;
            } else if (hook < 0) {
               return ActionResultType.PASS;
            } else {
               if (clickedBlock instanceof IGrowable) {
                  IGrowable growable = (IGrowable)clickedBlock;
                  if (growable.func_176473_a(world, pos, clickedState, world.isClientSide)) {
                     if (!world.isClientSide) {
                        if (growable.isBonemealSuccess(world, world.random, pos, clickedState)) {
                           growable.performBonemeal(world, world.random, pos, clickedState);
                           spawnSaplingUseParticles(world, pos, world.random);
                        }

                        if (!player.abilities.instabuild) {
                           stack.shrink(1);
                        }
                     }

                     return ActionResultType.SUCCESS;
                  }
               }

               return ActionResultType.PASS;
            }
         } else {
            boolean any = boneMealEffect(world, pos, facing);
            if (any && !player.abilities.instabuild) {
               stack.shrink(1);
            }

            return any ? ActionResultType.SUCCESS : ActionResultType.PASS;
         }
      }
   }

   private static void spawnSaplingUseParticles(World world, BlockPos pos, Random rand) {
      if (!world.isClientSide) {
         ServerWorld ws = (ServerWorld)world;
         double x = (double)pos.getX() + (double)0.5F;
         double y = (double)pos.getY() + 0.6;
         double z = (double)pos.getZ() + (double)0.5F;

         for(int i = 0; i < 4; ++i) {
            double ox = (rand.nextDouble() - (double)0.5F) * 0.4;
            double oy = rand.nextDouble() * 0.2 + 0.05;
            double oz = (rand.nextDouble() - (double)0.5F) * 0.4;
            ws.sendParticles(ParticleTypes.SMOKE_LARGE, x + ox, y, z + oz, 1, (double)0.0F, 0.02, (double)0.0F, (double)0.0F, new int[0]);
         }

         for(int i = 0; i < 6; ++i) {
            double ox = (rand.nextDouble() - (double)0.5F) * 0.6;
            double oy = rand.nextDouble() * 0.3 + 0.1;
            double oz = (rand.nextDouble() - (double)0.5F) * 0.6;
            ws.sendParticles(ParticleTypes.VILLAGER_HAPPY, x + ox, y, z + oz, 1, (double)0.0F, 0.02, (double)0.0F, (double)0.0F, new int[0]);
         }

      }
   }

   private static boolean isAnyLog(Block b, String path) {
      return b instanceof RotatedPillarBlock || path.contains("log");
   }

   private static boolean isAnyPlanks(Block b, String path) {
      return b instanceof BlockPlanks || path.contains("plank");
   }

   private static boolean isAnyLeaves(Block b, String path) {
      return b instanceof LeavesBlock || path.contains("leaves") || path.contains("leaf");
   }

   private static boolean isAnyStoneBrick(Block b, String path) {
      return path.contains("stonebrick") || path.contains("stone_brick");
   }

   private static boolean isAnyWall(Block b, String path) {
      return b instanceof BlockWall || path.endsWith("_wall") || path.contains("wall");
   }

   private static boolean isAnyFence(Block b, String path) {
      return b instanceof FenceBlock || path.endsWith("_fence") || path.contains("fence");
   }

   private static boolean isAnyGlassBlock(Block b, String path) {
      return b instanceof GlassBlock && !(b instanceof PaneBlock) || path.contains("glass") && !path.contains("pane");
   }

   private static boolean isAnyGlassPane(Block b, String path) {
      return b instanceof PaneBlock || path.contains("pane");
   }

   private static boolean isSandstoneStairs(Block b, String path) {
      return b instanceof StairsBlock && path.contains("sandstone") && path.contains("stairs");
   }

   private static boolean isWoodStairs(Block b, BlockState s, String path) {
      return b instanceof StairsBlock && s.getMaterial() == Material.WOOD;
   }

   private static boolean isStoneStairs(Block b, BlockState s, String path) {
      if (!(b instanceof StairsBlock)) {
         return false;
      } else if (isSandstoneStairs(b, path)) {
         return false;
      } else {
         return s.getMaterial() == Material.STONE;
      }
   }

   private static boolean isChiseledSandstone(BlockState s, Block b, String path) {
      if (b == Blocks.SANDSTONE && s.func_177228_b().containsKey(BlockSandStone.field_176297_a)) {
         return s.getValue(BlockSandStone.field_176297_a) == EnumType.CHISELED;
      } else {
         return path.contains("chiseled") && path.contains("sandstone");
      }
   }

   private static boolean isFlower(Block b, String path) {
      return b instanceof FlowerBlock || b instanceof BlockDoublePlant || path.contains("flower");
   }

   private static boolean isVine(Block b, String path) {
      return b instanceof VineBlock || path.contains("vine");
   }

   private static boolean isCrop(Block b, String path) {
      return b instanceof CropsBlock || b instanceof BlockStem || b instanceof SugarCaneBlock || path.contains("wart");
   }

   private static boolean isGrassPath(Block b, String path) {
      return b == Blocks.field_185774_da || path.contains("grass_path") || path.endsWith("_path");
   }

   private static boolean isWool(Block b, String path) {
      return b == Blocks.field_150325_L || path.contains("wool");
   }

   private static Integer oreMetaFor(Block b, String path) {
      if (b == Blocks.field_150365_q) {
         return 0;
      } else if (b == Blocks.field_150482_ag) {
         return 1;
      } else if (b == Blocks.field_150412_bA) {
         return 2;
      } else if (b == Blocks.field_150352_o) {
         return 3;
      } else if (b == Blocks.field_150366_p) {
         return 4;
      } else if (b == Blocks.field_150369_x) {
         return 5;
      } else if (b == Blocks.field_150450_ax) {
         return 6;
      } else {
         return path != null && path.contains("ore") ? 7 : null;
      }
   }

   private static boolean setAir(World w, BlockPos p) {
      return w.setBlock(p, Blocks.AIR.defaultBlockState(), 18);
   }

   private static boolean setBlock(World w, BlockPos p, ResourceLocation rl) {
      BlockState st = stateOf(rl, 0);
      return st != null && w.setBlock(p, st, 18);
   }

   private static boolean setBlockMeta(World w, BlockPos p, ResourceLocation rl, int meta) {
      BlockState st = stateOf(rl, meta);
      return st != null && w.setBlock(p, st, 18);
   }

   private static boolean hasPendingTick(World world, BlockPos p, Block b) {
      return world instanceof ServerWorld && ((ServerWorld)world).func_175691_a(p, b);
   }

   private static boolean setStairs(World w, BlockPos p, BlockState srcStairsState, ResourceLocation targetRL) {
      BlockState tgt = stateOf(targetRL, 0);
      if (tgt == null) {
         return false;
      } else {
         tgt = copyStairProps(srcStairsState, tgt);
         return w.setBlock(p, tgt, 18);
      }
   }

   private static BlockState copyStairProps(BlockState from, BlockState to) {
      to = copyPropByName(from, to, "facing");
      to = copyPropByName(from, to, "half");
      to = copyPropByName(from, to, "shape");
      return to;
   }

   private static BlockState copyPropByName(BlockState from, BlockState to, String propName) {
      Property src = findProp(from, propName);
      Property tgt = findProp(to, propName);
      if (src != null && tgt != null) {
         Comparable val = from.getValue(src);
         String name = src.func_177702_a(val);

         for(Object cand : tgt.func_177700_c()) {
            if (tgt.func_177702_a((Comparable)cand).equals(name)) {
               to = to.setValue(tgt, (Comparable)cand);
               break;
            }
         }

         return to;
      } else {
         return to;
      }
   }

   private static Property<?> findProp(BlockState st, String name) {
      for(Property<?> p : st.getProperties()) {
         if (p.func_177701_a().equals(name)) {
            return p;
         }
      }

      return null;
   }

   private static boolean canPlaceClean(World w, BlockPos p, BlockState stateToPlace) {
      if (!canReplace(w, p)) {
         return false;
      } else {
         return isLiquid(w, p) ? false : stateToPlace.getBlock().checkBush(w, p);
      }
   }

   private static boolean canReplace(World w, BlockPos p) {
      BlockState s = w.getBlockState(p);
      return w.isEmptyBlock(p) || s.getBlock().canSurvive(w, p);
   }

   private static boolean isLiquid(World w, BlockPos p) {
      return w.getBlockState(p).getMaterial().isLiquid();
   }

   private static void smoke(World w, BlockPos p) {
      if (w instanceof ServerWorld) {
         ((ServerWorld)w).sendParticles(ParticleTypes.SMOKE_LARGE, (double)p.getX() + (double)0.5F, (double)p.getY() + (double)0.5F, (double)p.getZ() + (double)0.5F, 6, 0.3, 0.3, 0.3, 0.01, new int[0]);
      }

   }

   private static BlockState stateOf(ResourceLocation rl, int meta) {
      Block b = (Block)ForgeRegistries.BLOCKS.getValue(rl);
      return b == null ? null : b.func_176203_a(meta);
   }

   private static BlockState pickInfestedPlant(Random r) {
      switch (r.nextInt(5)) {
         case 0:
            return stateOf(RL_INFESTEDBUSH, 0);
         case 1:
            return stateOf(RL_INFESTEDBUSH, 1);
         case 2:
            return stateOf(RL_INFESTEDBUSH, 2);
         case 3:
            return stateOf(RL_INFESTEDBUSH, 5);
         default:
            return stateOf(RL_PARASITEBUSH, 4);
      }
   }
}
