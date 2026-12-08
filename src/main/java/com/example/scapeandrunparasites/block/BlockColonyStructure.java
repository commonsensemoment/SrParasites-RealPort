package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityKol;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyB1;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyB2;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyB3;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyBS1;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyBase;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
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

        SRPWorldData data = SRPWorldData.get(worldIn);
        if (data.nearestColonyPosition(pos, false) == null) return;

        int meta = state.getValue(ACTIVE);
        if (meta > 0) {
            AxisAlignedBB box = new AxisAlignedBB(pos).inflate(20.0D, 5.0D, 20.0D);
            List<EntityKol> moblist = worldIn.getEntitiesOfClass(EntityKol.class, box);
            if (moblist.isEmpty()) {
                ParasiteEventEntity.spawnFromBlock(worldIn, new String[]{"srparasites:architect;1"}, 5, pos.above());
            }
        }

        switch (meta) {
            case 1:
                if (rand.nextBoolean()) {
                    if (rand.nextInt(4) == 0) {
                        if (this.makePillar(worldIn, pos, 23, 4)) {
                            WorldGenParasiteColonyBase tree = new WorldGenParasiteColonyB3(false, 2);
                            tree.generate(worldIn, new Random(), pos.above());
                        }
                    } else if (rand.nextBoolean()) {
                        if (this.makePillar(worldIn, pos, 23, 4)) {
                            WorldGenParasiteColonyBase tree = new WorldGenParasiteColonyB2(false, 2);
                            tree.generate(worldIn, new Random(), pos.above());
                        }
                    } else if (this.makePillar(worldIn, pos, 23, 4)) {
                        WorldGenParasiteColonyBase tree = new WorldGenParasiteColonyB1(false, 2);
                        tree.generate(worldIn, new Random(), pos.above());
                    }
                }
                break;
            case 2:
                if (rand.nextBoolean()) {
                    if (this.makePillar(worldIn, pos, 13, 3)) {
                        WorldGenParasiteColonyBS1 tree = new WorldGenParasiteColonyBS1(false, 2);
                        tree.generate(worldIn, new Random(), pos.above());
                    }
                }
                break;
        }
    }

    private boolean makePillar(World worldIn, BlockPos pos, int totalCheck, int blocks) {
        pos = pos.above();
        int times = 0;
        Block look = worldIn.getBlockState(pos).getBlock();

        while (blocks > 0) {
            if (look == SRPBlocks.ParasiteStain.get()) {
                ++times;
                pos = pos.above();
                look = worldIn.getBlockState(pos).getBlock();
                if (times >= totalCheck) {
                    return true;
                }
            } else {
                ++times;
                boolean reached = times >= totalCheck;
                --blocks;
                this.placePillarBlock(worldIn, pos, 0 >= blocks);
                pos = pos.above();
                look = worldIn.getBlockState(pos).getBlock();
                if (reached) {
                    return true;
                }
            }
        }
        return false;
    }

    protected void placePillarBlock(World worldIn, BlockPos pos, boolean checkCanister) {
        int range = 10;
        for (int x = pos.getX() - range; pos.getX() + range >= x; ++x) {
            for (int z = pos.getZ() - range; pos.getZ() + range >= z; ++z) {
                BlockPos targetPos = new BlockPos(x, pos.getY(), z);
                BlockState targetState = worldIn.getBlockState(targetPos);
                float hardness = targetState.getDestroySpeed(worldIn, targetPos);
                if (7.0F >= hardness && !(targetState.getBlock() instanceof BlockBase)) {
                    worldIn.setBlock(targetPos, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        worldIn.setBlock(pos, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), 3);
        if (checkCanister) {
            AxisAlignedBB itemBox = new AxisAlignedBB(pos).inflate(32.0D, 16.0D, 32.0D);
            List<ItemEntity> items = worldIn.getEntitiesOfClass(ItemEntity.class, itemBox);
            if (items.size() > 7) {
                worldIn.setBlock(pos.north(), SRPBlocks.ParasiteCanisterActive.get().defaultBlockState(), 3);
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
