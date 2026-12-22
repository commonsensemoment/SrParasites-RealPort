package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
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
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyB4;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyBS1;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyBS2;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyBS3;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyBase;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteMouth;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteNodeCore;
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
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;

public class BlockColonyStructure extends BlockBase {
    public static final IntegerProperty ACTIVE = IntegerProperty.create("active", 0, 3);

   public BlockColonyStructure(Material material, String name, float hardness, boolean creative, boolean tick, float resistance) {
      super(material, name, hardness, creative, tick, resistance);
      this.sound(SRPSoundTypes.FLESH);
      this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, 0));
   }

   public boolean use(World worldIn, BlockPos pos, BlockState state, PlayerEntity playerIn, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      int i = 101;
      Random rand = new Random();
      worldIn.setBlock(pos, Blocks.AIR.defaultBlockState());
      if (worldIn.isClientSide) {
         return false;
      } else {
         switch (i) {
            case -2:
               this.randomTick(worldIn, pos, state, rand);
               break;
            case 1:
               EntityKol out = new EntityKol(worldIn);
               out.func_70080_a((double)pos.getX(), (double)(pos.getY() + 1), (double)pos.getZ(), 0.0F, 0.0F);
               worldIn.addFreshEntity(out);
               out.setOrigin(pos);
               break;
            case 2:
               WorldGenParasiteColonyBase tree = new WorldGenParasiteColonyB3(false, 1);
               tree.generate(worldIn, new Random(), pos.above());
               break;
            case 3:
               worldIn.setBlock(pos, Blocks.WATER.defaultBlockState(), 1);
            case 4:
            case 6:
            default:
               break;
            case 5:
               ParasiteEventEntity.spawnFromBlock(worldIn, new String[]{"srparasites:worker;1"}, 5, pos.above());
               break;
            case 7:
               WorldGenAbstractTree gen = new WorldGenParasiteTreeThin(false);
               if (!gen.generate(worldIn, rand, pos.above(3)) && worldIn.getBlockState(pos.above(3)).getBlock() == Blocks.AIR) {
                  worldIn.setBlock(pos.above(3), SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE));
               }
               break;
            case 8:
               WorldGenAbstractTree gen = new WorldGenParasiteTree(false);
               if (!gen.generate(worldIn, rand, pos.above(3)) && worldIn.getBlockState(pos.above(3)).getBlock() == Blocks.AIR) {
                  worldIn.setBlock(pos.above(3), SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE));
               }
               break;
            case 9:
               WorldGenParasiteTenFlower genF = new WorldGenParasiteTenFlower(false);
               if (!genF.generate(worldIn, rand, pos.above(3)) && worldIn.getBlockState(pos.above(3)).getBlock() == Blocks.AIR) {
                  worldIn.setBlock(pos.above(3), SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE));
               }
               break;
            case 10:
               WorldGenParasiteTallFlower genTF = new WorldGenParasiteTallFlower(false);
               if (!genTF.generate(worldIn, rand, pos.above(3)) && worldIn.getBlockState(pos.above(3)).getBlock() == Blocks.AIR) {
                  worldIn.setBlock(pos.above(3), SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE));
               }
               break;
            case 11:
               WorldGenParasiteSpine genS = new WorldGenParasiteSpine(false);
               if (!genS.generate(worldIn, rand, pos.above(3)) && worldIn.getBlockState(pos.above(3)).getBlock() == Blocks.AIR) {
                  worldIn.setBlock(pos.above(3), SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE));
               }
               break;
            case 12:
               WorldGenParasiteMouth genM = new WorldGenParasiteMouth(false);
               if (!genM.generate(worldIn, rand, pos.above(3)) && worldIn.getBlockState(pos.above(3)).getBlock() == Blocks.AIR) {
                  worldIn.setBlock(pos.above(3), SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE));
               }
               break;
            case 13:
               WorldGenParasiteNodeCore genN = new WorldGenParasiteNodeCore(false, 1, 1);
               if (!genN.generate(worldIn, rand, pos.above(6)) && worldIn.getBlockState(pos.above(6)).getBlock() == Blocks.AIR) {
                  worldIn.setBlock(pos.above(6), SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE));
               }
               break;
            case 14:
               BeckonBlockInfestation.spawnGenRoofInfested(worldIn, pos.below(1), rand);
               break;
            case 15:
               WorldGenParasiteBigBall ball = new WorldGenParasiteBigBall(false);
               ball.generate(worldIn, new Random(), pos.above());
               break;
            case 100:
               int offset = 20;
               WorldGenParasiteColonyB1 bu1 = new WorldGenParasiteColonyB1(false, 1);
               bu1.generate(worldIn, new Random(), pos.west(offset));
               WorldGenParasiteColonyB2 bu2 = new WorldGenParasiteColonyB2(false, 1);
               bu2.generate(worldIn, new Random(), pos.south(offset));
               WorldGenParasiteColonyB3 bu3 = new WorldGenParasiteColonyB3(false, 1);
               bu3.generate(worldIn, new Random(), pos.east(offset));
               WorldGenParasiteColonyB4 b4 = new WorldGenParasiteColonyB4(false, 1);
               b4.generate(worldIn, new Random(), pos.north(offset));
               break;
            case 101:
               boolean var26 = true;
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
               label25:
               switch (meta) {
                  case 1:
                     switch (rand.nextInt(3)) {
                        case 1:
                           WorldGenParasiteColonyBase b3 = new WorldGenParasiteColonyB3(false, 2);
                           b3.generate(worldIn, new Random(), pos);
                           break label25;
                        case 2:
                           WorldGenParasiteColonyBase b2 = new WorldGenParasiteColonyB2(false, 2);
                           b2.generate(worldIn, new Random(), pos);
                           break label25;
                        case 3:
                           WorldGenParasiteColonyBase b4 = new WorldGenParasiteColonyB4(false, 2);
                           b4.generate(worldIn, new Random(), pos);
                           break label25;
                        default:
                           WorldGenParasiteColonyBase b1 = new WorldGenParasiteColonyB1(false, 2);
                           b1.generate(worldIn, new Random(), pos);
                           break label25;
                     }
                  case 2:
                     switch (rand.nextInt(3)) {
                        case 1:
                           WorldGenParasiteColonyBase bs1 = new WorldGenParasiteColonyBS1(false, 2);
                           bs1.generate(worldIn, new Random(), pos);
                           break;
                        case 2:
                           WorldGenParasiteColonyBase bs3 = new WorldGenParasiteColonyBS3(false, 2);
                           bs3.generate(worldIn, new Random(), pos);
                           break;
                        default:
                           WorldGenParasiteColonyBase bs2 = new WorldGenParasiteColonyBS2(false, 2);
                           bs2.generate(worldIn, new Random(), pos);
                     }
               }

               worldIn.setBlock(pos, this.func_176203_a(3));
            }
         }
      }
   }

    private boolean makePillar(World worldIn, BlockPos pos, int totalCheck, int blocks) {
        pos = pos.above();
        int times = 0;
        Block look = worldIn.getBlockState(pos).getBlock();

        while (blocks > 0) {
            if (look == SRPBlocks.ParasiteStain.get()) {
                ++times;
                pos = pos.above();
                look = worldIn.getBlockState(pos).getBlock();
                if (times >= totalCheck) {
                    return true;
                }
            } else {
                ++times;
                boolean reached = times >= totalCheck;
                --blocks;
                this.placePillarBlock(worldIn, pos, 0 >= blocks);
                pos = pos.above();
                look = worldIn.getBlockState(pos).getBlock();
                if (reached) {
                    return true;
                }
            }
        }
        return false;
    }

    protected void placePillarBlock(World worldIn, BlockPos pos, boolean checkCanister) {
        int range = 10;
        for (int x = pos.getX() - range; pos.getX() + range >= x; ++x) {
            for (int z = pos.getZ() - range; pos.getZ() + range >= z; ++z) {
                BlockPos targetPos = new BlockPos(x, pos.getY(), z);
                BlockState targetState = worldIn.getBlockState(targetPos);
                float hardness = targetState.getDestroySpeed(worldIn, targetPos);
                if (7.0F >= hardness && !(targetState.getBlock() instanceof BlockBase)) {
                    worldIn.setBlock(targetPos, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        worldIn.setBlock(pos, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), 3);
        if (checkCanister) {
            AxisAlignedBB itemBox = new AxisAlignedBB(pos).inflate(32.0D, 16.0D, 32.0D);
            List<ItemEntity> items = worldIn.getEntitiesOfClass(ItemEntity.class, itemBox);
            if (items.size() > 7) {
                worldIn.setBlock(pos.north(), SRPBlocks.ParasiteCanisterActive.get().defaultBlockState(), 3);
            }
        }
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.BLOCK;
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }
}
