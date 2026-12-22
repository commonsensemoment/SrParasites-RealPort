package com.example.scapeandrunparasites.block;

import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDod;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSIII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSIV;
import com.example.scapeandrunparasites.util.LangHelper;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.state.IntegerProperty;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

public class BlockNodeLamp extends BlockBase {
   public static final BooleanProperty POWERED = BooleanProperty.create("powered");
   public static final IntegerProperty RANGE_LEVEL = IntegerProperty.create("range_level", 0, 5);

   public BlockNodeLamp() {
      super(Material.field_151591_t, "node_redstone_lamp", 0.3F, true, true);
      this.sound(SoundType.GLASS);
      this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false).setValue(RANGE_LEVEL, 0));
      this.noCollission(true);
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(POWERED, RANGE_LEVEL);
   }

   public BlockState func_176203_a(int meta) {
      boolean powered = (meta & 8) != 0;
      int level = meta & 7;
      return this.defaultBlockState().setValue(POWERED, powered).setValue(RANGE_LEVEL, level);
   }

   public int getValue(BlockState state) {
      int meta = (Integer)state.getValue(RANGE_LEVEL);
      if ((Boolean)state.getValue(POWERED)) {
         meta |= 8;
      }

      return meta;
   }

   public boolean func_149744_f(BlockState state) {
      return false;
   }

   public int func_180656_a(BlockState state, IBlockReader world, BlockPos pos, Direction side) {
      return 0;
   }

   public int func_176211_b(BlockState state, IBlockReader world, BlockPos pos, Direction side) {
      return 0;
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState state, World world, BlockPos pos) {
      return (Integer)state.getValue(RANGE_LEVEL) * 3;
   }

   public void randomTick(World world, BlockPos pos, BlockState state, Random rand) {
      if (!world.isClientSide) {
         this.updateLampState(world, pos, state);
         world.getBlockTicks().scheduleTick(pos, this, 100);
      }

   }

   public void onPlace(BlockState state, World world, BlockPos pos, BlockState oldState, boolean isMoving) {
      super.onPlace(state, world, pos, oldState, isMoving);
      if (!world.isClientSide) {
         this.updateLampState(world, pos, state);
         world.getBlockTicks().scheduleTick(pos, this, 20);
      }

   }

   public void createBlockStateDefinition(BlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
      if (!world.isClientSide) {
         this.updateLampState(world, pos, state);
      }

   }

   private boolean updateLampState(World world, BlockPos pos, BlockState state) {
      int newLevel = 0;
      List<Entity> entities = world.getEntitiesOfClass(Entity.class, (new AxisAlignedBB(pos)).inflate((double)250.0F));
      double nearestDistSq = Double.MAX_VALUE;

      for(Entity e : entities) {
         if (e != null && e.isAlive() && (e instanceof EntityDod || e instanceof EntityDodSII || e instanceof EntityDodSIII || e instanceof EntityDodSIV)) {
            double distSq = e.func_174818_b(pos);
            if (distSq < nearestDistSq) {
               nearestDistSq = distSq;
            }
         }
      }

      if (nearestDistSq <= (double)2500.0F) {
         newLevel = 5;
      } else if (nearestDistSq <= (double)5625.0F) {
         newLevel = 4;
      } else if (nearestDistSq <= (double)10000.0F) {
         newLevel = 3;
      } else if (nearestDistSq <= (double)22500.0F) {
         newLevel = 2;
      } else if (nearestDistSq <= (double)40000.0F) {
         newLevel = 1;
      } else if (nearestDistSq <= (double)62500.0F) {
         newLevel = 0;
      }

      boolean powered = newLevel > 0;
      boolean changed = powered != (Boolean)state.getValue(POWERED) || newLevel != (Integer)state.getValue(RANGE_LEVEL);
      if (changed) {
         world.setBlock(pos, state.setValue(POWERED, powered).setValue(RANGE_LEVEL, newLevel), 3);
         world.func_175664_x(pos);
         world.updateNeighbourForOutputSignal(pos, this);
      }

      return changed;
   }

   private static String distanceColored(int displayTier) {
      switch (displayTier) {
         case 0:
         default:
            return "§70";
         case 1:
            return "§c1";
         case 2:
            return "§62";
         case 3:
            return "§e3";
         case 4:
            return "§a4";
         case 5:
            return "§25";
      }
   }

   public boolean use(World world, BlockPos pos, BlockState state, PlayerEntity player, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      if (world.isClientSide) {
         return true;
      } else {
         boolean powered = (Boolean)state.getValue(POWERED);
         int maxStrength = 0;
         double nearestDistSq = Double.MAX_VALUE;

         for(Entity e : world.getEntitiesOfClass(Entity.class, (new AxisAlignedBB(pos)).inflate((double)250.0F))) {
            if (e != null && e.isAlive()) {
               int s = 0;
               if (e instanceof EntityDod) {
                  s = 1;
               } else if (e instanceof EntityDodSII) {
                  s = 2;
               } else if (e instanceof EntityDodSIII) {
                  s = 3;
               } else if (e instanceof EntityDodSIV) {
                  s = 4;
               }

               if (s > 0) {
                  if (s > maxStrength) {
                     maxStrength = s;
                  }

                  double d = e.func_174818_b(pos);
                  if (d < nearestDistSq) {
                     nearestDistSq = d;
                  }
               }
            }
         }

         int distanceTierRaw = 0;
         if (nearestDistSq != Double.MAX_VALUE) {
            if (nearestDistSq <= (double)2500.0F) {
               distanceTierRaw = 5;
            } else if (nearestDistSq <= (double)5625.0F) {
               distanceTierRaw = 4;
            } else if (nearestDistSq <= (double)10000.0F) {
               distanceTierRaw = 3;
            } else if (nearestDistSq <= (double)22500.0F) {
               distanceTierRaw = 2;
            } else if (nearestDistSq <= (double)40000.0F) {
               distanceTierRaw = 1;
            } else if (nearestDistSq <= (double)62500.0F) {
               distanceTierRaw = 0;
            }
         }

         if (!powered) {
            maxStrength = 0;
            distanceTierRaw = 0;
         }

         int displayDistanceTier = distanceTierRaw == 0 ? 0 : 6 - distanceTierRaw;
         String strengthLabel = maxStrength == 0 ? "0" : LangHelper.toRoman(maxStrength);
         String distanceLabel = distanceColored(displayDistanceTier);
         player.sendFailure(new TranslationTextComponent("message.srparasites.node_lamp.strength", new Object[]{strengthLabel}));
         player.sendFailure(new TranslationTextComponent("message.srparasites.node_lamp.distance", new Object[]{distanceLabel}));
         return true;
      }
   }
}
