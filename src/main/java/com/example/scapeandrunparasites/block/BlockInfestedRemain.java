package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPBeckon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrol;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPResidueFireManager;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.biome.BiomeParasiteBase;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.Direction;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.Difficulty;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;

public class BlockInfestedRemain extends BushBlock {
    protected static final VoxelShape REMAIN_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D);
    public static final IntegerProperty SOURCE = IntegerProperty.create("source", 0, 1);
   public static final BooleanProperty INFESTED_BASE = BooleanProperty.create("infested_base");

   public BlockInfestedRemain(String name) {
      super(Material.REPLACEABLE_PLANT);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.sound(SRPSoundTypes.VOMIT);
      this.noCollission(true);
      this.registerDefaultState(this.stateDefinition.any().setValue(SOURCE, 0).setValue(INFESTED_BASE, Boolean.FALSE));
      SRPBlocks.SRP_BLOCKS.get().add(this);
      SRPItems.SRP_ITEMS.get().add((new BlockItem(this)).setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
      this.setHarvestLevel("shovel", 0);
      this.friction = 0.52F;
   }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader worldIn, BlockPos pos, ISelectionContext context) {
        return REMAIN_SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader worldIn, BlockPos pos) {
        BlockState below = worldIn.getBlockState(pos.below());
        return below.getMaterial().isSolid();
    }

   public void stepOn(World worldIn, BlockPos pos, Entity entityIn) {
      super.stepOn(worldIn, pos, entityIn);
      if (entityIn.onGround && entityIn instanceof LivingEntity && !entityIn.isShiftKeyDown()) {
         entityIn.xd *= 0.84;
         entityIn.zd *= 0.84;
      }

   }

   public void getDrops(NonNullList<ItemStack> drops, IBlockReader world, BlockPos pos, BlockState state, int fortune) {
      PlayerEntity harvester = (PlayerEntity)this.harvesters.get();
      if (harvester != null) {
         if (!harvester.abilities.instabuild) {
            ItemStack main = harvester.getMainHandItem();
            ItemStack off = harvester.getOffhandItem();
            boolean mainIsShovel = !main.isEmpty() && main.getItem().getToolClasses(main).contains("shovel");
            boolean offIsShovel = !off.isEmpty() && off.getItem().getToolClasses(off).contains("shovel");
            if (mainIsShovel || offIsShovel) {
               drops.add(new ItemStack(Item.byBlock(this)));
            }

         }
      }
   }

   private void scheduleInclineNeighbors(World world, BlockPos pos) {
      if (!world.isClientSide) {
         for(Direction f : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            BlockPos pSame = pos.getCollisionShape(f);
            BlockPos pUp = pSame.above();
            BlockPos pDown = pSame.below();
            if (world.getBlockState(pSame).getBlock() == this) {
               world.getBlockTicks().scheduleTick(pSame, this, 1);
            }

            if (world.getBlockState(pSame).isSolidRender() && world.getBlockState(pUp).getBlock() == this) {
               world.getBlockTicks().scheduleTick(pUp, this, 1);
            }

            if (world.getBlockState(pDown).getBlock() == this) {
               world.getBlockTicks().scheduleTick(pDown, this, 1);
            }
         }

      }
   }

   public void randomTick(World worldIn, BlockPos pos, BlockState state, Random rand) {
      if (!worldIn.isClientSide) {
         if (SRPConfigWorld.residueFlammableWave && (worldIn.getBlockState(pos.north()).getBlock() == Blocks.FIRE || worldIn.getBlockState(pos.south()).getBlock() == Blocks.FIRE || worldIn.getBlockState(pos.east()).getBlock() == Blocks.FIRE || worldIn.getBlockState(pos.west()).getBlock() == Blocks.FIRE || worldIn.getBlockState(pos.above()).getBlock() == Blocks.FIRE || worldIn.getBlockState(pos.below()).getBlock() == Blocks.FIRE)) {
            worldIn.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
            SRPResidueFireManager.lightAndTrack(worldIn, pos, 6);
            this.scheduleInclineNeighbors(worldIn, pos);
            worldIn.playSound((PlayerEntity)null, pos, SoundEvents.field_187646_bt, SoundCategory.BLOCKS, 0.7F, 1.1F + worldIn.random.nextFloat() * 0.2F);
            if (worldIn instanceof ServerWorld) {
               ((ServerWorld)worldIn).sendParticles(ParticleTypes.SMOKE_NORMAL, (double)pos.getX() + (double)0.5F, (double)pos.getY() + 0.6, (double)pos.getZ() + (double)0.5F, 1, (double)0.0F, 0.02, (double)0.0F, (double)0.0F, new int[0]);
            }

            return;
         }

         if (worldIn.getDifficulty() == Difficulty.PEACEFUL) {
            return;
         }

         if (!worldIn.getBlockState(pos.below()).isSolidRender()) {
            worldIn.setBlock(pos, Blocks.AIR.defaultBlockState());
            return;
         }

         if (rand.nextDouble() < (double)0.5F) {
            if (worldIn.getBiome(pos) instanceof BiomeParasiteBase) {
               BlockParasiteSpreading.spreadBiomeBlockStain(worldIn, pos, rand);
               return;
            }

            int heart = ParasiteEventWorld.canBiomeStillExist(worldIn, pos, true);
            if (heart > 0) {
               BlockParasiteSpreading.SpreadBiome(worldIn, pos, heart, ParasiteEventWorld.canBiomeStillExistType(worldIn, pos, true));
            }
         }

         if (!SRPConfig.allowMobs) {
            return;
         }

         List<Entity> serverList = worldIn.field_72996_f;
         int count = 0;

         for(int x = 0; x < serverList.size(); ++x) {
            if (serverList.get(x) instanceof EntityPBeckon) {
               ++count;
               if (count > SRPConfig.nexusVenkrolCap || this.getDistanceSq(pos, (Entity)serverList.get(x)) < (double)(SRPConfig.nexusVenkrolDis * SRPConfig.nexusVenkrolDis)) {
                  return;
               }
            }
         }

         if (SRPConfigSystems.rsResidueY <= pos.getY()) {
            if (SRPConfigSystems.useEvolution) {
               int chance = this.getEvoResidue(SRPSaveData.get(worldIn).getEvolutionPhase(SRPSaveData.getDimId(worldIn)));
               if (chance <= 0) {
                  return;
               }

               if (rand.nextInt(chance) == 0) {
                  if (SRPConfigSystems.rsSkyResidue && !worldIn.canSeeSky(new BlockPos((double)pos.getX() + (double)0.5F, (double)pos.getY() + (double)0.5F, (double)pos.getZ() + (double)0.5F))) {
                     return;
                  }

                  if (ParasiteEventEntity.getRSchance(worldIn) > (double)0.0F) {
                     this.spawnVenkorl(pos, worldIn);
                  }
               }
            } else {
               if (SRPConfigSystems.rsVenkrolChance <= 0) {
                  return;
               }

               if (rand.nextInt(SRPConfigSystems.rsVenkrolChance) == 0) {
                  if (SRPConfigSystems.rsSkyResidue && !worldIn.canSeeSky(new BlockPos((double)pos.getX() + (double)0.5F, (double)pos.getY() + (double)0.5F, (double)pos.getZ() + (double)0.5F))) {
                     return;
                  }

                  this.spawnVenkorl(pos, worldIn);
               }
            }
         }
      }

   }

   private double getDistanceSq(BlockPos pos, Entity entityIn) {
      double d0 = (double)pos.getX() - entityIn.getX();
      double d1 = (double)pos.getY() - entityIn.getY();
      double d2 = (double)pos.getZ() - entityIn.getZ();
      return d0 * d0 + d1 * d1 + d2 * d2;
   }

   public boolean isFlammable(IBlockReader world, BlockPos pos, Direction face) {
      return SRPConfigWorld.residueFlammableWave;
   }

   public int getFlammability(IBlockReader world, BlockPos pos, Direction face) {
      return SRPConfigWorld.residueFlammableWave ? 200 : 0;
   }

   public int getFireSpreadSpeed(IBlockReader world, BlockPos pos, Direction face) {
      return SRPConfigWorld.residueFlammableWave ? 300 : 0;
   }

   private void spawnVenkorl(BlockPos pos, World worldIn) {
      EntityVenkrol entityOut = new EntityVenkrol(worldIn);
      entityOut.setPos((double)pos.getX() + (double)0.5F, (double)(pos.getY() + 1), (double)pos.getZ() + (double)0.5F);
      if (!entityOut.level.noCollision(entityOut, entityOut.getBoundingBox()).isEmpty()) {
         entityOut.remove();
      } else {
         worldIn.addFreshEntity(entityOut);
         if (SRPConfigSystems.rsSounds) {
            if (SRPConfigSystems.disloGrowlNoise) {
               if (SRPSaveData.get(entityOut.level).getCurrentCode(SRPSaveData.getDimId(entityOut.level), 15) == 0) {
                  entityOut.playSound(SRPSounds.VENKROLSI.get(), 4.0F, 1.0F);
               }
            } else {
               entityOut.playSound(SRPSounds.VENKROLSI.get(), 4.0F, 1.0F);
            }
         }

      }
   }

   private void igniteIfPossible(World world, BlockPos pos) {
      if (world.isEmptyBlock(pos.above())) {
         world.setBlock(pos.above(), Blocks.FIRE.defaultBlockState(), 3);
      }

   }

   private boolean anyNeighborIsFire(World world, BlockPos pos) {
      return world.getBlockState(pos.north()).getBlock() == Blocks.FIRE || world.getBlockState(pos.south()).getBlock() == Blocks.FIRE || world.getBlockState(pos.east()).getBlock() == Blocks.FIRE || world.getBlockState(pos.west()).getBlock() == Blocks.FIRE || world.getBlockState(pos.above()).getBlock() == Blocks.FIRE || world.getBlockState(pos.below()).getBlock() == Blocks.FIRE;
   }

   private void sizzle(World world, BlockPos pos) {
      world.playSound((PlayerEntity)null, pos, SoundEvents.field_187646_bt, SoundCategory.BLOCKS, 0.7F, 1.1F + world.random.nextFloat() * 0.2F);
      double x = (double)pos.getX() + (double)0.5F;
      double y = (double)pos.getY() + 0.6;
      double z = (double)pos.getZ() + (double)0.5F;
      if (world.isClientSide) {
         world.addParticle(ParticleTypes.SMOKE_NORMAL, x, y, z, (double)0.0F, 0.02, (double)0.0F, new int[0]);
      } else if (world instanceof ServerWorld) {
         ((ServerWorld)world).sendParticles(ParticleTypes.SMOKE_NORMAL, x, y, z, 1, (double)0.0F, 0.02, (double)0.0F, (double)0.0F, new int[0]);
      }

   }

   private void igniteShort(World world, BlockPos pos) {
      int TTL = 5;
      SRPResidueFireManager.lightAndTrack(world, pos.above(), 5);
   }

   public void createBlockStateDefinition(BlockState state, World world, BlockPos pos, Block neighborBlock, BlockPos neighborPos) {
      super.createBlockStateDefinition(state, world, pos, neighborBlock, neighborPos);
      if (!world.isClientSide) {
         if (SRPConfigWorld.residueFlammableWave) {
            if (this.anyNeighborIsFire(world, pos)) {
               world.getBlockTicks().scheduleTick(pos, this, 1);
            }

         }
      }
   }

   public void onRemove(World world, BlockPos pos, BlockState state) {
      super.onRemove(world, pos, state);
      BlockPos up = pos.above();
      if (world.getBlockState(up).getBlock() == Blocks.FIRE) {
         world.removeBlock(up);
      }

   }

   public void onPlace(BlockState state, World world, BlockPos pos, BlockState oldState, boolean isMoving) {
      super.onPlace(state, world, pos, oldState, isMoving);
      if (!world.isClientSide) {
         if (SRPConfigWorld.residueFlammableWave) {
            if (this.anyNeighborIsFire(world, pos)) {
               world.getBlockTicks().scheduleTick(pos, this, 1);
            }

         }
      }
   }

    private int getEvoResidue(byte in) {
        switch (in) {
            case 1: return SRPConfigSystems.phaseResidueOne;
            case 2: return SRPConfigSystems.phaseResidueTwo;
            case 3: return SRPConfigSystems.phaseResidueThree;
            case 4: return SRPConfigSystems.phaseResidueFour;
            case 5: return SRPConfigSystems.phaseResidueFive;
            case 6: return SRPConfigSystems.phaseResidueSix;
            case 7: return SRPConfigSystems.phaseResidueSeven;
            case 8: return SRPConfigSystems.phaseResidueEight;
            default: return -5;
        }
    }

   public BlockState func_176221_a(BlockState state, IBlockReader world, BlockPos pos) {
      boolean underIsInfestedNormal = false;
      BlockState below = world.getBlockState(pos.below());
      Block b = below.getBlock();
      ResourceLocation rl = b.getRegistryName();
      if (rl != null) {
         String domain = rl.getNamespace();
         String path = rl.getPath();
         boolean idMatch = "srparasites".equals(domain) && path.startsWith("infested");
         boolean normalGeom = b.getRenderShape(below) == BlockRenderType.MODEL && b.func_149686_d(below) && b.getShape(below);
         underIsInfestedNormal = idMatch && normalGeom;
      }

      return state.setValue(INFESTED_BASE, underIsInfestedNormal);
   }

    @Override
    public void entityInside(BlockState state, World worldIn, BlockPos pos, Entity entityIn) {
        if (!worldIn.isClientSide) {
            if (0.5D > worldIn.random.nextDouble() && entityIn.tickCount % 20 != 0) {
                return;
            }
            boolean isParasite = entityIn.getType().getRegistryName() != null
                    && SRPMain.MOD_ID.equals(entityIn.getType().getRegistryName().getNamespace());
            if (!isParasite && entityIn instanceof LivingEntity) {
                LivingEntity target = (LivingEntity) entityIn;
            if (!target.hasEffect(SRPPotions.COTH_E.get()) && !target.hasEffect(SRPPotions.EPEL_E.get())) {
                        target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                    }
                }
            }
      if (entityIn.onGround && entityIn instanceof LivingEntity && !entityIn.isShiftKeyDown()) {
         entityIn.xd *= 0.86;
         entityIn.zd *= 0.86;
        }
        super.entityInside(state, worldIn, pos, entityIn);
    }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(SOURCE, INFESTED_BASE);
   }
}
