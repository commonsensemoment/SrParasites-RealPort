package com.example.scapeandrunparasites.block;

import net.minecraft.block.Block;
import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Objects;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.state.IntegerProperty;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockAshenGlass extends GlassBlock implements IStagedBlock {
   public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 5);

   public BlockAshenGlass(String name) {
      this(name, true);
   }

   public BlockAshenGlass(String name, boolean creative) {
      super(Material.GLASS, true);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.strength(0.3F);
      this.sound(SoundType.GLASS);
      this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, 0));
      if (creative) {
         this.getValue(SRPMain.SRP_CREATIVETAB);
      }

      SRPBlocks.SRP_BLOCKS.get().add(this);
      Item itemBlock = new BlockItem(this);
      SRPItems.SRP_ITEMS.get().add(itemBlock.setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   public IntegerProperty getStageProperty() {
      return STAGE;
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(STAGE);
   }

   public int getValue(BlockState state) {
      return (Integer)state.getValue(STAGE);
   }

   public BlockState func_176203_a(int meta) {
      if (meta < 0) {
         meta = 0;
      }

      if (meta > 5) {
         meta = 5;
      }

      return this.defaultBlockState().setValue(STAGE, meta);
   }

   public boolean getShape(BlockState state) {
      return false;
   }

   protected boolean func_149700_E() {
      return true;
   }
}
