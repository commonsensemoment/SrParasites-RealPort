package com.example.scapeandrunparasites.block;

import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.fx.ClientSRPParticles;
import com.example.scapeandrunparasites.client.fx.ParticleInfestedLeaf;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.IntegerProperty;
import net.minecraft.stats.Stats;
import net.minecraft.util.Direction;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockLeafLike extends Block implements IShearable {
   public static final IntegerProperty DECAY_AGE = IntegerProperty.create("decay_age", 0, 5);
   private static final int BASE_FALSE_APPLE_CHANCE = 40;

   public BlockLeafLike(String regName) {
      super(Material.LEAVES);
      this.setRegistryName(regName);
      this.canConnectTo("srparasites." + regName);
      this.strength(0.2F);
      this.sound(SoundType.GRASS);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.noCollission(true);
      this.registerDefaultState(this.stateDefinition.any().setValue(DECAY_AGE, 0));
      SRPBlocks.SRP_BLOCKS.get().add(this);
      SRPItems.SRP_ITEMS.get().add((new BlockItem(this)).setRegistryName(this.getRegistryName()));
   }

   public void randomTick(World world, BlockPos pos, BlockState state, Random rand) {
      if (!world.isClientSide) {
         if (this.touchingAnySRP(world, pos)) {
            int age = (Integer)state.getValue(DECAY_AGE);
            if (age > 0 && rand.nextInt(6) == 0) {
               world.setBlock(pos, state.setValue(DECAY_AGE, age - 1), 2);
            }

         } else {
            int age = (Integer)state.getValue(DECAY_AGE);
            if (rand.nextInt(12) == 0) {
               if (age < 5) {
                  world.setBlock(pos, state.setValue(DECAY_AGE, age + 1), 2);
               } else {
                  world.destroyBlock(pos, true);
               }
            }

         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public void animateTick(BlockState state, World world, BlockPos pos, Random rand) {
      if (world.isClientSide) {
         if (world.isEmptyBlock(pos.below())) {
            if (rand.nextInt(14) == 0) {
               if (ClientSRPParticles.canSpawn()) {
                  double x = (double)pos.getX() + 0.2 + rand.nextDouble() * 0.6;
                  double y = (double)pos.getY() + 0.95;
                  double z = (double)pos.getZ() + 0.2 + rand.nextDouble() * 0.6;
                  Particle p = new ParticleInfestedLeaf(world, x, y, z);
                  ClientSRPParticles.fx().add(p);
                  ClientSRPParticles.onSpawn();
               }
            }
         }
      }
   }

   private boolean touchingAnySRP(World world, BlockPos pos) {
      for(Direction f : Direction.field_82609_l) {
         BlockPos n = pos.getCollisionShape(f);
         BlockState s = world.getBlockState(n);
         Block b = s.getBlock();
         ResourceLocation key = (ResourceLocation)Block.field_149771_c.func_177774_c(b);
         if (key != null && "srparasites".equals(key.getNamespace())) {
            return true;
         }
      }

      return false;
   }

   public void getDrops(NonNullList<ItemStack> drops, IBlockReader world, BlockPos pos, BlockState state, int fortune) {
      int chance = Math.max(1, 40 - 8 * fortune);
      Random rand = world instanceof World ? ((World)world).random : new Random();
      if (rand.nextInt(chance) == 0) {
         drops.add(new ItemStack(SRPItems.falseapple.get()));
      }

   }

   public int func_149679_a(int fortune, Random random) {
      return 0;
   }

   public boolean canSilkHarvest(World world, BlockPos pos, BlockState state, PlayerEntity player) {
      return false;
   }

   public boolean isShearable(ItemStack item, IBlockReader world, BlockPos pos) {
      return item.getItem() instanceof ItemShears || item.getItem() == Items.field_151097_aZ;
   }

   public boolean isFlammable(IBlockReader world, BlockPos pos, Direction face) {
      return true;
   }

   public int getFlammability(IBlockReader world, BlockPos pos, Direction face) {
      return 60;
   }

   public int getFireSpreadSpeed(IBlockReader world, BlockPos pos, Direction face) {
      return 30;
   }

   public List<ItemStack> onSheared(ItemStack item, IBlockReader world, BlockPos pos, int fortune) {
      List<ItemStack> ret = new ArrayList();
      ret.add(new ItemStack(Item.byBlock(this), 1, this.getValue(((World)world).getBlockState(pos))));
      return ret;
   }

   public void func_180657_a(World world, PlayerEntity player, BlockPos pos, BlockState state, TileEntity te, ItemStack tool) {
      if (!world.isClientSide && tool != null && this.isShearable(tool, world, pos)) {
         for(ItemStack drop : this.onSheared(tool, world, pos, 0)) {
            func_180635_a(world, pos, drop);
         }

         if (tool.getItem() instanceof ItemShears) {
            tool.hurtAndBreak(1, player);
         }

         player.awardStat(Stats.func_188055_a(this));
         world.removeBlock(pos);
      } else {
         super.func_180657_a(world, player, pos, state, te, tool);
      }

   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(DECAY_AGE);
   }

   public BlockState func_176203_a(int meta) {
      int age = Math.max(0, Math.min(5, meta & 7));
      return this.defaultBlockState().setValue(DECAY_AGE, age);
   }

   public int getValue(BlockState state) {
      return (Integer)state.getValue(DECAY_AGE);
   }

   @OnlyIn(Dist.CLIENT)
   public boolean skipRendering(BlockState state, IBlockReader world, BlockPos pos, Direction side) {
      BlockState neighbor = world.getBlockState(pos.getCollisionShape(side));
      return neighbor.getBlock() != this || !neighbor.func_185914_p();
   }

   public boolean getShape(BlockState state) {
      return false;
   }
}
