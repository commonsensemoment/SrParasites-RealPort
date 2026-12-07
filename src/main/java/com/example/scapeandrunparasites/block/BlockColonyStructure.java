package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;

public class BlockColonyStructure extends BlockBase {
    public static final IntegerProperty ACTIVE = IntegerProperty.create("active", 0, 3);

    public BlockColonyStructure(Material material, float hardness, boolean tickRandom, float resistance) {
        super(material, hardness, tickRandom, resistance);
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, 0));
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3) || !SRPConfigWorld.coloniesActivated) return;

        // TODO: Check SRPWorldData.get(worldIn).nearestColonyPosition(pos, false) != null once SRPWorldData is ported
        int meta = state.getValue(ACTIVE);
        if (meta > 0) {
            EntityType<?> architectType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(SRPMain.MOD_ID, "architect"));
            if (architectType != null) {
                AxisAlignedBB box = new AxisAlignedBB(pos).inflate(20.0D, 5.0D, 20.0D);
                List<Entity> nearby = worldIn.getEntities((Entity) null, box, e -> e.getType() == architectType);
                if (nearby.isEmpty()) {
                    architectType.spawn(worldIn, null, null, pos.above(), SpawnReason.MOB_SUMMONED, false, false);
                }
            }
        }

        // TODO: Generate WorldGenParasiteColonyB1/B2/B3/BS1 pillars once worldgen features are ported
    }

    protected void placePillarBlock(World worldIn, BlockPos pos, boolean checkCanister) {
        int range = 10;
        for (int x = pos.getX() - range; x <= pos.getX() + range; ++x) {
            for (int z = pos.getZ() - range; z <= pos.getZ() + range; ++z) {
                BlockPos targetPos = new BlockPos(x, pos.getY(), z);
                BlockState targetState = worldIn.getBlockState(targetPos);
                float hardness = targetState.getDestroySpeed(worldIn, targetPos);
                if (hardness >= 0.0F && hardness <= 7.0F && !(targetState.getBlock() instanceof BlockBase)) {
                    worldIn.removeBlock(targetPos, false);
                }
            }
        }

        // TODO: Set ParasiteStain FLESH variant & ParasiteCanisterActive once those blocks are registered in SRPBlocks
        if (checkCanister) {
            AxisAlignedBB itemBox = new AxisAlignedBB(pos).inflate(32.0D, 16.0D, 32.0D);
            List<ItemEntity> items = worldIn.getEntitiesOfClass(ItemEntity.class, itemBox);
            if (items.size() > 7) {
                // TODO: worldIn.setBlock(pos.north(), SRPBlocks.ParasiteCanisterActive.get().defaultBlockState(), 3);
            }
        }
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.BLOCK;
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }
}
