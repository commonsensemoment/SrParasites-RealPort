package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockBase extends Block {
    public BlockBase(AbstractBlock.Properties properties) {
        super(properties);
    }

    public BlockBase(Material material, float hardness, boolean tickRandom) {
        super(createProps(material, hardness, hardness, tickRandom));
    }

    public BlockBase(Material material, float hardness, boolean tickRandom, float resistance) {
        super(createProps(material, hardness, resistance, tickRandom));
    }

    public BlockBase(Material material, String name, float hardness, boolean creative, boolean tickRandom) {
        this(material, hardness, tickRandom);
    }

    public BlockBase(Material material, String name, float hardness, boolean creative, boolean tickRandom, float resistance) {
        this(material, hardness, tickRandom, resistance);
    }

    protected static AbstractBlock.Properties createProps(Material material, float hardness, float resistance, boolean tickRandom) {
        AbstractBlock.Properties props = AbstractBlock.Properties.of(material)
                .strength(hardness, resistance);
        if (tickRandom) {
            props.randomTicks();
        }
        return props;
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
               count = 0;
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
}
