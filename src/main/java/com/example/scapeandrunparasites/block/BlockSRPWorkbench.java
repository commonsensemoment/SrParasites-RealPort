package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Objects;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockSRPWorkbench extends BlockWorkbench {
   public BlockSRPWorkbench(String name, float hardness, boolean creative, float resistance) {
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.strength(hardness);
      this.friction(resistance);
      this.sound(SoundType.WOOD);
      if (creative) {
         this.getValue(SRPMain.SRP_CREATIVETAB);
      }

      SRPBlocks.SRP_BLOCKS.get().add(this);
      Item itemBlock = new BlockItem(this);
      SRPItems.SRP_ITEMS.get().add(itemBlock.setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   public boolean use(World world, BlockPos pos, BlockState state, PlayerEntity player, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      if (world.isClientSide) {
         return true;
      } else {
         player.openGui(SRPMain.instance, 102, world, pos.getX(), pos.getY(), pos.getZ());
         return true;
      }
   }
}
