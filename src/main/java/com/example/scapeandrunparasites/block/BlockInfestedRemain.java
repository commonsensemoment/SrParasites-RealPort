package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.List;
import java.util.Random;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.potion.EffectInstance;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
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

    public BlockInfestedRemain() {
        super(AbstractBlock.Properties.of(Material.PLANT)
                .sound(SoundType.GRASS)
                .noCollission()
                .noOcclusion()
                .randomTicks());
        this.registerDefaultState(this.stateDefinition.any().setValue(SOURCE, 0));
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

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (worldIn.getDifficulty() == Difficulty.PEACEFUL) return;

        if (!worldIn.getBlockState(pos.below()).getMaterial().isSolid()) {
            worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            return;
        }

        if (0.5D > rand.nextDouble()) {
            // TODO: Hook up BiomeParasite & ParasiteEventWorld.spreadBiomeBlockStain / SpreadBiome once worldgen is ported
        }

        if (!SRPConfig.allowMobs) return;

        if (SRPConfigSystems.rsResidueY <= pos.getY() && !SRPConfigSystems.useEvolution) {
            if (SRPConfigSystems.rsVenkrolChance <= 0) return;

            if (rand.nextInt(SRPConfigSystems.rsVenkrolChance) == 0) {
                if (SRPConfigSystems.rsSkyResidue && !worldIn.canSeeSky(pos)) {
                    return;
                }

                EntityType<?> beckonType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(SRPMain.MOD_ID, "beckon_si"));
                if (beckonType == null) return;

                AxisAlignedBB box = new AxisAlignedBB(pos).inflate(SRPConfigMobs.venkrolsiiiRange - 1, SRPConfigMobs.venkrolsiiiRangeY, SRPConfigMobs.venkrolsiiiRange - 1);
                List<Entity> nearbyBeckons = worldIn.getEntities((Entity) null, box, e -> e.getType() == beckonType);
                if (nearbyBeckons.isEmpty()) {
                    Entity spawned = beckonType.spawn(worldIn, null, null, pos.above(), SpawnReason.NATURAL, false, false);
                    if (spawned != null && SRPConfigSystems.rsSounds) {
                        worldIn.playSound(null, pos.above(), SRPSounds.VENKROLSI.get(), SoundCategory.HOSTILE, 4.0F, 1.0F);
                    }
                }
            }
        }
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
                if (!target.hasEffect(SRPPotions.COTH_E.get())) {
                    if (target.hasEffect(SRPPotions.EPEL_E.get())) {
                        if (worldIn.random.nextDouble() >= SRPConfigSystems.epelChanceCOTH) {
                            target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                        }
                    } else {
                        target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                    }
                }
            }
        }
        super.entityInside(state, worldIn, pos, entityIn);
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(SOURCE);
    }
}
