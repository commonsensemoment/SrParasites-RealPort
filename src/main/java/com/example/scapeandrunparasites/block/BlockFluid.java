package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.compatibility.ModCompatibility;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPFluids;
import com.example.scapeandrunparasites.init.SRPPotions;
import java.util.Random;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.stats.Stats;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockFluid extends BlockFluidClassic {
   private final boolean pushesEntity;
   private static final Material DEADBLOOD_MATERIAL;

   public BlockFluid(String name, Fluid fluid, Material material, boolean pushEntities) {
      super(fluid, DEADBLOOD_MATERIAL);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.pushesEntity = pushEntities;
      SRPBlocks.SRP_BLOCKS.get().add(this);
   }

   public BlockRenderType getRenderShape(BlockState state) {
      return BlockRenderType.MODEL;
   }

   public boolean getPushesEntity() {
      return this.pushesEntity;
   }

   public Vector3d func_176197_a(World world, BlockPos pos, Entity entity, Vector3d vec) {
      return this.getPushesEntity() ? super.func_176197_a(world, pos, entity, vec) : vec;
   }

   public boolean causesDownwardCurrent(IBlockReader worldIn, BlockPos pos, Direction side) {
      BlockState iblockstate = worldIn.getBlockState(pos);
      Block block = iblockstate.getBlock();
      Material material = iblockstate.getMaterial();
      if (material == this.field_149764_J) {
         return false;
      } else if (side == Direction.UP) {
         return true;
      } else if (material == Material.ICE) {
         return false;
      } else {
         boolean flag = func_193382_c(block) || block instanceof StairsBlock;
         return !flag && iblockstate.func_193401_d(worldIn, pos, side) == BlockFaceShape.SOLID;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public void animateTick(BlockState state, World world, BlockPos pos, Random rand) {
      super.animateTick(state, world, pos, rand);
      if (this.isCalmDeadBloodSurface(world, pos) && rand.nextInt(90) == 0) {
         double x = (double)pos.getX() + (double)0.25F + rand.nextDouble() * (double)0.5F;
         double y = (double)pos.getY() + 1.02;
         double z = (double)pos.getZ() + (double)0.25F + rand.nextDouble() * (double)0.5F;
         double dx = (rand.nextDouble() - (double)0.5F) * 0.01;
         double dy = 0.02 + rand.nextDouble() * 0.01;
         double dz = (rand.nextDouble() - (double)0.5F) * 0.01;
         Minecraft.getInstance().particleEngine.func_178927_a(ParticleTypes.CLOUD.func_179348_c(), x, y, z, dx, dy, dz, new int[0]);
         if (rand.nextInt(3) == 0) {
            float r = 0.12F;
            float g = 0.28F;
            float b = 0.1F;
            Minecraft.getInstance().particleEngine.func_178927_a(ParticleTypes.SPELL_MOB_AMBIENT.func_179348_c(), x, y + 0.02, z, (double)r, (double)g, (double)b, new int[0]);
         }
      }

   }

   @OnlyIn(Dist.CLIENT)
   private boolean isCalmDeadBloodSurface(World world, BlockPos pos) {
      if (!this.isSourceBlock(world, pos)) {
         return false;
      } else {
         int same = 0;

         for(Direction f : Direction.field_176754_o) {
            if (this.getQuantaValue(world, pos.getCollisionShape(f)) > 0) {
               ++same;
               if (same >= 3) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public Boolean isEntityInsideMaterial(IBlockReader world, BlockPos blockpos, BlockState iblockstate, Entity entity, double yToTest, Material materialIn, boolean testingHead) {
      Boolean collides = super.isEntityInsideMaterial(world, blockpos, iblockstate, entity, yToTest, materialIn == Material.WATER ? iblockstate.getMaterial() : materialIn, testingHead);
      return collides == null ? materialIn == Material.WATER : collides;
   }

   public void entityInside(World world, BlockPos pos, BlockState state, Entity entity) {
      super.entityInside(world, pos, state, entity);
      if (entity instanceof EntityParasiteBase) {
         ((LivingEntity)entity).heal(1.0F);
      } else {
         entity.xd *= 0.85;
         entity.zd *= 0.85;
         if (entity.yd < (double)0.0F) {
            entity.yd *= 0.92;
         }

         entity.fallDistance = 0.0F;
         if (!world.isClientSide && entity instanceof LivingEntity) {
            this.attackEntityAsMobMinimum((LivingEntity)entity, 0.1F);
            if (!ModCompatibility.FLUIDLOGGED_API && !this.isHeadInDeadBlood(world, entity)) {
               return;
            }

            LivingEntity mob = (LivingEntity)entity;
            int CORRO_DUR = 100;
            int VIRA_DUR = 200;
            Effect CORRO = SRPPotions.CORRO_E.get();
            Effect VIRA = SRPPotions.VIRA_E.get();
            EffectInstance curCorro = mob.getEffect(CORRO);
            if (curCorro == null || curCorro.getDuration() < 20) {
               mob.addEffect(new EffectInstance(CORRO, 100, 0, false, false));
            }

            EffectInstance curVira = mob.getEffect(VIRA);
            if (curVira == null || curVira.getDuration() < 20) {
               mob.addEffect(new EffectInstance(VIRA, 200, 1, false, false));
            }
         }

      }
   }

   private boolean isHeadInDeadBlood(World world, Entity entity) {
      if (entity == null) {
         return false;
      } else {
         double eyeY = entity.getY() + (double)entity.getStandingEyeHeight();
         BlockPos headPos = new BlockPos(entity.getX(), eyeY, entity.getZ());
         BlockState state = world.getBlockState(headPos);
         Block b = state.getBlock();
         if (b instanceof IFluidBlock) {
            return ((IFluidBlock)b).getFluid() == SRPFluids.DEADBLOOD_FLUID;
         } else {
            return false;
         }
      }
   }

   public boolean attackEntityAsMobMinimum(LivingEntity target, float MinimumDamage) {
      if (MinimumDamage <= 0.0F) {
         return false;
      } else {
         float f1 = target.getHealth();
         if (f1 <= 0.0F) {
            return false;
         } else if (target instanceof PlayerEntity && ((PlayerEntity)target).abilities.instabuild) {
            return false;
         } else {
            DamageSource s = DamageSource.MAGIC;
            float damage = 0.0F;
            if (target.hasEffect(SRPPotions.VIRA_E.get())) {
               damage = MinimumDamage * (float)(target.getEffect(SRPPotions.VIRA_E.get()).getAmplifier() + 1);
            }

            damage += MinimumDamage;

            try {
               target.func_110142_aN().func_94547_a(s, f1, damage);
            } catch (Exception var12) {
            }

            if (target.getAbsorptionAmount() > 0.0F) {
               target.setHealth(f1 - damage / 2.0F);
               target.func_110149_m(target.getAbsorptionAmount() - damage / 2.0F);
            } else {
               target.setHealth(f1 - damage);
            }

            target.level.broadcastEntityEvent(target, (byte)2);
            if (target.getHealth() <= 0.0F) {
               ItemStack itemstack = null;

               for(Hand enumhand : Hand.values()) {
                  ItemStack itemstack1 = target.getItemInHand(enumhand);
                  if (itemstack1.getItem() == Items.TOTEM_OF_UNDYING) {
                     itemstack = itemstack1.copy();
                     itemstack1.shrink(1);
                     break;
                  }
               }

               if (itemstack != null) {
                  if (target instanceof ServerPlayerEntity) {
                     ServerPlayerEntity entityplayermp = (ServerPlayerEntity)target;
                     entityplayermp.awardStat(Stats.func_188057_b(Items.TOTEM_OF_UNDYING));
                     CriteriaTriggers.USED_TOTEM.trigger(entityplayermp, itemstack);
                  }

                  target.setHealth(1.0F);
                  target.removeAllEffects();
                  target.addEffect(new EffectInstance(Effects.HUNGER, 900, 1));
                  target.addEffect(new EffectInstance(Effects.ABSORPTION, 100, 1));
                  target.level.broadcastEntityEvent(target, (byte)35);
               } else {
                  target.die(s);
               }
            }

            return true;
         }
      }
   }

   static {
      DEADBLOOD_MATERIAL = new MaterialLiquid(MapColor.field_151655_K);
   }
}
