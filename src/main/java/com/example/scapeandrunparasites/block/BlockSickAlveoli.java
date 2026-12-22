package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPSoundTypes;
import java.util.Collections;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockSickAlveoli extends BlockBase implements IShearable {
   public BlockSickAlveoli() {
      super(Material.CLAY, "sick_alveoli", 1.0F, true, true);
      this.sound(SRPSoundTypes.FLESH);
   }

   public boolean getShape(BlockState s) {
      return false;
   }

   public boolean doesSideBlockRendering(BlockState s, IBlockReader w, BlockPos p, Direction f) {
      return false;
   }

   public void stepOn(World world, BlockPos pos, Entity entity) {
      if (entity instanceof LivingEntity) {
         ((LivingEntity)entity).addEffect(new EffectInstance(Effects.POISON, 40, 0));
      }

   }

   public boolean isShearable(ItemStack item, IBlockReader world, BlockPos pos) {
      return true;
   }

   public List<ItemStack> onSheared(ItemStack item, IBlockReader world, BlockPos pos, int fortune) {
      return Collections.singletonList(new ItemStack(this));
   }
}
