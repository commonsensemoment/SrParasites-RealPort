package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Objects;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class SRPDoor extends DoorBlock {
   private final String regName;
   private final Item doorItem;

   public SRPDoor(Material material, String regName) {
      super(material);
      this.regName = regName;
      this.setRegistryName("srparasites", regName);
      this.canConnectTo("srparasites." + regName);
      this.strength(material == Material.METAL ? 5.0F : 3.0F);
      this.sound(material == Material.METAL ? SoundType.METAL : SoundType.WOOD);
      SRPBlocks.SRP_BLOCKS.get().add(this);
      ItemDoor door = new ItemDoor(this);
      door.setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName()));
      door.stacksTo("srparasites." + regName);
      door;
      SRPItems.SRP_ITEMS.get().add(door);
      this.doorItem = door;
   }

   public ItemStack getPickBlock(BlockState state, RayTraceResult target, World world, BlockPos pos, PlayerEntity player) {
      return new ItemStack(this.doorItem);
   }

   public ItemStack getCloneItemStack(World worldIn, BlockPos pos, BlockState state) {
      return new ItemStack(this.doorItem);
   }
}
