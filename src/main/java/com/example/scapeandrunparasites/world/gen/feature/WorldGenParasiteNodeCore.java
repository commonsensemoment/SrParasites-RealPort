package com.example.scapeandrunparasites.world.gen.feature;

import com.example.scapeandrunparasites.block.BlockBiomeCore;
import com.example.scapeandrunparasites.block.BlockParasiteRubbleDense;
import com.example.scapeandrunparasites.block.BlockParasiteStain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPFluids;
import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WorldGenParasiteNodeCore extends WorldGenParasiteGenAbstract {
    private int core;
   private int type;

   public WorldGenParasiteNodeCore(boolean notify, int stage, int biomeType) {
      super(notify);
      this.core = stage;
      this.type = biomeType;
   }

   public boolean generate(World worldIn, Random rand, BlockPos position) {
      switch (this.type) {
         case 3:
            this.placeHeartHarlequin(worldIn, rand, position);
            break;
         default:
            this.placeHeartShrouded(worldIn, rand, position);
      }

      this.placeCore(worldIn, position, this.core);
      return true;
   }

   private boolean placeHeartShrouded(World worldIn, Random rand, BlockPos position) {
      switch (this.core) {
         case 1:
            BlockPos helper = position;
            int down = 5;

            while(down >= 0 && helper.below().getY() >= 1) {
               helper = helper.below();
               this.placeTrunk(worldIn, helper);
               --down;

               for(int yyy = 0; yyy <= 0; ++yyy) {
                  for(int xs = -1; xs <= 1; ++xs) {
                     for(int zs = -1; zs <= 1; ++zs) {
                        BlockPos helperTwo = new BlockPos(helper.getX() + xs, helper.getY(), helper.getZ() + zs);
                        this.placeTrunk(worldIn, helperTwo);

                        for(int z = 0; z <= 3; ++z) {
                           this.placeTrunk(worldIn, this.directionToGrow(helperTwo, z, false));
                           if (xs == 0 && zs == 0) {
                              BlockPos helperTwo2 = helperTwo;

                              for(int kkk = 0; kkk <= 2; ++kkk) {
                                 helperTwo = this.directionToGrow(helperTwo, z, false);
                              }

                              this.placeDirt(worldIn, helperTwo);
                              helperTwo = helperTwo2;
                           }
                        }
                     }
                  }
               }
            }

            down = 2;

            while(down >= 0 && helper.below().getY() >= 1) {
               helper = helper.below();
               this.placeTrunk(worldIn, helper);
               --down;

               for(int yyy = 0; yyy <= 0; ++yyy) {
                  for(int xs = -1; xs <= 1; ++xs) {
                     for(int zs = -1; zs <= 1; ++zs) {
                        BlockPos var21 = new BlockPos(helper.getX() + xs, helper.getY(), helper.getZ() + zs);
                        this.placeTrunk(worldIn, var21);

                        for(int z = 0; z <= 3; ++z) {
                           if (worldIn.getBlockState(this.directionToGrow(var21, z, false)).getBlock() != SRPBlocks.ParasiteRubbleDense.get()) {
                              this.placeDirt(worldIn, this.directionToGrow(var21, z, false));
                           }
                        }
                     }
                  }
               }
            }

            this.placeDirt(worldIn, position.below());
            worldIn.func_175654_a(position.below(), worldIn.getBlockState(position.below()).getBlock(), 60, 5);

            for(int i = 0; i <= 3; ++i) {
               helper = this.directionToGrow(position, i, false);
               if (!worldIn.getBlockState(helper.below()).isSolidRender()) {
                  this.placeTrunk(worldIn, helper.below());
               }

               this.placeTrunk(worldIn, helper);
               BlockPos rootH = helper;

               for(int o = 0; o < 2; ++o) {
                  if (o == 0) {
                     helper = this.directionToGrow(rootH, (i + 1) % 4, false);
                  } else {
                     helper = this.directionToGrow(rootH, (i + 3) % 4, false);
                  }

                  if (!worldIn.getBlockState(helper.below()).isSolidRender()) {
                     this.placeTrunk(worldIn, helper.below());
                  }

                  this.placeTrunk(worldIn, helper);
               }

               helper = this.directionToGrow(rootH, i, false);
               if (!worldIn.getBlockState(helper.below()).isSolidRender()) {
                  this.placeTrunk(worldIn, helper.below());
               }

               this.placeTrunk(worldIn, helper);
               rootH = helper;

               for(int o = 0; o < 2; ++o) {
                  if (o == 0) {
                     helper = this.directionToGrow(rootH, (i + 1) % 4, false);
                  } else {
                     helper = this.directionToGrow(rootH, (i + 3) % 4, false);
                  }

                  if (!worldIn.getBlockState(helper.below()).isSolidRender()) {
                     this.placeTrunk(worldIn, helper.below());
                  }

                  this.placeTrunk(worldIn, helper);
               }

               helper = this.directionToGrow(rootH, i, false);
               if (!worldIn.getBlockState(helper.below()).isSolidRender()) {
                  this.placeTrunk(worldIn, helper.below());
               }

               this.placeTrunk(worldIn, helper);
            }

            position = position.above();
            this.placeTrunk(worldIn, position);
            this.placePeri(worldIn, position);
            position = position.above();
            this.placeTrunk(worldIn, position);
            break;
         case 2:
            position = position.above(2);
            this.placeLiquid(worldIn, position);

            for(int i = 0; i < 3; ++i) {
               this.placePeri(worldIn, position);
               this.placeLiquid(worldIn, position);
               position = position.above();
            }

            int dir = 0;

            for(int i = 0; i <= 3; ++i) {
               BlockPos i = this.getDirectionRoot(position.below(), i, 2);
               BlockPos xs = i;

               for(int o = 0; o < 2; ++o) {
                  if (o == 0) {
                     if (rand.nextInt(2) == 0) {
                        dir = (i + 1) % 4;
                        i = this.directionToGrow(xs, dir, false);
                        this.placeTen(worldIn, i);
                        i = this.directionToGrow(i, i, false);
                        this.placeTen(worldIn, i);

                        for(; !worldIn.getBlockState(i.below()).isSolidRender() && i.below().getY() >= 1; i = this.placeColumn(worldIn, i, rand.nextInt(2) + 2, rand, (double)0.0F)) {
                           if (rand.nextInt(1) == 0) {
                              i = this.directionToGrow(i, i * 10, true);
                           } else {
                              i = this.directionToGrow(i, i, false);
                           }
                        }

                        this.placeDirt(worldIn, i.below());
                     }
                  } else if (rand.nextInt(2) == 0) {
                     dir = (i + 3) % 4;
                     i = this.directionToGrow(xs, dir, false);
                     this.placeTen(worldIn, i);
                     i = this.directionToGrow(i, i, false);
                     this.placeTen(worldIn, i);

                     while(!worldIn.getBlockState(i.below()).isSolidRender() && i.below().getY() >= 1) {
                        if (rand.nextInt(1) == 0) {
                           i = this.directionToGrow(i, i * 10 + 1, true);
                        } else {
                           i = this.directionToGrow(i, i, false);
                        }

                        this.placeTen(worldIn, i);
                        i = this.placeColumn(worldIn, i, rand.nextInt(2) + 2, rand, (double)0.0F);
                     }

                     this.placeDirt(worldIn, i.below());
                  }
               }
            }

            this.placeLiquid(worldIn, position);

            for(int i = 0; i < 5; ++i) {
               this.placePeri(worldIn, position);
               this.placeLiquid(worldIn, position);
               position = position.above();
            }

            for(int i = 0; i <= 3; ++i) {
               BlockPos var30 = this.getDirectionRoot(position.below(), i, 2);
               BlockPos xs = var30;

               for(int o = 0; o < 2; ++o) {
                  if (o == 0) {
                     if (rand.nextInt(2) == 0) {
                        dir = (i + 1) % 4;
                        var30 = this.directionToGrow(xs, dir, false);
                        this.placeTen(worldIn, var30);
                        var30 = this.directionToGrow(var30, i, false);
                        this.placeTen(worldIn, var30);

                        while(!worldIn.getBlockState(var30.below()).isSolidRender() && var30.below().getY() >= 1) {
                           if (rand.nextInt(1) == 0) {
                              var30 = this.directionToGrow(var30, i * 10, true);
                           } else {
                              var30 = this.directionToGrow(var30, i, false);
                           }

                           this.placeTen(worldIn, var30);
                           var30 = this.placeColumn(worldIn, var30, rand.nextInt(2) + 1, rand, (double)0.0F);
                        }

                        this.placeDirt(worldIn, var30.below());
                     }
                  } else if (rand.nextInt(2) == 0) {
                     dir = (i + 3) % 4;
                     var30 = this.directionToGrow(xs, dir, false);
                     this.placeTen(worldIn, var30);
                     var30 = this.directionToGrow(var30, i, false);
                     this.placeTen(worldIn, var30);

                     while(!worldIn.getBlockState(var30.below()).isSolidRender() && var30.below().getY() >= 1) {
                        if (rand.nextInt(1) == 0) {
                           var30 = this.directionToGrow(var30, i * 10 + 1, true);
                        } else {
                           var30 = this.directionToGrow(var30, i, false);
                        }

                        this.placeTen(worldIn, var30);
                        var30 = this.placeColumn(worldIn, var30, rand.nextInt(2) + 1, rand, (double)0.0F);
                     }

                     this.placeDirt(worldIn, var30.below());
                  }
               }
            }

            this.placeLiquid(worldIn, position);

            for(int i = 0; i < 5; ++i) {
               this.placePeri(worldIn, position);
               this.placeLiquid(worldIn, position);
               position = position.above();
            }

            this.placeTrunk(worldIn, position);
         case 3:
      }

      return true;
   }

   private boolean placeHeartBoils(World worldIn, Random rand, BlockPos position) {
      switch (this.core) {
         case 1:
         case 2:
         case 3:
         default:
            return true;
      }
   }

   private boolean placeHeartHarlequin(World worldIn, Random rand, BlockPos position) {
      switch (this.core) {
         case 1:
         case 2:
         case 3:
         default:
            return true;
      }
   }

   private boolean placeHeartDemen(World worldIn, Random rand, BlockPos position) {
      switch (this.core) {
         case 1:
         case 2:
         case 3:
         default:
            return true;
      }
   }
    private void placeTen(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FEELER));
    }
    private void placeTrunk(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteRubbleDense.get().defaultBlockState().setValue(BlockParasiteRubbleDense.VARIANT, BlockParasiteRubbleDense.EnumType.BIOME));
    }
    private void placeCore(World worldIn, BlockPos pos, int stage) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.BiomeHeart.get().defaultBlockState().setValue(BlockBiomeCore.ACTIVE, stage));
    }
    private void placeDirt(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPBlocks.ParasiteStain.get().defaultBlockState());
    }
    private void placeLiquid(World worldIn, BlockPos pos) {
        this.setBlockAndNotifyAdequately(worldIn, pos, SRPFluids.DEADBLOOD_BLOCK.get().defaultBlockState());
    }
    private BlockPos getDirectionRoot(BlockPos center, int direction, int times) {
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
    private BlockPos placeColumn(World worldIn, BlockPos pos, int in, Random rand, double extraChance) {
        int current = pos.getY();
        int atm = current;
        BlockPos newPos;
        for (newPos = pos; atm + in > current; ++current) {
            this.placeTen(worldIn, newPos);
            newPos = newPos.below();
        }
        this.placeTen(worldIn, newPos);
        return newPos;
    }
    private void placePeri(World worldIn, BlockPos position) {
        for (int i = 0; 3 >= i; ++i) {
            BlockPos helper = this.directionToGrow(position, i, false);
            if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                this.placeTrunk(worldIn, helper.below());
            }
            this.placeTrunk(worldIn, helper);
            BlockPos rootH = helper;
            for (int o = 0; 2 > o; ++o) {
                if (o == 0) {
                    helper = this.directionToGrow(rootH, (i + 1) % 4, false);
                } else {
                    helper = this.directionToGrow(rootH, (i + 3) % 4, false);
                }
                if (!worldIn.getBlockState(helper.below()).isSolidRender(worldIn, helper.below())) {
                    this.placeTrunk(worldIn, helper.below());
                }
                this.placeTrunk(worldIn, helper);
            }
        }
    }
    private BlockPos directionToGrow(BlockPos atm, int choice, boolean sideCurse) {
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
}