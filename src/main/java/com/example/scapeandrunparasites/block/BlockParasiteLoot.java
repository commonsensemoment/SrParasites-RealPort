package com.example.scapeandrunparasites.block;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.block.Block;
import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.tile.TileEntityParasiteLoot;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import com.example.scapeandrunparasites.item.ItemBlockVariant;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.state.EnumProperty;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.logging.log4j.Level;

public class BlockParasiteLoot extends BlockBase implements IMetaName {
   public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);

   public BlockParasiteLoot(Material material, String name, float hardness, boolean creative, boolean tickRandom) {
      super(material, name, hardness, creative, tickRandom);
      this.setHarvestLevel("pickaxe", 1);
      this.field_149784_t = 10;
      this.sound(SRPSoundTypes.FLESH);
      this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, BlockParasiteLoot.EnumType.COMMON));
   }

   public void randomTick(ItemGroup itemIn, NonNullList<ItemStack> items) {
      for(EnumType variant : BlockParasiteLoot.EnumType.values()) {
         items.add(new ItemStack(this, 1, variant.ordinal()));
      }

   }

   public BlockState func_176203_a(int meta) {
      return this.defaultBlockState().setValue(VARIANT, BlockParasiteLoot.EnumType.values()[meta]);
   }

   public int getValue(BlockState state) {
      return ((EnumType)state.getValue(VARIANT)).ordinal();
   }

   public ItemStack getPickBlock(BlockState state, RayTraceResult target, World world, BlockPos pos, PlayerEntity player) {
      return new ItemStack(Item.byBlock(this), 1, this.getValue(world.getBlockState(pos)));
   }

   public boolean hasTileEntity(BlockState state) {
      return true;
   }

   public boolean use(World world, BlockPos pos, BlockState state, PlayerEntity player, Hand hand, Direction side, float hitX, float hitY, float hitZ) {
      if (world.isClientSide) {
         return true;
      } else {
         TileEntity te = world.getBlockEntity(pos);
         if (te instanceof TileEntityParasiteLoot) {
            player.openGui(SRPMain.instance, 101, world, pos.getX(), pos.getY(), pos.getZ());
            return true;
         } else {
            return false;
         }
      }
   }

   public void onRemove(World worldIn, BlockPos pos, BlockState state) {
      TileEntity te = worldIn.getBlockEntity(pos);
      if (te instanceof TileEntityParasiteLoot) {
         TileEntityParasiteLoot chest = (TileEntityParasiteLoot)te;
         chest.func_174888_l();
      }

      super.onRemove(worldIn, pos, state);
   }

   @Nullable
   public TileEntity createTileEntity(World world, BlockState state) {
      return new TileEntityParasiteLoot();
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(VARIANT);
   }

   public Enum[] getVariants() {
      return BlockParasiteLoot.EnumType.values();
   }

   public void func_190948_a(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
      tooltip.add(TextFormatting.GREEN + I18n.get("tooltip.srparasites.parasite_loot", new Object[0]));
   }

   public BlockItem getItemBlock() {
      return new ItemBlockVariant(this);
   }

   @OnlyIn(Dist.CLIENT)
   public void animateTick(BlockState stateIn, World worldIn, BlockPos pos, Random rand) {
      if (worldIn.getBlockState(pos.above()).getBlock() == Blocks.AIR || worldIn.getBlockState(pos.above()).getBlock() == SRPBlocks.ParasiteBush.get()) {
         if (rand.nextDouble() <= (double)SRPConfigSystems.rsBlockParticleS) {
            double d0 = (double)pos.getX() + rand.nextDouble();
            double d1 = (double)pos.getY() + (double)2.5F;
            double d2 = (double)pos.getZ() + rand.nextDouble();
            ParticleSpawner.spawnParticle(SRPEnumParticle.SPORE, d0, d1, d2, (double)0.0F, (double)0.0F, (double)0.0F, 0, 0, 0);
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

   public static enum EnumType implements IStringSerializable {
      COMMON,
      UNCOMMON,
      RARE;

      public String getSerializedName() {
         return this.name().toLowerCase();
      }

      public String toString() {
         return this.getSerializedName();
      }
   }
}
