package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockEscaBulb extends BlockBase {
   public BlockEscaBulb(String name) {
      this(name, true);
   }

   public BlockEscaBulb(String name, boolean creative) {
      super(Material.GLASS, name, 0.0F, creative, false);
      this.sound(SRPSoundTypes.FLESH_LIGHT);
      this.func_149715_a(1.0F);
   }

   public void animateTick(BlockState state, World world, BlockPos pos, Random rand) {
      if (rand.nextFloat() < 0.5F) {
         double x = (double)pos.getX() + 0.2 + rand.nextDouble() * 0.6;
         double y = (double)pos.getY() + 3.05 + rand.nextDouble() * 0.9;
         double z = (double)pos.getZ() + 0.2 + rand.nextDouble() * 0.6;
         ParticleSpawner.spawnParticle(SRPEnumParticle.BLOOD, x, y, z, (double)0.0F, (double)0.0F, (double)0.0F, 0, 0, 0);
      }

   }

   public boolean getShape(BlockState state) {
      return false;
   }
}
