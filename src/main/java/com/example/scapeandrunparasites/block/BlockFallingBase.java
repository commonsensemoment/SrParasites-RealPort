package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.Objects;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockFallingBase extends FallingBlock {
   public BlockFallingBase(Material material, String name, float hardness, boolean creative, boolean tickRandom) {
      super(material);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.strength(hardness);
      this.noCollission(tickRandom);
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

   public BlockFallingBase(Material material, String name, float hardness, boolean creative, boolean tickRandom, float resistance) {
      this(material, name, hardness, creative, tickRandom);
      this.friction(resistance);
   }

   public boolean removedByPlayer(BlockState state, World world, BlockPos pos, PlayerEntity player, boolean willHarvest) {
      if (!world.isClientSide) {
         ParasiteEventWorld.setDisloWorldPhase(world, SRPAttributes.EVENTPARABLOCKBR, SRPConfigSystems.chanceEventParaBlockB, 0, (BlockPos)null);
         SRPSaveData dataLol = SRPSaveData.get(world);
         int goo = SRPConfigSystems.disloParasiteBlock ? dataLol.getCurrentCode(SRPSaveData.getDimId(world), 25) : 0;
         if (goo != 0 && world.random.nextDouble() < SRPConfigSystems.disloParasiteBlockChance) {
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
}
