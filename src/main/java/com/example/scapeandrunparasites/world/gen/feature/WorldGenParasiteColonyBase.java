package com.example.scapeandrunparasites.world.gen.feature;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.block.BlockBase;
import com.example.scapeandrunparasites.block.BlockParasiteBush;
import com.example.scapeandrunparasites.block.BlockParasiteLoot;
import com.example.scapeandrunparasites.block.BlockParasiteRubble;
import com.example.scapeandrunparasites.block.BlockParasiteRubbleDense;
import com.example.scapeandrunparasites.block.BlockParasiteStain;
import com.example.scapeandrunparasites.entity.tile.TileEntityParasiteLoot;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.apache.logging.log4j.Level;

public abstract class WorldGenParasiteColonyBase extends WorldGenParasiteGenAbstract {
    protected int type;
    protected BlockState floor;
    protected BlockState tacle;
    protected BlockState wall;
    protected BlockState floorColony;

    public WorldGenParasiteColonyBase(boolean notify, int stage) {
        super(notify);
        this.floor = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.DIRT);
        this.tacle = SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER);
        this.wall = SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.WALL);
        this.floorColony = SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.FLESH);
        this.type = stage;
    }

    protected void placeBlock(World worldIn, BlockPos pos, BlockState state) {
        this.setBlockAndNotifyAdequately(worldIn, pos, state);
    }

    protected void placeVine(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteBush.get().defaultBlockState().setValue(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.BINE));
    }

    protected void placeReplacement(World worldIn, BlockPos pos, BlockState in) {
        this.setBlockAndNotifyAdequately(worldIn, pos, in);
    }

    protected BlockPos getDirectionRoot(BlockPos center, int direction, int times) {
        switch (direction) {
            case 0:
                return center.south(times);
            case 1:
                return center.west(times);
            case 2:
                return center.north(times);
            default:
                return center.east(times);
        }
    }

    protected BlockPos placeColumn(World worldIn, BlockPos pos, int in, Random rand, double extraChance, BlockState state) {
        int current = pos.getY();
        int atm = current;

        BlockPos newPos;
        for (newPos = pos; atm + in > current; ++current) {
            this.placeBlock(worldIn, newPos, state);
         if (extraChance == (double)1.0F) {
            newPos = newPos.above();
         } else {
            newPos = newPos.below();
         }
        }

        this.placeBlock(worldIn, newPos, state);
        return newPos;
    }

    protected BlockPos directionToGrow(BlockPos atm, int choice, boolean sideCurse) {
        if (sideCurse) {
            switch (choice) {
                case 0:
                    atm = atm.north();
                    atm = atm.east();
                    break;
                case 1:
                    atm = atm.north();
                    atm = atm.west();
                    break;
                case 10:
                    atm = atm.east();
                    atm = atm.south();
                    break;
                case 11:
                    atm = atm.east();
                    atm = atm.north();
                    break;
                case 20:
                    atm = atm.south();
                    atm = atm.west();
                    break;
                case 21:
                    atm = atm.south();
                    atm = atm.east();
                    break;
                case 30:
                    atm = atm.west();
                    atm = atm.north();
                    break;
                default:
                    atm = atm.west();
                    atm = atm.south();
            }

            return atm;
        } else {
            switch (choice) {
                case 0:
                    atm = atm.north();
                    break;
                case 1:
                    atm = atm.east();
                    break;
                case 2:
                default:
                    atm = atm.south();
                    break;
                case 3:
                    atm = atm.west();
            }

            return atm;
        }
    }

    protected void addVines(World worldIn, BlockPos position, Random rand, int longer) {
        if (worldIn.getBlockState(position).getBlock() == Blocks.AIR) {
            this.placeVine(worldIn, position);

            for (int chance = longer; worldIn.getBlockState(position.below()).getBlock() == Blocks.AIR && worldIn.getBlockState(position.below(2)).getBlock() == Blocks.AIR; --chance) {
                if (rand.nextInt(chance) == 0) {
                    return;
                }

                position = position.below();
                this.placeVine(worldIn, position);
            }
        }
    }

    protected void replaceLayer(World worldIn, BlockPos position, int range, BlockState toReplace, BlockState in) {
        int xx = position.getX();
        int zz = position.getZ();
        int yy = position.getY();

        for (int x = xx - range; xx + range >= x; ++x) {
            for (int z = zz - range; zz + range >= z; ++z) {
                BlockPos neww = new BlockPos(x, yy, z);
                if (worldIn.getBlockState(neww) == toReplace) {
                    this.placeReplacement(worldIn, neww, in);
                }
            }
        }
    }

    protected void addFloor(World worldIn, BlockPos position, int range, boolean fill) {
        if (fill) {
            this.placeReplacement(worldIn, position, this.floorColony);
        }

        int offsetN = 2;

        for (BlockPos atm = position.north(); !(worldIn.getBlockState(atm).getBlock() instanceof BlockBase); offsetN += 2) {
            this.placeReplacement(worldIn, atm, this.floorColony);
            this.genFloorFloor(worldIn, atm.below(), 15, fill);
            this.placeReplacement(worldIn, atm.south(offsetN), this.floorColony);
            this.genFloorFloor(worldIn, atm.south(offsetN).below(), 15, fill);
            atm = atm.north();
        }

        for (BlockPos here = position.west(1); !(worldIn.getBlockState(here).getBlock() instanceof BlockBase); here = here.east()) {
            int offsetN2 = 2;

            for (BlockPos atm = here.north(); !(worldIn.getBlockState(atm).getBlock() instanceof BlockBase); offsetN2 += 2) {
                this.placeReplacement(worldIn, atm, this.floorColony);
                this.genFloorFloor(worldIn, atm.below(), 15, fill);
                this.placeReplacement(worldIn, atm.south(offsetN2), this.floorColony);
                this.genFloorFloor(worldIn, atm.south(offsetN2).below(), 15, fill);
                atm = atm.north();
            }

            this.placeReplacement(worldIn, here, this.floorColony);
            this.genFloorFloor(worldIn, here.below(), 15, fill);
        }

        for (BlockPos var9 = position.east(1); !(worldIn.getBlockState(var9).getBlock() instanceof BlockBase); var9 = var9.west()) {
            int offsetN3 = 2;

            for (BlockPos atm = var9.north(); !(worldIn.getBlockState(atm).getBlock() instanceof BlockBase); offsetN3 += 2) {
                this.placeReplacement(worldIn, atm, this.floorColony);
                this.genFloorFloor(worldIn, atm.below(), 15, fill);
                this.placeReplacement(worldIn, atm.south(offsetN3), this.floorColony);
                this.genFloorFloor(worldIn, atm.south(offsetN3).below(), 15, fill);
                atm = atm.north();
            }

            this.placeReplacement(worldIn, var9, this.floorColony);
            this.genFloorFloor(worldIn, var9.below(), 15, fill);
        }

        if (!fill) {
            this.addFloorSpace(worldIn, position);
        }
    }

   protected void genFloorFloor(World worldIn, BlockPos position, int range, boolean fill) {
      if (fill) {
         for(BlockPos filler = position; (worldIn.getBlockState(filler).getBlock() == Blocks.AIR || worldIn.getBlockState(filler).getBlock() == SRPBlocks.ParasiteBush.get() || worldIn.getBlockState(filler).getBlock() instanceof LeavesBlock || worldIn.getBlockState(filler).getBlock() instanceof BushBlock) && range > 0; --range) {
            this.placeReplacement(worldIn, filler, this.floor);
            filler = filler.below();
         }
      }

   }

   protected void addFloorSpace(World worldIn, BlockPos position) {
      int xx = position.getX();
      int zz = position.getZ();
      int yy = position.getY();
      int range = 1;

      for(int x = xx - range; x <= xx + range; ++x) {
         for(int z = zz - range; z <= zz + range; ++z) {
            BlockPos neww = new BlockPos(x, yy, z);
            if (worldIn.getBlockState(neww) == this.floorColony) {
               this.placeReplacement(worldIn, neww, Blocks.AIR.defaultBlockState());
            }
         }
      }

   }

    protected void addMobSpawner(World worldIn, BlockPos position, int type, double chance) {
    }

   protected void generateSphere(World worldIn, BlockPos posss, int innerHeight, int outerHeight, Random rand, boolean invertedTip, int valueStarting, boolean random, int heightBelow, int heightAbove, int tip, BlockState state1, BlockState state2, BlockState state3, int incomplete) {
      int xx = valueStarting;
      int zz = valueStarting;
      int test = innerHeight;
      int ticc = 2;

      while(test > 0) {
         --test;

         for(int heig = heightBelow; heig > 0; posss = posss.above()) {
            --heig;
            this.generateCircle(state1, state2, worldIn, worldIn.random, posss, xx, zz, 1, incomplete, 6);
            this.generateCircle(state3, state3, worldIn, worldIn.random, posss, xx - ticc, zz - ticc, 1, 50000, 6);
         }

         if (rand.nextBoolean() && random) {
            xx += 2;
         } else {
            ++xx;
         }

         if (rand.nextBoolean() && random) {
            zz += 2;
         } else {
            ++zz;
         }
      }

      for(int var22 = outerHeight; var22 > 0; posss = posss.above()) {
         --var22;
         this.generateCircle(state1, state2, worldIn, worldIn.random, posss, xx, zz, 1, incomplete, 0);
         this.generateCircle(state3, state3, worldIn, worldIn.random, posss, xx - 2, zz - 2, 1, 50000, 0);
      }

      test = valueStarting + tip;
      if (invertedTip) {
         tip = 0;
         heightAbove = (int)((double)heightAbove * (double)0.5F);
      }

      while(test > 0) {
         --test;

         for(int heig = heightAbove; heig > 0; posss = posss.above()) {
            --heig;
            this.generateCircle(state1, state2, worldIn, worldIn.random, posss, xx, zz, 1, incomplete, invertedTip ? 9 : 0);
            this.generateCircle(state3, state3, worldIn, worldIn.random, posss, xx - ticc, zz - ticc, 1, 50000, invertedTip ? 9 : 0);
         }

         if (invertedTip) {
            if (rand.nextBoolean() && random) {
               xx += 2;
            } else {
               ++xx;
            }

            if (rand.nextBoolean() && random) {
               zz += 2;
            } else {
               ++zz;
            }
         } else {
            if (rand.nextBoolean() && random) {
               xx -= 2;
            } else {
               --xx;
            }

            if (rand.nextBoolean() && random) {
               zz -= 2;
            } else {
               --zz;
            }
         }
      }

   }

   protected boolean generateCircle(BlockState state, BlockState state2, World world, Random rand, BlockPos pos, int radiusX, int radiusZ, int height, int incomplete, int veins) {
      if (pos.getY() > 2 && pos.getY() < 240) {
         for(int y = 0; y < height; ++y) {
            BlockPos layerPos = pos.above(y);

            for(int x = -radiusX; x <= radiusX; ++x) {
               for(int z = -radiusZ; z <= radiusZ; ++z) {
                  double normalizedX = (double)x / (double)radiusX;
                  double normalizedZ = (double)z / (double)radiusZ;
                  if (normalizedX * normalizedX + normalizedZ * normalizedZ <= (double)1.0F) {
                     BlockPos newBlockPos = layerPos.offset(x, 0, z);
                     boolean flagAir = state.getBlock() == Blocks.AIR && state2.getBlock() == Blocks.AIR;
                     if ((world.getBlockState(newBlockPos).getBlock() == Blocks.AIR || world.getBlockState(newBlockPos).getBlock() instanceof BlockBase || flagAir) && rand.nextInt(incomplete) != 0) {
                        if ((x == radiusX || z == radiusZ || x == -radiusX || z == -radiusZ || x + 1 == radiusX || z + 1 == radiusZ || x - 1 == -radiusX || z - 1 == -radiusZ) && rand.nextInt(60) == 0) {
                           if (rand.nextInt(4) == 0) {
                              if (!flagAir) {
                                 world.setBlock(newBlockPos, SRPBlocks.DeadBlood.get().defaultBlockState());
                                 if (veins > 0) {
                                    this.addVines(world, newBlockPos.below(), rand, veins);
                                 }
                              }
                           } else if (!flagAir) {
                              if (rand.nextInt(10) == 0) {
                                 this.placeLoot(world, newBlockPos, SRPConfigWorld.blockLootRare, SRPBlocks.ParasiteLoot.get().defaultBlockState().setValue(BlockParasiteLoot.VARIANT, BlockParasiteLoot.EnumType.RARE));
                              } else if (rand.nextInt(4) == 0) {
                                 this.placeLoot(world, newBlockPos, SRPConfigWorld.blockLootUncommon, SRPBlocks.ParasiteLoot.get().defaultBlockState().setValue(BlockParasiteLoot.VARIANT, BlockParasiteLoot.EnumType.UNCOMMON));
                              } else {
                                 this.placeLoot(world, newBlockPos, SRPConfigWorld.blockLootCommon, SRPBlocks.ParasiteLoot.get().defaultBlockState().setValue(BlockParasiteLoot.VARIANT, BlockParasiteLoot.EnumType.COMMON));
                              }

                              if (veins > 0) {
                                 this.addVines(world, newBlockPos.below(), rand, veins);
                              }
                           }
                        } else if (rand.nextBoolean()) {
                           world.setBlock(newBlockPos, state);
                           if (veins > 0 && !flagAir) {
                              this.addVines(world, newBlockPos.below(), rand, veins);
                           }
                        } else {
                           world.setBlock(newBlockPos, state2);
                           if (veins > 0 && !flagAir) {
                              this.addVines(world, newBlockPos.below(), rand, veins);
                           }
                        }
                     }
                  }
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   protected void placeLoot(World world, BlockPos pos, String[] list, BlockState state) {
      world.setBlock(pos, state);
      TileEntity tileentity = world.getBlockEntity(pos);
      if (tileentity instanceof TileEntityParasiteLoot) {
         TileEntityParasiteLoot cyst = (TileEntityParasiteLoot)tileentity;

         for(int i = 0; i < cyst.getContainerSize(); ++i) {
            if (world.random.nextInt(2) != 0) {
               cyst.setItem(i, new ItemStack(this.loot(world.random, list)));
            }
         }
      }

   }

   private Item loot(Random rand, String[] drop) {
      try {
         if (drop.length != 0) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(drop[rand.nextInt(drop.length)]));
            if (item != null) {
               return item;
            }
         }
      } catch (Exception e) {
         SRPMain.logger.log(Level.ERROR, "Problem with loot event", e);
      }

      return null;
   }

   protected boolean generateDNAHelix(BlockState state, World world, Random rand, BlockPos pos, double radius, int numTurns, double pitch) {
      if (pos.getY() > 2 && pos.getY() < 240) {
         double tStep = 0.1;

         for(double t = (double)0.0F; t <= (double)(numTurns * 2) * Math.PI; t += tStep) {
            double yOffset = pitch / (Math.PI * 2D) * t;
            int y = pos.getY() + (int)Math.round(yOffset);
            int x1 = pos.getX() + (int)Math.round(radius * Math.cos(t));
            int z1 = pos.getZ() + (int)Math.round(radius * Math.sin(t));
            int x2 = pos.getX() + (int)Math.round(radius * Math.cos(t + Math.PI));
            int z2 = pos.getZ() + (int)Math.round(radius * Math.sin(t + Math.PI));
            BlockPos pos1 = new BlockPos(x1, y, z1);
            BlockPos pos2 = new BlockPos(x2, y, z2);
            world.setBlock(pos1, state);
            world.setBlock(pos2, state);
            if ((int)Math.round(t / Math.PI) % 2 == 0) {
               int midX = (x1 + x2) / 2;
               int midZ = (z1 + z2) / 2;
               new BlockPos(midX, y, midZ);
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public BlockPos getCirclePoint(BlockPos center, int radius, double theta) {
      int x = center.getX() + (int)Math.round(Math.cos(theta) * (double)radius);
      int z = center.getZ() + (int)Math.round(Math.sin(theta) * (double)radius);
      return new BlockPos(x, center.getY(), z);
   }

   public List<BlockPos> getCirclePoints(BlockPos center, int radius, int steps) {
      List<BlockPos> points = new ArrayList();
      double cx = (double)center.getX();
      double cz = (double)center.getZ();
      double cy = (double)center.getY();

      for(int i = 0; i < steps; ++i) {
         double theta = (Math.PI * 2D) * (double)i / (double)steps;
         int x = center.getX() + (int)Math.round(Math.cos(theta) * (double)radius);
         int z = center.getZ() + (int)Math.round(Math.sin(theta) * (double)radius);
         points.add(new BlockPos(x, (int)cy, z));
      }

      return points;
   }

   public void generatePillar(World world, BlockPos basePos, int height, BlockState blockState, BlockState blockState2) {
      for(int dy = 0; dy < height; ++dy) {
         BlockPos pos = basePos.above(dy);
         if (world.random.nextBoolean()) {
            world.setBlock(pos, blockState);
         } else {
            world.setBlock(pos, blockState2);
         }
      }

   }

   public void replaceCircleGround(World world, BlockPos center, int radius, BlockState targetBlock) {
      int cx = center.getX();
      int cz = center.getZ();
      int cy = center.getY();
      if (cy > 2 && cy < 240) {
         for(int dx = -radius; dx <= radius; ++dx) {
            for(int dz = -radius; dz <= radius; ++dz) {
               if (dx * dx + dz * dz <= radius * radius) {
                  BlockPos pos = new BlockPos(cx + dx, cy, cz + dz);
                  BlockState current = world.getBlockState(pos);
                  if (!(current.getBlock() instanceof BlockBase) && current.getBlock() != Blocks.AIR) {
                     world.setBlock(pos, targetBlock);
                  }
               }
            }
         }

      }
   }

   public void generateVerticalCircle(World world, BlockPos center, int radius, boolean useXZPlane) {
      double step = Math.PI / (double)(radius * 4);

      for(double theta = (double)0.0F; theta < (Math.PI * 2D); theta += step) {
         int dy = (int)Math.round((double)radius * Math.sin(theta));
         int dPrimary = (int)Math.round((double)radius * Math.cos(theta));
         BlockPos target;
         if (useXZPlane) {
            target = center.offset(dPrimary, dy, 0);
         } else {
            target = center.offset(0, dy, dPrimary);
         }

         world.setBlock(target, Blocks.STONE.defaultBlockState());
      }

   }

   public void generateFilledVerticalDisk(World world, BlockPos center, int radius, boolean useXZPlane) {
      int rSq = radius * radius;

      for(int dx = -radius; dx <= radius; ++dx) {
         for(int dy = -radius; dy <= radius; ++dy) {
            if (dx * dx + dy * dy <= rSq) {
               BlockPos target;
               if (useXZPlane) {
                  target = center.offset(dx, dy, 0);
               } else {
                  target = center.offset(0, dy, dx);
               }

               if (world.getBlockState(target).getBlock() != SRPBlocks.DeadBlood.get() && world.getBlockState(target).getBlock() != SRPBlocks.ParasiteBush.get()) {
                  world.setBlock(target, Blocks.AIR.defaultBlockState());
               }
            }
         }
      }

   }

   public void addEntrance(World worldIn, Random rand, BlockPos position, int entrance) {
      int direction = rand.nextInt(4);
      int offset = 3;

      while(entrance > 0) {
         if (offset > 0) {
            position = this.directionToGrow(position, direction, false);
            --offset;
         } else {
            --entrance;
            position = this.directionToGrow(position, direction, false);
            this.generateFilledVerticalDisk(worldIn, position.above(1), 3, direction != 1 && direction != 3);
         }
      }

   }
}

