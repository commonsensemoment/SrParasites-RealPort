package com.example.scapeandrunparasites.block;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.PushReaction;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockParasiteBarrier extends BlockBase {
   public BlockParasiteBarrier() {
      super(Material.field_175972_I, "parasite_barrier", -1.0F, true, true, 6000000.0F);
      this.func_149722_s();
      this.friction(6000000.0F);
      this.sound(SoundType.STONE);
   }

   public boolean hasTileEntity(BlockState state) {
      return true;
   }

   @Nullable
   public TileEntity createTileEntity(World world, BlockState state) {
      return new TileEntityParasiteBarrier();
   }

   public void onPlace(BlockState state, World w, BlockPos pos, BlockState oldState, boolean isMoving) {
      super.onPlace(state, w, pos, oldState, isMoving);
      if (!w.isClientSide) {
         TileEntity te = w.getBlockEntity(pos);
         if (te instanceof TileEntityParasiteBarrier) {
            TileEntityParasiteBarrier b = (TileEntityParasiteBarrier)te;
            b.initCenterFromPos(pos);
            b.scrubMobsAroundField();
         }
      }

   }

   public void onRemove(World w, BlockPos pos, BlockState state) {
      super.onRemove(w, pos, state);
      w.func_175713_t(pos);
   }

   public boolean use(World w, BlockPos pos, BlockState st, PlayerEntity pl, Hand hand, Direction f, float hitX, float hitY, float hitZ) {
      if (w.isClientSide) {
         return true;
      } else if (!canConfigure(pl)) {
         if (pl instanceof ServerPlayerEntity) {
            TranslationTextComponent msg = new TranslationTextComponent("msg.srparasites.barrier.no_permission", new Object[0]);
            msg.withStyle((new Style()).func_150238_a(TextFormatting.RED));
            ((ServerPlayerEntity)pl).sendFailure(msg);
         }

         return true;
      } else {
         TileEntity te = w.getBlockEntity(pos);
         if (te instanceof TileEntityParasiteBarrier) {
            TileEntityParasiteBarrier b = (TileEntityParasiteBarrier)te;
            int r = b.getRadiusChunks();
            r = r % 10 + 1;
            b.setRadiusChunks(r);
            if (pl instanceof ServerPlayerEntity) {
               TranslationTextComponent msg = new TranslationTextComponent("msg.srparasites.barrier.radius_set", new Object[]{r});
               msg.withStyle((new Style()).func_150238_a(TextFormatting.GREEN));
               ((ServerPlayerEntity)pl).sendFailure(msg);
            }
         }

         return true;
      }
   }

   private static boolean canConfigure(PlayerEntity pl) {
      if (pl.abilities.instabuild) {
         return true;
      } else {
         return pl instanceof ServerPlayerEntity ? ((ServerPlayerEntity)pl).hasPermission(2, "srpbarrier") : false;
      }
   }

   public boolean getShape(BlockState s) {
      return true;
   }

   public boolean isNormalCube(BlockState s, IBlockReader w, BlockPos p) {
      return true;
   }

   public boolean func_185481_k(BlockState s) {
      return true;
   }

   public boolean func_176205_b(IBlockReader w, BlockPos p) {
      return false;
   }

   @Nullable
   public AxisAlignedBB func_180646_a(BlockState s, IBlockReader w, BlockPos p) {
      return field_185505_j;
   }

   public BlockRenderType getRenderShape(BlockState s) {
      return BlockRenderType.MODEL;
   }

   public boolean skipRendering(BlockState state, IBlockReader world, BlockPos pos, Direction side) {
      BlockState adj = world.getBlockState(pos.getCollisionShape(side));
      return adj.getBlock() != this || super.skipRendering(state, world, pos, side);
   }

   public float func_176195_g(BlockState state, World world, BlockPos pos) {
      return -1.0F;
   }

   public boolean canEntityDestroy(BlockState state, IBlockReader world, BlockPos pos, Entity entity) {
      return false;
   }

   public boolean dropFromExplosion(Explosion explosionIn) {
      return false;
   }

   public void onBlockExploded(World world, BlockPos pos, Explosion explosion) {
   }

   public PushReaction getPistonPushReaction(BlockState state) {
      return PushReaction.BLOCK;
   }

   public static class ItemBlockParasiteBarrier extends BlockItem {
      public ItemBlockParasiteBarrier(Block block) {
         super(block);
      }

      @OnlyIn(Dist.CLIENT)
      public void appendHoverText(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
         tooltip.add(TextFormatting.RED + I18n.get("tooltip.srparasites.parasite_barrier.creative_only", new Object[0]));
         tooltip.add(TextFormatting.WHITE + I18n.get("tooltip.srparasites.parasite_barrier.desc1", new Object[0]));
         tooltip.add(TextFormatting.WHITE + I18n.get("tooltip.srparasites.parasite_barrier.desc2", new Object[0]));
      }
   }
}
