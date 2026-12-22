package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import java.util.Objects;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SoundType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockParasiteCactus extends BlockCactus {
   private static final String NBT_PCACTUS_LAST_PUSH = "srp_pcactus_last_push";
   private static final double PUSH_H = 0.35;
   private static final double PUSH_Y = 0.08;
   private static final long PUSH_CD = 8L;

   public BlockParasiteCactus(String name, float hardness, boolean creative, float resistance) {
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.strength(hardness);
      this.friction(resistance);
      this.sound(SoundType.WOOL);
      this.noCollission(true);
      this.setHarvestLevel("axe", 0);
      if (creative) {
         this.getValue(SRPMain.SRP_CREATIVETAB);
      }

      SRPBlocks.SRP_BLOCKS.get().add(this);
      Item itemBlock;
      if (this instanceof IMetaName) {
         itemBlock = ((IMetaName)this).getItemBlock();
      } else {
         itemBlock = new BlockItem(this);
      }

      SRPItems.SRP_ITEMS.get().add(itemBlock.setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   public boolean removedByPlayer(BlockState state, World world, BlockPos pos, PlayerEntity player, boolean willHarvest) {
      if (!world.isClientSide) {
         ParasiteEventWorld.setDisloWorldPhase(world, SRPAttributes.EVENTPARABLOCKBR, SRPConfigSystems.chanceEventParaBlockB, 0, (BlockPos)null);
         SRPSaveData dataLol = SRPSaveData.get(world);
         int goo = SRPConfigSystems.disloParasiteBlock ? dataLol.getCurrentCode(SRPSaveData.getDimId(world), 25) : 0;
         if (goo != 0 && world.random.nextDouble() < SRPConfigSystems.disloParasiteBlockChance) {
            List<Entity> serverList = world.field_72996_f;
            int count = 0;

            for(int x = 0; x < serverList.size(); ++x) {
               if (serverList.get(x) instanceof EntityParasiteBase) {
                  ++count;
               }
            }

            if (count > SRPConfig.worldMobCap) {
               return super.removedByPlayer(state, world, pos, player, willHarvest);
            }

            EntityParasiteBase halo = ParasiteEventEntity.getRandomFeral(world);
            if (goo >= SRPConfigSystems.disloParasiteBlockValue1) {
               halo = ParasiteEventEntity.getRandomPrimitive(world);
            }

            if (goo >= SRPConfigSystems.disloParasiteBlockValue2) {
               halo = ParasiteEventEntity.getRandomAdapted(world);
            }

            if (goo >= SRPConfigSystems.disloParasiteBlockValue3) {
               halo = ParasiteEventEntity.getRandomPure(world);
            }

            halo.setPos((double)pos.getX() + (double)0.5F, (double)pos.getY(), (double)pos.getZ() + (double)0.5F);
            halo.finalizeSpawn(world.finalizeSpawn(new BlockPos(halo)), (ILivingEntityData)null);
            world.addFreshEntity(halo);
            world.levelEvent((PlayerEntity)null, 1026, new BlockPos(halo), 0);
            halo.particleStatus((byte)7);
            halo.addEffect(new EffectInstance(SRPPotions.EPEL_E.get(), 600, 0, false, false));
         }
      }

      return super.removedByPlayer(state, world, pos, player, willHarvest);
   }

   public boolean func_189872_a(BlockState state, Entity entityIn) {
      return !(entityIn instanceof EntityParasiteBase) ? false : super.func_189872_a(state, entityIn);
   }

   public boolean func_176586_d(World worldIn, BlockPos pos) {
      BlockState downState = worldIn.getBlockState(pos.below());
      if (downState.getBlock() != Blocks.SAND && downState.getBlock() != Blocks.field_180395_cM && downState.getBlock() != SRPBlocks.InfestedSand.get() && downState.getBlock() != this) {
         return false;
      } else {
         for(Direction f : Plane.HORIZONTAL) {
            BlockState side = worldIn.getBlockState(pos.getCollisionShape(f));
            if (side.getMaterial().isSolid() && side.getBlock() != this) {
               return false;
            }
         }

         return true;
      }
   }

   public void entityInside(World worldIn, BlockPos pos, BlockState state, Entity entityIn) {
      super.entityInside(worldIn, pos, state, entityIn);
      if (!worldIn.isClientSide) {
         if (entityIn instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity)entityIn;
            if (!player.removed) {
               long now = worldIn.getGameTime();
               long last = player.getEntityData().getLong("srp_pcactus_last_push");
               if (now - last >= 8L) {
                  player.getEntityData().putLong("srp_pcactus_last_push", now);
                  double cx = (double)pos.getX() + (double)0.5F;
                  double cz = (double)pos.getZ() + (double)0.5F;
                  double dx = player.getX() - cx;
                  double dz = player.getZ() - cz;
                  double mag = Math.sqrt(dx * dx + dz * dz);
                  if (mag < 1.0E-4) {
                     dx = (double)0.0F;
                     dz = (double)1.0F;
                     mag = (double)1.0F;
                  }

                  dx /= mag;
                  dz /= mag;
                  player.push(dx * 0.35, 0.08, dz * 0.35);
                  player.hurtMarked = true;
               }
            }
         }
      }
   }
}
