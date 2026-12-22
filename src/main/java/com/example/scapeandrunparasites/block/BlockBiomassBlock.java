package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import java.util.Objects;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockBiomassBlock extends Block {
   private static final float DAMAGE_PER_HIT = 1.0F;
   private static final int APPLY_COOLDOWN_TICKS = 20;
   private static final String NBT_KEY_NEXT_APPLY = "srp_biomass_next_apply";
   private static final DamageSource SRC_BIOMASS = (new DamageSource("biomass")).bypassArmor();

   public BlockBiomassBlock(String name) {
      this(name, true);
   }

   public BlockBiomassBlock(String name, boolean creative) {
      super(Material.CLAY);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.strength(0.6F);
      this.sound(SoundType.field_185859_l);
      this.friction = 0.8F;
      this.func_149715_a(0.4F);
      if (creative) {
         this.getValue(SRPMain.SRP_CREATIVETAB);
      }

      SRPBlocks.SRP_BLOCKS.get().add(this);
      Item itemBlock = new BlockItem(this);
      SRPItems.SRP_ITEMS.get().add(itemBlock.setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   public void stepOn(World worldIn, BlockPos pos, Entity entityIn) {
      super.stepOn(worldIn, pos, entityIn);
      this.tryAffect(worldIn, pos, entityIn);
   }

   public void entityInside(World worldIn, BlockPos pos, BlockState state, Entity entityIn) {
      this.tryAffect(worldIn, pos, entityIn);
   }

   private void tryAffect(World world, BlockPos pos, Entity entity) {
      if (!world.isClientSide) {
         if (entity instanceof LivingEntity) {
            if (!(entity instanceof EntityParasiteBase)) {
               if (!(entity instanceof PlayerEntity) || !((PlayerEntity)entity).abilities.instabuild) {
                  LivingEntity mob = (LivingEntity)entity;
                  long now = world.getGameTime();
                  CompoundNBT tag = mob.getEntityData();
                  long nextAllowed = tag.getLong("srp_biomass_next_apply");
                  if (now >= nextAllowed) {
                     tag.putLong("srp_biomass_next_apply", now + 20L);
                     mob.hurt(SRC_BIOMASS, 1.0F);
                     mob.removeEffect(SRPPotions.CORRO_E.get());
                     mob.addEffect(new EffectInstance(SRPPotions.CORRO_E.get(), 100, 0, false, true));
                     mob.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 1000, 3, false, true));
                     SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), mob, 200, 1);
                  }
               }
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public void animateTick(BlockState state, World world, BlockPos pos, Random rand) {
      if (rand.nextFloat() < 0.25F) {
         double x = (double)pos.getX() + 0.2 + rand.nextDouble() * 0.6;
         double y = (double)pos.getY() + 0.05 + rand.nextDouble() * 0.9;
         double z = (double)pos.getZ() + 0.2 + rand.nextDouble() * 0.6;
         double r = 0.1;
         double g = 0.85;
         double b = 0.2;
         world.addParticle(ParticleTypes.SPELL_MOB_AMBIENT, x, y, z, r, g, b, new int[0]);
         BlockPos above = pos.above();
         boolean openAbove = world.isEmptyBlock(above) || !world.getBlockState(above).isSideSolid(world, above, Direction.DOWN);
         if (openAbove) {
            ParticleSpawner.spawnParticle(SRPEnumParticle.DOT, x, y, z, (double)0.0F, (double)0.0F, (double)0.0F, 165, 255, 0);
         }
      }

      BlockPos below = pos.below();
      boolean openBelow = world.isEmptyBlock(below) || !world.getBlockState(below).isSideSolid(world, below, Direction.UP);
      if (openBelow && rand.nextFloat() < 0.1F) {
         double x = (double)pos.getX() + (double)0.25F + rand.nextDouble() * (double)0.5F;
         double y = (double)pos.getY() + 0.01;
         double z = (double)pos.getZ() + (double)0.25F + rand.nextDouble() * (double)0.5F;
         double vx = (rand.nextDouble() - (double)0.5F) * 0.02;
         double vy = -0.07 - rand.nextDouble() * 0.03;
         double vz = (rand.nextDouble() - (double)0.5F) * 0.02;
         world.addParticle(ParticleTypes.SLIME, x, y, z, vx, vy, vz, new int[0]);
      }

   }
}
