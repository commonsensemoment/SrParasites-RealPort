package com.example.scapeandrunparasites.block;

import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.tile.TileEntityNodeRelay;
import com.example.scapeandrunparasites.entity.tile.TileEntityRelayController;
import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockRelayController extends Block {
   public static final PropertyDirection FACING;

   public BlockRelayController(String name) {
      super(Material.METAL);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.strength(3.0F);
      this.friction(10.0F);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
      this.getValue(SRPMain.SRP_CREATIVETAB);
      SRPBlocks.SRP_BLOCKS.get().add(this);
   }

   public BlockRenderType getRenderShape(BlockState state) {
      return BlockRenderType.MODEL;
   }

   public boolean getShape(BlockState state) {
      return false;
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(FACING);
   }

   public BlockState func_176203_a(int meta) {
      return this.defaultBlockState().setValue(FACING, Direction.func_176731_b(meta & 3));
   }

   @OnlyIn(Dist.CLIENT)
   public boolean addDestroyEffects(World world, BlockPos pos, ParticleManager manager) {
      return true;
   }

   @OnlyIn(Dist.CLIENT)
   public boolean addHitEffects(BlockState state, World world, RayTraceResult target, ParticleManager manager) {
      return true;
   }

   public int getValue(BlockState state) {
      return ((Direction)state.getValue(FACING)).get2DDataValue();
   }

   public BlockState func_180642_a(World world, BlockPos pos, Direction side, float hitX, float hitY, float hitZ, int meta, LivingEntity placer) {
      return this.defaultBlockState().setValue(FACING, Direction.NORTH);
   }

   private static void spawnBreakSmoke(World world, BlockPos pos) {
      if (!world.isClientSide) {
         if (world instanceof ServerWorld) {
            ServerWorld ws = (ServerWorld)world;
            Random r = world.random;

            for(int dx = -1; dx <= 1; ++dx) {
               for(int dz = -1; dz <= 1; ++dz) {
                  int puffs = dx == 0 && dz == 0 ? 10 : 6;

                  for(int i = 0; i < puffs; ++i) {
                     double x = (double)pos.getX() + (double)0.5F + (double)dx + (r.nextDouble() - (double)0.5F) * 0.9;
                     double y = (double)pos.getY() + 0.05 + r.nextDouble() * 0.3;
                     double z = (double)pos.getZ() + (double)0.5F + (double)dz + (r.nextDouble() - (double)0.5F) * 0.9;
                     double vx = (r.nextDouble() - (double)0.5F) * 0.04;
                     double vy = 0.08 + r.nextDouble() * 0.06;
                     double vz = (r.nextDouble() - (double)0.5F) * 0.04;
                     ws.sendParticles(ParticleTypes.SMOKE_LARGE, x, y, z, 1, vx, vy, vz, (double)0.0F, new int[0]);
                  }
               }
            }

            ws.sendParticles(ParticleTypes.SMOKE_LARGE, (double)pos.getX() + (double)0.5F, (double)pos.getY() + (double)1.0F, (double)pos.getZ() + (double)0.5F, 10, 0.35, 0.45, 0.35, (double)0.0F, new int[0]);
            ws.sendParticles(ParticleTypes.SMOKE_LARGE, (double)pos.getX() + (double)0.5F, (double)pos.getY() + 1.6, (double)pos.getZ() + (double)0.5F, 6, (double)0.25F, 0.35, (double)0.25F, (double)0.0F, new int[0]);
         }
      }
   }

   public void onRemove(World world, BlockPos pos, BlockState state) {
      spawnBreakSmoke(world, pos);
      super.onRemove(world, pos, state);
   }

   public boolean hasTileEntity(BlockState state) {
      return true;
   }

   public TileEntity createTileEntity(World world, BlockState state) {
      return new TileEntityRelayController();
   }

   public Block.EnumOffsetType func_176218_Q() {
      return EnumOffsetType.NONE;
   }

   public boolean use(World world, BlockPos pos, BlockState state, PlayerEntity player, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      if (world.isClientSide) {
         return true;
      } else {
         player.openGui("srparasites", 0, world, pos.getX(), pos.getY(), pos.getZ());
         return true;
      }
   }

   public void onRemove(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (!world.isClientSide) {
         TileEntity te = world.getBlockEntity(pos);
         if (te instanceof TileEntityRelayController) {
            TileEntityRelayController ctrl = (TileEntityRelayController)te;
            Direction facing = (Direction)state.getValue(FACING);
            List<BlockPos> nodes = this.computeNodePositions(pos, facing);
            List<BlockPos> toClear = new ArrayList();

            for(BlockPos p : nodes) {
               if (!world.isEmptyBlock(p)) {
                  BlockState s = world.getBlockState(p);
                  Block b = s.getBlock();
                  if (!b.canSurvive(world, p) && !s.getMaterial().func_76222_j()) {
                     if (placer instanceof PlayerEntity) {
                        ((PlayerEntity)placer).displayClientMessage(new TranslationTextComponent("block.srparasites.relay_controller.no_space", new Object[0]), true);
                     }

                     world.destroyBlock(pos, true);
                     return;
                  }

                  toClear.add(p);
               }
            }

            for(BlockPos p : toClear) {
               world.removeBlock(p);
            }

            for(BlockPos p : nodes) {
               world.setBlock(p, SRPBlocks.NODE_RELAY.get().defaultBlockState(), 2);
               TileEntity nte = world.getBlockEntity(p);
               if (nte instanceof TileEntityNodeRelay) {
                  ((TileEntityNodeRelay)nte).setControllerPos(pos);
               }
            }

            ctrl.setChildPositions(nodes);
            ctrl.setFormed(true);
            ctrl.setChanged();
         }
      }
   }

   public void playerWillDestroy(World world, BlockPos pos, BlockState state, PlayerEntity player) {
      if (!world.isClientSide) {
         TileEntity te = world.getBlockEntity(pos);
         if (te instanceof TileEntityRelayController) {
            ((TileEntityRelayController)te).dismantle();
         }
      }

      super.playerWillDestroy(world, pos, state, player);
   }

   private List<BlockPos> computeNodePositions(BlockPos origin, Direction facingIgnored) {
      List<BlockPos> out = new ArrayList();
      List<BlockPos> rel = new ArrayList();

      for(int dx = -1; dx <= 1; ++dx) {
         for(int dz = -1; dz <= 1; ++dz) {
            if (dx != 0 || dz != 0) {
               rel.add(new BlockPos(dx, 0, dz));
            }
         }
      }

      for(int y = 1; y <= 3; ++y) {
         for(int dx = -1; dx <= 1; ++dx) {
            for(int dz = -1; dz <= 1; ++dz) {
               rel.add(new BlockPos(dx, y, dz));
            }
         }
      }

      for(int y = 4; y <= 6; ++y) {
         rel.add(new BlockPos(0, y, 0));
      }

      for(BlockPos r : rel) {
         out.add(origin.offset(r.getX(), r.getY(), r.getZ()));
      }

      return out;
   }

   static {
      FACING = PropertyDirection.func_177712_a("facing", Plane.HORIZONTAL);
   }
}
