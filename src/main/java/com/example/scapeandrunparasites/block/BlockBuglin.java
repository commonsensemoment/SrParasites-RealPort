package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;

public class BlockBuglin extends BlockBase {
    protected static final VoxelShape TUNNEL_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D);

    public BlockBuglin(float hardness, boolean tickRandom, float resistance) {
        super(createProps(Material.PLANT, hardness, resistance, tickRandom)
                .sound(SoundType.GRASS)
                .noCollission()
                .noOcclusion());
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
        if (worldIn.getDifficulty() == Difficulty.PEACEFUL || !SRPConfigMobs.lodoEnabled) return;

        EntityType<?> buglinType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(SRPMain.MOD_ID, "buglin"));
        if (buglinType == null) return;

        AxisAlignedBB immediateBox = new AxisAlignedBB(pos).inflate(1.0D);
        List<Entity> nearbyBuglins = worldIn.getEntities((Entity) null, immediateBox, e -> e.getType() == buglinType);
        if (nearbyBuglins.isEmpty()) {
            AxisAlignedBB areaBox = new AxisAlignedBB(pos).inflate(16.0D);
            List<Entity> areaParasites = worldIn.getEntities((Entity) null, areaBox,
                    e -> e.getType().getRegistryName() != null && SRPMain.MOD_ID.equals(e.getType().getRegistryName().getNamespace()));
            if (areaParasites.size() <= 10) {
                buglinType.spawn(worldIn, null, null, pos, SpawnReason.NATURAL, false, false);
            }
        }
    }

    @Override
    public boolean dropFromExplosion(Explosion explosionIn) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader worldIn, BlockPos pos, ISelectionContext context) {
        return TUNNEL_SHAPE;
    }
}
