package com.example.scapeandrunparasites.block;

import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityKol;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.util.convert.BeckonBlockInfestation;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteBigBall;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyB1;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyB2;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyB3;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyBS1;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyBase;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteMouth;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteSpine;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTallFlower;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTenFlower;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTree;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTreeThin;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.state.IntegerProperty;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockColonyOutpost extends BlockBase {
   public static final IntegerProperty ACTIVE = IntegerProperty.create("active", 0, 3);

   public BlockColonyOutpost(Material material, String name, float hardness, boolean creative, boolean tick, float resistance) {
      super(material, name, hardness, creative, tick, resistance);
      this.sound(SRPSoundTypes.FLESH);
      this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, 0));
   }

   public boolean use(World worldIn, BlockPos pos, BlockState state, PlayerEntity playerIn, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      int i = 2;
      Random rand = new Random();
      if (worldIn.isClientSide) {
         return false;
      } else {
         switch (i) {
            case -2:
               this.randomTick(worldIn, pos, state, rand);
            case -1:
            case 0:
            case 4:
            case 6:
            case 13:
            default:
               break;
            case 1:
               EntityKol out = new EntityKol(worldIn);
               out.func_70080_a((double)pos.getX(), (double)(pos.getY() + 1), (double)pos.getZ(), 0.0F, 0.0F);
               worldIn.addFreshEntity(out);
               out.setOrigin(pos);
               break;
            case 2:
               (new WorldGenParasiteColonyB3(false, 1)).generate(worldIn, new Random(), pos.above());
               break;
            case 3:
               worldIn.setBlock(pos, Blocks.WATER.defaultBlockState(), 1);
               break;
            case 5:
               ParasiteEventEntity.spawnFromBlock(worldIn, new String[]{"srparasites:worker;1"}, 5, pos.above());
               break;
            case 7:
               if (!(new WorldGenParasiteTreeThin(false)).generate(worldIn, rand, pos.above(3)) && worldIn.getBlockState(pos.above(3)).getBlock() == Blocks.AIR) {
                  worldIn.setBlock(pos.above(3), SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE));
               }
               break;
            case 8:
               if (!(new WorldGenParasiteTree(false)).generate(worldIn, rand, pos.above(3)) && worldIn.getBlockState(pos.above(3)).getBlock() == Blocks.AIR) {
                  worldIn.setBlock(pos.above(3), SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE));
               }
               break;
            case 9:
               if (!(new WorldGenParasiteTenFlower(false)).generate(worldIn, rand, pos.above(3)) && worldIn.getBlockState(pos.above(3)).getBlock() == Blocks.AIR) {
                  worldIn.setBlock(pos.above(3), SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE));
               }
               break;
            case 10:
               if (!(new WorldGenParasiteTallFlower(false)).generate(worldIn, rand, pos.above(3)) && worldIn.getBlockState(pos.above(3)).getBlock() == Blocks.AIR) {
                  worldIn.setBlock(pos.above(3), SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE));
               }
               break;
            case 11:
               if (!(new WorldGenParasiteSpine(false)).generate(worldIn, rand, pos.above(3)) && worldIn.getBlockState(pos.above(3)).getBlock() == Blocks.AIR) {
                  worldIn.setBlock(pos.above(3), SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE));
               }
               break;
            case 12:
               if (!(new WorldGenParasiteMouth(false)).generate(worldIn, rand, pos.above(3)) && worldIn.getBlockState(pos.above(3)).getBlock() == Blocks.AIR) {
                  worldIn.setBlock(pos.above(3), SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE));
               }
               break;
            case 14:
               BeckonBlockInfestation.spawnGenRoofInfested(worldIn, pos.below(1), rand);
               break;
            case 15:
               (new WorldGenParasiteBigBall(false)).generate(worldIn, new Random(), pos.above());
         }

         return false;
      }
   }

   public void randomTick(World worldIn, BlockPos pos, BlockState state, Random rand) {
      if (worldIn.isAreaLoaded(pos, 3) && !worldIn.isClientSide) {
         if (SRPConfigWorld.coloniesActivated) {
            SRPWorldData data = SRPWorldData.get(worldIn);
            if (data.nearestColonyPosition(pos, false) != null) {
               int meta = this.getValue(state);
               if (meta > 0) {
                  AxisAlignedBB axisalignedbb = (new AxisAlignedBB((double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), (double)(pos.getX() + 1), (double)(pos.getY() + 1), (double)(pos.getZ() + 1))).inflate((double)20.0F, (double)5.0F, (double)20.0F);
                  List<EntityKol> moblist = worldIn.getEntitiesOfClass(EntityKol.class, axisalignedbb);
                  if (moblist.isEmpty()) {
                     ParasiteEventEntity.spawnFromBlock(worldIn, new String[]{"srparasites:worker;1"}, 5, pos.above());
                     ParasiteEventEntity.spawnFromBlock(worldIn, new String[]{"srparasites:worker;1"}, 5, pos.above());
                  }
               }

               switch (meta) {
                  case 1:
                     if (rand.nextBoolean()) {
                        if (rand.nextInt(4) == 0) {
                           if (this.makePillar(worldIn, pos, 23, 4)) {
                              WorldGenParasiteColonyBase tree = new WorldGenParasiteColonyB3(false, 2);
                              tree.generate(worldIn, new Random(), pos.above());
                           }
                        } else if (rand.nextBoolean()) {
                           if (this.makePillar(worldIn, pos, 23, 4)) {
                              WorldGenParasiteColonyBase tree = new WorldGenParasiteColonyB2(false, 2);
                              tree.generate(worldIn, new Random(), pos.above());
                           }
                        } else if (this.makePillar(worldIn, pos, 23, 4)) {
                           WorldGenParasiteColonyBase tree = new WorldGenParasiteColonyB1(false, 2);
                           tree.generate(worldIn, new Random(), pos.above());
                        }
                     }
                     break;
                  case 2:
                     if (rand.nextBoolean()) {
                        if (rand.nextBoolean()) {
                           if (this.makePillar(worldIn, pos, 13, 3)) {
                              WorldGenParasiteColonyBS1 tree = new WorldGenParasiteColonyBS1(false, 2);
                              tree.generate(worldIn, new Random(), pos.above());
                           }
                        } else if (this.makePillar(worldIn, pos, 13, 3)) {
                           WorldGenParasiteColonyBS1 tree = new WorldGenParasiteColonyBS1(false, 2);
                           tree.generate(worldIn, new Random(), pos.above());
                        }
                     }
               }

            }
         }
      }
   }

   private boolean makePillar(World worldIn, BlockPos pos, int totalCheck, int blocks) {
      pos = pos.above();
      int times = 0;
      Block look = worldIn.getBlockState(pos).getBlock();

      while(blocks > 0) {
         boolean g = false;
         if (look == SRPBlocks.ParasiteStain.get()) {
            ++times;
            pos = pos.above();
            look = worldIn.getBlockState(pos).getBlock();
            g = times >= totalCheck;
            if (g) {
               return true;
            }
         } else {
            if (look != Blocks.AIR && !(look instanceof LeavesBlock)) {
            }

            ++times;
            g = times >= totalCheck;
            --blocks;
            this.placePillarBlock(worldIn, pos, blocks <= 0);
            pos = pos.above();
            look = worldIn.getBlockState(pos).getBlock();
            if (g) {
               return true;
            }
         }
      }

      return false;
   }

   private void placePillarBlock(World worldIn, BlockPos pos, boolean flag) {
      int xx = pos.getX();
      int zz = pos.getZ();
      int yy = pos.getY();
      int range = 10;

      for(int x = xx - range; x <= xx + range; ++x) {
         for(int z = zz - range; z <= zz + range; ++z) {
            BlockPos neww = new BlockPos(x, yy, z);
            float har = worldIn.getBlockState(neww).getDestroySpeed(worldIn, neww);
            if (!(har > 7.0F) && !(worldIn.getBlockState(neww).getBlock() instanceof BlockBase)) {
               worldIn.destroyBlock(neww, true);
            }
         }
      }

      worldIn.setBlock(pos, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH));
      if (flag) {
         AxisAlignedBB axisalignedbb2 = (new AxisAlignedBB((double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), (double)(pos.getX() + 1), (double)(pos.getY() + 1), (double)(pos.getZ() + 1))).inflate((double)32.0F, (double)16.0F, (double)32.0F);
         List<ItemEntity> moblist2 = worldIn.getEntitiesOfClass(ItemEntity.class, axisalignedbb2);
         if (moblist2.size() > 7) {
            worldIn.setBlock(pos.north(), SRPBlocks.ParasiteCanisterActive.get().defaultBlockState(), 3);
         }
      }

   }

   public PushReaction getPistonPushReaction(BlockState state) {
      return PushReaction.BLOCK;
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(ACTIVE);
   }

   public int getValue(BlockState state) {
      return (Integer)state.getValue(ACTIVE);
   }

   public BlockState func_176203_a(int meta) {
      return this.defaultBlockState().setValue(ACTIVE, meta & 3);
   }
}
