package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.MsgSpawnPureParticles;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.handlers.BiomeUpdateQueue;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.example.scapeandrunparasites.world.biome.BiomeParasiteBase;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;

public class BlockBiomePurifier extends BlockBase {
   public BlockBiomePurifier(String name, float hardness, boolean creative, boolean tickRandom, float resistance) {
      super(Material.field_151583_m, name, hardness, creative, tickRandom, resistance);
      this.sound(SRPSoundTypes.PURIFIER);
      this.registerDefaultState(this.stateDefinition.any());
   }

   public boolean use(World worldIn, BlockPos pos, BlockState state, PlayerEntity playerIn, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      boolean flag = super.use(worldIn, pos, state, playerIn, hand, facing, hitX, hitY, hitZ);
      if (worldIn.isClientSide) {
         return flag;
      } else {
         ItemStack head = new ItemStack(playerIn.getItemBySlot(EquipmentSlotType.MAINHAND).getItem());
         if (head.getItem() != Items.AIR) {
            return flag;
         } else {
            worldIn.playSound((PlayerEntity)null, pos, SRPSounds.PURIFIER_USE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            killBiome(worldIn, pos, 16);
            worldIn.setBlock(pos, Blocks.AIR.defaultBlockState());
            double ax = (double)pos.getX() + (double)0.5F;
            double ay = (double)pos.getY() + 0.1;
            double az = (double)pos.getZ() + (double)0.5F;
            SRPNetwork.CHANNEL.sendToAllAround(new MsgSpawnPureParticles(ax, ay, az, 24, 0), new NetworkRegistry.TargetPoint(SRPSaveData.getDimId(worldIn), ax, ay, az, (double)64.0F));
            double bx = (double)pos.getX() + (double)0.5F;
            double by = (double)pos.getY() + 0.9;
            double bz = (double)pos.getZ() + (double)0.5F;
            SRPNetwork.CHANNEL.sendToAllAround(new MsgSpawnPureParticles(bx, by, bz, 24, 1), new NetworkRegistry.TargetPoint(SRPSaveData.getDimId(worldIn), bx, by, bz, (double)64.0F));
            double cx = (double)pos.getX() + (double)0.5F;
            double cy = (double)pos.getY() + (double)0.5F;
            double cz = (double)pos.getZ() + (double)0.5F;
            ParticleSpawner.spawnParticle(SRPEnumParticle.FLASH, cx, cy, cz, (double)0.0F, (double)0.0F, (double)0.0F, 0, 20, 20);
            return flag;
         }
      }
   }

   public boolean removedByPlayer(BlockState state, World world, BlockPos pos, PlayerEntity player, boolean willHarvest) {
      this.playerWillDestroy(world, pos, state, player);
      return world.setBlock(pos, Blocks.AIR.defaultBlockState(), world.isClientSide ? 11 : 3);
   }

   public void randomTick(World worldIn, BlockPos pos, BlockState state, Random rand) {
      if (!worldIn.isClientSide) {
         if (worldIn.isAreaLoaded(pos, 3)) {
            ParasiteEventWorld.setDisloWorldPhase(worldIn, SRPAttributes.EVENTPARAPURIFIER, SRPConfigSystems.chanceEventParaPurifier, 0, (BlockPos)null);
            int raan = 32;
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB((double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), (double)(pos.getX() + 1), (double)(pos.getY() + 1), (double)(pos.getZ() + 1))).inflate((double)raan);
            List<EntityParasiteBase> moblist = worldIn.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb);
            boolean oneTime = true;
            if (!moblist.isEmpty()) {
               for(EntityParasiteBase mob : moblist) {
                  if (oneTime && mob instanceof EntityPStationaryArchitect) {
                     mob.addEffect(new EffectInstance(Effects.LEVITATION, 200, 0, false, false));
                     oneTime = false;
                  }

                  mob.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 600, 1, false, false));
               }
            }

            int i1 = pos.getY();
            double l1 = (double)pos.getX();
            double i2 = (double)pos.getZ();
            raan = 5;
            int BGrange = raan;
            int BGheight = raan;

            for(int k2 = -1 * raan; k2 <= BGrange; ++k2) {
               for(int l2 = -1 * BGrange; l2 <= BGrange; ++l2) {
                  for(int j = -1 * BGheight; j <= BGheight; ++j) {
                     double i3 = l1 + (double)k2;
                     double k = (double)(i1 + j);
                     double l = i2 + (double)l2;
                     BlockPos blockpos = new BlockPos(i3, k, l);
                     BlockState iblockstate = worldIn.getBlockState(blockpos);
                     Block block = iblockstate.getBlock();
                     if (block == SRPBlocks.InfestedStain.get()) {
                        worldIn.setBlock(blockpos, SRPBlocks.InfestedStain.get().defaultBlockState().setValue(BlockInfestedStain.STAGE, 5));
                        worldIn.func_175654_a(blockpos, SRPBlocks.InfestedStain.get().defaultBlockState().setValue(BlockInfestedStain.STAGE, 5).getBlock(), 40, 5);
                     }

                     if (block == SRPBlocks.InfestedRubble.get()) {
                        worldIn.setBlock(blockpos, SRPBlocks.InfestedRubble.get().defaultBlockState().setValue(BlockInfestedRubble.STAGE, 5));
                        worldIn.func_175654_a(blockpos, SRPBlocks.InfestedRubble.get().defaultBlockState().setValue(BlockInfestedRubble.STAGE, 5).getBlock(), 40, 5);
                     }
                  }
               }
            }

         }
      }
   }

   public static void killBiome(World worldIn, BlockPos pos, int range) {
      SRPWorldData data = SRPWorldData.get(worldIn);
      int worldTime = 0;

      for(int x = pos.getX() - range; x <= pos.getX() + range; ++x) {
         for(int z = pos.getZ() - range; z <= pos.getZ() + range; ++z) {
            int age = data.nearestHeartAge(pos, true, worldTime);
            data.getDistanceSpreadByAge(age, false);
            BlockPos convert = new BlockPos(x, pos.getY(), z);
            if (worldIn.getBiome(convert) instanceof BiomeParasiteBase) {
               Biome originalBiome = worldIn.func_72959_q().func_180300_a(pos, Biomes.PLAINS);
               positionToBiome(worldIn, convert, Biome.get(originalBiome));
               BiomeUpdateQueue.enqueue(convert.getX(), convert.getY(), convert.getZ(), false, Biome.get(originalBiome), SRPSaveData.getDimId(worldIn));
            }
         }
      }

   }

   public static void positionToBiome(World worldIn, BlockPos pos, int type) {
      int inChunkX = pos.getX() & 15;
      int inChunkZ = pos.getZ() & 15;
      worldIn.registryAccess(pos).registryOrThrow()[inChunkZ << 4 | inChunkX] = (byte)type;
      worldIn.registryAccess(pos).func_76630_e();
      worldIn.func_72975_g(pos.getX(), pos.getZ(), 0, pos.getY());
   }
}
